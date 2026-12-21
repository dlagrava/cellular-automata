plugins {
    application
}

dependencies {
    implementation(project(":core"))
    implementation(project(":examples"))
    implementation(project(":display"))
}

application {
    mainClass.set("cellularautomata.cli.BatchCli")
}

tasks.register<JavaExec>("runHPPReversibility") {
    group = "application"
    description = "Run HPP two-chamber reversibility frame export"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("cellularautomata.cli.HPPReversibilityCli")
    javaLauncher.set(javaToolchains.launcherFor(java.toolchain))
}
