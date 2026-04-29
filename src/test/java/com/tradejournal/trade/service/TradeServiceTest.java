package com.tradejournal.trade.service;

import com.tradejournal.setup.domain.Setup;
import com.tradejournal.trade.domain.Trade;
import com.tradejournal.trade.dto.TradeFilterCriteria;
import com.tradejournal.trade.repository.TradeMistakeTagRepository;
import com.tradejournal.trade.repository.TradeRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TradeServiceTest {

    private final TradeRepository tradeRepository = mock(TradeRepository.class);
    private final TradeMistakeTagRepository tradeMistakeTagRepository = mock(TradeMistakeTagRepository.class);
    private final TradeService tradeService = new TradeService(
            tradeRepository,
            mock(PnLCalculator.class),
            tradeMistakeTagRepository,
            mock(com.tradejournal.mistake.repository.MistakeTagRepository.class),
            mock(com.tradejournal.setup.repository.SetupRepository.class),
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
