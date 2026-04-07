package com.tradejournal.trade.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.shared.security.JwtAuthFilter;
import com.tradejournal.trade.domain.Mt5ImportPreview;
import com.tradejournal.trade.repository.Mt5ImportPreviewRepository;
import com.tradejournal.trade.service.TradeImportService;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/trades/import")
public class TradeImportApiController {

    private final TradeImportService tradeImportService;
    private final UserService userService;
    private final Mt5ImportPreviewRepository previewRepository;
    private final EntityManager entityManager;

    public TradeImportApiController(
            TradeImportService tradeImportService,
            UserService userService,
            Mt5ImportPreviewRepository previewRepository,
            EntityManager entityManager
    ) {
        this.tradeImportService = tradeImportService;
        this.userService = userService;
        this.previewRepository = previewRepository;
        this.entityManager = entityManager;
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

            Mt5ImportPreview entity = new Mt5ImportPreview();
            entity.setId(preview.previewId());
            entity.setUser(currentUser);
            entity.setSourceFileName(preview.sourceFileName());
            entity.setAccountLabel(preview.accountLabel());
            entity.setSetupName(preview.setupName());
            entity.setDefaultHtf(preview.defaultHtf());
            entity.setDefaultLtf(preview.defaultLtf());
            entity.setSessionMode(preview.sessionMode());
            entity.setClosedPositionCount(preview.closedPositionCount());
            entity.setImportableCount(preview.importableCount());
            entity.setDuplicateCount(preview.duplicateCount());
            entity.setSkippedCount(preview.skippedCount());
            entity.setProAccess(preview.proAccess());
            entity.setRemainingTradeSlots(preview.remainingTradeSlots());
            entity.setCanImport(preview.canImport());
            entity.setBlockingMessage(preview.blockingMessage());
            entity.setPreviewTrades(preview.previewTrades().stream()
                    .map(this::toJsonTrade)
                    .collect(Collectors.toList()));
            previewRepository.save(entity);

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
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @Transactional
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
        Mt5ImportPreview entity = previewRepository.findByIdAndUserId(previewId, currentUser.getId())
                .orElse(null);

        if (entity == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "No MT5 import preview is available. Please upload the file again."));
        }

        TradeImportService.ImportPreview preview = toServicePreview(entity);
        if (!Objects.equals(preview.previewId(), previewId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "This preview is outdated. Please review the latest MT5 preview before confirming."));
        }

        try {
            TradeImportService.ImportResult result = tradeImportService.confirmImport(currentUser, preview);

            // Use EntityManager.remove() instead of raw @Query delete so Hibernate
            // keeps the persistence context consistent and won't try to UPDATE
            // the already-deleted entity on flush.
            entityManager.remove(entityManager.contains(entity) ? entity : entityManager.merge(entity));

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
        } catch (ObjectOptimisticLockingFailureException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "This preview was modified by another request. "
                            + "Please refresh the page and try again."));
        }
    }

    @Transactional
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
        previewRepository.findByIdAndUserId(previewId, currentUser.getId())
                .ifPresent(entityManager::remove);
        return ResponseEntity.ok(Map.of("message", "MT5 import preview cleared."));
    }

    private Mt5ImportPreview.PreviewTradeJson toJsonTrade(TradeImportService.ImportPreviewTrade t) {
        Mt5ImportPreview.PreviewTradeJson j = new Mt5ImportPreview.PreviewTradeJson();
        j.setPositionId(t.positionId());
        j.setSymbol(t.symbol());
        j.setDirection(t.direction());
        j.setVolume(t.volume());
        j.setEntryTime(t.entryTime());
        j.setExitTime(t.exitTime());
        j.setEntryPrice(t.entryPrice());
        j.setExitPrice(t.exitPrice());
        j.setStopLoss(t.stopLoss());
        j.setTakeProfit(t.takeProfit());
        j.setPnl(t.pnl());
        j.setResult(t.result());
        j.setSession(t.session());
        j.setNote(t.note());
        j.setPlaceholderStopLoss(t.placeholderStopLoss());
        j.setPlaceholderTakeProfit(t.placeholderTakeProfit());
        j.setDuplicate(t.duplicate());
        return j;
    }

    private TradeImportService.ImportPreview toServicePreview(Mt5ImportPreview entity) {
        List<TradeImportService.ImportPreviewTrade> trades = entity.getPreviewTrades().stream()
                .map(this::toServiceTrade)
                .collect(Collectors.toList());

        return new TradeImportService.ImportPreview(
                entity.getId(),
                entity.getUser().getId(),
                entity.getSourceFileName(),
                entity.getAccountLabel(),
                entity.getSetupName(),
                entity.getDefaultHtf(),
                entity.getDefaultLtf(),
                entity.getSessionMode(),
                entity.getClosedPositionCount(),
                entity.getImportableCount(),
                entity.getDuplicateCount(),
                entity.getSkippedCount(),
                entity.isProAccess(),
                entity.getRemainingTradeSlots(),
                entity.isCanImport(),
                entity.getBlockingMessage(),
                trades
        );
    }

    private TradeImportService.ImportPreviewTrade toServiceTrade(Mt5ImportPreview.PreviewTradeJson j) {
        return new TradeImportService.ImportPreviewTrade(
                j.getPositionId(),
                j.getSymbol(),
                j.getDirection(),
                j.getVolume(),
                j.getEntryTime(),
                j.getExitTime(),
                j.getEntryPrice(),
                j.getExitPrice(),
                j.getStopLoss(),
                j.getTakeProfit(),
                j.getPnl(),
                j.getResult(),
                j.getSession(),
                j.getNote(),
                j.isPlaceholderStopLoss(),
                j.isPlaceholderTakeProfit(),
                j.isDuplicate()
        );
    }
}
