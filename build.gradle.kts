
plugins {
    id("java")
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "com.taller.ii"
version = "1.0-SNAPSHOT"

// Versiones y configuración de LWJGL
val lwjglVersion = "3.3.6"
val lwjglNatives = "natives-windows"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// Configuración JavaFX
javafx {
    version = "21.0.7"
    modules = listOf(
        "javafx.controls",
        "javafx.graphics",
        "javafx.swing"
    )
}

// Clase principal
application {
    mainClass.set("com.taller.ii.gui.TallerIIApp")
}

dependencies {

    // JUNIT 6
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // ==========================================
    // LWJGL - Lightweight Java Game Library
    // ==========================================

    // Administrador de versiones
    implementation(platform("org.lwjgl:lwjgl-bom:$lwjglVersion"))

    // LWJGL Core
    implementation("org.lwjgl:lwjgl")

    // GLFW - Gestión de ventanas, teclado y ratón
    implementation("org.lwjgl:lwjgl-glfw")

    // OpenGL - Renderizado gráfico
    implementation("org.lwjgl:lwjgl-opengl")

    // Bibliotecas nativas para Windows
    runtimeOnly("org.lwjgl:lwjgl::$lwjglNatives")
    runtimeOnly("org.lwjgl:lwjgl-glfw::$lwjglNatives")
    runtimeOnly("org.lwjgl:lwjgl-opengl::$lwjglNatives")
}

// Configuración de compilación
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

// Configuración de pruebas
tasks.test {
    useJUnitPlatform()
}
