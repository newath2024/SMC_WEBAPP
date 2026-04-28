package com.tradejournal.settings.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.mistake.domain.MistakeTag;
import com.tradejournal.mistake.service.MistakeTagService;
import com.tradejournal.settings.service.SettingsService;
import com.tradejournal.setup.domain.Setup;
import com.tradejournal.setup.service.SetupService;
import com.tradejournal.shared.security.JwtAuthFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class ApiSettingsController {

    private final UserService userService;
    private final SettingsService settingsService;
    private final SetupService setupService;
    private final MistakeTagService mistakeTagService;

    public ApiSettingsController(
            UserService userService,
            SettingsService settingsService,
            SetupService setupService,
            MistakeTagService mistakeTagService
    ) {
        this.userService = userService;
        this.settingsService = settingsService;
        this.setupService = setupService;
        this.mistakeTagService = mistakeTagService;
    }

    @GetMapping
    public ResponseEntity<?> getSettings(HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        Map<String, Object> user = new HashMap<>();
        user.put("id", currentUser.getId());
        user.put("username", currentUser.getUsername());
        user.put("email", currentUser.getEmail());
        user.put("name", currentUser.getUsername());  // User has no separate 'name' field
        user.put("timezone", currentUser.getTimezone());
        user.put("country", currentUser.getCountry());
        user.put("avatarDataUrl", currentUser.getAvatarDataUrl());

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("defaultAccount", currentUser.getDefaultAccount());
        prefs.put("preferredCurrency", currentUser.getPreferredCurrency());
        prefs.put("riskUnit", currentUser.getRiskUnit());
        prefs.put("chartTimezone", currentUser.getChartTimezone());

        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("preferences", prefs);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("timezone") String timezone,
            @RequestParam("country") String country,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            @RequestParam(value = "removeAvatar", defaultValue = "false") boolean removeAvatar,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        try {
            settingsService.updateProfile(currentUser, name, email, timezone, country, avatarFile, removeAvatar);
            return ResponseEntity.ok(Map.of("message", "Profile updated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/preferences")
    public ResponseEntity<?> updatePreferences(
            @RequestBody Map<String, String> payload,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        try {
            settingsService.updateTradingPreferences(
                    currentUser,
                    payload.get("defaultAccount"),
                    payload.get("preferredCurrency"),
                    payload.get("riskUnit"),
                    payload.get("chartTimezone")
            );
            return ResponseEntity.ok(Map.of("message", "Preferences updated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ----- Setups -----

    @GetMapping("/setups")
    public ResponseEntity<?> getSetups(HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(setupService.findByUserIncludingArchived(currentUser.getId()));
    }

    @PostMapping("/setups")
    public ResponseEntity<?> createSetup(@RequestBody Setup payload, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(setupService.create(payload.getName(), payload.getDescription(), currentUser));
    }

    @PutMapping("/setups/{id}")
    public ResponseEntity<?> updateSetup(
            @PathVariable String id,
            @RequestBody Setup payload,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).build();
        try {
            Setup updated = setupService.updateForUser(
                    id,
                    currentUser.getId(),
                    payload.getName(),
                    payload.getDescription(),
                    payload.isActive()
            );
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/setups/{id}")
    public ResponseEntity<?> deleteSetup(@PathVariable String id, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).build();
        setupService.setActiveForUser(id, currentUser.getId(), false);
        return ResponseEntity.ok().build();
    }

    // ----- Mistake Tags -----

    @GetMapping("/mistakes")
    public ResponseEntity<?> getMistakes(HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(mistakeTagService.findAllVisibleToUser(currentUser.getId()));
    }

    @PostMapping("/mistakes")
    public ResponseEntity<?> createMistake(@RequestBody MistakeTag payload, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(mistakeTagService.createForUser(null, payload.getName(), payload.getDescription(), currentUser));
    }

    @PutMapping("/mistakes/{id}")
    public ResponseEntity<?> updateMistake(
            @PathVariable String id,
            @RequestBody MistakeTag payload,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).build();
        try {
            MistakeTag updated = mistakeTagService.updateForUser(
                    id,
                    null,
                    payload.getName(),
                    payload.getDescription(),
                    payload.isActive(),
                    currentUser.getId()
            );
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/mistakes/{id}")
    public ResponseEntity<?> deleteMistake(@PathVariable String id, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).build();
        mistakeTagService.deleteForUser(id, currentUser.getId());
        return ResponseEntity.ok().build();
    }
}
