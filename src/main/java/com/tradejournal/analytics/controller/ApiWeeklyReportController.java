package com.tradejournal.analytics.controller;

import com.tradejournal.analytics.service.WeeklyCoachReportGenerator;
import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.shared.security.JwtAuthFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ApiWeeklyReportController {

    private final WeeklyCoachReportGenerator weeklyCoachReportGenerator;
    private final UserService userService;

    public ApiWeeklyReportController(
            WeeklyCoachReportGenerator weeklyCoachReportGenerator,
            UserService userService
    ) {
        this.weeklyCoachReportGenerator = weeklyCoachReportGenerator;
        this.userService = userService;
    }

    @GetMapping("/weekly")
    public ResponseEntity<?> getWeeklyReport(
            @RequestParam(value = "userId", required = false) String userIdParam,
            @RequestParam(value = "periodEnd", required = false) String periodEndParam,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        if (!userService.hasProAccess(currentUser)) {
            return ResponseEntity.status(403).body(Map.of("error", "Weekly Trading Coach is a Pro feature."));
        }

        User targetUser = resolveTargetUser(currentUser, userIdParam);
        LocalDate periodEnd = parsePeriodEnd(periodEndParam);

        WeeklyCoachReportGenerator.WeeklyCoachReport report =
                weeklyCoachReportGenerator.buildReportForUser(targetUser.getId(), periodEnd);

        return ResponseEntity.ok(report);
    }

    private User resolveTargetUser(User currentUser, String userIdParam) {
        if (userIdParam != null && !userIdParam.isBlank() && userService.isAdmin(currentUser)) {
            return userService.getUserById(userIdParam);
        }
        return currentUser;
    }

    private LocalDate parsePeriodEnd(String periodEndParam) {
        if (periodEndParam == null || periodEndParam.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(periodEndParam);
        } catch (Exception ex) {
            return LocalDate.now();
        }
    }
}
