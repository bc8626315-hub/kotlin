/*
 * Copyright 2010-2019 JetBrains s.r.o. and Kotlin Programming Language contributors.
 * Use of this source code is governed by the Apache 2.0 license that can be found in the license/LICENSE.txt file.
 */

package org.jetbrains.kotlin.scripting.definitions

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Computable
import kotlin.script.experimental.api.SourceCode


inline fun <T> runReadAction(crossinline runnable: () -> T): T {
    return ApplicationManager.getApplication().runReadAction(Computable { runnable() })
}

// The PSI-based findScriptDefinition overloads (PsiFile/VirtualFile receivers) are located in the PSI support
// module of the scripting compiler plugin, along with the other PSI-dependent script definitions code.

@OptIn(K1SpecificScriptingServiceAccessor::class)
fun findScriptDefinition(project: Project, script: SourceCode): ScriptDefinition {
    val scriptDefinitionProvider = ScriptDefinitionProvider.getInstance(project)
        ?: error("Unable to get script definition: ScriptDefinitionProvider is not configured.")
    return scriptDefinitionProvider.findDefinition(script)
        ?: scriptDefinitionProvider.getDefaultDefinition()
            .also {
                Logger.getInstance("org.jetbrains.kotlin.scripting.definitions")
                    .debug("Default definition is used for ${script.locationId}")
            }
}
