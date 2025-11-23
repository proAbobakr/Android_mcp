# KSP Project Build Setup

This guide shows how to set up a KSP processor project in Android.

## Project Structure

```
my-ksp-project/
├── app/                          # Main Android app
│   └── build.gradle.kts
├── annotations/                  # Annotation definitions
│   └── build.gradle.kts
├── processor/                    # KSP processor
│   ├── build.gradle.kts
│   └── src/main/resources/
│       └── META-INF/services/
│           └── com.google.devtools.ksp.processing.SymbolProcessorProvider
├── build.gradle.kts              # Root build file
└── settings.gradle.kts
```

## 1. Root build.gradle.kts

```kotlin
// build.gradle.kts (root)
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.21" apply false
    id("com.google.devtools.ksp") version "1.9.21-1.0.15" apply false
}
```

## 2. settings.gradle.kts

```kotlin
// settings.gradle.kts
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MyKspProject"
include(":app")
include(":annotations")
include(":processor")
```

## 3. Annotations Module

```kotlin
// annotations/build.gradle.kts
plugins {
    id("org.jetbrains.kotlin.jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

// No dependencies needed - pure Kotlin annotations
```

## 4. Processor Module

```kotlin
// processor/build.gradle.kts
plugins {
    id("org.jetbrains.kotlin.jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    // KSP API
    implementation("com.google.devtools.ksp:symbol-processing-api:1.9.21-1.0.15")

    // Your annotations module
    implementation(project(":annotations"))

    // Optional: KotlinPoet for more elegant code generation
    implementation("com.squareup:kotlinpoet:1.15.3")
    implementation("com.squareup:kotlinpoet-ksp:1.15.3")
}
```

## 5. Register the Processor

Create the service file to register your processor:

```
processor/src/main/resources/META-INF/services/com.google.devtools.ksp.processing.SymbolProcessorProvider
```

Content:
```
com.example.processor.MyProcessorProvider
```

## 6. App Module

```kotlin
// app/build.gradle.kts
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Standard Android dependencies
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")

    // Your annotations (compile-time only)
    implementation(project(":annotations"))

    // Your KSP processor
    ksp(project(":processor"))
}

// Optional: Configure KSP arguments
ksp {
    arg("option.key", "option.value")
}
```

## KSP Configuration Options

### Pass Arguments to Processor

```kotlin
// In app/build.gradle.kts
ksp {
    arg("generateDocs", "true")
    arg("outputPackage", "com.example.generated")
}
```

Access in processor:
```kotlin
class MyProcessor(
    private val environment: SymbolProcessorEnvironment
) : SymbolProcessor {

    private val generateDocs = environment.options["generateDocs"] == "true"
    private val outputPackage = environment.options["outputPackage"] ?: "com.generated"
}
```

### Configure Generated Source Directory

Generated files are placed in:
```
app/build/generated/ksp/{buildVariant}/kotlin/
```

### Incremental Processing

KSP supports incremental processing by default. To optimize:

```kotlin
// Return unprocessed symbols for next round
override fun process(resolver: Resolver): List<KSAnnotated> {
    val symbols = resolver.getSymbolsWithAnnotation(ANNOTATION)
    val unprocessed = mutableListOf<KSAnnotated>()

    symbols.forEach { symbol ->
        if (!symbol.validate()) {
            unprocessed.add(symbol)  // Will be processed in next round
        } else {
            processSymbol(symbol)
        }
    }

    return unprocessed
}
```

## Using KotlinPoet for Code Generation

KotlinPoet provides a fluent API for generating Kotlin code:

```kotlin
import com.squareup.kotlinpoet.*
import com.squareup.kotlinpoet.ksp.writeTo

fun generateClass(codeGenerator: CodeGenerator) {
    val fileSpec = FileSpec.builder("com.example.generated", "GeneratedClass")
        .addType(
            TypeSpec.classBuilder("GeneratedClass")
                .addProperty(
                    PropertySpec.builder("name", String::class)
                        .initializer("%S", "default")
                        .build()
                )
                .addFunction(
                    FunSpec.builder("greet")
                        .returns(String::class)
                        .addStatement("return %S + name", "Hello, ")
                        .build()
                )
                .build()
        )
        .build()

    fileSpec.writeTo(codeGenerator, Dependencies.ALL_FILES)
}
```

## Testing KSP Processors

Add test dependencies:

```kotlin
// processor/build.gradle.kts
dependencies {
    testImplementation("com.github.tschuchortdev:kotlin-compile-testing-ksp:1.5.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
}
```

Write tests:

```kotlin
class MyProcessorTest {

    @Test
    fun `test processor generates expected code`() {
        val source = SourceFile.kotlin(
            "TestClass.kt",
            """
            package com.example

            @MyAnnotation
            class TestClass
            """
        )

        val compilation = KotlinCompilation().apply {
            sources = listOf(source)
            symbolProcessorProviders = listOf(MyProcessorProvider())
            inheritClassPath = true
        }

        val result = compilation.compile()

        assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode)

        // Verify generated file exists
        val generatedFile = compilation.kspSourcesDir
            .resolve("kotlin/com/example/TestClassGenerated.kt")
        assertTrue(generatedFile.exists())
    }
}
```

## Debugging Tips

1. **Enable logging**:
```kotlin
logger.info("Processing: ${symbol.simpleName.asString()}")
logger.warn("Warning message")
logger.error("Error message", symbol)  // Includes source location
```

2. **View generated files**: Check `build/generated/ksp/`

3. **Clean build**: Run `./gradlew clean` when processor changes

4. **Check dependencies**: Ensure annotation module is `implementation`, not `compileOnly`
