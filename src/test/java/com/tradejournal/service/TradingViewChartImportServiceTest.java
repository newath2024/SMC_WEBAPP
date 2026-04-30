package com.tradejournal.service;

import com.tradejournal.ai.integration.TradingViewChartImportService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TradingViewChartImportServiceTest {

    @Test
    void parsesTradingViewUsdLabelsWithThousandsSeparators() {
        assertEquals(73388.3, TradingViewChartImportService.parseVisiblePrice("73,388.3"));
        assertEquals(74216.6, TradingViewChartImportService.parseVisiblePrice("74,216.6"));
        assertEquals(70874.5, TradingViewChartImportService.parseVisiblePrice("70,874.5"));
    }

    @Test
    void parsesEuropeanStyleVisibleLabels() {
        assertEquals(74216.6, TradingViewChartImportService.parseVisiblePrice("74.216,6"));
        assertEquals(71135.0, TradingViewChartImportService.parseVisiblePrice("71.135,0"));
    }

    @Test
    void parsesFxPricesWithThreeDecimalPlacesAsDecimals() {
        assertEquals(159.101, TradingViewChartImportService.parseVisiblePrice("159.101"));
        assertEquals(159.207, TradingViewChartImportService.parseVisiblePrice("159.207"));
        assertEquals(158.729, TradingViewChartImportService.parseVisiblePrice("158.729"));
    }

    @Test
    void stripsExtraDecorationsAroundPriceLabels() {
        assertEquals(73388.3, TradingViewChartImportService.parseVisiblePrice("Entry: 73,388.3 USD"));
        assertEquals(74216.6, TradingViewChartImportService.parseVisiblePrice("SL 74,216.6"));
        assertEquals(70874.5, TradingViewChartImportService.parseVisiblePrice("TP 70,874.5"));
    }

    @Test
    void returnsNullForMissingOrInvalidPrices() {
        assertNull(TradingViewChartImportService.parseVisiblePrice(null));
        assertNull(TradingViewChartImportService.parseVisiblePrice(""));
        assertNull(TradingViewChartImportService.parseVisiblePrice("not-visible"));
    }

    @Test
    void rejectsSvgScreenshots() {
        TradingViewChartImportService service = new TradingViewChartImportService(
                "test-key",
                "https://api.openai.com/v1",
                "gpt-4.1",
                60
        );
        MockMultipartFile svg = new MockMultipartFile(
                "file",
                "chart.svg",
                "image/svg+xml",
                "<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>".getBytes()
        );

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.analyzeChart(svg));
        assertTrue(error.getMessage().contains("Only PNG, JPG, WEBP, or GIF"));
    }

    @Test
    void labelsImagesWithUserProvidedRolesInOpenAiRequest() throws Exception {
        TradingViewChartImportService service = new TradingViewChartImportService(
                "test-key",
                "https://api.openai.com/v1",
                "gpt-4.1",
                60
        );
        Method method = TradingViewChartImportService.class.getDeclaredMethod("buildRequestBody", List.class, List.class);
        method.setAccessible(true);

        String body = (String) method.invoke(
                service,
                List.of("data:image/png;base64,aaa", "data:image/png;base64,bbb", "data:image/png;base64,ccc"),
                List.of("HTF", "LTF", "AFTER")
        );

        assertTrue(body.contains("Image 1 role provided by user: HTF context"));
        assertTrue(body.contains("Image 2 role provided by user: LTF execution"));
        assertTrue(body.contains("Image 3 role provided by user: After / result"));
    }

    @Test
    void asksModelToReturnPricesThatAreReasonableForTheInstrument() throws Exception {
        TradingViewChartImportService service = new TradingViewChartImportService(
                "test-key",
                "https://api.openai.com/v1",
                "gpt-4.1",
                60
        );
        Method method = TradingViewChartImportService.class.getDeclaredMethod("buildRequestBody", List.class, List.class);
        method.setAccessible(true);

        String body = (String) method.invoke(service, List.of("data:image/png;base64,aaa"), List.of("LTF"));

        assertTrue(body.contains("reasonable for the visible symbol or currency pair"));
    }

    @Test
    void asksModelToPreserveVisibleDecimalSeparators() throws Exception {
        TradingViewChartImportService service = new TradingViewChartImportService(
                "test-key",
                "https://api.openai.com/v1",
                "gpt-4.1",
                60
        );
        Method method = TradingViewChartImportService.class.getDeclaredMethod("buildRequestBody", List.class, List.class);
        method.setAccessible(true);

        String body = (String) method.invoke(service, List.of("data:image/png;base64,aaa"), List.of("LTF"));

        assertTrue(body.contains("Preserve the exact visible decimal separator"));
        assertTrue(body.contains("159.101 must be returned as \\\"159.101\\\", not \\\"159101\\\""));
    }
}
