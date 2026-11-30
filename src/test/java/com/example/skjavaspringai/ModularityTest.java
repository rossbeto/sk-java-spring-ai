package com.example.skjavaspringai;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** Spring Modulith: modules only use each other's public API, and there are no cycles. */
class ModularityTest {

  @Test
  void modulesAreValid() {
    ApplicationModules.of(Application.class).verify();
  }
}
