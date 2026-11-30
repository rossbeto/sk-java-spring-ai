package com.example.skjavaspringai;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Properties;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

/**
 * Every profile loads, and deployed ones keep the safe settings (config-check checks the same
 * rules).
 */
class ProfilesTest {

  static Properties load(String env) {
    var factory = new YamlPropertiesFactoryBean();
    factory.setResources(new ClassPathResource("application-" + env + ".yml"));
    Properties properties = factory.getObject();
    assertThat(properties).isNotNull();
    return properties;
  }

  @ParameterizedTest
  @ValueSource(strings = {"ci", "stg", "prod"})
  void deployedProfilesAreSafe(String env) {
    Properties p = load(env);
    assertThat(p.getProperty("app.environment")).isEqualTo(env);
    assertThat(p.getProperty("spring.datasource.password")).isEqualTo("${DB_PASSWORD}");
    assertThat(p.getProperty("management.endpoint.health.show-details")).isEqualTo("never");
    assertThat(p.getProperty("logging.structured.format.console")).isEqualTo("ecs");
    assertThat(p.getProperty("spring.datasource.url")).contains("sslmode=require");
    assertThat(p.getProperty("app.anthropic.api-key")).isEqualTo("${ANTHROPIC_API_KEY}");
  }

  @ParameterizedTest
  @ValueSource(strings = {"local", "ci", "stg", "prod"})
  void everyProfileLoads(String env) {
    assertThat(load(env).getProperty("app.environment")).isEqualTo(env);
  }
}
