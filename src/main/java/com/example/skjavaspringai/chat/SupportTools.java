package com.example.skjavaspringai.chat;

import com.example.skjavaspringai.support.domain.ShippingQuote;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** Tools the model may call; the logic lives in the pure domain. */
@Component
public class SupportTools {

  @Tool(description = "Quote the price and delivery time of shipping a parcel to a country")
  public ShippingQuote quoteShipping(
      @ToolParam(description = "ISO 3166 country code, e.g. FI") String country,
      @ToolParam(description = "Parcel weight in kilograms") double weightKg) {
    return ShippingQuote.quote(country, weightKg);
  }
}
