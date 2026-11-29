package com.moniraksam.stockwatch.model;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Represents a stock identified by its ticker and company name,
 * tracking its current market price.
 */
public class Stock {
    private final String ticker;
    private final String companyName;
    private BigDecimal currentPrice;

    /**
     * Creates a stock with its ticker, current market price and company name.
     * The ticker is normalized to uppercase.
     *
     * @param ticker       the stock ticker
     * @param currentPrice the current market price per share
     * @param companyName  the name of the company
     * @throws IllegalArgumentException if the ticker or company name is null
     *                                  or blank, or the price is null or negative
     */
    public Stock(String ticker, BigDecimal currentPrice, String companyName) {
        validateTicker(ticker);
        validateCurrentPrice(currentPrice);
        validateCompanyName(companyName);

        this.ticker = ticker.toUpperCase(Locale.ROOT);
        this.currentPrice = currentPrice;
        this.companyName = companyName;
    }

    // Getters
    public String getTicker() {
        return this.ticker;
    }

    public BigDecimal getCurrentPrice() {
        return this.currentPrice;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * Updates the current market price per share.
     *
     * @param newPrice the new market price
     * @throws IllegalArgumentException if the price is null or negative
     */
    public void setCurrentPrice(BigDecimal newPrice) {
        validateCurrentPrice(newPrice);
        this.currentPrice = newPrice;
    }

    // Helper methods
    private static void validateTicker(String ticker) {
        if (ticker == null || ticker.isBlank())
            throw new IllegalArgumentException("Ticker cannot be null, empty or blank.");

    }

    private static void validateCompanyName(String companyName) {
        if (companyName == null || companyName.isBlank())
            throw new IllegalArgumentException("Company name cannot be null, empty or blank");
    }

    private static void validateCurrentPrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Current price cannot be negative.");

    }

    /**
     * Returns a formatted stock summary with the price displayed
     * to two decimal places.
     *
     * @return a string containing the ticker, company name and current price
     */
    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "Stock: %s%n" +
                        "Company name: %s%n" +
                        "Current price: %.2f",
                ticker,
                companyName,
                currentPrice);
    }

}