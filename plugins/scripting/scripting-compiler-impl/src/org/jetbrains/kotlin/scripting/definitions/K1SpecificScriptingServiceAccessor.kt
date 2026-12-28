/*
 * Copyright 2010-2019 JetBrains s.r.o. and Kotlin Programming Language contributors.
 * Use of this source code is governed by the Apache 2.0 license that can be found in the license/LICENSE.txt file.
 */

package org.jetbrains.kotlin.scripting.definitions

@RequiresOptIn(
    message = "For K2 use scripting host configuration based helpers (e.g. getRefinedCompilationConfiguration)",
    level = RequiresOptIn.Level.WARNING
)
annotation class K1SpecificScriptingServiceAccessor
