package com.tradejournal.trade.service;

import com.tradejournal.auth.domain.User;
import com.tradejournal.setup.domain.Setup;
import com.tradejournal.setup.repository.SetupRepository;
import com.tradejournal.trade.domain.Trade;
import com.tradejournal.trade.dto.TradeFilterCriteria;
import com.tradejournal.trade.repository.TradeMistakeTagRepository;
import com.tradejournal.trade.repository.TradeRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TradeServiceTest {

    private final TradeRepository tradeRepository = mock(TradeRepository.class);
    private final TradeMistakeTagRepository tradeMistakeTagRepository = mock(TradeMistakeTagRepository.class);
    private final SetupRepository setupRepository = mock(SetupRepository.class);
    private final TradeService tradeService = new TradeService(
            tradeRepository,
            mock(PnLCalculator.class),
            tradeMistakeTagRepository,
            mock(com.tradejournal.mistake.repository.MistakeTagRepository.class),
            setupRepository,
            mock(com.tradejournal.mistake.service.MistakeTagService.class),
            mock(com.tradejournal.trade.repository.TradeReviewRepository.class)
    );

    @Test
    void setupFilterMatchesSetupIdFromNextJsTradesUrl() {
        Trade trade = tradeWithSetup("trade-1", "setup-1", "Liquidity Sweep");
        when(tradeRepository.findByUserIdOrderByEntryTimeDesc("user-1")).thenReturn(List.of(trade));
        when(tradeMistakeTagRepository.findByTradeId("trade-1")).thenReturn(List.of());

        List<Trade> result = tradeService.findFilteredByUser(
                "user-1",
                new TradeFilterCriteria(null, "setup-1", null, null, null, null, null, null)
        );

        assertEquals(List.of(trade), result);
    }

    @Test
    void saveForUserUsesDefaultAccountWhenPayloadOmitsAccountLabel() {
        User user = new User();
        user.setId("user-1");
        user.setDefaultAccount("Funded Account");

        Setup setup = new Setup();
        setup.setId("setup-1");
        setup.setUser(user);

        Trade trade = tradeWithSetup("trade-1", "setup-1", "Liquidity Sweep");
        trade.setSymbol("XAUUSD");
        trade.setDirection("BUY");
        trade.setResult("WIN");
        trade.setHtf("H1");
        trade.setLtf("M5");
        trade.setEntryPrice(100);
        trade.setStopLoss(90);
        trade.setTakeProfit(120);
        trade.setExitPrice(120);
        trade.setPositionSize(1);

        when(setupRepository.findByIdAndUserId("setup-1", "user-1")).thenReturn(Optional.of(setup));
        when(tradeRepository.save(any(Trade.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(tradeRepository.findByUserIdOrderByEntryTimeDesc("user-1")).thenReturn(List.of());
        when(tradeRepository.findByIdAndUserId(any(), any())).thenReturn(Optional.empty());

        Trade saved = tradeService.saveForUser(trade, user, List.of(), null);

        assertEquals("Funded Account", saved.getAccountLabel());
    }

    @Test
    void setupFilterStillMatchesLegacySetupName() {
        Trade trade = tradeWithSetup("trade-1", "setup-1", "Liquidity Sweep");
        when(tradeRepository.findByUserIdOrderByEntryTimeDesc("user-1")).thenReturn(List.of(trade));
        when(tradeMistakeTagRepository.findByTradeId("trade-1")).thenReturn(List.of());

        List<Trade> result = tradeService.findFilteredByUser(
                "user-1",
                new TradeFilterCriteria(null, "Liquidity Sweep", null, null, null, null, null, null)
        );

        assertEquals(List.of(trade), result);
    }

    private Trade tradeWithSetup(String tradeId, String setupId, String setupName) {
        Setup setup = new Setup();
        setup.setId(setupId);
        setup.setName(setupName);

        Trade trade = new Trade();
        trade.setId(tradeId);
        trade.setSetup(setup);
        return trade;
    }
}
