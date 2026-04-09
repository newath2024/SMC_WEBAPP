package com.tradejournal.trade.controller;

import com.tradejournal.ai.service.AiTradeReviewService;
import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.mistake.service.MistakeTagService;
import com.tradejournal.setup.service.SetupService;
import com.tradejournal.shared.security.JwtAuthFilter;
import com.tradejournal.trade.domain.Trade;
import com.tradejournal.trade.domain.TradeImage;
import com.tradejournal.trade.domain.TradeReview;
import com.tradejournal.trade.dto.TradeFilterCriteria;
import com.tradejournal.trade.service.TradeImageService;
import com.tradejournal.trade.service.TradeReviewService;
import com.tradejournal.trade.service.TradeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/trades")
public class ApiTradeController {

    private final TradeService tradeService;
    private final UserService userService;
    private final SetupService setupService;
    private final MistakeTagService mistakeTagService;
    private final TradeImageService tradeImageService;
    private final TradeReviewService tradeReviewService;
    private final AiTradeReviewService aiTradeReviewService;

    public ApiTradeController(
            TradeService tradeService,
            UserService userService,
            SetupService setupService,
            MistakeTagService mistakeTagService,
            TradeImageService tradeImageService,
            TradeReviewService tradeReviewService,
            AiTradeReviewService aiTradeReviewService
    ) {
        this.tradeService = tradeService;
        this.userService = userService;
        this.setupService = setupService;
        this.mistakeTagService = mistakeTagService;
        this.tradeImageService = tradeImageService;
        this.tradeReviewService = tradeReviewService;
        this.aiTradeReviewService = aiTradeReviewService;
    }

    // ----- List & Form data -----

    @GetMapping
    public ResponseEntity<?> getTrades(
            @RequestParam(value = "view", required = false) String view,
            @RequestParam(value = "setup", required = false) String setup,
            @RequestParam(value = "session", required = false) String sessionFilter,
            @RequestParam(value = "symbol", required = false) String symbol,
            @RequestParam(value = "result", required = false) String resultFilter,
            @RequestParam(value = "mistake", required = false) String mistakeFilter,
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        if (userService.isAdmin(currentUser)) {
            // Admin: return all trades (respecting filter)
            List<Trade> allTrades = tradeService.findAllForAdmin();
            return ResponseEntity.ok(Map.of("trades", allTrades, "stats", buildStats(allTrades)));
        }

        TradeFilterCriteria criteria = new TradeFilterCriteria(view, setup, sessionFilter, symbol, resultFilter, mistakeFilter, from, to);
        List<Trade> trades = tradeService.findFilteredByUser(currentUser.getId(), criteria);
        return ResponseEntity.ok(Map.of("trades", trades, "stats", buildStats(trades)));
    }

    @GetMapping("/form-data")
    public ResponseEntity<?> getTradeFormData(HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        Map<String, Object> data = new HashMap<>();
        data.put("setups", setupService.findActiveByUser(currentUser.getId()));
        data.put("mistakeTags", mistakeTagService.findActive());
        return ResponseEntity.ok(data);
    }

    // ----- CRUD -----

    @PostMapping
    public ResponseEntity<?> createTrade(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        if (!userService.hasProAccess(currentUser) && tradeService.findAllByUser(currentUser.getId()).size() >= userService.resolveTradeLimit(currentUser)) {
            return ResponseEntity.status(403).body(Map.of("error", "Free plan limit reached (100 trades). Upgrade to Pro."));
        }

        Trade trade = buildTradeFromPayload(payload);
        String setupId = (String) payload.get("setupId");
        if (setupId == null || setupId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Setup is required"));
        }

        List<String> mistakeIds = extractMistakeIds(payload);
        String customMistakes = (String) payload.get("customMistakes");

        try {
            trade.setSetup(setupService.findByIdForUser(setupId, currentUser.getId()));
            Trade saved = tradeService.saveForUser(trade, currentUser, mistakeIds, customMistakes);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).body(Map.of("error", "Internal error: " + ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTradeDetails(@PathVariable String id, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            Trade trade = userService.isAdmin(currentUser)
                    ? tradeService.findByIdForAdmin(id)
                    : tradeService.findByIdForUser(id, currentUser.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("trade", trade);
            response.put("images", tradeImageService.findByTradeId(trade.getId()));
            response.put("review", tradeReviewService.findByTradeId(trade.getId()));
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", "Trade not found"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTrade(
            @PathVariable String id,
            @RequestBody Map<String, Object> payload,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            Trade formTrade = buildTradeFromPayload(payload);
            String setupId = (String) payload.get("setupId");
            if (setupId == null || setupId.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Setup is required"));
            }
            formTrade.setSetup(userService.isAdmin(currentUser)
                    ? setupService.findByIdForAdmin(setupId)
                    : setupService.findByIdForUser(setupId, currentUser.getId()));

            List<String> mistakeIds = extractMistakeIds(payload);
            String customMistakes = (String) payload.get("customMistakes");

            Trade updated = userService.isAdmin(currentUser)
                    ? tradeService.updateForAdmin(id, formTrade, mistakeIds, customMistakes)
                    : tradeService.updateForUser(id, formTrade, currentUser, mistakeIds, customMistakes);

            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).body(Map.of("error", "Internal error: " + ex.getMessage()));
        }
    }

    @PatchMapping("/{id}/mistakes")
    public ResponseEntity<?> updateTradeMistakes(
            @PathVariable String id,
            @RequestBody Map<String, Object> payload,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            List<String> mistakeIds = extractMistakeIds(payload);

            Trade trade = userService.isAdmin(currentUser)
                    ? tradeService.findByIdForAdmin(id)
                    : tradeService.findByIdForUser(id, currentUser.getId());

            tradeService.saveForUser(trade, currentUser, mistakeIds, null);

            return ResponseEntity.ok(Map.of("message", "Mistakes updated"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTrade(@PathVariable String id, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            if (userService.isAdmin(currentUser)) {
                tradeService.deleteForAdmin(id);
            } else {
                tradeService.deleteForUser(id, currentUser.getId());
            }
            return ResponseEntity.ok(Map.of("message", "Trade deleted"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", "Trade not found"));
        }
    }

    @DeleteMapping
    public ResponseEntity<?> deleteTrades(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        List<String> tradeIds = extractMistakeIds(payload); // reuse same helper
        if (tradeIds == null || tradeIds.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "tradeIds required"));
        }

        int deleted = tradeService.deleteForUserIds(tradeIds, currentUser.getId());
        return ResponseEntity.ok(Map.of("message", "Deleted " + deleted + " trades", "deleted", deleted));
    }

    // ----- Self Review -----

    @GetMapping("/{id}/review")
    public ResponseEntity<?> getReview(@PathVariable String id, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            Trade trade = userService.isAdmin(currentUser)
                    ? tradeService.findByIdForAdmin(id)
                    : tradeService.findByIdForUser(id, currentUser.getId());

            TradeReview review = tradeReviewService.findByTradeId(trade.getId());
            return ResponseEntity.ok(review != null ? review : Map.of());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", "Trade not found"));
        }
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<?> saveReview(
            @PathVariable String id,
            @RequestBody TradeReview form,
            HttpServletRequest request
    ) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            Trade trade = userService.isAdmin(currentUser)
                    ? tradeService.findByIdForAdmin(id)
                    : tradeService.findByIdForUser(id, currentUser.getId());

            TradeReview saved = tradeReviewService.upsertForTrade(trade, form);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", "Trade not found"));
        }
    }

    // ----- AI Review -----

    @PostMapping("/{id}/ai-review/generate")
    public ResponseEntity<?> generateAiReview(@PathVariable String id, HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        try {
            Trade trade = userService.isAdmin(currentUser)
                    ? tradeService.findByIdForAdmin(id)
                    : tradeService.findByIdForUser(id, currentUser.getId());

            TradeReview existingReview = tradeReviewService.findByTradeId(trade.getId());
            List<TradeImage> images = tradeImageService.findByTradeId(trade.getId());
            AiTradeReviewService.AiReviewView aiView = aiTradeReviewService.generateForTrade(trade, existingReview, images);
            return ResponseEntity.ok(Map.of("message", "AI Review generated.", "review", aiView));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", "Trade not found"));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).body(Map.of("error", "AI Review failed: " + ex.getMessage()));
        }
    }

    // ----- Private helpers -----

    private Trade buildTradeFromPayload(Map<String, Object> payload) {
        Trade trade = new Trade();
        trade.setSymbol((String) payload.get("symbol"));
        trade.setDirection((String) payload.get("direction"));
        trade.setResult((String) payload.get("result"));
        trade.setNote((String) payload.get("note"));
        trade.setSession((String) payload.get("session"));
        trade.setAccountLabel((String) payload.get("accountLabel"));
        trade.setHtf((String) payload.get("htf"));
        trade.setLtf((String) payload.get("ltf"));

        if (payload.get("pnl") != null) trade.setPnl(Double.parseDouble(payload.get("pnl").toString()));
        if (payload.get("entryPrice") != null) trade.setEntryPrice(Double.parseDouble(payload.get("entryPrice").toString()));
        if (payload.get("exitPrice") != null) trade.setExitPrice(Double.parseDouble(payload.get("exitPrice").toString()));
        if (payload.get("stopLoss") != null) trade.setStopLoss(Double.parseDouble(payload.get("stopLoss").toString()));
        if (payload.get("takeProfit") != null) trade.setTakeProfit(Double.parseDouble(payload.get("takeProfit").toString()));
        if (payload.get("positionSize") != null) trade.setPositionSize(Double.parseDouble(payload.get("positionSize").toString()));
        if (payload.get("entryTime") != null) trade.setEntryTime(LocalDateTime.parse((String) payload.get("entryTime"), DateTimeFormatter.ISO_DATE_TIME));
        if (payload.get("exitTime") != null) trade.setExitTime(LocalDateTime.parse((String) payload.get("exitTime"), DateTimeFormatter.ISO_DATE_TIME));

        return trade;
    }

    @SuppressWarnings("unchecked")
    private List<String> extractMistakeIds(Map<String, Object> payload) {
        Object raw = payload.get("mistakeIds");
        if (raw instanceof List<?> list) {
            return list.stream().map(Object::toString).toList();
        }
        Object rawTradeIds = payload.get("tradeIds");
        if (rawTradeIds instanceof List<?> list) {
            return list.stream().map(Object::toString).toList();
        }
        return List.of();
    }

    private Map<String, Object> buildStats(List<Trade> trades) {
        long winCount = trades.stream().map(Trade::getResult).filter(Objects::nonNull).filter("WIN"::equalsIgnoreCase).count();
        double winRate = trades.isEmpty() ? 0.0 : (winCount * 100.0) / trades.size();
        double totalPnl = trades.stream().mapToDouble(Trade::getPnl).sum();
        long knownR = trades.stream().filter(Trade::hasKnownRMultiple).count();
        double avgR = knownR == 0 ? 0.0 : trades.stream().filter(Trade::hasKnownRMultiple).mapToDouble(Trade::getRMultiple).average().orElse(0.0);

        Map<String, Object> stats = new HashMap<>();
        stats.put("tradeCount", trades.size());
        stats.put("winRate", Math.round(winRate * 100.0) / 100.0);
        stats.put("totalPnl", Math.round(totalPnl * 100.0) / 100.0);
        stats.put("averageR", Math.round(avgR * 100.0) / 100.0);
        return stats;
    }
}
