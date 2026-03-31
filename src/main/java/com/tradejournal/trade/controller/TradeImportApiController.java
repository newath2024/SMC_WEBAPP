package com.tradejournal.trade.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.shared.security.JwtAuthFilter;
import com.tradejournal.trade.service.TradeImportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/trades/import")
public class TradeImportApiController {

    private static final String MT5_IMPORT_PREVIEW_SESSION_KEY = "mt5ImportPreview";

    private final TradeImportService tradeImportService;
    private final UserService userService;

    public TradeImportApiController(
            TradeImportService tradeImportService,
            UserService userService
    ) {
        this.tradeImportService = tradeImportService;
        this.userService = userService;
    }

    @PostMapping(value = "/mt5/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> previewMt5Import(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "setupName", required = false) String setupName,
            @RequestParam(value = "defaultHtf", required = false) String defaultHtf,
            @RequestParam(value = "defaultLtf", required = false) String defaultLtf,
            @RequestParam(value = "sessionMode", required = false) String sessionMode,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized"));
        }
        if (userService.isAdmin(currentUser)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Admin cannot import trades."));
        }

        try {
            TradeImportService.ImportPreview preview = tradeImportService.previewWorkbook(
                    file,
                    currentUser,
                    new TradeImportService.ImportOptions(setupName, defaultHtf, defaultLtf, sessionMode)
            );

            HttpSession session = request.getSession(true);
            session.setAttribute(MT5_IMPORT_PREVIEW_SESSION_KEY, preview);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("previewId", preview.previewId());
            response.put("accountLabel", preview.accountLabel());
            response.put("sourceFileName", preview.sourceFileName());
            response.put("setupName", preview.setupName());
            response.put("closedPositionCount", preview.closedPositionCount());
            response.put("importableCount", preview.importableCount());
            response.put("duplicateCount", preview.duplicateCount());
            response.put("skippedCount", preview.skippedCount());
            response.put("canImport", preview.canImport());
            response.put("blockingMessage", preview.blockingMessage());
            response.put("trades", preview.previewTrades());

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute(MT5_IMPORT_PREVIEW_SESSION_KEY);
            }
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/mt5/confirm")
    public ResponseEntity<?> confirmMt5Import(
            @RequestBody Map<String, String> body,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized"));
        }
        if (userService.isAdmin(currentUser)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Admin cannot import trades."));
        }

        String previewId = body != null ? body.get("previewId") : null;
        HttpSession session = request.getSession(false);
        TradeImportService.ImportPreview preview = getStoredImportPreview(session, currentUser);

        if (preview == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "No MT5 import preview is available. Please upload the file again."));
        }
        if (!Objects.equals(preview.previewId(), previewId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "This preview is outdated. Please review the latest MT5 preview before confirming."));
        }

        try {
            TradeImportService.ImportResult result = tradeImportService.confirmImport(currentUser, preview);
            clearImportPreview(session);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Import completed successfully.");
            response.put("importedCount", result.importedCount());
            response.put("duplicateCount", result.duplicateCount());
            response.put("skippedCount", result.skippedCount());
            response.put("accountLabel", result.accountLabel());
            response.put("setupName", result.setupName());

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/mt5/cancel")
    public ResponseEntity<?> cancelMt5Import(
            @RequestBody Map<String, String> body,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized"));
        }

        String previewId = body != null ? body.get("previewId") : null;
        HttpSession session = request.getSession(false);
        TradeImportService.ImportPreview preview = getStoredImportPreview(session, currentUser);

        if (preview != null && Objects.equals(preview.previewId(), previewId)) {
            clearImportPreview(session);
        }

        return ResponseEntity.ok(Map.of("message", "MT5 import preview cleared."));
    }

    private TradeImportService.ImportPreview getStoredImportPreview(HttpSession session, User currentUser) {
        if (session == null) {
            return null;
        }
        Object attribute = session.getAttribute(MT5_IMPORT_PREVIEW_SESSION_KEY);
        if (!(attribute instanceof TradeImportService.ImportPreview preview)) {
            return null;
        }
        if (currentUser == null || !Objects.equals(preview.userId(), currentUser.getId())) {
            session.removeAttribute(MT5_IMPORT_PREVIEW_SESSION_KEY);
            return null;
        }
        return preview;
    }

    private void clearImportPreview(HttpSession session) {
        if (session != null) {
            session.removeAttribute(MT5_IMPORT_PREVIEW_SESSION_KEY);
        }
    }
}
