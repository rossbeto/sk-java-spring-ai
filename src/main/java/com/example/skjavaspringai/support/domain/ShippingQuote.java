package com.example.skjavaspringai.support.domain;

import java.util.Locale;
import java.util.Set;

/**
 * A shipping quote: what the {@code quoteShipping} tool returns.
 *
 * @param country ISO country code
 * @param weightKg parcel weight
 * @param priceEur price in euros
 * @param days delivery days
 */
public record ShippingQuote(String country, double weightKg, double priceEur, int days) {

  static final Set<String> EU = Set.of("FI", "SE", "DE", "FR", "NL", "EE", "ES", "IT");

  /** Price: base + per kg; outside the EU costs more and takes longer. */
  public static ShippingQuote quote(String country, double weightKg) {
    if (weightKg <= 0 || weightKg > 30) {
      throw new IllegalArgumentException("weight must be between 0 and 30 kg");
    }
    String code = country.strip().toUpperCase(Locale.ROOT);
    boolean eu = EU.contains(code);
    double price = (eu ? 5.0 : 15.0) + weightKg * (eu ? 1.5 : 4.0);
    return new ShippingQuote(code, weightKg, Math.round(price * 100) / 100.0, eu ? 3 : 7);
  }
}
