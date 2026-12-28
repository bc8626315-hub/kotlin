plugins {
    id("common-configuration")
    id("com.autonomousapps.dependency-analysis")
    kotlin("jvm")
}

/*
 * The PSI support of the CLI pipeline (see `CliPsiSupport`). The generic CLI modules load it at runtime, so dropping the PSI
 * support of the CLI means removing this module and the `runtimeOnly` dependency on it in `:compiler:cli`.
 */
dependencies {
    implementation(project(":compiler:cli"))
    implementation(project(":compiler:cli-base"))
    implementation(project(":compiler:config"))
    implementation(project(":compiler:frontend.common"))
    implementation(project(":compiler:frontend.common-psi"))
    implementation(project(":compiler:fir:tree"))
    implementation(project(":compiler:fir:entrypoint"))
    implementation(project(":compiler:fir:raw-fir:raw-fir.common"))
    implementation(project(":compiler:plugin-api"))
    implementation(project(":compiler:psi:psi-api"))
    implementation(project(":compiler:util"))

    compileOnly(intellijCore())
}
