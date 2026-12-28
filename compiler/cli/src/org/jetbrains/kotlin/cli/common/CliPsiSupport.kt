/*
 * Copyright 2010-2026 JetBrains s.r.o. and Kotlin Programming Language contributors.
 * Use of this source code is governed by the Apache 2.0 license that can be found in the license/LICENSE.txt file.
 */

package org.jetbrains.kotlin.cli.common

import org.jetbrains.kotlin.KtSourceFile
import org.jetbrains.kotlin.cli.jvm.compiler.VfsBasedProjectEnvironment
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.diagnostics.impl.BaseDiagnosticsCollector
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirFile
import org.jetbrains.kotlin.psi.KtFile
import java.io.File
import java.util.ServiceLoader

/**
 * The parts of the CLI pipeline that exist only for the PSI parse tree kind.
 *
 * The implementation lives in `:compiler:cli:cli-psi`, so that the PSI support of the CLI can be dropped by removing that module.
 * The generic pipeline calls it only when [CompilerConfiguration.parseTreeKind][org.jetbrains.kotlin.cli.parseTreeKind] is PSI.
 */
interface CliPsiSupport {
    /**
     * Collects the Kotlin sources of the compilation as PSI source files, looking them up through [projectEnvironment].
     */
    fun collectSources(configuration: CompilerConfiguration, projectEnvironment: VfsBasedProjectEnvironment): GroupedKtSources

    /**
     * Finds the source file for [file] in the file system of [projectEnvironment], as needed by
     * [CollectAdditionalSourceFilesExtension][org.jetbrains.kotlin.fir.extensions.CollectAdditionalSourceFilesExtension].
     */
    fun findSourceFile(projectEnvironment: VfsBasedProjectEnvironment, file: File): KtSourceFile?

    /**
     * Builds the raw FIR of the PSI source [files], reporting the syntax errors to [diagnosticsCollector] and the source
     * statistics to [reportFilesAndLines].
     */
    fun buildRawFir(
        session: FirSession,
        files: List<KtSourceFile>,
        diagnosticsCollector: BaseDiagnosticsCollector,
        reportFilesAndLines: ((Int, Int) -> Unit)?,
    ): List<FirFile>

    /**
     * Selects the files of [allSourceFiles] that are [moduleSourceFiles] or lie in one of the [moduleSourceFiles] directories.
     */
    fun selectModuleSourceFiles(allSourceFiles: List<KtSourceFile>, moduleSourceFiles: List<File>): List<KtFile>

    companion object {
        val instance: CliPsiSupport by lazy {
            ServiceLoader.load(CliPsiSupport::class.java, CliPsiSupport::class.java.classLoader).firstOrNull()
                ?: error(
                    "The PSI parse tree kind requires the PSI support of the compiler (module 'cli-psi'), " +
                            "which is not on the classpath"
                )
        }
    }
}
