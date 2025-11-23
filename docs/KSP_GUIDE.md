# KSP (Kotlin Symbol Processing) Guide for Android

## What is KSP?

**KSP (Kotlin Symbol Processing)** is a Kotlin-first alternative to KAPT (Kotlin Annotation Processing Tool). It's developed by Google and provides a simplified API for building lightweight compiler plugins that generate code at compile time.

### Key Benefits

| Feature | KSP | KAPT |
|---------|-----|------|
| Speed | Up to 2x faster | Slower (uses Java stubs) |
| Kotlin Support | Native Kotlin API | Java-based API |
| Incremental Processing | Built-in support | Limited |
| Memory Usage | Lower | Higher |
| Multiplatform | Supported | JVM only |

## How KSP Works

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│  Kotlin Source  │────▶│  KSP Processor  │────▶│ Generated Code  │
│     Files       │     │   (Your Logic)  │     │   (.kt files)   │
└─────────────────┘     └─────────────────┘     └─────────────────┘
         │                      │                        │
         │                      ▼                        │
         │              ┌─────────────────┐              │
         │              │   Annotations   │              │
         │              │   & Symbols     │              │
         │              └─────────────────┘              │
         │                                               │
         └───────────────────────────────────────────────┘
                    Final Compilation
```

### Processing Flow

1. **Collect Symbols**: KSP scans your code for annotated elements
2. **Process**: Your processor analyzes the symbols
3. **Generate**: Create new Kotlin source files
4. **Compile**: Generated code is compiled with your source

## Setting Up KSP in Android

### 1. Project-level build.gradle.kts

```kotlin
plugins {
    id("com.google.devtools.ksp") version "1.9.21-1.0.15" apply false
}
```

### 2. Module-level build.gradle.kts

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

dependencies {
    // KSP API for creating processors
    implementation("com.google.devtools.ksp:symbol-processing-api:1.9.21-1.0.15")

    // Your KSP processor
    ksp(project(":your-processor-module"))
}
```

## Core KSP Concepts

### 1. SymbolProcessor

The main interface for processing annotations:

```kotlin
interface SymbolProcessor {
    // Called each round of processing
    fun process(resolver: Resolver): List<KSAnnotated>

    // Called when processing is complete
    fun finish() {}

    // Called on error
    fun onError() {}
}
```

### 2. SymbolProcessorProvider

Factory for creating processors:

```kotlin
class MyProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor {
        return MyProcessor(
            codeGenerator = environment.codeGenerator,
            logger = environment.logger
        )
    }
}
```

### 3. Key Symbol Types

| Type | Description | Example |
|------|-------------|---------|
| `KSClassDeclaration` | Classes, interfaces, objects | `class MyClass` |
| `KSFunctionDeclaration` | Functions and methods | `fun doSomething()` |
| `KSPropertyDeclaration` | Properties and fields | `val name: String` |
| `KSAnnotation` | Annotations on elements | `@MyAnnotation` |
| `KSType` | Type information | `String`, `List<Int>` |

### 4. Resolver

The resolver provides access to symbols:

```kotlin
// Get all symbols with a specific annotation
resolver.getSymbolsWithAnnotation("com.example.MyAnnotation")

// Get class by name
resolver.getClassDeclarationByName("com.example.MyClass")

// Get new files since last round
resolver.getNewFiles()
```

## Common Use Cases in Android Automation

### 1. Auto-generating Boilerplate Code
- Intent builders for Activities
- Bundle argument handlers for Fragments
- Parcelable implementations
- ViewBinding/DataBinding helpers

### 2. Dependency Injection
- Dagger/Hilt use KSP for component generation
- Custom DI frameworks

### 3. Navigation
- Auto-generating navigation graphs
- Deep link handlers
- Safe Args alternatives

### 4. Database
- Room uses KSP for DAO implementations
- Custom ORM solutions

### 5. API Clients
- Retrofit-like interface implementations
- GraphQL client generation

### 6. Validation
- Form validation rules
- Data class validation

## Best Practices

### 1. Incremental Processing

Always return unprocessed symbols for the next round:

```kotlin
override fun process(resolver: Resolver): List<KSAnnotated> {
    val symbols = resolver.getSymbolsWithAnnotation(ANNOTATION_NAME)
    val unprocessed = mutableListOf<KSAnnotated>()

    symbols.forEach { symbol ->
        if (!symbol.validate()) {
            unprocessed.add(symbol)
        } else {
            processSymbol(symbol)
        }
    }

    return unprocessed
}
```

### 2. Error Handling

Use the logger for errors:

```kotlin
logger.error("Error message", symbol)
logger.warn("Warning message", symbol)
logger.info("Info message")
```

### 3. Dependencies Configuration

Declare dependencies properly:

```kotlin
codeGenerator.createNewFile(
    dependencies = Dependencies(
        aggregating = false,
        sources = arrayOf(symbol.containingFile!!)
    ),
    packageName = "com.generated",
    fileName = "GeneratedFile"
)
```

### 4. Testing

Use KSP testing utilities:

```kotlin
@Test
fun testProcessor() {
    val compilation = KotlinCompilation().apply {
        sources = listOf(sourceFile)
        symbolProcessorProviders = listOf(MyProcessorProvider())
    }

    val result = compilation.compile()
    assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode)
}
```

## Comparison with Alternatives

### KSP vs KAPT

```kotlin
// KAPT: Uses Java annotation processing
// - Generates Java stubs from Kotlin
// - Slower compilation
// - Limited Kotlin support

// KSP: Native Kotlin processing
// - Direct access to Kotlin symbols
// - Faster compilation
// - Full Kotlin support including multiplatform
```

### KSP vs Kotlin Compiler Plugins

```kotlin
// Compiler Plugins: Full compiler access
// - Can modify existing code
// - Complex API
// - Version-specific

// KSP: Code generation only
// - Simpler API
// - Stable across versions
// - Generates new files only
```

## Resources

- [Official KSP Documentation](https://kotlinlang.org/docs/ksp-overview.html)
- [KSP GitHub Repository](https://github.com/google/ksp)
- [KSP Quickstart Guide](https://kotlinlang.org/docs/ksp-quickstart.html)
- [Migration from KAPT to KSP](https://developer.android.com/build/migrate-to-ksp)

---

See the `examples/` directory for practical KSP implementations for Android automation.
