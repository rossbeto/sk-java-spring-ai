package com.example.skjavaspringai.direct;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The Anthropic Java SDK client (the base URL is a setting so tests can point it at recorded
 * responses).
 */
@Configuration(proxyBeanMethods = false)
class AnthropicConfig {

  @Bean(destroyMethod = "close")
  AnthropicClient anthropicClient(
      @Value("${app.anthropic.base-url:https://api.anthropic.com}") String baseUrl,
      @Value("${app.anthropic.api-key:}") String apiKey) {
    var builder = AnthropicOkHttpClient.builder().baseUrl(baseUrl);
    return apiKey.isBlank() ? builder.fromEnv().build() : builder.apiKey(apiKey).build();
  }
}
