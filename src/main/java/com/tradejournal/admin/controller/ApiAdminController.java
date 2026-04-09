package com.tradejournal.admin.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.repository.UserRepository;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.billing.domain.BillingCycle;
import com.tradejournal.billing.domain.BillingPaymentStatus;
import com.tradejournal.billing.domain.BillingPlan;
import com.tradejournal.billing.domain.BillingSubscription;
import com.tradejournal.billing.domain.BillingInvoice;
import com.tradejournal.billing.domain.PlanType;
import com.tradejournal.billing.domain.SubscriptionStatus;
import com.tradejournal.billing.repository.BillingInvoiceRepository;
import com.tradejournal.billing.repository.BillingSubscriptionRepository;
import com.tradejournal.shared.security.JwtAuthFilter;
import com.tradejournal.trade.domain.Trade;
import com.tradejournal.trade.domain.TradeMistakeTag;
import com.tradejournal.trade.repository.TradeMistakeTagRepository;
import com.tradejournal.trade.repository.TradeRepository;
import com.tradejournal.trade.service.TradeImageService;
import com.tradejournal.trade.service.TradeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@RestController
@RequestMapping("/api/admin")
public class ApiAdminController {

    private static final DateTimeFormatter BILL_DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH);
    private static final double PRO_MONTHLY_PRICE = 29.0;

    private final UserRepository userRepository;
    private final TradeRepository tradeRepository;
    private final TradeMistakeTagRepository tradeMistakeTagRepository;
    private final UserService userService;
    private final TradeService tradeService;
    private final TradeImageService tradeImageService;
    private final BillingSubscriptionRepository billingSubscriptionRepository;
    private final BillingInvoiceRepository billingInvoiceRepository;

    public ApiAdminController(
            UserRepository userRepository,
            TradeRepository tradeRepository,
            TradeMistakeTagRepository tradeMistakeTagRepository,
            UserService userService,
            TradeService tradeService,
            TradeImageService tradeImageService,
            BillingSubscriptionRepository billingSubscriptionRepository,
            BillingInvoiceRepository billingInvoiceRepository
    ) {


        this.userRepository = userRepository;
        this.tradeRepository = tradeRepository;
        this.tradeMistakeTagRepository = tradeMistakeTagRepository;
        this.userService = userService;
        this.tradeService = tradeService;
        this.tradeImageService = tradeImageService;
        this.billingSubscriptionRepository = billingSubscriptionRepository;
        this.billingInvoiceRepository = billingInvoiceRepository;
    }

    // ─── Analytics Detail DTO records ─────────────────────────────────────────────
    private record _AbnormalTmp(String user, int count, String activity, String severity, String date) {}
    private record _SuspiciousTmp(String user, String reason, String flaggedDate) {}

    // ─── Analytics Detail (Engagement Trend, Cohort, R-distribution, Session, Monitoring) ──
    @GetMapping("/analytics/detail")
    public ResponseEntity<?> getAnalyticsDetail(
            @RequestParam(name = "period", defaultValue = "30") String period,
            HttpServletRequest request
    ) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        int days = switch (period) {
            case "60" -> 60;
            case "90" -> 90;
            case "ALL" -> 365;
            default -> 30;
        };

        List<User> allUsers = userRepository.findAll(Sort.by(Sort.Direction.ASC, "createdAt"));
        Map<String, User> traderUserMap = allUsers.stream()
                .filter(u -> u.getRole() == null || !"ADMIN".equalsIgnoreCase(u.getRole()))
                .collect(java.util.stream.Collectors.toMap(User::getId, u -> u, (a, b) -> a));

        List<Trade> allTrades = tradeRepository.findAll(Sort.by(Sort.Direction.ASC, "entryTime"));
        List<Trade> traderTrades = allTrades.stream()
                .filter(t -> t.getUser() != null && traderUserMap.containsKey(t.getUser().getId()))
                .toList();

        Map<LocalDate, java.util.Set<String>> activeUsersByDay = new LinkedHashMap<>();
        Map<String, java.util.Set<LocalDate>> activeDaysByUser = new LinkedHashMap<>();
        Map<String, List<Trade>> tradesByUser = new LinkedHashMap<>();
        Map<String, String> tradeOwnerByTradeId = new LinkedHashMap<>();
        java.util.Set<String> traderUserIds = traderUserMap.keySet();

        for (Trade t : traderTrades) {
            if (t.getUser() == null) continue;
            LocalDate date = resolveTradeDateLocal(t);
            if (date == null) continue;
            String uid = t.getUser().getId();
            activeUsersByDay.computeIfAbsent(date, k -> new java.util.LinkedHashSet<>()).add(uid);
            activeDaysByUser.computeIfAbsent(uid, k -> new java.util.LinkedHashSet<>()).add(date);
            tradesByUser.computeIfAbsent(uid, k -> new ArrayList<>()).add(t);
            tradeOwnerByTradeId.put(t.getId(), uid);
        }

        List<TradeMistakeTag> allMistakeLinks = tradeMistakeTagRepository.findAll();

        // Engagement trend
        LocalDate today = LocalDate.now();
        LocalDate trendStart = today.minusDays(days - 1);
        List<Map<String, Object>> engagementTrend = new ArrayList<>();
        for (LocalDate day = trendStart; !day.isAfter(today); day = day.plusDays(1)) {
            long dau = activeUsersByDay.getOrDefault(day, java.util.Set.of()).size();
            long wau = unionCount(activeUsersByDay, day.minusDays(6), day, traderUserIds);
            long mau = unionCount(activeUsersByDay, day.minusDays(29), day, traderUserIds);
            engagementTrend.add(Map.of(
                    "date", day.format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)),
                    "dau", dau, "wau", wau, "mau", mau
            ));
        }

        // Trade distribution (per-user histogram)
        long d0_5 = 0, d5_10 = 0, d10_20 = 0, d20p = 0;
        for (User u : traderUserMap.values()) {
            int cnt = tradesByUser.getOrDefault(u.getId(), List.of()).size();
            if (cnt <= 5) d0_5++;
            else if (cnt <= 10) d5_10++;
            else if (cnt <= 20) d10_20++;
            else d20p++;
        }
        List<Map<String, Object>> tradeDistribution = List.of(
                Map.of("bucket", "0-5 trades", "users", d0_5),
                Map.of("bucket", "5-10 trades", "users", d5_10),
                Map.of("bucket", "10-20 trades", "users", d10_20),
                Map.of("bucket", "20+ trades", "users", d20p)
        );

        // R Multiple Distribution
        long rMinus2 = 0, rMinus1 = 0, rZero = 0, rOne = 0, rTwo = 0, rThree = 0;
        for (Trade t : traderTrades) {
            if (!t.hasKnownRMultiple()) continue;
            double r = t.getRMultiple();
            if (r <= -2.0) rMinus2++;
            else if (r < 0) rMinus1++;
            else if (Math.abs(r) < 0.0001) rZero++;
            else if (r <= 1.0) rOne++;
            else if (r <= 2.0) rTwo++;
            else rThree++;
        }
        List<Map<String, Object>> rDistribution = List.of(
                Map.<String, Object>of("bucket", "< -2R", "count", rMinus2),
                Map.<String, Object>of("bucket", "-2R to -1R", "count", rMinus1),
                Map.<String, Object>of("bucket", "-1R to 0R", "count", rZero),
                Map.<String, Object>of("bucket", "0R to 1R", "count", rOne),
                Map.<String, Object>of("bucket", "1R to 2R", "count", rTwo),
                Map.<String, Object>of("bucket", "2R to 3R", "count", Math.max(0, rTwo - rThree)),
                Map.<String, Object>of("bucket", "> 3R", "count", rThree)
        );

        // Session performance
        List<Map<String, Object>> sessionPerformance = new ArrayList<>();
        for (String rawSession : List.of("LONDON", "NEW_YORK", "ASIA")) {
            String sessionKey = rawSession.toUpperCase(Locale.ENGLISH);
            List<Trade> sessTrades = traderTrades.stream()
                    .filter(t -> sessionKey.equals(t.getSession() != null ? t.getSession().toUpperCase(Locale.ENGLISH) : ""))
                    .toList();
            double avgR = sessTrades.stream().filter(Trade::hasKnownRMultiple)
                    .mapToDouble(Trade::getRMultiple).average().orElse(0.0);
            double totalPnl = Math.round(sessTrades.stream().mapToDouble(Trade::getPnl).sum() * 100.0) / 100.0;
            String label = switch (rawSession) {
                case "LONDON" -> "London Open";
                case "NEW_YORK" -> "NY Open";
                case "ASIA" -> "Asia Open";
                default -> rawSession;
            };
            sessionPerformance.add(Map.of(
                    "name", label,
                    "avgR", round2(avgR),
                    "totalPnL", totalPnl,
                    "trades", sessTrades.size()
            ));
        }

        // Cohort retention (weekly, last 6 weeks)
        LocalDate cohortStart = today.minusWeeks(6);
        Map<LocalDate, List<User>> cohortMap = new LinkedHashMap<>();
        for (User u : traderUserMap.values()) {
            if (u.getCreatedAt() == null) continue;
            LocalDate w = startOfWeek(u.getCreatedAt().toLocalDate());
            if (!w.isBefore(cohortStart)) {
                cohortMap.computeIfAbsent(w, k -> new ArrayList<>()).add(u);
            }
        }
        List<LocalDate> cohortWeeks = cohortMap.keySet().stream().sorted().toList();
        List<Map<String, Object>> cohortRows = new ArrayList<>();
        for (LocalDate week : cohortWeeks) {
            List<User> cohortUsers = cohortMap.getOrDefault(week, List.of());
            List<Integer> values = new ArrayList<>();
            for (int offset = 0; offset < 6; offset++) {
                if (offset == 0) {
                    values.add(100);
                    continue;
                }
                LocalDate targetWeek = week.plusWeeks(offset);
                long retained = cohortUsers.stream()
                        .filter(u -> activeDaysByUser.getOrDefault(u.getId(), java.util.Set.of()).stream()
                                .map(this::startOfWeek)
                                .anyMatch(targetWeek::equals))
                        .count();
                values.add(cohortUsers.isEmpty() ? 0 : (int) Math.round((retained * 100.0) / cohortUsers.size()));
            }
            cohortRows.add(new LinkedHashMap<String, Object>() {{
                put("cohort", week.format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)));
                put("users", cohortUsers.size());
                put("weeks", values);
            }});
        }

        // Abnormal activity (trade volume outlier)
        List<Integer> tradeCounts = traderUserMap.values().stream()
                .map(u -> tradesByUser.getOrDefault(u.getId(), List.of()).size())
                .toList();
        double avgCount = tradeCounts.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        double variance = tradeCounts.stream().mapToDouble(c -> Math.pow(c - avgCount, 2)).average().orElse(0.0);
        double threshold = avgCount + Math.sqrt(variance);
        List<_AbnormalTmp> abnormalTmp = traderUserMap.values().stream()
                .map(u -> {
                    int cnt = tradesByUser.getOrDefault(u.getId(), List.of()).size();
                    LocalDateTime last = tradesByUser.getOrDefault(u.getId(), List.of()).stream()
                            .map(this::resolveTradeCreatedAt)
                            .filter(Objects::nonNull)
                            .max(LocalDateTime::compareTo).orElse(null);
                    String sev = cnt > avgCount * 3 ? "HIGH" : cnt > avgCount * 2 ? "MEDIUM" : "LOW";
                    String dateStr = last != null ? last.format(DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH)) : "N/A";
                    return new _AbnormalTmp(u.getUsername(), cnt, "Trade volume outlier", sev, dateStr);
                })
                .filter(obj -> obj.count() >= Math.max(8, (int) Math.ceil(threshold)))
                .sorted(Comparator.comparingInt(_AbnormalTmp::count).reversed())
                .limit(6)
                .toList();
        List<Map<String, Object>> abnormalUsers = new ArrayList<>();
        int idx = 0;
        for (_AbnormalTmp row : abnormalTmp) {
            abnormalUsers.add(Map.of(
                    "id", idx++,
                    "user", row.user(),
                    "activity", row.activity(),
                    "count", row.count(),
                    "severity", row.severity(),
                    "date", row.date()
            ));
        }

        // Suspicious users (high loss rate or mistake density)
        Map<String, Long> mistakesByUser = allMistakeLinks.stream()
                .filter(l -> l.getTrade() != null && tradeOwnerByTradeId.containsKey(l.getTrade().getId()))
                .collect(java.util.stream.Collectors.groupingBy(l -> tradeOwnerByTradeId.get(l.getTrade().getId()), java.util.stream.Collectors.counting()));
        List<_SuspiciousTmp> suspiciousTmp = traderUserMap.values().stream()
                .map(u -> {
                    List<Trade> ut = tradesByUser.getOrDefault(u.getId(), List.of());
                    long tc = ut.size();
                    long lc = ut.stream().filter(t -> "LOSS".equalsIgnoreCase(t.getResult())).count();
                    long mc = mistakesByUser.getOrDefault(u.getId(), 0L);
                    double lr = tc == 0 ? 0 : lc * 100.0 / tc;
                    double mr = tc == 0 ? 0 : mc * 100.0 / tc;
                    String reason = lr >= 80 && tc >= 10 ? "High loss concentration" : "High mistake density";
                    double metricVal = lr >= 80 && tc >= 10 ? lr : mr;
                    LocalDateTime last = ut.stream().map(this::resolveTradeCreatedAt).filter(Objects::nonNull)
                            .max(LocalDateTime::compareTo).orElse(null);
                    String flaggedDate = last != null ? last.format(DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH)) : "N/A";
                    return new _SuspiciousTmp(u.getUsername(), reason, flaggedDate);
                })
                .filter(obj -> obj.reason().equals("High loss concentration") || _extractDouble(obj.reason()) >= 60.0)
                .sorted(Comparator.comparing(_SuspiciousTmp::reason).thenComparing(_SuspiciousTmp::flaggedDate, Comparator.reverseOrder()))
                .limit(6)
                .toList();
        List<Map<String, Object>> suspiciousUsers = new ArrayList<>();
        int si = 0;
        for (_SuspiciousTmp row : suspiciousTmp) {
            suspiciousUsers.add(Map.of(
                    "id", si++,
                    "user", row.user(),
                    "reason", row.reason(),
                    "flaggedDate", row.flaggedDate()
            ));
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("engagementTrend", engagementTrend);
        response.put("tradeDistribution", tradeDistribution);
        response.put("rDistribution", rDistribution);
        response.put("sessionPerformance", sessionPerformance);
        response.put("cohortRows", cohortRows);
        response.put("abnormalUsers", abnormalUsers);
        response.put("suspiciousUsers", suspiciousUsers);
        response.put("periodDays", days);

        return ResponseEntity.ok(response);
    }

    private long unionCount(Map<LocalDate, java.util.Set<String>> activeUsersByDay, LocalDate start, LocalDate end, java.util.Set<String> traderUserIds) {
        java.util.Set<String> users = new java.util.LinkedHashSet<>();
        for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
            activeUsersByDay.getOrDefault(day, java.util.Set.of()).stream().filter(traderUserIds::contains).forEach(users::add);
        }
        return users.size();
    }

    private LocalDate startOfWeek(LocalDate date) {
        return date.with(java.time.DayOfWeek.MONDAY);
    }

    private double extractLeadingDouble(String value) {
        if (value == null) return 0.0;
        String numeric = value.split(" ")[0].replaceAll("[^0-9.]", "");
        return numeric.isBlank() ? 0.0 : Double.parseDouble(numeric);
    }

    private LocalDateTime resolveTradeCreatedAt(Trade t) {
        if (t == null) return null;
        if (t.getCreatedAt() != null) return t.getCreatedAt();
        if (t.getEntryTime() != null) return t.getEntryTime();
        return t.getTradeDate();
    }

    private LocalDate resolveTradeDateLocal(Trade t) {
        LocalDateTime dt = resolveTradeCreatedAt(t);
        return dt != null ? dt.toLocalDate() : null;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    // ─── Extra helpers ─────────────────────────────────────────────────────────
    private String normalizeLabel(String value) {
        return (value == null || value.isBlank()) ? "N/A" : value.trim();
    }

    // ─── Metrics ────────────────────────────────────────────────────────────────
    @GetMapping("/metrics")
    public ResponseEntity<?> getMetrics(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();
        List<User> allUsers = userRepository.findAll();
        List<Trade> allTrades = tradeRepository.findAll();
        long totalUsers = allUsers.size();
        long activeUsers = allUsers.stream().filter(User::isActive).count();
        long totalTrades = allTrades.size();
        LinkedHashMap<String, Object> m = new LinkedHashMap<>();
        m.put("totalUsers", totalUsers);
        m.put("activeUsers", activeUsers);
        m.put("totalTrades", totalTrades);
        return ResponseEntity.ok(m);
    }

    // ─── Analytics Overview ───────────────────────────────────────────────────
    @GetMapping("/analytics")
    public ResponseEntity<?> getAnalytics(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        List<User> allUsers = userRepository.findAll(Sort.by(Sort.Direction.ASC, "createdAt"));
        List<Trade> allTrades = tradeRepository.findAll(Sort.by(Sort.Direction.ASC, "entryTime"));
        List<User> traderUsers = allUsers.stream()
                .filter(u -> u.getRole() == null || !"ADMIN".equalsIgnoreCase(u.getRole()))
                .toList();

        long totalUsers = allUsers.size();
        long activeUsers = traderUsers.stream().filter(User::isActive).count();
        long totalTrades = allTrades.size();
        long winTrades = allTrades.stream().filter(t -> "WIN".equalsIgnoreCase(t.getResult())).count();
        long lossTrades = allTrades.stream().filter(t -> "LOSS".equalsIgnoreCase(t.getResult())).count();
        double winRate = totalTrades == 0 ? 0.0 : winTrades * 100.0 / totalTrades;
        double totalPnl = allTrades.stream().mapToDouble(Trade::getPnl).sum();

        Map<String, Long> symbolCounts = new LinkedHashMap<>();
        for (Trade t : allTrades) {
            String sym = normalizeLabel(t.getSymbol());
            symbolCounts.merge(sym, 1L, Long::sum);
        }
        Map<String, Long> setupCounts = new LinkedHashMap<>();
        for (Trade t : allTrades) {
            String s = normalizeLabel(t.getSetupName());
            setupCounts.merge(s, 1L, Long::sum);
        }

        List<Map<String, Object>> topSymbols = new ArrayList<>();
        symbolCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .forEach(e -> {
                    LinkedHashMap<String, Object> row = new LinkedHashMap<>();
                    row.put("label", e.getKey()); row.put("count", e.getValue());
                    topSymbols.add(row);
                });

        List<Map<String, Object>> topSetups = new ArrayList<>();
        setupCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .forEach(e -> {
                    LinkedHashMap<String, Object> row = new LinkedHashMap<>();
                    row.put("label", e.getKey()); row.put("count", e.getValue());
                    topSetups.add(row);
                });

        List<Map<String, Object>> topMistakes = new ArrayList<>();

        Map<LocalDate, Long> userGrowthMap = new LinkedHashMap<>();
        for (User u : allUsers) {
            if (u.getCreatedAt() != null) {
                LocalDate d = u.getCreatedAt().toLocalDate();
                userGrowthMap.merge(d, 1L, Long::sum);
            }
        }
        List<Map<String, Object>> userGrowth = new ArrayList<>();
        for (Map.Entry<LocalDate, Long> e : userGrowthMap.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("date", e.getKey().format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)));
            row.put("count", e.getValue());
            userGrowth.add(row);
        }

        Map<LocalDate, Long> tradeVolumeMap = new LinkedHashMap<>();
        for (Trade t : allTrades) {
            LocalDate d = resolveTradeDateLocal(t);
            if (d != null) tradeVolumeMap.merge(d, 1L, Long::sum);
        }
        List<Map<String, Object>> tradeVolume = new ArrayList<>();
        for (Map.Entry<LocalDate, Long> e : tradeVolumeMap.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("date", e.getKey().format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)));
            row.put("count", e.getValue());
            tradeVolume.add(row);
        }

        long adminCount = allUsers.stream().filter(u -> "ADMIN".equalsIgnoreCase(u.getRole())).count();
        long disabledCount = allUsers.stream().filter(u -> !u.isActive()).count();
        List<Map<String, Object>> userStatus = new ArrayList<>();
        LinkedHashMap<String, Object> s1 = new LinkedHashMap<>(); s1.put("label", "Active"); s1.put("value", Math.max(0L, activeUsers - adminCount)); userStatus.add(s1);
        LinkedHashMap<String, Object> s2 = new LinkedHashMap<>(); s2.put("label", "Inactive"); s2.put("value", 0L); userStatus.add(s2);
        LinkedHashMap<String, Object> s3 = new LinkedHashMap<>(); s3.put("label", "Disabled"); s3.put("value", disabledCount); userStatus.add(s3);

        long proCount = traderUsers.stream().filter(u -> u.getPlanType() == PlanType.PRO).count();
        long standardCount = traderUsers.stream().filter(u -> u.getPlanType() == null || u.getPlanType() == PlanType.STANDARD).count();
        List<Map<String, Object>> planDistribution = new ArrayList<>();
        LinkedHashMap<String, Object> p1 = new LinkedHashMap<>(); p1.put("label", "Standard"); p1.put("value", standardCount); planDistribution.add(p1);
        LinkedHashMap<String, Object> p2 = new LinkedHashMap<>(); p2.put("label", "Pro"); p2.put("value", proCount); planDistribution.add(p2);

        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("totalUsers", totalUsers);
        response.put("activeUsers", activeUsers);
        response.put("totalTrades", totalTrades);
        response.put("winTrades", winTrades);
        response.put("lossTrades", lossTrades);
        response.put("winRate", round2(winRate));
        response.put("totalPnl", round2(totalPnl));
        response.put("topSymbols", topSymbols);
        response.put("topSetups", topSetups);
        response.put("topMistakes", topMistakes);
        response.put("userGrowth", userGrowth);
        response.put("tradeVolume", tradeVolume);
        response.put("userStatus", userStatus);
        response.put("planDistribution", planDistribution);
        return ResponseEntity.ok(response);
    }

    // ─── Billing Overview ──────────────────────────────────────────────────────
    @GetMapping("/billing")
    public ResponseEntity<?> getBillingOverview(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        LocalDate today = LocalDate.now();
        LocalDateTime trialCutoff = LocalDateTime.now().minusDays(7);
        List<User> allUsers = userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<User> customers = allUsers.stream()
                .filter(u -> u.getRole() == null || !"ADMIN".equalsIgnoreCase(u.getRole()))
                .toList();
        ensureBillingData(customers, trialCutoff, today);

        List<BillingSubscription> subs = billingSubscriptionRepository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(s -> s.getUser() != null && customers.stream().anyMatch(c -> c.getId().equals(s.getUser().getId())))
                .toList();

        long activePro = subs.stream().filter(s -> s.getPlan() == BillingPlan.PRO)
                .filter(s -> s.getStatus() == SubscriptionStatus.ACTIVE).filter(s -> s.getPaymentStatus() == BillingPaymentStatus.PAID).count();
        long trialUsers = subs.stream().filter(s -> s.getPlan() == BillingPlan.TRIAL).count();
        long failedPayments = subs.stream().filter(s -> s.getPaymentStatus() == BillingPaymentStatus.FAILED).count();
        long churnedSubscriptions = subs.stream().filter(s -> s.getStatus() == SubscriptionStatus.CANCELED).count();
        double mrr = activePro * PRO_MONTHLY_PRICE;
        double arpu = activePro == 0 ? 0.0 : mrr / activePro;
        double conversionRate = customers.size() == 0 ? 0.0 : (activePro + trialUsers) * 100.0 / customers.size();

        long freeUsers = subs.stream().filter(s -> s.getPlan() == BillingPlan.FREE).count();
        List<Map<String, Object>> planMix = new ArrayList<>();
        LinkedHashMap<String, Object> pm1 = new LinkedHashMap<>(); pm1.put("label", "Pro"); pm1.put("value", activePro); planMix.add(pm1);
        LinkedHashMap<String, Object> pm2 = new LinkedHashMap<>(); pm2.put("label", "Trial"); pm2.put("value", trialUsers); planMix.add(pm2);
        LinkedHashMap<String, Object> pm3 = new LinkedHashMap<>(); pm3.put("label", "Free"); pm3.put("value", freeUsers); planMix.add(pm3);

        List<Map<String, Object>> paymentStatus = new ArrayList<>();
        LinkedHashMap<String, Object> ps1 = new LinkedHashMap<>(); ps1.put("label", "Paid"); ps1.put("value", subs.stream().filter(s -> s.getPaymentStatus() == BillingPaymentStatus.PAID).count()); paymentStatus.add(ps1);
        LinkedHashMap<String, Object> ps2 = new LinkedHashMap<>(); ps2.put("label", "Pending"); ps2.put("value", subs.stream().filter(s -> s.getPaymentStatus() == BillingPaymentStatus.PENDING).count()); paymentStatus.add(ps2);
        LinkedHashMap<String, Object> ps3 = new LinkedHashMap<>(); ps3.put("label", "Failed"); ps3.put("value", failedPayments); paymentStatus.add(ps3);
        LinkedHashMap<String, Object> ps4 = new LinkedHashMap<>(); ps4.put("label", "Refunded"); ps4.put("value", subs.stream().filter(s -> s.getPaymentStatus() == BillingPaymentStatus.REFUNDED).count()); paymentStatus.add(ps4);

        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("monthlyRevenue", round2(mrr));
        response.put("mrr", round2(mrr));
        response.put("arpu", round2(arpu));
        response.put("activeProUsers", activePro);
        response.put("trialUsers", trialUsers);
        response.put("conversionRate", round2(conversionRate));
        response.put("failedPayments", failedPayments);
        response.put("churnedSubscriptions", churnedSubscriptions);
        response.put("planMix", planMix);
        response.put("paymentStatus", paymentStatus);
        return ResponseEntity.ok(response);
    }

    // ─── Billing Subscriptions ──────────────────────────────────────────────────
    @GetMapping("/billing/subscriptions")
    public ResponseEntity<?> getBillingSubscriptions(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        Set<String> adminIds = userRepository.findAll().stream()
                .filter(u -> "ADMIN".equalsIgnoreCase(u.getRole()))
                .map(User::getId).collect(java.util.stream.Collectors.toSet());

        ArrayList<Map<String, Object>> rows = new ArrayList<>();
        for (BillingSubscription s : billingSubscriptionRepository.findAllByOrderByUpdatedAtDesc()) {
            if (s.getUser() == null || adminIds.contains(s.getUser().getId())) continue;
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("id", s.getId() == null ? "" : s.getId());
            row.put("userId", s.getUser().getId());
            row.put("userName", normalizeLabel(s.getUser().getUsername()));
            row.put("email", s.getUser().getEmail() == null ? "" : s.getUser().getEmail());
            row.put("plan", s.getPlan() == null ? "FREE" : s.getPlan().name());
            row.put("status", s.getStatus() == null ? "UNKNOWN" : s.getStatus().name());
            row.put("billingCycle", s.getBillingCycle() == null ? "NONE" : s.getBillingCycle().name());
            row.put("startDate", s.getStartDate() == null ? "" : s.getStartDate().format(BILL_DATE_FORMAT));
            row.put("nextBillingDate", s.getNextBillingDate() == null ? "" : s.getNextBillingDate().format(BILL_DATE_FORMAT));
            row.put("amount", s.getAmount());
            row.put("paymentStatus", s.getPaymentStatus() == null ? "PENDING" : s.getPaymentStatus().name());
            row.put("createdAt", s.getCreatedAt() == null ? null : s.getCreatedAt().toString());
            row.put("updatedAt", s.getUpdatedAt() == null ? null : s.getUpdatedAt().toString());
            rows.add(row);
            if (rows.size() >= 20) break;
        }
        return ResponseEntity.ok(rows);
    }

    // ─── Billing Invoices ──────────────────────────────────────────────────────
    @GetMapping("/billing/invoices")
    public ResponseEntity<?> getBillingInvoices(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        Set<String> adminIds = userRepository.findAll().stream()
                .filter(u -> "ADMIN".equalsIgnoreCase(u.getRole()))
                .map(User::getId).collect(java.util.stream.Collectors.toSet());

        ArrayList<Map<String, Object>> rows = new ArrayList<>();
        for (BillingInvoice inv : billingInvoiceRepository.findTop200ByOrderByInvoiceDateDesc()) {
            if (inv.getUser() == null || adminIds.contains(inv.getUser().getId())) continue;
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("id", inv.getId() == null ? "" : inv.getId());
            row.put("invoiceNo", inv.getInvoiceNo() == null ? "" : inv.getInvoiceNo());
            row.put("userId", inv.getUser().getId());
            row.put("userName", normalizeLabel(inv.getUser().getUsername()));
            row.put("email", inv.getUser().getEmail() == null ? "" : inv.getUser().getEmail());
            row.put("amount", inv.getAmount());
            row.put("method", inv.getPaymentMethod() == null ? "" : inv.getPaymentMethod());
            row.put("currency", "USD");
            row.put("date", inv.getInvoiceDate() == null ? "" : inv.getInvoiceDate().format(BILL_DATE_FORMAT));
            row.put("status", inv.getStatus() == null ? "UNKNOWN" : inv.getStatus().name());
            row.put("billingPeriod", inv.getBillingPeriod() == null ? "" : inv.getBillingPeriod());
            row.put("downloadLabel", inv.getDownloadLabel() == null ? "PDF" : inv.getDownloadLabel());
            rows.add(row);
        }
        return ResponseEntity.ok(rows);
    }

    // ─── Billing Alerts ────────────────────────────────────────────────────────
    @GetMapping("/billing/alerts")
    public ResponseEntity<?> getBillingAlerts(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        LocalDate today = LocalDate.now();
        Set<String> adminIds = userRepository.findAll().stream()
                .filter(u -> "ADMIN".equalsIgnoreCase(u.getRole()))
                .map(User::getId).collect(java.util.stream.Collectors.toSet());

        List<Map<String, Object>> alerts = new ArrayList<>();

        billingSubscriptionRepository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(s -> s.getPaymentStatus() == BillingPaymentStatus.FAILED)
                .filter(s -> s.getUser() != null && !adminIds.contains(s.getUser().getId()))
                .limit(6)
                .forEach(s -> {
                    LinkedHashMap<String, Object> a = new LinkedHashMap<>();
                    a.put("type", "failed"); a.put("userId", s.getUser().getId());
                    a.put("userName", normalizeLabel(s.getUser().getUsername()));
                    a.put("email", s.getUser().getEmail() == null ? "" : s.getUser().getEmail());
                    a.put("title", "Payment retry needed");
                    a.put("note", "Last charge of $" + s.getAmount() + " failed for " + normalizeLabel(s.getUser().getUsername()) + ".");
                    a.put("severity", "Critical");
                    a.put("date", s.getUpdatedAt() == null ? "" : s.getUpdatedAt().toLocalDate().toString());
                    alerts.add(a);
                });

        for (BillingSubscription s : billingSubscriptionRepository.findAllByOrderByUpdatedAtDesc()) {
            if (s.getPlan() != BillingPlan.TRIAL) continue;
            if (s.getNextBillingDate() == null) continue;
            if (s.getUser() == null || adminIds.contains(s.getUser().getId())) continue;
            long daysLeft = ChronoUnit.DAYS.between(today, s.getNextBillingDate());
            if (daysLeft < 0 || daysLeft > 3) continue;
            LinkedHashMap<String, Object> a = new LinkedHashMap<>();
            a.put("type", "upcoming"); a.put("userId", s.getUser().getId());
            a.put("userName", normalizeLabel(s.getUser().getUsername()));
            a.put("email", s.getUser().getEmail() == null ? "" : s.getUser().getEmail());
            a.put("title", "Upcoming expiration");
            a.put("note", normalizeLabel(s.getUser().getUsername()) + " trial expires in " + daysLeft + " day" + (daysLeft == 1 ? "" : "s") + ".");
            a.put("severity", "Warning");
            a.put("date", s.getNextBillingDate().toString());
            a.put("daysLeft", daysLeft);
            alerts.add(a);
            if (alerts.size() >= 6) break;
        }

        return ResponseEntity.ok(alerts);
    }

    // ─── Platform Activity ──────────────────────────────────────────────────────
    @GetMapping("/activity")
    public ResponseEntity<?> getActivity(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        List<User> allUsers = userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Trade> allTrades = tradeRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        List<Map<String, Object>> recentTrades = new ArrayList<>();
        for (Trade t : allTrades.stream().limit(10).toList()) {
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("id", t.getId() == null ? "" : t.getId());
            row.put("userId", t.getUser() == null ? "" : t.getUser().getId());
            row.put("userName", t.getUser() == null ? "Unknown" : normalizeLabel(t.getUser().getUsername()));
            row.put("symbol", normalizeLabel(t.getSymbol()));
            row.put("direction", t.getDirection() == null ? "" : t.getDirection().toUpperCase(Locale.ENGLISH));
            row.put("result", t.getResult() == null ? "UNKNOWN" : t.getResult().toUpperCase(Locale.ENGLISH));
            row.put("pnl", t.getPnl());
            row.put("date", formatRelativeTime(t.getCreatedAt()));
            recentTrades.add(row);
        }

        List<Map<String, Object>> recentRegistrations = new ArrayList<>();
        for (User u : allUsers.stream().limit(10).toList()) {
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("id", u.getId() == null ? "" : u.getId());
            row.put("userName", normalizeLabel(u.getUsername()));
            row.put("email", u.getEmail() == null ? "" : u.getEmail());
            row.put("plan", u.getPlanType() == PlanType.PRO ? "PRO" : u.getPlanType() == PlanType.ADMIN ? "ADMIN" : "Standard");
            row.put("joined", formatRelativeTime(u.getCreatedAt()));
            row.put("status", u.isActive() ? "Active" : "Disabled");
            row.put("createdAt", u.getCreatedAt() == null ? null : u.getCreatedAt().toString());
            recentRegistrations.add(row);
        }

        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("recentTrades", recentTrades);
        response.put("recentRegistrations", recentRegistrations);
        return ResponseEntity.ok(response);
    }

    // ─── Users List ────────────────────────────────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<?> getUsers(
            @RequestParam Map<String, String> params,
            HttpServletRequest request
    ) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        List<User> allUsers = userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        Map<String, Long> tradeCountByUser = new LinkedHashMap<>();
        for (Trade t : tradeRepository.findAll()) {
            if (t.getUser() != null) tradeCountByUser.merge(t.getUser().getId(), 1L, Long::sum);
        }

        List<Map<String, Object>> users = new ArrayList<>();
        for (User u : allUsers) {
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("id", u.getId() == null ? "" : u.getId());
            row.put("username", normalizeLabel(u.getUsername()));
            row.put("email", u.getEmail() == null ? "" : u.getEmail());
            row.put("role", u.getRole() == null ? "USER" : u.getRole().toUpperCase(Locale.ENGLISH));
            row.put("planType", u.getPlanType() == null ? "STANDARD" : u.getPlanType().name());
            row.put("active", u.isActive());
            row.put("createdAt", u.getCreatedAt() == null ? null : u.getCreatedAt().toString());
            row.put("tradeCount", tradeCountByUser.getOrDefault(u.getId(), 0L));
            users.add(row);
        }

        return ResponseEntity.ok(users);
    }

    // ─── User Detail ────────────────────────────────────────────────────────────
    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable String id, HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        User u = userRepository.findById(id).orElse(null);
        if (u == null) return ResponseEntity.notFound().build();

        List<Trade> trades = tradeRepository.findByUserIdOrderByEntryTimeDesc(id);
        long tradeCount = trades.size();
        long winCount = trades.stream().filter(t -> "WIN".equalsIgnoreCase(t.getResult())).count();
        double winRate = tradeCount == 0 ? 0.0 : winCount * 100.0 / tradeCount;
        double avgR = trades.stream().filter(Trade::hasKnownRMultiple).mapToDouble(Trade::getRMultiple).average().orElse(0.0);
        double totalPnl = trades.stream().mapToDouble(Trade::getPnl).sum();
        LocalDateTime lastTrade = trades.stream().map(Trade::getCreatedAt).filter(Objects::nonNull).max(LocalDateTime::compareTo).orElse(null);

        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("id", u.getId() == null ? "" : u.getId());
        response.put("username", normalizeLabel(u.getUsername()));
        response.put("email", u.getEmail() == null ? "" : u.getEmail());
        response.put("role", u.getRole() == null ? "USER" : u.getRole().toUpperCase(Locale.ENGLISH));
        response.put("planType", u.getPlanType() == null ? "STANDARD" : u.getPlanType().name());
        response.put("active", u.isActive());
        response.put("createdAt", u.getCreatedAt() == null ? null : u.getCreatedAt().toString());
        response.put("tradeCount", tradeCount);
        response.put("winRate", round2(winRate));
        response.put("avgR", round2(avgR));
        response.put("totalPnl", round2(totalPnl));
        response.put("lastActive", lastTrade == null ? null : lastTrade.toString());
        return ResponseEntity.ok(response);
    }

    // ─── User Trades ───────────────────────────────────────────────────────────
    @GetMapping("/users/{id}/trades")
    public ResponseEntity<?> getUserTrades(@PathVariable String id, HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        List<Trade> trades = tradeRepository.findByUserIdOrderByEntryTimeDesc(id);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Trade t : trades) {
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("id", t.getId() == null ? "" : t.getId());
            row.put("symbol", normalizeLabel(t.getSymbol()));
            row.put("direction", t.getDirection() == null ? "" : t.getDirection().toUpperCase(Locale.ENGLISH));
            row.put("result", t.getResult() == null ? "" : t.getResult().toUpperCase(Locale.ENGLISH));
            row.put("pnl", t.getPnl());
            row.put("rMultiple", t.hasKnownRMultiple() ? t.getRMultiple() : null);
            row.put("entryTime", t.getEntryTime() == null ? "" : t.getEntryTime().format(DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm", Locale.ENGLISH)));
            rows.add(row);
        }
        return ResponseEntity.ok(rows);
    }

    // ─── User Actions ─────────────────────────────────────────────────────────
    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable String id,
            @RequestBody Map<String, Object> body,
            HttpServletRequest request
    ) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        User u = userRepository.findById(id).orElse(null);
        if (u == null) return ResponseEntity.notFound().build();

        if (body.containsKey("active")) {
            u.setActive((Boolean) body.get("active"));
        }
        if (body.containsKey("planType")) {
            String pt = (String) body.get("planType");
            u.setPlanType(PlanType.valueOf(pt.toUpperCase(Locale.ENGLISH)));
        }
        userRepository.save(u);

        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("id", u.getId() == null ? "" : u.getId());
        response.put("username", normalizeLabel(u.getUsername()));
        response.put("email", u.getEmail() == null ? "" : u.getEmail());
        response.put("role", u.getRole() == null ? "USER" : u.getRole().toUpperCase(Locale.ENGLISH));
        response.put("planType", u.getPlanType() == null ? "STANDARD" : u.getPlanType().name());
        response.put("active", u.isActive());
        response.put("createdAt", u.getCreatedAt() == null ? null : u.getCreatedAt().toString());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id, HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        User admin = JwtAuthFilter.getAuthenticatedUser(request);
        if (admin != null && admin.getId().equals(id)) {
            LinkedHashMap<String, Object> err = new LinkedHashMap<>();
            err.put("message", "Cannot delete yourself");
            return ResponseEntity.badRequest().body(err);
        }

        User u = userRepository.findById(id).orElse(null);
        if (u == null) return ResponseEntity.notFound().build();

        List<String> tradeIds = tradeRepository.findByUserIdOrderByEntryTimeDesc(id).stream()
                .map(Trade::getId).filter(Objects::nonNull).toList();
        if (!tradeIds.isEmpty()) {
            tradeImageService.deleteByTradeIds(tradeIds);
            tradeService.deleteForAdminIds(tradeIds);
        }
        userRepository.delete(u);

        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("message", "User deleted successfully");
        return ResponseEntity.ok(response);
    }

    // ─── Billing data helpers (copied from AdminBillingController) ───────────
    private void ensureBillingData(List<User> users, LocalDateTime trialCutoff, LocalDate today) {
        for (User user : users) {
            billingSubscriptionRepository.findByUserId(user.getId())
                    .orElseGet(() -> billingSubscriptionRepository.save(createDefaultSubscription(user, today, trialCutoff)));
        }
    }

    private BillingSubscription createDefaultSubscription(User user, LocalDate today, LocalDateTime trialCutoff) {
        BillingSubscription sub = new BillingSubscription();
        sub.setUser(user);
        sub.setStartDate(user.getCreatedAt() != null ? user.getCreatedAt().toLocalDate() : today);
        if (user.getPlanType() == PlanType.PRO) {
            sub.setPlan(BillingPlan.PRO);
            sub.setStatus(user.isActive() ? SubscriptionStatus.ACTIVE : SubscriptionStatus.PAST_DUE);
            sub.setBillingCycle(BillingCycle.MONTHLY);
            sub.setAmount(PRO_MONTHLY_PRICE);
            sub.setPaymentStatus(user.isActive() ? BillingPaymentStatus.PAID : BillingPaymentStatus.FAILED);
            sub.setNextBillingDate(today.plusDays(1 + Math.floorMod(user.getId().hashCode(), 27)));
        } else if (user.getCreatedAt() != null && !user.getCreatedAt().isBefore(trialCutoff) && user.isActive()) {
            sub.setPlan(BillingPlan.TRIAL);
            sub.setStatus(SubscriptionStatus.TRIALING);
            sub.setBillingCycle(BillingCycle.TRIAL);
            sub.setAmount(0.0);
            sub.setPaymentStatus(BillingPaymentStatus.PENDING);
            sub.setNextBillingDate(user.getCreatedAt().toLocalDate().plusDays(7));
        } else {
            sub.setPlan(BillingPlan.FREE);
            sub.setStatus(user.isActive() ? SubscriptionStatus.ACTIVE : SubscriptionStatus.CANCELED);
            sub.setBillingCycle(BillingCycle.NONE);
            sub.setAmount(0.0);
            sub.setPaymentStatus(BillingPaymentStatus.PENDING);
            sub.setNextBillingDate(null);
        }
        return sub;
    }

    private String resolveTradeDate(Trade t) {
        if (t.getCreatedAt() != null) {
            long mins = ChronoUnit.MINUTES.between(t.getCreatedAt(), LocalDateTime.now());
            if (mins < 60) return mins + "m ago";
            long hours = mins / 60;
            if (hours < 24) return hours + "h ago";
            long days = hours / 24;
            return days + "d ago";
        }
        if (t.getEntryTime() != null) return t.getEntryTime().format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
        return "N/A";
    }

    private double _extractDouble(String value) {
        if (value == null) return 0.0;
        String numeric = value.replaceAll("[^0-9.]", "");
        return numeric.isBlank() ? 0.0 : Double.parseDouble(numeric);
    }

    private boolean isAdmin(HttpServletRequest request) {
        User user = JwtAuthFilter.getAuthenticatedUser(request);
        return user != null && userService.isAdmin(user);
    }

    private String formatRelativeTime(LocalDateTime value) {
        if (value == null) return "N/A";
        long mins = ChronoUnit.MINUTES.between(value, LocalDateTime.now());
        if (mins < 60) return (int) mins + "m ago";
        long hours = mins / 60;
        if (hours < 24) return (int) hours + "h ago";
        long days = hours / 24;
        if (days < 30) return (int) days + "d ago";
        return value.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH));
    }
}
