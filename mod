pluginManagement {
    repositories {
        maven { url = 'https://maven.fabricmc.net/' }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id 'fabric-loom' version '1.8-SNAPSHOT'
    id 'maven-publish'
}

version = project.mod_version
group = project.maven_group

base {
    archivesName = project.archives_base_name
}

repositories {
}

dependencies {
    minecraft "com.mojang:minecraft:${project.minecraft_version}"
    mappings "net.fabricmc:yarn:${project.yarn_mappings}:v2"
    modImplementation "net.fabricmc:fabric-loader:${project.loader_version}"
    modImplementation "net.fabricmc.fabric-api:fabric-api:${project.fabric_version}"
}

processResources {
    inputs.property "version", project.version
    filesMatching("fabric.mod.json") {
        expand "version": inputs.properties.version
    }
}

tasks.withType(JavaCompile).configureEach {
    it.options.release = 21
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

org.gradle.jvmargs=-Xmx2G
org.gradle.parallel=true

# Проверь актуальные версии на https://fabricmc.net/develop
minecraft_version=1.21.1
yarn_mappings=1.21.1+build.3
loader_version=0.16.9
fabric_version=0.115.0+1.21.1

mod_version=0.1.0
maven_group=com.newstate
archives_base_name=newstate

# Новое государство (Fabric 1.21.1)

## Запуск
1. Нужен JDK 21 и IntelliJ IDEA.
2. Gradle wrapper не включён: создай пустой проект на https://fabricmc.net/develop/template
   (1.21.1), скопируй из него папку `gradle/`, файлы `gradlew`, `gradlew.bat`, затем
   замени/добавь файлы из этого архива (src, build.gradle, gradle.properties, settings.gradle).
3. Открой в IntelliJ, дождись импорта, запусти конфигурацию `Minecraft Client`.

## Что сделано (шаг 1)
- Предмет "Новое государство" выдаётся при первом входе в мир.
- В руке показывает зелёную границу 128x128 вокруг игрока.
- ПКМ — заглушка (окно будет на шаге 2).
