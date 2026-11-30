package com.example.skjavaspringai.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

/** One ChatClient: the versioned system prompt and the support tools by default. */
@Configuration(proxyBeanMethods = false)
class ChatConfig {

  @Bean
  ChatClient chatClient(
      ChatClient.Builder builder,
      SupportTools tools,
      @Value("classpath:prompts/support.v1.st") Resource systemPrompt) {
    return builder.defaultSystem(systemPrompt).defaultTools(tools).build();
  }
}
