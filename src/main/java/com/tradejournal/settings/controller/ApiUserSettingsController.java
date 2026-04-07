package com.tradejournal.settings.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.settings.service.AccountPrivacyService;
import com.tradejournal.settings.service.SettingsService;
import com.tradejournal.shared.security.JwtAuthFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class ApiUserSettingsController {

    private final SettingsService settingsService;
    private final AccountPrivacyService accountPrivacyService;
    private final UserService userService;

    public ApiUserSettingsController(
            SettingsService settingsService,
            AccountPrivacyService accountPrivacyService,
            UserService userService
    ) {
        this.settingsService = settingsService;
        this.accountPrivacyService = accountPrivacyService;
        this.userService = userService;
    }

    @PostMapping("/password")
    public ResponseEntity<?> changePassword(
            @RequestBody Map<String, String> payload,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        try {
            settingsService.updatePassword(
                    currentUser,
                    payload.get("currentPassword"),
                    payload.get("newPassword"),
                    payload.get("confirmPassword")
            );
            return ResponseEntity.ok(Map.of("status", "success", "message", "Password updated successfully."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/notifications")
    public ResponseEntity<?> updateNotifications(
            @RequestBody NotificationPayload payload,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        try {
            settingsService.updateNotifications(
                    currentUser,
                    payload.emailNotificationsEnabled(),
                    payload.weeklySummaryEnabled(),
                    payload.billingNotificationsEnabled()
            );
            return ResponseEntity.ok(Map.of("status", "success", "message", "Notification preferences updated."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping(value = "/export/all", produces = "application/json")
    public ResponseEntity<?> exportAllData(HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        AccountPrivacyService.ExportFile file = accountPrivacyService.exportAllData(currentUser);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.fileName() + "\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(file.content());
    }

    @GetMapping(value = "/export/trades", produces = "text/csv")
    public ResponseEntity<?> exportTradesCsv(HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        AccountPrivacyService.ExportFile file = accountPrivacyService.exportTradesCsv(currentUser);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.fileName() + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(file.content());
    }

    public record NotificationPayload(
            boolean emailNotificationsEnabled,
            boolean weeklySummaryEnabled,
            boolean billingNotificationsEnabled
    ) {}
}
