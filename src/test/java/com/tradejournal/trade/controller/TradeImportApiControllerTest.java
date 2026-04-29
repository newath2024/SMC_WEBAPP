package com.tradejournal.trade.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.shared.security.JwtAuthFilter;
import com.tradejournal.trade.domain.Mt5ImportPreview;
import com.tradejournal.trade.repository.Mt5ImportPreviewRepository;
import com.tradejournal.trade.service.TradeImportService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TradeImportApiControllerTest {

    @Test
    void confirmMt5ImportDoesNotWrapServiceErrorsInControllerTransaction() throws Exception {
        Method method = TradeImportApiController.class.getMethod(
                "confirmMt5Import",
                Map.class,
                HttpServletRequest.class
        );

        assertFalse(method.isAnnotationPresent(Transactional.class));
    }

    @Test
    void confirmMt5ImportReturnsBadRequestWhenImportServiceRejectsPreview() {
        TradeImportService importService = mock(TradeImportService.class);
        UserService userService = mock(UserService.class);
        Mt5ImportPreviewRepository previewRepository = mock(Mt5ImportPreviewRepository.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        User user = new User();
        user.setId("user-1");

        Mt5ImportPreview entity = new Mt5ImportPreview();
        entity.setId("preview-1");
        entity.setUser(user);
        entity.setPreviewTrades(java.util.List.of());

        when(request.getAttribute(JwtAuthFilter.USER_ATTRIBUTE)).thenReturn(user);
        when(userService.isAdmin(user)).thenReturn(false);
        when(previewRepository.findByIdAndUserId("preview-1", "user-1"))
                .thenReturn(Optional.of(entity));
        when(importService.confirmImport(any(), any()))
                .thenThrow(new IllegalStateException("There are no new trades left to import from this preview."));

        TradeImportApiController controller = new TradeImportApiController(
                importService,
                userService,
                previewRepository
        );

        ResponseEntity<?> response = controller.confirmMt5Import(Map.of("previewId", "preview-1"), request);

        assertEquals(400, response.getStatusCode().value());
        assertEquals(
                "There are no new trades left to import from this preview.",
                ((Map<?, ?>) response.getBody()).get("error")
        );
    }
}
