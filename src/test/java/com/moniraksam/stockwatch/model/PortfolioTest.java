package com.moniraksam.stockwatch.model;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PortfolioTest {

    private Portfolio portfolio;
    private Stock apple;
    private Stock microsoft;
    private Stock nvidia;

    @BeforeEach
    void setUp() {
        portfolio = new Portfolio();

        apple = new Stock("AAPL", new BigDecimal("180.00"), "Apple Inc.");
        microsoft = new Stock("MSFT", new BigDecimal("400.00"), "Microsoft Corporation");
        nvidia = new Stock("NVDA", new BigDecimal("120.00"), "NVIDIA Corporation");
    }

    // Constructor and empty portfolio tests

    @Test
    void shouldConstructEmptyPortfolio() {
        assertTrue(portfolio.isPortfolioEmpty());
        assertFalse(portfolio.containsTicker("AAPL"));
        assertBigDecimalEquals("0", portfolio.getCurrentMarketValue());
        assertBigDecimalEquals("0", portfolio.getTotalCostBasis());
        assertBigDecimalEquals("0", portfolio.getProfitLoss());
    }

    // BUY tests

    @Test
    void shouldAddNewStockPosition() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        assertFalse(portfolio.isPortfolioEmpty());
        assertTrue(portfolio.containsTicker("AAPL"));
        assertBigDecimalEquals("1800.00", portfolio.getCurrentMarketValue());
        assertBigDecimalEquals("1500.00", portfolio.getTotalCostBasis());
    }

    @Test
    void shouldUpdateExistingPositionAfterBuy() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));
        portfolio.buyStock(apple, 5, new BigDecimal("180.00"));

        // 15 shares at an average cost of $160
        assertTrue(portfolio.containsTicker("AAPL"));
        assertBigDecimalEquals("2400.00", portfolio.getTotalCostBasis());
        assertBigDecimalEquals("2700.00", portfolio.getCurrentMarketValue());
        assertBigDecimalEquals("300.00", portfolio.getProfitLoss());
    }

    @Test
    void shouldSupportMultipleStockPositions() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));
        portfolio.buyStock(microsoft, 5, new BigDecimal("350.00"));
        portfolio.buyStock(nvidia, 20, new BigDecimal("100.00"));

        assertTrue(portfolio.containsTicker("AAPL"));
        assertTrue(portfolio.containsTicker("MSFT"));
        assertTrue(portfolio.containsTicker("NVDA"));
        assertFalse(portfolio.isPortfolioEmpty());

        assertBigDecimalEquals("5250.00", portfolio.getTotalCostBasis());
        assertBigDecimalEquals("6200.00", portfolio.getCurrentMarketValue());
        assertBigDecimalEquals("950.00", portfolio.getProfitLoss());
    }

    @Test
    void buyShouldRejectNullStock() {
        assertThrows(IllegalArgumentException.class,
                () -> portfolio.buyStock(null, 10, new BigDecimal("150.00")));

        assertTrue(portfolio.isPortfolioEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1, -10 })
    void buyShouldRejectInvalidQuantity(int quantity) {
        assertThrows(IllegalArgumentException.class,
                () -> portfolio.buyStock(apple, quantity, new BigDecimal("150.00")));

        assertTrue(portfolio.isPortfolioEmpty());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "0", "-1", "-100.50" })
    void buyShouldRejectInvalidPrice(String price) {
        BigDecimal value = price == null ? null : new BigDecimal(price);

        assertThrows(IllegalArgumentException.class,
                () -> portfolio.buyStock(apple, 10, value));

        assertTrue(portfolio.isPortfolioEmpty());
    }

    // SELL tests

    @Test
    void shouldSellSomeShares() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));
        portfolio.sellStock("AAPL", 4);

        assertTrue(portfolio.containsTicker("AAPL"));
        assertBigDecimalEquals("900.00", portfolio.getTotalCostBasis());
        assertBigDecimalEquals("1080.00", portfolio.getCurrentMarketValue());
        assertBigDecimalEquals("180.00", portfolio.getProfitLoss());
    }

    @Test
    void shouldRemovePositionWhenAllSharesSold() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));
        portfolio.sellStock("AAPL", 10);

        assertFalse(portfolio.containsTicker("AAPL"));
        assertTrue(portfolio.isPortfolioEmpty());
        assertBigDecimalEquals("0", portfolio.getCurrentMarketValue());
        assertBigDecimalEquals("0", portfolio.getTotalCostBasis());
    }

    @Test
    void shouldPreserveOtherPositionsAfterCompleteSale() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));
        portfolio.buyStock(microsoft, 5, new BigDecimal("350.00"));

        portfolio.sellStock("AAPL", 10);

        assertFalse(portfolio.containsTicker("AAPL"));
        assertTrue(portfolio.containsTicker("MSFT"));
        assertFalse(portfolio.isPortfolioEmpty());
        assertBigDecimalEquals("1750.00", portfolio.getTotalCostBasis());
    }

    @Test
    void shouldRejectSellingMoreSharesThanOwned() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        assertThrows(IllegalArgumentException.class,
                () -> portfolio.sellStock("AAPL", 11));

        assertTrue(portfolio.containsTicker("AAPL"));
        assertBigDecimalEquals("1500.00", portfolio.getTotalCostBasis());
    }

    @Test
    void shouldRejectSellingNonexistentStock() {
        assertThrows(NoSuchElementException.class,
                () -> portfolio.sellStock("AAPL", 5));

        assertTrue(portfolio.isPortfolioEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1, -10 })
    void sellShouldRejectInvalidQuantity(int quantity) {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        assertThrows(IllegalArgumentException.class,
                () -> portfolio.sellStock("AAPL", quantity));

        assertBigDecimalEquals("1500.00", portfolio.getTotalCostBasis());
    }

    // Ticker normalization tests

    @Test
    void shouldFindTickerCaseInsensitively() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        assertTrue(portfolio.containsTicker("AAPL"));
        assertTrue(portfolio.containsTicker("aapl"));
        assertTrue(portfolio.containsTicker("AaPl"));
    }

    @Test
    void shouldSellStockUsingLowercaseTicker() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));
        portfolio.sellStock("aapl", 5);

        assertBigDecimalEquals("750.00", portfolio.getTotalCostBasis());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " ", "   " })
    void shouldRejectInvalidTicker(String ticker) {
        assertThrows(IllegalArgumentException.class,
                () -> portfolio.containsTicker(ticker));

        assertThrows(IllegalArgumentException.class,
                () -> portfolio.sellStock(ticker, 5));

        assertThrows(IllegalArgumentException.class,
                () -> portfolio.updateStockPrice(ticker, new BigDecimal("200.00")));
    }

    // Market price update tests

    @Test
    void shouldUpdateStockPrice() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        portfolio.updateStockPrice("AAPL", new BigDecimal("200.00"));

        assertBigDecimalEquals("2000.00", portfolio.getCurrentMarketValue());
        assertBigDecimalEquals("500.00", portfolio.getProfitLoss());
    }

    @Test
    void shouldUpdateStockPriceUsingLowercaseTicker() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        portfolio.updateStockPrice("aapl", new BigDecimal("200.00"));

        assertBigDecimalEquals("2000.00", portfolio.getCurrentMarketValue());
    }

    @Test
    void shouldRejectUpdatingNonexistentStock() {
        assertThrows(NoSuchElementException.class,
                () -> portfolio.updateStockPrice("AAPL", new BigDecimal("200.00")));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "-1", "-100.50" })
    void shouldRejectInvalidMarketPrice(String price) {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        BigDecimal value = price == null ? null : new BigDecimal(price);

        assertThrows(IllegalArgumentException.class,
                () -> portfolio.updateStockPrice("AAPL", value));

        assertBigDecimalEquals("1800.00", portfolio.getCurrentMarketValue());
    }

    @Test
    void shouldAllowZeroMarketPrice() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        portfolio.updateStockPrice("AAPL", BigDecimal.ZERO);

        assertBigDecimalEquals("0", portfolio.getCurrentMarketValue());
        assertBigDecimalEquals("-1500.00", portfolio.getProfitLoss());
    }

    // Portfolio performance tests

    @Test
    void shouldCalculatePortfolioProfit() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        assertBigDecimalEquals("300.00", portfolio.getProfitLoss());
    }

    @Test
    void shouldCalculatePortfolioLoss() {
        portfolio.buyStock(apple, 10, new BigDecimal("200.00"));

        assertBigDecimalEquals("-200.00", portfolio.getProfitLoss());
    }

    @Test
    void shouldCalculatePortfolioPercentageReturn() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        assertBigDecimalEquals("20.00", portfolio.getPortfolioPercentReturn());
    }

    @Test
    void shouldCalculateNegativePercentageReturn() {
        portfolio.buyStock(apple, 10, new BigDecimal("200.00"));

        assertBigDecimalEquals("-10.00", portfolio.getPortfolioPercentReturn());
    }

    @Test
    void shouldRejectPercentageReturnForEmptyPortfolio() {
        assertThrows(IllegalStateException.class,
                () -> portfolio.getPortfolioPercentReturn());
    }

    // Most profitable position tests

    @Test
    void shouldReturnMostProfitableStockPosition() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00")); // +300
        portfolio.buyStock(microsoft, 5, new BigDecimal("350.00")); // +250
        portfolio.buyStock(nvidia, 20, new BigDecimal("100.00")); // +400

        Position mostProfitable = portfolio.getMostProfitableStockPosition();

        assertNotNull(mostProfitable);
        assertEquals("NVDA", mostProfitable.getTicker());
    }

    @Test
    void shouldReturnNullForEmptyPortfolio() {
        assertNull(portfolio.getMostProfitableStockPosition());
    }

    @Test
    void shouldReturnOnlyPositionWhenPortfolioHasOneStock() {
        portfolio.buyStock(apple, 10, new BigDecimal("150.00"));

        Position mostProfitable = portfolio.getMostProfitableStockPosition();

        assertNotNull(mostProfitable);
        assertEquals("AAPL", mostProfitable.getTicker());
    }

    // BigDecimal comparison helper

    private static void assertBigDecimalEquals(String expected, BigDecimal actual) {
        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual),
                "Expected " + expected + " but got " + actual);
    }
}
