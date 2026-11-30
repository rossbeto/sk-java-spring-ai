package com.example.skjavaspringai.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

  static final JavaClasses MAIN =
      new ClassFileImporter()
          .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
          .importPackages("com.example.skjavaspringai");

  @Test
  void domainIsFrameworkFree() {
    ArchitectureRules.DOMAIN_IS_FRAMEWORK_FREE.check(MAIN);
  }
}
