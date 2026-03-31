package com.tradejournal.billing.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.billing.repository.BillingInvoiceRepository;
import com.tradejournal.billing.repository.BillingSubscriptionRepository;
import com.tradejournal.shared.security.JwtAuthFilter;
import com.tradejournal.trade.service.TradeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/billing")
public class ApiBillingController {

    private static final DateTimeFormatter BILL_DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    private final UserService userService;
    private final TradeService tradeService;
    private final BillingInvoiceRepository billingInvoiceRepository;
    private final BillingSubscriptionRepository billingSubscriptionRepository;

    public ApiBillingController(
            UserService userService,
            TradeService tradeService,
            BillingInvoiceRepository billingInvoiceRepository,
            BillingSubscriptionRepository billingSubscriptionRepository
    ) {
        this.userService = userService;
        this.tradeService = tradeService;
        this.billingInvoiceRepository = billingInvoiceRepository;
        this.billingSubscriptionRepository = billingSubscriptionRepository;
    }

    @GetMapping
    public ResponseEntity<?> getBillingInfo(HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        boolean hasProAccess = userService.hasProAccess(currentUser);
        int tradeLimit = userService.resolveTradeLimit(currentUser);
        int tradeUsageRaw = tradeService.findAllByUser(currentUser.getId()).size();
        LocalDate today = LocalDate.now();

        // Trial detection
        boolean inTrial = false;
        int trialDaysRemaining = 0;
        LocalDate trialEnd = null;
        if (!hasProAccess && currentUser.getCreatedAt() != null) {
            trialEnd = currentUser.getCreatedAt().toLocalDate().plusDays(7);
            if (today.isBefore(trialEnd)) {
                inTrial = true;
                trialDaysRemaining = (int) Math.max(1, ChronoUnit.DAYS.between(today, trialEnd));
            }
        }

        // Status
        String billingStatus;
        if (!currentUser.isActive()) {
            billingStatus = "Canceled";
        } else if (inTrial) {
            billingStatus = "Trial";
        } else {
            billingStatus = "Active";
        }

        long imageCount = billingInvoiceRepository.findByUserIdOrderByInvoiceDateDesc(currentUser.getId()).size();
        double storageLimitGb = hasProAccess ? 10.0 : 2.0;
        double estimatedStorageGb = Math.max(0.01, tradeUsageRaw * 0.00008 + imageCount * 0.0025);

        int imageLimit = hasProAccess ? 250 : 50;
        int exportLimit = hasProAccess ? 25 : 10;
        int exportsUsed = hasProAccess
                ? Math.min(exportLimit, (tradeUsageRaw / 12) + 2)
                : Math.min(exportLimit, Math.max(0, tradeUsageRaw / 25));

        LocalDate nextBillingDate = hasProAccess
                ? today.plusDays(30)
                : (inTrial ? trialEnd : today.plusDays(14));

        String planStarted = currentUser.getCreatedAt() != null
                ? currentUser.getCreatedAt().toLocalDate().format(BILL_DATE_FORMAT)
                : today.minusDays(30).format(BILL_DATE_FORMAT);

        // Subscription detail from DB
        var subscriptionOpt = billingSubscriptionRepository.findByUserId(currentUser.getId());

        Map<String, Object> limits = new HashMap<>();
        limits.put("tradesUsed", tradeUsageRaw);
        limits.put("tradeLimit", hasProAccess ? "Unlimited" : tradeLimit);
        limits.put("storageUsedGb", estimatedStorageGb);
        limits.put("storageLimitGb", storageLimitGb);
        limits.put("imagesUsed", imageCount);
        limits.put("imagesLimit", imageLimit);
        limits.put("exportsUsed", exportsUsed);
        limits.put("exportsLimit", exportLimit);

        Map<String, Object> subscription = new HashMap<>();
        subscription.put("monthlyPrice", hasProAccess ? "$29.00" : "$0.00");
        subscription.put("renewalType", hasProAccess ? "Auto-renew via Stripe" : "Manual");
        subscription.put("nextBillingDate", nextBillingDate != null ? nextBillingDate.format(BILL_DATE_FORMAT) : "N/A");
        subscription.put("planStarted", planStarted);
        subscription.put("inTrial", inTrial);
        subscription.put("trialDaysRemaining", trialDaysRemaining);
        subscriptionOpt.ifPresent(sub -> {
            subscription.put("status", sub.getStatus() != null ? sub.getStatus().name() : null);
            subscription.put("plan", sub.getPlan() != null ? sub.getPlan().name() : null);
        });

        // Invoices from DB
        List<Map<String, Object>> invoices = billingInvoiceRepository.findByUserIdOrderByInvoiceDateDesc(currentUser.getId())
                .stream()
                .map(inv -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", inv.getInvoiceNo());
                    m.put("amount", "$" + (int) inv.getAmount());
                    m.put("method", inv.getPaymentMethod());
                    m.put("date", inv.getInvoiceDate() != null ? inv.getInvoiceDate().format(BILL_DATE_FORMAT) : "");
                    m.put("status", inv.getStatus() != null ? inv.getStatus().name() : "");
                    return m;
                })
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("hasProAccess", hasProAccess);
        response.put("planName", userService.resolvePlanLabel(currentUser));
        response.put("billingStatus", billingStatus);
        response.put("limits", limits);
        response.put("subscription", subscription);
        response.put("invoices", invoices);

        return ResponseEntity.ok(response);
    }
}
