plugins {
    application
}

val lwjglVersion = "3.3.6"
val jomlVersion = "1.10.8"

val lwjglNatives = run {
    val os = System.getProperty("os.name")
    val arch = System.getProperty("os.arch")
    when {
        os.startsWith("Linux") || os.startsWith("FreeBSD") ->
            if (arch.startsWith("aarch64") || arch.startsWith("arm64")) "natives-linux-arm64"
            else if (arch.startsWith("arm")) "natives-linux-arm32"
            else "natives-linux"
        os.startsWith("Mac") || os.startsWith("Darwin") ->
            if (arch.startsWith("aarch64") || arch == "arm64") "natives-macos-arm64"
            else "natives-macos"
        os.startsWith("Windows") ->
            if (arch.startsWith("aarch64")) "natives-windows-arm64"
            else if (arch.contains("64")) "natives-windows"
            else "natives-windows-x86"
        else -> error("Unsupported OS for LWJGL natives: $os / $arch")
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":examples"))

    implementation(platform("org.lwjgl:lwjgl-bom:$lwjglVersion"))
    implementation("org.lwjgl:lwjgl")
    implementation("org.lwjgl:lwjgl-glfw")
    implementation("org.lwjgl:lwjgl-opengl")
    runtimeOnly("org.lwjgl:lwjgl::$lwjglNatives")
    runtimeOnly("org.lwjgl:lwjgl-glfw::$lwjglNatives")
    runtimeOnly("org.lwjgl:lwjgl-opengl::$lwjglNatives")

    implementation("org.joml:joml:$jomlVersion")
}

application {
    mainClass.set("cellularautomata.demo3d.Demo3DApp")
}

tasks.named<JavaExec>("run") {
    // GLFW on macOS must run on the first thread.
    if (System.getProperty("os.name").startsWith("Mac") || System.getProperty("os.name").startsWith("Darwin")) {
        jvmArgs("-XstartOnFirstThread")
    }
}
