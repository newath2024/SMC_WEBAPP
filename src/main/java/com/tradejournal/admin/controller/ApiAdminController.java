package com.tradejournal.admin.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.repository.UserRepository;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.billing.domain.BillingCycle;
import com.tradejournal.billing.domain.BillingPaymentStatus;
import com.tradejournal.billing.domain.BillingPlan;
import com.tradejournal.billing.domain.BillingSubscription;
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
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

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
                Map.of("bucket", "0–5 trades", "users", d0_5),
                Map.of("bucket", "5–10 trades", "users", d5_10),
                Map.of("bucket", "10–20 trades", "users", d10_20),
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
                Map.<String, Object>of("bucket", "< −2R", "count", rMinus2),
                Map.<String, Object>of("bucket", "−2R to −1R", "count", rMinus1),
                Map.<String, Object>of("bucket", "−1R to 0R", "count", rZero),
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

    // ─── Helpers ─────────────────────────────────────────────────────────────────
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
