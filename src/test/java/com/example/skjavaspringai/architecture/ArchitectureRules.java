package com.example.skjavaspringai.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.lang.ArchRule;

/** Layers inside a module (Spring Modulith checks the module boundaries). */
final class ArchitectureRules {

  private ArchitectureRules() {}

  static final ArchRule DOMAIN_IS_FRAMEWORK_FREE =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("org.springframework..", "jakarta..", "com.anthropic..")
          .as("the domain is free of Spring, Spring AI and the Anthropic SDK");
}
