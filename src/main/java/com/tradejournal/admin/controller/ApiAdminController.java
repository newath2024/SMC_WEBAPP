package com.tradejournal.admin.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.repository.UserRepository;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.billing.domain.PlanType;
import com.tradejournal.shared.security.JwtAuthFilter;
import com.tradejournal.trade.domain.Trade;
import com.tradejournal.trade.repository.TradeRepository;
import com.tradejournal.trade.service.TradeImageService;
import com.tradejournal.trade.service.TradeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/admin")
public class ApiAdminController {

    private final UserRepository userRepository;
    private final TradeRepository tradeRepository;
    private final UserService userService;
    private final TradeService tradeService;
    private final TradeImageService tradeImageService;

    public ApiAdminController(
            UserRepository userRepository,
            TradeRepository tradeRepository,
            UserService userService,
            TradeService tradeService,
            TradeImageService tradeImageService
    ) {
        this.userRepository = userRepository;
        this.tradeRepository = tradeRepository;
        this.userService = userService;
        this.tradeService = tradeService;
        this.tradeImageService = tradeImageService;
    }

    private boolean isAdmin(HttpServletRequest request) {
        User user = JwtAuthFilter.getAuthenticatedUser(request);
        return user != null && userService.isAdmin(user);
    }

    @GetMapping("/metrics")
    public ResponseEntity<?> getMetrics(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalUsers", userRepository.count());
        metrics.put("activeUsers", userRepository.findAll().stream().filter(User::isActive).count());
        metrics.put("totalTrades", tradeRepository.count());

        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/users")
    public ResponseEntity<?> getUsers(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        List<Map<String, Object>> result = userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(u -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", u.getId());
                    map.put("username", u.getUsername());
                    map.put("email", u.getEmail());
                    map.put("role", u.getRole() == null ? "USER" : u.getRole().toUpperCase());
                    map.put("planType", u.getPlanType() != null ? u.getPlanType().name() : "STANDARD");
                    map.put("active", u.isActive());
                    map.put("createdAt", u.getCreatedAt() != null ? u.getCreatedAt().toString() : null);
                    map.put("tradeCount", tradeRepository.countByUserId(u.getId()));
                    return map;
                })
                .toList();

        return ResponseEntity.ok(result);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable String id, HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();
        return userRepository.findById(id)
                .map(u -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", u.getId());
                    map.put("username", u.getUsername());
                    map.put("email", u.getEmail());
                    map.put("role", u.getRole() == null ? "USER" : u.getRole().toUpperCase());
                    map.put("planType", u.getPlanType() != null ? u.getPlanType().name() : "STANDARD");
                    map.put("active", u.isActive());
                    map.put("createdAt", u.getCreatedAt() != null ? u.getCreatedAt().toString() : null);
                    return ResponseEntity.ok((Object) map);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/users/{id}/trades")
    public ResponseEntity<?> getUserTrades(@PathVariable String id, HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();
        if (!userRepository.existsById(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(tradeRepository.findByUserIdOrderByEntryTimeDesc(id));
    }

    @PostMapping("/users/{id}/toggle-active")
    public ResponseEntity<?> toggleUserActive(@PathVariable String id, HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();
        User currentAdmin = JwtAuthFilter.getAuthenticatedUser(request);

        User target = userRepository.findById(id).orElse(null);
        if (target == null) return ResponseEntity.notFound().build();
        if (currentAdmin != null && currentAdmin.getId().equals(target.getId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cannot disable yourself"));
        }

        target.setActive(!target.isActive());
        userRepository.save(target);
        return ResponseEntity.ok(Map.of("message", "Status toggled", "active", target.isActive()));
    }

    @PostMapping("/users/{id}/upgrade")
    public ResponseEntity<?> upgradeUser(@PathVariable String id, HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        User target = userRepository.findById(id).orElse(null);
        if (target == null) return ResponseEntity.notFound().build();

        target.setPlanType(PlanType.PRO);
        userRepository.save(target);
        return ResponseEntity.ok(Map.of("message", "Upgraded to PRO"));
    }

    @GetMapping("/analytics")
    public ResponseEntity<?> getAnalytics(HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();

        List<User> allUsers = userRepository.findAll(Sort.by(Sort.Direction.ASC, "createdAt"));
        List<User> traderUsers = allUsers.stream()
                .filter(u -> u.getRole() == null || !"ADMIN".equalsIgnoreCase(u.getRole()))
                .toList();
        List<Trade> allTrades = tradeRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Trade> traderTrades = allTrades.stream()
                .filter(t -> t.getUser() != null)
                .filter(t -> traderUsers.stream().anyMatch(u -> u.getId().equals(t.getUser().getId())))
                .toList();

        long totalUsers = traderUsers.size();
        long activeUsers = traderUsers.stream().filter(User::isActive).count();
        long totalTrades = traderTrades.size();
        long winTrades = traderTrades.stream().filter(t -> "WIN".equalsIgnoreCase(t.getResult())).count();
        long lossTrades = traderTrades.stream().filter(t -> "LOSS".equalsIgnoreCase(t.getResult())).count();
        double winRate = totalTrades == 0 ? 0.0 : Math.round((winTrades * 10000.0) / totalTrades) / 100.0;
        double totalPnl = Math.round(traderTrades.stream().mapToDouble(Trade::getPnl).sum() * 100.0) / 100.0;

        Map<String, Long> symbolCounts = new java.util.LinkedHashMap<>();
        Map<String, Long> setupCounts = new java.util.LinkedHashMap<>();
        for (Trade t : traderTrades) {
            String sym = t.getSymbol() != null ? t.getSymbol().trim() : "N/A";
            symbolCounts.merge(sym, 1L, Long::sum);
            String setupName = t.getSetupName() != null ? t.getSetupName().trim() : "N/A";
            setupCounts.merge(setupName, 1L, Long::sum);
        }

        List<Map<String, Object>> topSymbols = symbolCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> { Map<String, Object> m = new java.util.LinkedHashMap<>(); m.put("symbol", e.getKey()); m.put("count", e.getValue()); return m; })
                .toList();

        List<Map<String, Object>> topSetups = setupCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> { Map<String, Object> m = new java.util.LinkedHashMap<>(); m.put("setup", e.getKey()); m.put("count", e.getValue()); return m; })
                .toList();

        Map<String, Object> response = new java.util.LinkedHashMap<>();
        response.put("totalUsers", totalUsers);
        response.put("activeUsers", activeUsers);
        response.put("totalTrades", totalTrades);
        response.put("winTrades", winTrades);
        response.put("lossTrades", lossTrades);
        response.put("winRate", winRate);
        response.put("totalPnl", totalPnl);
        response.put("topSymbols", topSymbols);
        response.put("topSetups", topSetups);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id, HttpServletRequest request) {
        if (!isAdmin(request)) return ResponseEntity.status(403).build();
        User currentAdmin = JwtAuthFilter.getAuthenticatedUser(request);

        User target = userRepository.findById(id).orElse(null);
        if (target == null) return ResponseEntity.notFound().build();
        if (currentAdmin != null && currentAdmin.getId().equals(target.getId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cannot delete yourself"));
        }

        List<Trade> userTrades = tradeRepository.findByUserIdOrderByEntryTimeDesc(target.getId());
        List<String> tradeIds = userTrades.stream().map(Trade::getId).filter(Objects::nonNull).toList();
        if (!tradeIds.isEmpty()) {
            tradeImageService.deleteByTradeIds(tradeIds);
            tradeService.deleteForAdminIds(tradeIds);
        }

        userRepository.delete(target);
        return ResponseEntity.ok(Map.of("message", "User deleted"));
    }
}
