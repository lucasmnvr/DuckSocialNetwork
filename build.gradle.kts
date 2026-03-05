plugins{
    java
    application
    id("org.openjfx.javafxplugin") version "0.0.13"
}

group="com.ducktaskrunner"
version="1.0-SNAPSHOT"

repositories{
    mavenCentral()
}

dependencies{
    implementation("org.postgresql:postgresql:42.7.3")
}

application{
    mainClass.set("com.ducktaskrunner.Main")
}

java{
    sourceCompatibility= JavaVersion.VERSION_21
    targetCompatibility= JavaVersion.VERSION_21
}

sourceSets {
    main {
        java {
            srcDirs("src")
        }
        resources {
            srcDirs("src/resources")
        }
    }
}

tasks.withType<JavaCompile>{
    options.encoding="UTF-8"
    options.compilerArgs.addAll(listOf("--enable-preview","--release","21"))
}

tasks.named<JavaExec>("run"){
    jvmArgs("--enable-preview")
    standardInput=System.`in`
}

javafx {
    version = "21"
    modules = listOf("javafx.controls", "javafx.fxml")
}