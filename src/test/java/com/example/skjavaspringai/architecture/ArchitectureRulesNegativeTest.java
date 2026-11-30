package com.example.skjavaspringai.architecture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

/** Each rule really fires: the fixtures break it on purpose. */
class ArchitectureRulesNegativeTest {

  static final JavaClasses FIXTURES =
      new ClassFileImporter().importPackages("com.example.skjavaspringai.architecture.fixtures");

  @Test
  void domainRuleFires() {
    assertThatThrownBy(() -> ArchitectureRules.DOMAIN_IS_FRAMEWORK_FREE.check(FIXTURES))
        .isInstanceOf(AssertionError.class);
  }
}
