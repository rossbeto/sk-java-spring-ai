package com.example.skjavaspringai.support.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ShippingQuoteTest {

  @Test
  void euIsCheaperAndFaster() {
    var eu = ShippingQuote.quote(" fi ", 2);
    var world = ShippingQuote.quote("US", 2);
    assertThat(eu.country()).isEqualTo("FI");
    assertThat(eu.priceEur()).isEqualTo(8.0);
    assertThat(eu.days()).isLessThan(world.days());
    assertThat(world.priceEur()).isGreaterThan(eu.priceEur());
  }

  @Test
  void weightLimits() {
    assertThatThrownBy(() -> ShippingQuote.quote("FI", 0))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> ShippingQuote.quote("FI", 31))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
