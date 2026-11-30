/** Cross-cutting pieces every module may use: problem details, the clock. */
@NullMarked
@org.springframework.modulith.ApplicationModule(
    displayName = "Shared",
    type = org.springframework.modulith.ApplicationModule.Type.OPEN)
package com.example.skjavaspringai.shared;

import org.jspecify.annotations.NullMarked;
