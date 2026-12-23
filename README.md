# Fabrikt Gradle Plugin

The Fabrikt Gradle Plugin integrates Fabrikt into your Gradle builds.
[Fabrikt](https://github.com/fabrikt-io/fabrikt) generates Kotlin code from an
OpenAPI 3 specification. It supports data classes with advanced features, Spring
or Micronaut controllers, Ktor route handlers, and OkHttp or OpenFeign clients.

This plugin can be permanently integrated into your Gradle build and will ensure
contract and code always match, even as your APIs evolve in complexity.

## Usage

[![Gradle Plugin Portal Version](https://img.shields.io/gradle-plugin-portal/v/ch.acanda.gradle.fabrikt?style=flat)](https://plugins.gradle.org/plugin/ch.acanda.gradle.fabrikt)

The plugin requires at least Gradle 9.0 and a JRE 21. If you are using Gradle
8.x, you can use version 1.18.0 of the plugin.

To use it with the Kotlin DSL (build.gradle.kts):

```kotlin
plugins {
    id("ch.acanda.gradle.fabrikt") version "2.5.0"
}

fabrikt {
    generate("dog") {
        apiFile = file("src/main/openapi/dog.yaml")
        basePackage = "com.example.api"
    }
}
```

To use it with the Groovy DSL (build.gradle):

```groovy
plugins {
    id 'ch.acanda.gradle.fabrikt' version '2.5.0'
}

fabrikt {
    dog {
        apiFile = file('src/main/openapi/dog.yaml')
        basePackage = 'com.example.api'
    }
}
```

> [!Note]
> Some configuration options are reserved words or type names that are
> imported by Groovy by default, so you have to prefix them with `owner.`.
> ```groovy
> typeOverrides {
>   binary = owner.InputStream
>   owner.'byte' = owner.String
>   datetime = owner.Instant
> }
> ```

When running `gradle fabriktGenerate`, the examples above will generate the
model classes from the OpenAPI specification in `src/main/openapi/dog.yaml`. The
model classes will be generated in
`build/generated/sources/fabrikt/src/main/kotlin/`.

The plugin provides the following tasks:

- `fabriktGenerate`: generates code for all configurations, unless they have
  `skip` set to  `true`.
- `fabriktGenerate[Name]`: generates code for the configuration with the
  specified name. The suffix `[Name]` is derived from the configuration´s name
  by removing non-alphanumeric characters and converting the rest to CamelCase.
  E.g. the code for the configuration `generate("dog-api") { ... }` can be
  generated with `gradle fabriktGenerateDogApi`.
- `fabriktPrintDependencies`: prints the dependencies of the generated code.

## Configuration

> [!NOTE]
> Version 2.0.0 of the plugin breaks compatibility with previous versions.
>
> - Fabrikt has stopped supporting Resilience4J for OkHttp clients. The property
>   `client.resilience4j` is therefore not available any more.
> - Sealed interfaces for `oneOf` are now always enabled and Fabrikt removed the
>   option to disable them. The property `model.sealedInterfacesForOneOf` is
>   therefore no longer available.
> - The default for `model.serializationLibrary` has changed from `Jackson2` to
>   `Jackson3`. The deprecated options `Jackson` and `Kotlin` have been
>   removed.
>   Use `Jackson2` or `Jackson3`, and `Kotlinx` instead.
>
> Please refer to Fabrikt's
> [migration guide](https://github.com/fabrikt-io/fabrikt/blob/28.0.0/MIGRATION.md)
> for more information.

> [!NOTE]
> Version 2.5.0 of the plugin changes the default for `model.instantLibrary`.
>
> - The default for `model.instantLibrary` has changed from `Kotlinx` to
>   `Kotlin`.

```kotlin
import java.net.URI

plugins {
    id("ch.acanda.gradle.fabrikt") version "2.5.0"
    // If you are using IntelliJ IDEA, the plugin will automatically add the
    // output directory as a generated sources directory.
    idea
}

fabrikt {
    generate("dog") {
        // mandatory properties
        // specify exactly one of apiFile, remoteApiFile, or jsonSchema
        apiFile = file("src/main/openapi/dog.yaml")
        remoteApiFile {
            apiFile = URI("https://example.com/openapi/dog.yaml")
            apiFragments = emptyList()
            auth = emptyMap()
        }
        jsonSchema {
            file = file("src/main/json-schema/dog.yaml")
            schemaPointer = "/spec/schemaObject"
            rootName = "Dog"
        }
        basePackage = "com.example.dog.api"
        // optional properties with their default values
        apiFragments = files()
        externalReferenceResolution = targeted
        outputDirectory = file("build/generated/sources/fabrikt")
        sourcesPath = "src/main/kotlin"
        resourcesPath = "src/main/resources"
        validationLibrary = Javax
        quarkusReflectionConfig = enabled
        addFileDisclaimer = disabled
        addGeneratedAnnotation = disabled
        visibility = public
        operationIdTransform {
            regex = null
            replacement = null
        }
        typeOverrides {
            datetime = OffsetDateTime
            byte = ByteArray
            binary = ByteArray
            uri = URI
            uuid = UUID
            date = LocalDate
            time = String
            untyped = Any
            custom = emptyList()
            // Example for a custom type override:
            // custom = listOf(
            //     customTypeMapping {
            //        openApiType = "string"
            //        format = "duration"
            //        kotlinType = "java.time.Duration"
            //        kotlinxSerializer = "com.example.DurationAsIsoStringSerializer"
            //    }
            // )
        }
        client {
            generate = disabled
            target = OkHttp
            suspendModifier = disabled
            springResponseEntityWrapper = disabled
            springCloudOpenFeignStarterAnnotation = disabled
            springUriBuilderFactory = disabled
            groupByTag = disabled
            aggregateClient = disabled
            aggregateClientName = null
            okHttpNonNullResponsePayloads = disabled
            dynamicBaseUrl = disabled
            responseMediaTypeFunctions = disabled
            openApiSecurity = disabled
            openFeignClientName = "fabrikt-client"
        }
        controller {
            generate = disabled
            authentication = disabled
            groupByTag = disabled
            suspendModifier = disabled
            completionStage = disabled
            ktorOperationMetadata = disabled
            ktorWrapRoute = disabled
            target = Spring
        }
        model {
            generate = enabled
            sharedCompositionContracts = disabled
            extensibleEnums = disabled
            javaSerialization = disabled
            quarkusReflection = disabled
            micronautIntrospection = disabled
            micronautReflection = disabled
            micronautSerdeable = disabled
            includeCompanionObject = disabled
            faultTolerantEnums = disabled
            faultTolerantOpenEnums = disabled
            ignoreUnknownProperties = disabled
            serializationLibrary = Jackson2
            jacksonNullabilityMode = None
            instantLibrary = Kotlin
            allOfInheritance = sealed
        }
        skip = false
    }
}
```

| Property                                     | Description                                                                                                                                                                                                                                                                                                                        | Default value                     |
|----------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------|
| apiFile                                      | The path to an Open API v3 specification, interpreted relative to the project directory.                                                                                                                                                                                                                                           |                                   |
| apiFragments                                 | A set of paths to Open API v3 specification fragments, interpreted relative to the project directory.                                                                                                                                                                                                                              | `files()`                         |
| remoteApiFile.apiFile                        | The URI of a remote Open API v3 specification.                                                                                                                                                                                                                                                                                     |                                   |
| remoteApiFile.apiFragments                   | A set of URIs to Open API v3 specification fragments.                                                                                                                                                                                                                                                                              | `emptyList()`                     |
| remoteApiFile.auth                           | Authorization headers sent when fetching an URI, as a map of header names to values. See [Fabrikt's configuration options](https://github.com/fabrikt-io/fabrikt#configuration-options) for more details.                                                                                                                          | `emptyMap()`                      |
| jsonSchema.file                              | The path of a JSON Schema document (draft-04 through 2020-12), interpreted relative to the project directory.                                                                                                                                                                                                                      |                                   |
| jsonSchema.schemaPointer                     | A JSON pointer selecting the schema nested inside a larger resource. If not set, the file must be a JSON schema document.                                                                                                                                                                                                          | `null`                            |
| jsonSchema.rootName                          | The name of the generated root schema. If not set, it defaults to the schema's `title`, then the resource's `/metadata/name`, then `Schema`.                                                                                                                                                                                       | `null`                            |
| externalReferenceResolution                  | Specify to which degree referenced schemas from external files are included in model generation. `targeted` generates models only for directly referenced schemas in external API files. `aggressive` triggers generation of every external schema in a file containing a referenced schema.<br/>Values: `targeted`, `aggressive`. | `targeted`                        |
| basePackage                                  | The base package under which all code is built.                                                                                                                                                                                                                                                                                    |                                   |
| outputDirectory                              | The directory to which the generated classes are written, interpreted relative to the project directory.                                                                                                                                                                                                                           | `build/generated/sources/fabrikt` |
| sourcesPath                                  | The path for generated source files, interpreted relative to the output directory.                                                                                                                                                                                                                                                 | `src/main/kotlin`                 |
| resourcesPath                                | The path for generated resource files, interpreted relative to the output directory.                                                                                                                                                                                                                                               | `src/main/resources`              |
| typeOverrides.datetime                       | Specifies the Kotlin type for the OAS type `datetime`.<br/>Values: `OffsetDateTime`, `Instant`, `LocalDateTime`.                                                                                                                                                                                                                   | `OffsetDateTime`                  |
| typeOverrides.byte                           | Specifies the Kotlin type for the OAS type `string` with format `byte`.<br/>Values: `ByteArray`, `String`.                                                                                                                                                                                                                         | `ByteArray`                       |
| typeOverrides.binary                         | Specifies the Kotlin type for the OAS type `string` with format `binary`.<br/>Values: `ByteArray`, `InputStream`, `String`.                                                                                                                                                                                                        | `ByteArray`                       |
| typeOverrides.uri                            | Specifies the Kotlin type for the OAS type `string` with format `uri`.<br/>Values: `URI`, `String`.                                                                                                                                                                                                                                | `URI`                             |
| typeOverrides.uuid                           | Specifies the Kotlin type for the OAS type `string` with format `uuid`.<br/>Values: `UUID`, `KotlinUuid`, `String`.                                                                                                                                                                                                                 | `UUID`                            |
| typeOverrides.date                           | Specifies the Kotlin type for the OAS type `string` with format `date`.<br/>Values: `LocalDate`, `KotlinxLocalDate`, `String`.                                                                                                                                                                                                     | `LocalDate`                       |
| typeOverrides.time                           | Specifies the Kotlin type for the OAS type `string` with format `time`.<br/>Values: `String`, `OffsetTime`, `LocalTime`.                                                                                                                                                                                                           | `String`                          |
| typeOverrides.untyped                        | Specifies the Kotlin type for untyped schemas.<br/>Values: `Any`, `JsonElement` (requires `model.serializationLibrary` to be `Kotlinx`).                                                                                                                                                                                           | `Any`                             |
| typeOverrides.custom                         | Specifies custom type mappings. You can specify multiple type mappings with `listOf( customTypeMapping { ... }, customTypeMapping { ... } )`. The mappings in the individual configurations extend rather than replace the mappings in `defaults`.                                                                                 | `emptyList()`                     |
| typeOverrides.custom.openApiType             | The OpenAPI type, e.g. `string`.                                                                                                                                                                                                                                                                                                   | `null`                            |
| typeOverrides.custom.format                  | The OpenAPI type format, e.g. `duration`.                                                                                                                                                                                                                                                                                          | `null`                            |
| typeOverrides.custom.kotlinType              | The fully qualified name of the Kotlin type.                                                                                                                                                                                                                                                                                       | `null`                            |
| typeOverrides.custom.kotlinxSerializer       | Optional, the fully qualified name of the Kotlinx serializer.                                                                                                                                                                                                                                                                      | `null`                            |
| validationLibrary                            | Specifies the validation library used for annotations in generated model classes.<br/>Values: `Javax`, `Jakarta`, `NoValidation`.                                                                                                                                                                                                  | `Jakarta`                         |
| quarkusReflectionConfig                      | Enables generating the reflection-config.json file for quarkus integration projects.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                           | `enabled`                         |
| addFileDisclaimer                            | Enables adding a disclaimer to the generated files.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                                            | `disabled`                        |
| addGeneratedAnnotation                       | Enables annotating generated types and top-level functions with `javax.annotation.processing.Generated`.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                       | `disabled`                        |
| visibility                                   | Visibility of generated models, clients, controllers and supporting declarations.<br/>Values: `public`, `internal`.                                                                                                                                                                                                                | `public`                          |
| additionalProperties                         | Controls undeclared object properties when `additionalProperties` is absent. `onlyWhenRequested` allows them only when declared in the schema and `unlessExplicitlyDisabled` allows them unless explicitly disabled.<br/>Values: `onlyWhenRequested`, `unlessExplicitlyDisabled`                                                   | `onlyWhenRequested`               |
| operationIdTransform.regex                   | Regex applied to every operation ID before it becomes a generated client or controller function name.                                                                                                                                                                                                                              | `null`                            |
| operationIdTransform.replacement             | Replacement used with `operationIdTransform.regex`.                                                                                                                                                                                                                                                                                | `null`                            |
| client.generate                              | Enables generating the http client code.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                                                       | `disabled`                        |
| client.target                                | The type of client you want to be generated.<br/>`OkHttp`, `OpenFeign`, `SpringHttpInterface`, `Ktor`.                                                                                                                                                                                                                             | `OkHttp`                          |
| client.suspendModifier                       | Enables adding the suspend modifier to the generated client functions. Only for OpenFeign clients.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                             | `disabled`                        |
| client.springResponseEntityWrapper           | Enables adding the Spring-ResponseEntity generic around the response to be able to get response headers and status (only for target `OpenFeign`).<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                              | `disabled`                        |
| client.springCloudOpenFeignStarterAnnotation | Enables adding the the `@FeignClient` annotation to generated client interface (only for target `OpenFeign`).<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                  | `disabled`                        |
| client.springUriBuilderFactory               | Enables adding a UriBuilderFactory argument to each operation for choosing the base URL per call (only for Spring HTTP Interface clients).<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                     | `disabled`                        |
| client.groupByTag                            | Enables grouping clients based on the first tag rather than paths.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                             | `disabled`                        |
| client.aggregateClient                       | Enables generating one class in the base package with a property for each generated client.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                    | `disabled`                        |
| client.aggregateClientName                   | Specifies the class name for `client.aggregateClient`. If not set, it defaults to `info.title` with the `Client` suffix.                                                                                                                                                                                                           | `null`                            |
| client.okHttpNonNullResponsePayloads         | Enables making `ApiResponse.data` non-null. Only for OkHttp clients.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                           | `disabled`                        |
| client.responseMediaTypeFunctions            | Enables generating one function per media type for operations with different schemas per media type. Only for OkHttp, OpenFeign and Spring HTTP Interface clients.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                             | `disabled`                        |
| client.dynamicBaseUrl                        | Enables making `ApiConfiguration.basePath` empty, allowing you to set the base URL at runtime. Only for Ktor clients.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                          | `disabled`                        |
| client.openApiSecurity                       | Enables emitting a scheme-agnostic security declaration (scheme dictionary, per-operation requirements) and a single header resolver.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                          | `disabled`                        |
| client.openFeignClientName                   | Specifies the OpenFeign client name for `spring-cloud-starter-openfeign` (only for target `OpenFeign`).                                                                                                                                                                                                                            | `fabrikt-client`                  |
| controller.generate                          | Enables generating the http controller code.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                                                   | `disabled`                        |
| controller.authentication                    | Enables adding the authentication parameter to the generated controller functions.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                             | `disabled`                        |
| controller.groupByTag                        | Enables grouping controllers based on the first tag rather than paths.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                         | `disabled`                        |
| controller.suspendModifier                   | Enables adding the suspend modifier to the generated controller functions.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                     | `disabled`                        |
| controller.completionStage                   | Enables the generated controller functions to have type CompletionStage (only for target `Spring`).<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                            | `disabled`                        |
| controller.ktorOperationMetadata             | Enables emitting `OperationMetadata`, `OperationMetadataKey`, and `ApplicationCall.operationMetadata`, and attaching per-operation metadata to Ktor `Route.attributes` (only for target `Ktor`).<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                               | `disabled`                        |
| controller.ktorWrapRoute                     | Enables adding a `wrapRoute` parameter to generated Ktor `*Routes` functions to wrap each route with custom logic; implies `controller.ktorOperationMetadata` (only for target `Ktor`).<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                        | `disabled`                        |
| controller.target                            | The target framework tor the controllers you want to be generated.<br/>Values: `Spring`, `Micronaut`, `Ktor`.                                                                                                                                                                                                                      | `Spring`                          |
| model.generate                               | Enables generating the http model code.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                                                        | `enabled`                         |
| model.sharedCompositionContracts             | Enables exposing explicitly included object schemas through shared Kotlin interfaces.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                          | `disabled`                        |
| model.extensibleEnums                        | Enables treating x-extensible-enums as enums.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                                                  | `disabled`                        |
| model.javaSerialization                      | Enables adding the Java `Serializable` interface to the generated models.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                      | `disabled`                        |
| model.quarkusReflection                      | Enables adding `@RegisterForReflection` to the generated models.<br/>Requires the dependency `io.quarkus:quarkus-core:+`.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                      | `disabled`                        |
| model.micronautIntrospection                 | Enables adding `@Introspected` to the generated models.<br/>Requires the dependency `io.micronaut:micronaut-core:+`.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                           | `disabled`                        |
| model.micronautReflection                    | Enables adding `@ReflectiveAccess` to the generated models.<br/>Requires the dependency `io.micronaut:micronaut-core:+`.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                       | `disabled`                        |
| model.micronautSerdeable                     | Enables adding `@Serdeable` to the generated models.<br/>Requires the dependency `io.micronaut.serde:micronaut-serde-jackson:+`.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                               | `disabled`                        |
| model.includeCompanionObject                 | Enables adding a companion object to the generated models.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                                                     | `disabled`                        |
| model.nonNullMapValues                       | This option makes map values non-null when enabled. The default is to make map values nullable.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                | `disabled`                        |
| model.faultTolerantEnums                     | Enables adding an `UNRECOGNIZED` enum entry as a fallback for unmapped values, preventing deserialization exceptions.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                          | `disabled`                        |
| model.faultTolerantOpenEnums                 | Enables converting the "open enum" pattern (an `anyOf` combining a string enum with an open `type: string`) into a fault-tolerant enum, i.e. an enum carrying the declared values plus an `UNRECOGNIZED` fallback, instead of collapsing the type to a plain `String`.<br/>Values: `enabled`, `disabled`, `true`, `false`.         | `disabled`                        |
| model.excludeReadOnly                        | Excludes `readOnly` properties and honours requiredness of retained `writeOnly` properties.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                    | `disabled`                        |
| model.excludeWriteOnly                       | Excludes `writeOnly` properties and honours requiredness of retained `readOnly` properties.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                    | `disabled`                        |
| model.requestResponseModels                  | Generates separate Request and Response model sets, excluding `readOnly` and `writeOnly` properties respectively.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                              | `disabled`                        |
| model.ignoreUnknownProperties                | Enables adding `@JacksonIgnoreProperties(ignoreUnknown = true)` to the generated models.<br/>Values: `enabled`, `disabled`, `true`, `false`.                                                                                                                                                                                       | `disabled`                        |
| model.suffix                                 | Specifies a custom suffix for all generated model classes.                                                                                                                                                                                                                                                                         | `null` (no suffix)                |
| model.serializationLibrary                   | Specifies the serialization library to use for annotations in generated model classes.<br/>Values: `Jackson2`, `Jackson3`, `Kotlinx`.                                                                                                                                                                                              | `Jackson3`                        |
| model.jacksonNullabilityMode                 | Specifies the handling of null values when serializing with Jackson.<br/>Values: `None`, `EnforceOptionalNonNull`, `EnforceRequiredNullable`, `Strict`.                                                                                                                                                                            | `None`                            |
| model.instantLibrary                         | Specifies the Instant library to use in generated model classes when using the `Kotlinx` serialization library.<br/>Values: `Kotlinx`, `Kotlin`.                                                                                                                                                                                   | `Kotlin`                          |
| model.allOfInheritance                       | Specifies whether to generate open or sealed classes for discriminated allOf parents.<br/>Values: `open` (only for Jackson 2 or 3, ignored for kotlinx.serialization), `sealed`.                                                                                                                                                   | `sealed`                          |
| skip                                         | Skips generating code if set to `true` when running the task `fabriktGenerate`. Tasks generating code for a single configuration, i.e. `fabriktGenerate[Name]`, ignore this setting.<br/>Values: `true`, `false`.                                                                                                                  | `false`                           |

### Defaults

If you have many OpenAPI specifications with nearly the same configuration, you
can set the common values in the `defaults`. All properties except `apiFile`,
`remoteApiFile.apiFile`, `jsonSchema`, and `basePackage` can be configured with
default values. For properties with list values, the items from the `defaults`
are appended to those in the individual configuration. For map values, entries
are merged, with the individual configuration taking precedence for matching
keys.

> Note: The `defaults` block is only supported in the Kotlin DSL and not in the
> Groovy DSL.

```kotlin
fabrikt {
    defaults {
        client {
            generate = true
            target = OpenFeign
        }
    }
    generate("dog") {
        apiFile = file("src/main/openapi/dog.yaml")
        basePackage = "com.example.dog.api"
    }
    generate("cat") {
        apiFile = file("src/main/openapi/cat.yaml")
        basePackage = "com.example.cat.api"
    }
}
```

The above example generates OpenFeign clients for both the dog and cat
specifications.

## Development

### Local Installation

You can use `gradle publishToMavenLocal` to install the plugin to your local
Maven repository. Then add the local maven repository to settings.gradle.kts of
the project where you want to use the plugin:

```kotlin
pluginManagement {
    repositories {
        mavenLocal()
        // other repositories go here
    }
}
```

### Publish to Gradle Plugin Portal

Validate the plugin:

```bash
gradle publishPlugins --validate-only
```

Publish the plugin:

```bash
gradle publishPlugins \
  -Pgradle.publish.key=... \ 
  -Pgradle.publish.secret=... \
  -Psigning.gnupg.keyName=...
```
