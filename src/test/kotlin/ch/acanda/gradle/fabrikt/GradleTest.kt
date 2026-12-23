package ch.acanda.gradle.fabrikt

import com.sun.net.httpserver.HttpServer
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.gradle.internal.classpath.DefaultClassPath
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.gradle.testkit.runner.internal.PluginUnderTestMetadataReading
import org.gradle.tooling.GradleConnector
import org.gradle.tooling.ProjectConnection
import org.gradle.tooling.internal.consumer.DefaultModelBuilder
import org.gradle.tooling.model.idea.IdeaProject
import java.io.File
import java.net.InetSocketAddress
import java.net.URI
import kotlin.reflect.KClass

@Suppress("LargeClass")
class GradleTest : StringSpec({

    "`gradle fabriktGenerate` with full configuration should run fabrikt" {
        val projectDir = projectDir("full-configuration")
        val basePackage = "ch.acanda"
        val outputPath = "build/generated/custom"
        val sourcePath = "src/fabrikt/kotlin"
        val resourcePath = "src/fabrikt/res"
        val openapiPath = createSpec(projectDir)
        val fragmentPaths = createSpecFragments(projectDir)
        projectDir.resolve("build.gradle.kts").writeText(
            """
            |plugins {
            |  id("ch.acanda.gradle.fabrikt")
            |}
            |
            |fabrikt {
            |  generate("dog") { 
            |    apiFile = file("$openapiPath")
            |    apiFragments = files(${fragmentPaths.joinToString { "\"$it\"" }})
            |    externalReferenceResolution = aggressive
            |    basePackage = "$basePackage"
            |    outputDirectory = file("$outputPath")
            |    sourcesPath = "$sourcePath"
            |    resourcesPath = "$resourcePath"
            |    validationLibrary = NoValidation
            |    quarkusReflectionConfig = enabled
            |    addFileDisclaimer = enabled
            |    addGeneratedAnnotation = enabled
            |    visibility = internal
            |    additionalProperties = unlessExplicitlyDisabled
            |    operationIdTransform {
            |      regex = ".*_"
            |      replacement = ""
            |    }
            |    typeOverrides {
            |      datetime = Instant
            |      byte = String
            |      binary = String
            |      uri = String
            |      uuid = KotlinUuid
            |      date = String
            |      time = OffsetTime
            |      untyped = JsonElement
            |      custom = listOf(
            |        customTypeMapping {
            |          openApiType = "string"
            |          format = "duration"
            |          kotlinType = "java.time.Duration"
            |          kotlinxSerializer = "com.example.DurationAsIsoStringSerializer"
            |        }
            |      )
            |    }
            |    client {
            |      generate = enabled
            |      target = Ktor
            |      suspendModifier = enabled
            |      springResponseEntityWrapper = enabled
            |      springCloudOpenFeignStarterAnnotation = enabled
            |      springUriBuilderFactory = enabled
            |      groupByTag = enabled
            |      aggregateClient = enabled
            |      aggregateClientName = "DogApiClient"
            |      okHttpNonNullResponsePayloads = enabled
            |      responseMediaTypeFunctions = enabled
            |      dynamicBaseUrl = enabled
            |      openApiSecurity = enabled
            |      openFeignClientName = "custom-client"
            |    }
            |    controller {
            |      generate = enabled
            |      authentication = enabled
            |      groupByTag = enabled
            |      suspendModifier = enabled
            |      completionStage = enabled
            |      ktorOperationMetadata = enabled
            |      ktorWrapRoute = enabled
            |      target = Ktor
            |    }
            |    model {
            |      generate = enabled
            |      sharedCompositionContracts = enabled
            |      extensibleEnums = enabled
            |      javaSerialization = enabled
            |      quarkusReflection = enabled
            |      micronautIntrospection = enabled
            |      micronautReflection = enabled
            |      micronautSerdeable = enabled
            |      includeCompanionObject = enabled
            |      nonNullMapValues = enabled
            |      faultTolerantEnums = enabled
            |      faultTolerantOpenEnums = enabled
            |      excludeReadOnly = enabled
            |      excludeWriteOnly = enabled
            |      requestResponseModels = enabled
            |      ignoreUnknownProperties = enabled
            |      suffix = "Dto"
            |      serializationLibrary = Kotlinx
            |      jacksonNullabilityMode = Strict
            |      instantLibrary = Kotlin
            |      allOfInheritance = open
            |    }
            |    skip = false
            |  }
            |}
            """.trimMargin()
        )

        val result = runGradle(projectDir)

        result.task(":fabriktGenerate")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        val outputs = projectDir.resolve(outputPath).listFilesRelative()

        val basePath = "$sourcePath/${basePackage.packageToPath()}"
        outputs shouldContain "$basePath/models/DogDtoRequest.kt"
        outputs shouldContain "$basePath/models/DogDtoResponse.kt"
        outputs shouldContain "$basePath/client/DogClient.kt"
        outputs shouldContain "$basePath/DogApiClient.kt"
        outputs shouldContain "$basePath/controllers/DogController.kt"
        outputs shouldContain "$basePath/controllers/OperationMetadata.kt"
        outputs shouldContain "$resourcePath/reflection-config.json"
    }

    "`gradle fabriktGenerate` with full configuration using defaults should run fabrikt" {
        val projectDir = projectDir("full-configuration-with-defaults")
        val basePackage = "ch.acanda"
        val outputPath = "build/generated/custom"
        val sourcePath = "src/fabrikt/kotlin"
        val resourcePath = "src/fabrikt/res"
        val openapiPath = createSpec(projectDir)
        val fragmentPaths = createSpecFragments(projectDir)
        projectDir.resolve("build.gradle.kts").writeText(
            """
            |plugins {
            |  id("ch.acanda.gradle.fabrikt")
            |}
            |
            |fabrikt {
            |  defaults {
            |    externalReferenceResolution = aggressive
            |    outputDirectory = file("$outputPath")
            |    sourcesPath = "$sourcePath"
            |    resourcesPath = "$resourcePath"
            |    validationLibrary = Jakarta
            |    quarkusReflectionConfig = enabled
            |    addFileDisclaimer = enabled
            |    addGeneratedAnnotation = enabled
            |    visibility = public
            |    additionalProperties = unlessExplicitlyDisabled
            |    operationIdTransform {
            |      regex = ".*_"
            |      replacement = ""
            |    }
            |    typeOverrides {
            |      datetime = Instant
            |      byte = String
            |      binary = String
            |      uri = String
            |      uuid = KotlinUuid
            |      date = String
            |      time = LocalTime
            |      untyped = Any
            |      custom = listOf(
            |        customTypeMapping {
            |          openApiType = "string"
            |          format = "duration"
            |          kotlinType = "java.time.Duration"
            |          kotlinxSerializer = "com.example.DurationAsIsoStringSerializer"
            |        }
            |      )
            |    }
            |    client {
            |      generate = enabled
            |      target = Ktor
            |      suspendModifier = enabled
            |      springResponseEntityWrapper = enabled
            |      springCloudOpenFeignStarterAnnotation = enabled
            |      springUriBuilderFactory = enabled
            |      groupByTag = enabled
            |      aggregateClient = enabled
            |      aggregateClientName = "DogApiClient"
            |      okHttpNonNullResponsePayloads = enabled
            |      responseMediaTypeFunctions = enabled
            |      dynamicBaseUrl = enabled
            |      openApiSecurity = enabled
            |      openFeignClientName = "custom-client"
            |    }
            |    controller {
            |      generate = enabled
            |      authentication = enabled
            |      groupByTag = enabled
            |      suspendModifier = enabled
            |      completionStage = enabled
            |      ktorOperationMetadata = enabled
            |      ktorWrapRoute = enabled
            |      target = Micronaut
            |    }
            |    model {
            |      generate = enabled
            |      sharedCompositionContracts = enabled
            |      extensibleEnums = enabled
            |      javaSerialization = enabled
            |      quarkusReflection = enabled
            |      micronautIntrospection = enabled
            |      micronautReflection = enabled
            |      micronautSerdeable = enabled
            |      includeCompanionObject = enabled
            |      nonNullMapValues = enabled
            |      faultTolerantEnums = enabled
            |      faultTolerantOpenEnums = enabled
            |      excludeReadOnly = enabled
            |      excludeWriteOnly = enabled
            |      requestResponseModels = enabled
            |      ignoreUnknownProperties = enabled
            |      suffix = "Dto"
            |      serializationLibrary = Kotlinx
            |      jacksonNullabilityMode = Strict
            |      instantLibrary = Kotlin
            |      allOfInheritance = open
            |    }
            |  }
            |
            |  generate("dog") { 
            |    apiFile = file("$openapiPath")
            |    apiFragments = files(${fragmentPaths.joinToString { "\"$it\"" }})
            |    basePackage = "$basePackage"
            |    skip = false
            |  }
            |}
            """.trimMargin()
        )

        val result = runGradle(projectDir)

        result.task(":fabriktGenerate")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        val outputs = projectDir.resolve(outputPath).listFilesRelative()

        val basePath = "$sourcePath/${basePackage.packageToPath()}"
        outputs shouldContain "$basePath/models/DogDtoRequest.kt"
        outputs shouldContain "$basePath/models/DogDtoResponse.kt"
        outputs shouldContain "$basePath/client/DogClient.kt"
        outputs shouldContain "$basePath/DogApiClient.kt"
        outputs shouldContain "$basePath/controllers/DogController.kt"
        outputs shouldContain "$resourcePath/reflection-config.json"
    }

    "`gradle fabriktGenerate` with remote api specification should run fabrikt" {
        val projectDir = projectDir("remote-api")
        val basePackage = "ch.acanda"
        val spec = createSpec()
        withServer(spec) { specUri ->
            projectDir.resolve("build.gradle.kts").writeText(
                """
                |import java.net.URI
                |
                |plugins {
                |    id("ch.acanda.gradle.fabrikt")
                |}
                |
                |fabrikt {
                |  generate("dog") {
                |    remoteApiFile {
                |      apiFile = URI("$specUri")
                |      apiFragments = listOf()
                |      auth = mapOf("Authorization" to "Bearer test-token")
                |    }
                |    basePackage = "$basePackage"
                |  }
                |}
                """.trimMargin()
            )
            val result = runGradle(projectDir)
            result.task(":fabriktGenerate")
                .shouldNotBeNull()
                .outcome shouldBe TaskOutcome.SUCCESS

            val modelsPath = "build/generated/sources/fabrikt/src/main/kotlin/${basePackage.packageToPath()}/models"
            val files = projectDir.resolve(modelsPath).listFilesRelative()
            files shouldContain "Dog.kt"
        }
    }

    "`gradle fabriktGenerate` with json schema should run fabrikt" {
        val projectDir = projectDir("json-schema")
        val basePackage = "ch.acanda"
        val jsonSchema = createJsonSchema(projectDir)
        projectDir.resolve("build.gradle.kts").writeText(
            """
            |plugins {
            |    id("ch.acanda.gradle.fabrikt")
            |}
            |
            |fabrikt {
            |  generate("dog") {
            |    jsonSchema {
            |      file = file("$jsonSchema")
            |      schemaPointer = "/spec/schemaObject"
            |      rootName = "Dog"
            |    }
            |    basePackage = "$basePackage"
            |  }
            |}
            """.trimMargin()
        )
        val result = runGradle(projectDir)

        result.task(":fabriktGenerate")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        val modelsPath = "build/generated/sources/fabrikt/src/main/kotlin/${basePackage.packageToPath()}/models"
        val files = projectDir.resolve(modelsPath).listFilesRelative()
        files shouldContain "Dog.kt"
    }

    "`gradle fabriktGenerate` with minimal configuration should run fabrikt" {
        val projectDir = projectDir("minimal-configuration")
        val basePackage = "ch.acanda"
        val openapiPath = createSpec(projectDir)
        projectDir.resolve("build.gradle.kts").writeText(
            """
            |plugins {
            |    id("ch.acanda.gradle.fabrikt")
            |}
            |
            |fabrikt {
            |  generate("dog") {
            |    apiFile = file("$openapiPath")
            |    basePackage = "$basePackage"
            |  }
            |}
            """.trimMargin()
        )
        val result = runGradle(projectDir)

        result.task(":fabriktGenerate")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        val modelsPath = "build/generated/sources/fabrikt/src/main/kotlin/${basePackage.packageToPath()}/models"
        val files = projectDir.resolve(modelsPath).listFilesRelative()
        files shouldContain "Dog.kt"
    }

    "`gradle fabriktGenerate` with multiple kotlin configurations should run fabrikt" {
        val projectDir = projectDir("multi-config")
        val basePackageA = "ch.acanda.a"
        val basePackageB = "ch.acanda.b"
        val openapiPathDog = createSpec(projectDir, "Dog")
        val openapiPathCat = createSpec(projectDir, "Cat")
        val openapiPathMouse = createSpec(projectDir, "Mouse")
        projectDir.resolve("build.gradle.kts").writeText(
            """
            |plugins {
            |    id("ch.acanda.gradle.fabrikt")
            |}
            |
            |fabrikt {
            |  generate("dog") {
            |    apiFile = file("$openapiPathDog")
            |    basePackage = "$basePackageA"
            |  }
            |  generate("cat") {
            |    apiFile = file("$openapiPathCat")
            |    basePackage = "$basePackageB"
            |  }
            |  generate("mouse") {
            |    apiFile = file("$openapiPathMouse")
            |    basePackage = "$basePackageB"
            |  }
            |}
            """.trimMargin()
        )
        val result = runGradle(projectDir)

        result.task(":fabriktGenerate")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        val modelsPathA = "build/generated/sources/fabrikt/src/main/kotlin/${basePackageA.packageToPath()}/models"
        val filesA = projectDir.resolve(modelsPathA).listFilesRelative()
        filesA shouldContain "Dog.kt"

        val modelsPathB = "build/generated/sources/fabrikt/src/main/kotlin/${basePackageB.packageToPath()}/models"
        val filesB = projectDir.resolve(modelsPathB).listFilesRelative()
        filesB shouldNotContain "Cat.kt"
        filesB shouldContain "Mouse.kt"
    }

    "`gradle fabriktGenerate` with multiple groovy configurations should run fabrikt" {
        val projectDir = projectDir("groovy-config")
        val basePackage = "ch.acanda"
        val openapiPathDog = createSpec(projectDir, "Dog")
        val openapiPathCat = createSpec(projectDir, "Cat")
        projectDir.resolve("build.gradle").writeText(
            """
            |plugins {
            |    id 'ch.acanda.gradle.fabrikt'
            |}
            |
            |fabrikt {
            |  dog {
            |    apiFile = file('$openapiPathDog')
            |    basePackage = '$basePackage.dog'
            |  }
            |  cat {
            |    apiFile = file('$openapiPathCat')
            |    basePackage = '$basePackage.cat'
            |  }
            |}
            """.trimMargin()
        )
        val result = runGradle(projectDir)

        result.task(":fabriktGenerate")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        val modelsPath = "build/generated/sources/fabrikt/src/main/kotlin/${basePackage.packageToPath()}"
        val files = projectDir.resolve(modelsPath).listFilesRelative()
        files shouldContain "dog/models/Dog.kt"
        files shouldContain "cat/models/Cat.kt"
    }

    "`gradle fabriktGenerate` with full groovy configurations should run fabrikt" {
        val projectDir = projectDir("groovy-config")
        val basePackage = "ch.acanda"
        val outputPath = "build/generated/custom"
        val sourcePath = "src/fabrikt/kotlin"
        val resourcePath = "src/fabrikt/res"
        val openapiPath = createSpec(projectDir)
        val fragmentPaths = createSpecFragments(projectDir)
        projectDir.resolve("build.gradle").writeText(
            """
            |plugins {
            |    id 'ch.acanda.gradle.fabrikt'
            |}
            |
            |fabrikt {
            |  dog {
            |    apiFile = file("$openapiPath")
            |    apiFragments = files(${fragmentPaths.joinToString { "\"$it\"" }})
            |    externalReferenceResolution = aggressive
            |    basePackage = "$basePackage"
            |    outputDirectory = file("$outputPath")
            |    sourcesPath = "$sourcePath"
            |    resourcesPath = "$resourcePath"
            |    validationLibrary = NoValidation
            |    quarkusReflectionConfig = enabled
            |    addFileDisclaimer = enabled
            |    addGeneratedAnnotation = enabled
            |    visibility = internal
            |    additionalProperties = unlessExplicitlyDisabled
            |    operationIdTransform {
            |      regex = ".*_"
            |      replacement = ""
            |    }
            |    typeOverrides {
            |      datetime = owner.Instant
            |      owner.'byte' = owner.String
            |      binary = owner.InputStream
            |      uri = owner.String
            |      uuid = KotlinUuid
            |      date = owner.String
            |      time = owner.OffsetTime
            |      untyped = Any
            |      custom = [
            |        customTypeMapping {
            |          openApiType = "string"
            |          format = "duration"
            |          kotlinType = "java.time.Duration"
            |          kotlinxSerializer = "com.example.DurationAsIsoStringSerializer"
            |        }
            |      ]
            |    }
            |    client {
            |      generate = enabled
            |      target = Ktor
            |      suspendModifier = enabled
            |      springResponseEntityWrapper = enabled
            |      springCloudOpenFeignStarterAnnotation = enabled
            |      springUriBuilderFactory = enabled
            |      groupByTag = enabled
            |      aggregateClient = enabled
            |      aggregateClientName = "DogApiClient"
            |      okHttpNonNullResponsePayloads = enabled
            |      responseMediaTypeFunctions = enabled
            |      dynamicBaseUrl = enabled
            |      openApiSecurity = enabled
            |      openFeignClientName = "custom-client"
            |    }
            |    controller {
            |      generate = enabled
            |      authentication = enabled
            |      groupByTag = enabled
            |      suspendModifier = enabled
            |      completionStage = enabled
            |      ktorOperationMetadata = enabled
            |      ktorWrapRoute = enabled
            |      target = Ktor
            |    }
            |    model {
            |      generate = enabled
            |      sharedCompositionContracts = enabled
            |      extensibleEnums = enabled
            |      javaSerialization = enabled
            |      quarkusReflection = enabled
            |      micronautIntrospection = enabled
            |      micronautReflection = enabled
            |      micronautSerdeable = enabled
            |      includeCompanionObject = enabled
            |      nonNullMapValues = enabled
            |      faultTolerantEnums = enabled
            |      faultTolerantOpenEnums = enabled
            |      excludeReadOnly = enabled
            |      excludeWriteOnly = enabled
            |      requestResponseModels = enabled
            |      ignoreUnknownProperties = enabled
            |      suffix = "Dto"
            |      serializationLibrary = Kotlinx
            |      jacksonNullabilityMode = Strict
            |      instantLibrary = Kotlin
            |      allOfInheritance = open
            |    }
            |    skip = false
            |  }
            |}
            """.trimMargin()
        )
        val result = runGradle(projectDir)

        result.task(":fabriktGenerate")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        val outputs = projectDir.resolve(outputPath).listFilesRelative()

        val basePath = "$sourcePath/${basePackage.packageToPath()}"
        outputs shouldContain "$basePath/models/DogDtoRequest.kt"
        outputs shouldContain "$basePath/models/DogDtoResponse.kt"
        outputs shouldContain "$basePath/client/DogClient.kt"
        outputs shouldContain "$basePath/DogApiClient.kt"
        outputs shouldContain "$basePath/controllers/DogController.kt"
        outputs shouldContain "$basePath/controllers/OperationMetadata.kt"
        outputs shouldContain "$resourcePath/reflection-config.json"
    }

    "`gradle compileKotlin` should run fabrikt" {
        val projectDir = projectDir("compileKotlin")
        val basePackage = "ch.acanda"
        val openapiPath = createSpec(projectDir)
        projectDir.resolve("build.gradle.kts").writeText(
            """
            |plugins {
            |  kotlin("jvm")
            |  id("ch.acanda.gradle.fabrikt")
            |}
            |
            |repositories {
            |  mavenCentral()
            |}
            |
            |dependencies {
            |  implementation("com.fasterxml.jackson.core:jackson-annotations:2.15.2")
            |  implementation("jakarta.validation:jakarta.validation-api:3.0.2")
            |}
            |
            |fabrikt {
            |  generate("dog") {
            |    apiFile = file("$openapiPath")
            |    basePackage = "$basePackage"
            |  }
            |}
            """.trimMargin()
        )
        val result = runGradle(projectDir, "compileKotlin")

        result.task(":fabriktGenerate")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        result.task(":compileKotlin")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        val modelsPath = "build/classes/kotlin/main/${basePackage.packageToPath()}/models"
        val files = projectDir.resolve(modelsPath).listFilesRelative()
        files shouldContain "Dog.class"
    }

    "should add the output directory as a generated source directory in IntelliJ IDEA" {
        val projectDir = projectDir("idea")
        val basePackage = "ch.acanda"
        val openapiPath = createSpec(projectDir)
        projectDir.resolve("build.gradle.kts").writeText(
            """
            |plugins {
            |  kotlin("jvm")
            |  idea
            |  id("ch.acanda.gradle.fabrikt")
            |}
            |
            |fabrikt {
            |  generate("dog") {
            |    apiFile = file("$openapiPath")
            |    basePackage = "$basePackage"
            |  }
            |}
            """.trimMargin()
        )

        GradleConnector.newConnector()
            .forProjectDirectory(projectDir)
            .useBuildDistribution()
            .connect()
            .use { connection ->
                val ideaProject = connection.getModel(IdeaProject::class)
                val srcDirs = ideaProject.modules
                    .flatMap { module -> module.contentRoots }
                    .flatMap { root -> root.sourceDirectories }
                    .map { srcDir ->
                        val dir = srcDir.directory.relativeTo(projectDir.absoluteFile).path.replace('\\', '/')
                        val gen = if (srcDir.isGenerated) " (gen)" else ""
                        "$dir$gen"
                    }

                srcDirs shouldContain "build/generated/sources/fabrikt/src/main/kotlin (gen)"
            }

    }

    "`gradle fabriktPrintDependencies` should print dependencies for all Fabrikt configurations" {
        val projectDir = projectDir("print-dependencies")
        val basePackage = "ch.acanda"
        val openapiPath = createSpec(projectDir)
        projectDir.resolve("build.gradle.kts").writeText(
            """
            |plugins {
            |    id("ch.acanda.gradle.fabrikt")
            |}
            |
            |fabrikt {
            |  generate("dog") {
            |    apiFile = file("$openapiPath")
            |    basePackage = "$basePackage"
            |  }
            |  generate("cat") {
            |    apiFile = file("$openapiPath")
            |    basePackage = "$basePackage"
            |  }
            |}
            """.trimMargin()
        )
        val result = runGradle(projectDir, "fabriktPrintDependencies")

        result.task(":fabriktPrintDependencies")
            .shouldNotBeNull()
            .outcome shouldBe TaskOutcome.SUCCESS

        result.output shouldContain "\nDependencies for configuration dog:\n  implementation(\""
        result.output shouldContain "\nDependencies for configuration cat:\n  implementation(\""
    }

}) {

    companion object {

        private fun createSpec(name: String = "Dog"): String =
            """
            |openapi: 3.0.3
            |info:
            |  title: Test $name API
            |  version: "1.0"
            |paths:
            |  /${name.lowercase()}:
            |    get:
            |      responses:
            |        200:
            |          description: get $name
            |          content:
            |            application/json:
            |              schema:
            |                ${'$'}ref: "#/components/schemas/$name"
            |
            |components:
            |  schemas: 
            |    $name:
            |      type: object
            |      properties:
            |        isGoodBoy:
            |          type: boolean
            |          default: true
            """.trimMargin()

        private fun createSpec(projectDir: File, name: String = "Dog"): String {
            val specPath = "src/main/openapi/$name.yaml"
            val specFile = projectDir.resolve(specPath)
            specFile.parentFile.mkdirs()
            specFile.writeText(createSpec(name))
            return specPath
        }

        private fun createSpecFragments(projectDir: File): List<String> {
            val infoPath = "src/main/openapi/info.yaml"
            val infoFile = projectDir.resolve(infoPath)
            infoFile.parentFile.mkdirs()
            infoFile.writeText(
                """
                |info:
                |  title: The API
                |  version: 1.0.0
                """.trimMargin()
            )

            val securityPath = "src/main/openapi/info.yaml"
            val securityFile = projectDir.resolve(securityPath)
            securityFile.parentFile.mkdirs()
            securityFile.writeText(
                """
                |security:
                |  - basicAuth: []
                """.trimMargin()
            )

            return listOf(securityPath)
        }

        private fun createJsonSchema(projectDir: File): String {
            val specPath = "src/main/json-schema/Dog.yaml"
            val specFile = projectDir.resolve(specPath)
            specFile.parentFile.mkdirs()
            specFile.writeText(
                $$"""
                |apiVersion: nakadi.zalan.do/v1
                |kind: EventType
                |metadata:
                |  name: pop.offers-config-test
                |spec:
                |  owningApplication: pop-offers
                |  category: data
                |  schemaObject:
                |    $schema: 'http://json-schema.org/draft-04/schema#'
                |    definitions:
                |      Money:
                |        type: object
                |        properties:
                |          amount:
                |            type: number
                |          currency:
                |            type: string
                |        required: [amount, currency]
                |    properties:
                |      total:
                |        $ref: '#/definitions/Money'
                |    required: [total]
                """.trimMargin()
            )
            return specPath
        }

        private fun runGradle(
            projectDir: File,
            vararg arguments: String = arrayOf("fabriktGenerate")
        ): BuildResult {
            projectDir.parentFile.resolve("out.log").writer().use { out ->
                projectDir.parentFile.resolve("err.log").writer().use { err ->
                    val args = arrayOf("--console=plain", "--info", "--configuration-cache", "--stacktrace") + arguments
                    return GradleRunner.create()
                        .withProjectDir(projectDir)
                        .forwardStdOutput(out)
                        .forwardStdError(err)
                        .withArguments(*args)
                        .withPluginClasspath()
                        .build()
                }
            }
        }

        private fun projectDir(name: String): File {
            val kotlinVersion = File("gradle/libs.versions.toml").readLines()
                .mapNotNull { Regex("""kotlin\s*=\s*"([^"]+)"""").find(it)?.groupValues?.get(1) }
                .single()
            val testDir = File("build/gradle-tests/$name")
            val projectDir = File(testDir, "project")
            projectDir.deleteRecursivelyExcept(".gradle")
            testDir.deleteRecursivelyExcept("project")
            projectDir.mkdirs()
            projectDir.resolve("settings.gradle.kts").writeText(
                """
                |pluginManagement {
                |  plugins {
                |      kotlin("jvm") version "$kotlinVersion"
                |  }
                |}
                """.trimMargin()
            )
            return projectDir
        }

        private fun File.deleteRecursivelyExcept(path: String) {
            val except = resolve(path)
            listFiles { file -> file != except }?.forEach { it.deleteRecursively() }
        }

        private fun <M : Any> ProjectConnection.getModel(modelClass: KClass<M>): M {
            val classpath = DefaultClassPath.of(PluginUnderTestMetadataReading.readImplementationClasspath())
            return (model(modelClass.java) as DefaultModelBuilder)
                .withInjectedClassPath(classpath)
                .get()
        }

        private fun withServer(spec: String, block: (spec: URI) -> Unit) {
            val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
            server.createContext("/") { exchange ->
                val body = spec.toByteArray()
                exchange.responseHeaders["Content-Type"] = "application/yaml"
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            try {
                server.start()
                block(URI.create("http://127.0.0.1:${server.address.port}/dog.yaml"))
            } finally {
                server.stop(0)
            }
        }

    }

}
