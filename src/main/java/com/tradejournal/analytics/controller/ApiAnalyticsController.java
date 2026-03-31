package com.tradejournal.analytics.controller;

import com.tradejournal.analytics.service.AnalyticsService;
import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.shared.security.JwtAuthFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class ApiAnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserService userService;

    public ApiAnalyticsController(AnalyticsService analyticsService, UserService userService) {
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<?> getAnalytics(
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

    private ResolvedRange resolveRange(String period, LocalDate from, LocalDate to) {
        if ("CUSTOM".equalsIgnoreCase(period) && from != null && to != null) {
            return new ResolvedRange(period, from, to, from.atStartOfDay(), to.atTime(LocalTime.MAX));
        }
        if (period == null || "ALL".equalsIgnoreCase(period) || period.isBlank()) {
            return new ResolvedRange("ALL", null, null, null, null);
        }

        LocalDate now = LocalDate.now();
        LocalDate fromDate = switch (period.toUpperCase()) {
            case "TODAY" -> now;
            case "YESTERDAY" -> now.minusDays(1);
            case "THIS_WEEK" -> now.minusDays(now.getDayOfWeek().getValue() - 1);
            case "LAST_WEEK" -> now.minusDays(now.getDayOfWeek().getValue() - 1 + 7);
            case "THIS_MONTH" -> now.withDayOfMonth(1);
            case "LAST_MONTH" -> now.minusMonths(1).withDayOfMonth(1);
            case "THIS_YEAR" -> now.withDayOfYear(1);
            default -> null;
        };

        LocalDate toDate = switch (period.toUpperCase()) {
            case "YESTERDAY" -> now.minusDays(1);
            case "LAST_WEEK" -> now.minusDays(now.getDayOfWeek().getValue());
            case "LAST_MONTH" -> now.withDayOfMonth(1).minusDays(1);
            default -> now;
        };

        if (fromDate == null) {
            return new ResolvedRange("ALL", null, null, null, null);
        }

        return new ResolvedRange(
                period.toUpperCase(),
                fromDate,
                toDate,
                fromDate.atStartOfDay(),
                toDate.atTime(LocalTime.MAX)
        );
    }

    public record ResolvedRange(String period, LocalDate fromDate, LocalDate toDate,
                                LocalDateTime fromDateTime, LocalDateTime toDateTime) {}
}
