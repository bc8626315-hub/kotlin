/*
 * Copyright 2010-2026 JetBrains s.r.o. and Kotlin Programming Language contributors.
 * Use of this source code is governed by the Apache 2.0 license that can be found in the license/LICENSE.txt file.
 */

package org.jetbrains.kotlin.scripting.compiler.plugin.impl

import org.jetbrains.kotlin.KtSourceFile
import org.jetbrains.kotlin.diagnostics.impl.BaseDiagnosticsCollector
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirFile
import org.jetbrains.kotlin.syntax.ParseTreeKind
import java.util.ServiceLoader
import kotlin.script.experimental.api.SourceCode

/**
 * The PSI support of the scripting compiler plugin, implemented in `kotlin-scripting-compiler-psi` and loaded with
 * [ServiceLoader]. The compiler plugin itself contains no PSI code, so the CLI scripting jars do not need the PSI
 * classes; the IDE, the Analysis API and Kotlin Notebook put the PSI module on the classpath, and the PSI-based
 * refinement entry points of that module work as before.
 */
interface ScriptPsiSupport {
    /**
     * Whether the annotation resolution session created for [script] can reuse the [parseTreeKind] of the context
     * session: the PSI implementation accepts a PSI kind only for a script backed by PSI.
     */
    fun isSupportedAnnotationSessionParseTreeKind(parseTreeKind: ParseTreeKind, script: SourceCode): Boolean

    /**
     * Converts a PSI-backed [sourceFile] to a script source, or returns null when it is not PSI-backed, so the generic
     * conversion is used.
     */
    fun sourceFileToScriptSource(sourceFile: KtSourceFile): SourceCode?

    /**
     * Converts the script to FIR when the parse tree kind of the [session] is the PSI one, or returns null, so the
     * generic conversion is used.
     */
    fun convertScriptToFir(script: SourceCode, session: FirSession, diagnosticsReporter: BaseDiagnosticsCollector): FirFile?

    companion object {
        /**
         * Null when `kotlin-scripting-compiler-psi` is not on the classpath (e.g. in the CLI): no script or session is
         * backed by PSI there, and the generic code paths are used.
         */
        val instance: ScriptPsiSupport? by lazy(LazyThreadSafetyMode.PUBLICATION) {
            ServiceLoader.load(ScriptPsiSupport::class.java, ScriptPsiSupport::class.java.classLoader).firstOrNull()
        }
    }
}
