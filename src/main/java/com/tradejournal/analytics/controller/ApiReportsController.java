package com.tradejournal.analytics.controller;

import com.tradejournal.analytics.service.AnalyticsService;
import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.shared.security.JwtAuthFilter;
import com.tradejournal.trade.domain.Trade;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics/reports")
public class ApiReportsController {

    private final AnalyticsService analyticsService;
    private final UserService userService;

    public ApiReportsController(AnalyticsService analyticsService, UserService userService) {
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<?> getReports(
            @RequestParam(value = "period", required = false, defaultValue = "ALL") String period,
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "account", required = false) String account,
            @RequestParam(value = "symbol", required = false) String symbol,
            @RequestParam(value = "setup", required = false) String setup,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        ResolvedRange range = resolveRange(period, from, to);

        AnalyticsService.AnalyticsReport report = analyticsService.buildReportForUser(
                currentUser.getId(),
                range.fromDateTime(),
                range.toDateTime(),
                account,
                symbol,
                setup
        );
        AnalyticsService.AnalyticsWorkspaceReport workspaceReport = analyticsService.buildWorkspaceReportForUser(
                currentUser.getId(),
                range.fromDateTime(),
                range.toDateTime(),
                account,
                symbol,
                setup
        );

        Map<String, Object> response = new HashMap<>();
        response.put("report", report);
        response.put("workspaceReport", workspaceReport);
        response.put("period", range.period());
        response.put("from", range.fromDate() != null ? range.fromDate().toString() : null);
        response.put("to", range.toDate() != null ? range.toDate().toString() : null);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/export")
    public ResponseEntity<?> exportReportsCsv(
            @RequestParam(value = "format", required = false, defaultValue = "csv") String format,
            @RequestParam(value = "period", required = false, defaultValue = "ALL") String period,
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "account", required = false) String account,
            @RequestParam(value = "symbol", required = false) String symbol,
            @RequestParam(value = "setup", required = false) String setup,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        if (!userService.hasProAccess(currentUser)) {
            return ResponseEntity.status(403).body(Map.of("error", "Pro feature required"));
        }

        ResolvedRange range = resolveRange(period, from, to);
        AnalyticsService.AnalyticsReport report = analyticsService.buildReportForUser(
                currentUser.getId(),
                range.fromDateTime(),
                range.toDateTime(),
                account,
                symbol,
                setup
        );
        List<Trade> trades = analyticsService.findTradesForUser(
                currentUser.getId(),
                range.fromDateTime(),
                range.toDateTime(),
                account,
                symbol,
                setup
        );

        String csv = buildCsv(currentUser, range, report, trades);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = "reports_export_" + timestamp + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "csv"))
                .body(csv.getBytes());
    }

    private String buildCsv(User user, ResolvedRange range, AnalyticsService.AnalyticsReport report, List<Trade> trades) {
        StringBuilder sb = new StringBuilder();
        sb.append("Report,Value\n");
        sb.append(csvField("Username")).append(",").append(csvField(user.getUsername())).append("\n");
        sb.append(csvField("Period")).append(",").append(csvField(range.period())).append("\n");
        sb.append(csvField("From")).append(",").append(csvField(range.fromDate() == null ? "" : range.fromDate().toString())).append("\n");
        sb.append(csvField("To")).append(",").append(csvField(range.toDate() == null ? "" : range.toDate().toString())).append("\n");
        sb.append("\n");

        AnalyticsService.TradeOverview overview = report.getOverview();
        sb.append("Overview,Value\n");
        sb.append(csvField("Total Trades")).append(",").append(overview.getTotalTrades()).append("\n");
        sb.append(csvField("Win Trades")).append(",").append(overview.getWinTrades()).append("\n");
        sb.append(csvField("Loss Trades")).append(",").append(overview.getLossTrades()).append("\n");
        sb.append(csvField("BE Trades")).append(",").append(overview.getBeTrades()).append("\n");
        sb.append(csvField("Win Rate %")).append(",").append(overview.getWinRate()).append("\n");
        sb.append(csvField("Total PnL")).append(",").append(overview.getTotalPnl()).append("\n");
        sb.append(csvField("Avg PnL")).append(",").append(overview.getAvgPnl()).append("\n");
        sb.append(csvField("Total R")).append(",").append(overview.getTotalR()).append("\n");
        sb.append(csvField("Avg R")).append(",").append(overview.getAvgR()).append("\n");
        sb.append("\n");

        sb.append("Trades\n");
        sb.append("Id,Entry Time,Symbol,Direction,Setup,Session,Result,PnL,R Multiple,Account\n");
        for (Trade trade : trades) {
            sb.append(csvField(trade.getId())).append(",")
                    .append(csvField(formatDateTime(trade.getEntryTime()))).append(",")
                    .append(csvField(trade.getSymbol())).append(",")
                    .append(csvField(trade.getDirection())).append(",")
                    .append(csvField(trade.getSetupName())).append(",")
                    .append(csvField(trade.getSession())).append(",")
                    .append(csvField(trade.getResult())).append(",")
                    .append(trade.getPnl()).append(",")
                    .append(csvField(trade.hasKnownRMultiple() ? String.valueOf(trade.getRMultiple()) : "")).append(",")
                    .append(csvField(trade.getAccountLabel()))
                    .append("\n");
        }
        return sb.toString();
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private String csvField(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private ResolvedRange resolveRange(String period, LocalDate from, LocalDate to) {
        if ("CUSTOM".equalsIgnoreCase(period) && from != null && to != null) {
            return new ResolvedRange(period, from, to, from.atStartOfDay(), to.atTime(LocalTime.MAX));
        }
        String normalized = normalizePeriod(period);
        if ("ALL".equals(normalized)) {
            return new ResolvedRange("ALL", null, null, null, null);
        }

        LocalDate now = LocalDate.now();
        LocalDate fromDate = switch (normalized) {
            case "TODAY" -> now;
            case "THIS_WEEK" -> now.minusDays(now.getDayOfWeek().getValue() - 1);
            case "LAST_WEEK" -> now.minusDays(now.getDayOfWeek().getValue() - 1 + 7);
            case "THIS_MONTH" -> now.withDayOfMonth(1);
            case "LAST_MONTH" -> now.minusMonths(1).withDayOfMonth(1);
            case "THIS_YEAR" -> now.withDayOfYear(1);
            case "7D" -> now.minusDays(6);
            case "30D" -> now.minusDays(29);
            case "90D" -> now.minusDays(89);
            default -> null;
        };
        LocalDate toDate = switch (normalized) {
            case "LAST_WEEK" -> now.minusDays(now.getDayOfWeek().getValue());
            case "LAST_MONTH" -> now.withDayOfMonth(1).minusDays(1);
            default -> now;
        };

        if (fromDate == null) {
            return new ResolvedRange("ALL", null, null, null, null);
        }
        return new ResolvedRange(normalized, fromDate, toDate, fromDate.atStartOfDay(), toDate.atTime(LocalTime.MAX));
    }

    private String normalizePeriod(String period) {
        if (period == null || period.isBlank()) return "ALL";
        String upper = period.trim().toUpperCase(Locale.ROOT);
        return switch (upper) {
            case "TODAY", "THIS_WEEK", "LAST_WEEK", "THIS_MONTH", "LAST_MONTH", "THIS_YEAR",
                 "7D", "30D", "90D", "CUSTOM", "ALL" -> upper;
            default -> "ALL";
        };
    }

    private record ResolvedRange(String period, LocalDate fromDate, LocalDate toDate,
                                 LocalDateTime fromDateTime, LocalDateTime toDateTime) {}
}
