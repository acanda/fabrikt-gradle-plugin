package ch.acanda.gradle.fabrikt

import ch.acanda.gradle.fabrikt.FabriktPlugin.Companion.toTaskNameSuffix
import ch.acanda.gradle.fabrikt.matchers.shouldContain
import ch.acanda.gradle.fabrikt.matchers.shouldContainString
import io.kotest.core.spec.style.WordSpec
import io.kotest.engine.spec.tempdir
import io.kotest.engine.spec.tempfile
import io.kotest.matchers.collections.beEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.gradle.api.Project
import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder

/**
 * Tests that the FabriktPlugin:
 * - creates its extensions
 * - registers the task `fabriktGenerate`
 *     - sets all its properties correctly
 *     - uses the proper defaults where the properties are not set
 * - registers the tasks `fabriktGenerate<Name>`
 *
 * It does not test the output of the task `fabriktGenerate`.
 */
class FabriktPluginTest : WordSpec({

    "The fabrikt plugin" should {
        "register the task fabriktGenerate with a full configuration" {
            val project = ProjectBuilder.builder().build()
            val apiFile = tempfile("apiSpec", ".yaml")
            val apiFragment = tempfile("apiFragment", ".yaml")
            val basePackage = "ch.acanda"
            val outputDirectory = tempdir("out")
            val srcDir = "src/fabrikt/kotlin"
            val resDir = "src/fabrikt/res"

            project.pluginManager.apply("ch.acanda.gradle.fabrikt")
            project.extensions.configure(FabriktExtension::class.java) { ext ->
                ext.generate("api") {
                    it.apiFile.set(apiFile)
                    it.apiFragments.setFrom(apiFragment)
                    it.externalReferenceResolution.set(it.aggressive)
                    it.basePackage.set(basePackage)
                    it.outputDirectory.set(outputDirectory)
                    it.sourcesPath.set(srcDir)
                    it.resourcesPath.set(resDir)
                    it.validationLibrary.set(it.Javax)
                    it.quarkusReflectionConfig.set(it.enabled)
                    it.addFileDisclaimer.set(it.enabled)
                    it.visibility.set(it.internal)
                    it.additionalProperties.set(it.unlessExplicitlyDisabled)
                    with(it.operationIdTransform) {
                        regex.set(".*_")
                        replacement.set("")
                    }
                    with(it.typeOverrides) {
                        datetime.set(Instant)
                        byte.set(String)
                        binary.set(InputStream)
                        uri.set(String)
                        uuid.set(KotlinUuid)
                        date.set(String)
                        time.set(OffsetTime)
                        untyped.set(JsonElement)
                    }
                    with(it.client) {
                        generate.set(it.enabled)
                        target.set(Ktor)
                        suspendModifier.set(it.enabled)
                        springResponseEntityWrapper.set(it.enabled)
                        springCloudOpenFeignStarterAnnotation.set(it.enabled)
                        springUriBuilderFactory.set(it.enabled)
                        groupByTag.set(it.enabled)
                        aggregateClient.set(it.enabled)
                        aggregateClientName.set("ApiClient")
                        okHttpNonNullResponsePayloads.set(it.enabled)
                        responseMediaTypeFunctions.set(it.enabled)
                        dynamicBaseUrl.set(it.enabled)
                        openApiSecurity.set(it.enabled)
                        openFeignClientName.set("api-client")
                    }
                    with(it.controller) {
                        generate.set(it.enabled)
                        target.set(Micronaut)
                        authentication.set(it.enabled)
                        groupByTag.set(it.enabled)
                        suspendModifier.set(it.enabled)
                        completionStage.set(it.enabled)
                        ktorOperationMetadata.set(it.enabled)
                        ktorWrapRoute.set(it.enabled)
                    }
                    with(it.model) {
                        generate.set(it.disabled)
                        sharedCompositionContracts.set(it.enabled)
                        extensibleEnums.set(it.enabled)
                        javaSerialization.set(it.enabled)
                        quarkusReflection.set(it.enabled)
                        micronautIntrospection.set(it.enabled)
                        micronautReflection.set(it.enabled)
                        micronautSerdeable.set(it.enabled)
                        includeCompanionObject.set(it.enabled)
                        nonNullMapValues.set(it.enabled)
                        faultTolerantEnums.set(it.enabled)
                        excludeReadOnly.set(it.enabled)
                        excludeWriteOnly.set(it.enabled)
                        requestResponseModels.set(it.enabled)
                        ignoreUnknownProperties.set(it.enabled)
                        suffix.set("Dto")
                        serializationLibrary.set(Kotlinx)
                        jacksonNullabilityMode.set(Strict)
                        instantLibrary.set(Kotlin)
                        allOfInheritance.set(open)
                    }
                }
            }

            project.tasks.findByName("fabriktGenerate")
                .shouldNotBeNull()
                .shouldBeInstanceOf<FabriktGenerateTask>()
                .configurations.get().shouldHaveSize(1)
                .first().run {
                    this.apiFile shouldContain apiFile
                    this.apiFragments.files shouldContainExactly listOf(apiFragment)
                    this.externalReferenceResolution.option shouldBe ExternalReferencesResolutionOption.aggressive
                    this.basePackage shouldContainString basePackage
                    this.outputDirectory shouldContain outputDirectory
                    this.sourcesPath shouldContainString srcDir
                    this.resourcesPath shouldContainString resDir
                    this.validationLibrary.option shouldBe ValidationLibraryOption.Javax
                    this.quarkusReflectionConfig shouldContain true
                    this.addFileDisclaimer shouldContain true
                    this.visibility.option shouldBe VisibilityOption.internal
                    this.additionalProperties.option shouldBe AdditionalPropertiesOption.unlessExplicitlyDisabled
                    with(operationIdTransform) {
                        regex shouldContainString ".*_"
                        replacement shouldContainString ""
                    }
                    with(typeOverrides) {
                        datetime.option shouldBe DateTimeOverrideOption.Instant
                        byte.option shouldBe ByteOverrideOption.String
                        binary.option shouldBe BinaryOverrideOption.InputStream
                        uri.option shouldBe UriOverrideOption.String
                        uuid.option shouldBe UuidOverrideOption.KotlinUuid
                        date.option shouldBe DateOverrideOption.String
                        time.option shouldBe TimeOverrideOption.OffsetTime
                        untyped.option shouldBe UntypedOverrideOption.JsonElement
                    }
                    with(client) {
                        generate shouldContain true
                        target.option shouldBe ClientTargetOption.Ktor
                        suspendModifier shouldContain true
                        springResponseEntityWrapper shouldContain true
                        springCloudOpenFeignStarterAnnotation shouldContain true
                        springUriBuilderFactory shouldContain true
                        groupByTag shouldContain true
                        aggregateClient shouldContain true
                        aggregateClientName shouldContainString "ApiClient"
                        okHttpNonNullResponsePayloads shouldContain true
                        responseMediaTypeFunctions shouldContain true
                        dynamicBaseUrl shouldContain true
                        openApiSecurity shouldContain true
                        openFeignClientName shouldContain "api-client"
                    }
                    with(controller) {
                        generate shouldContain true
                        authentication shouldContain true
                        groupByTag shouldContain true
                        suspendModifier shouldContain true
                        completionStage shouldContain true
                        ktorOperationMetadata shouldContain true
                        ktorWrapRoute shouldContain true
                        target.option shouldBe ControllerTargetOption.Micronaut
                    }
                    with(model) {
                        generate shouldContain false
                        sharedCompositionContracts shouldContain true
                        extensibleEnums shouldContain true
                        javaSerialization shouldContain true
                        quarkusReflection shouldContain true
                        micronautIntrospection shouldContain true
                        micronautReflection shouldContain true
                        micronautSerdeable shouldContain true
                        includeCompanionObject shouldContain true
                        nonNullMapValues shouldContain true
                        faultTolerantEnums shouldContain true
                        excludeReadOnly shouldContain true
                        excludeWriteOnly shouldContain true
                        requestResponseModels shouldContain true
                        ignoreUnknownProperties shouldContain true
                        suffix shouldContainString "Dto"
                        serializationLibrary.option shouldBe SerializationLibraryOption.Kotlinx
                        jacksonNullabilityMode.option shouldBe JacksonNullabilityModeOption.Strict
                        instantLibrary.option shouldBe InstantLibraryOption.Kotlin
                        allOfInheritance.option shouldBe AllOfInheritanceOption.open
                    }
                }
        }

        "register the task fabriktGenerate with a minimal configuration" {
            val project = ProjectBuilder.builder().build()
            val apiFile = tempfile("apiSpec", ".yaml")
            val basePackage = "ch.acanda"
            val outputDirectory = project.layout.buildDirectory.dir("generated/sources/fabrikt").get().asFile

            project.pluginManager.apply("ch.acanda.gradle.fabrikt")
            project.extensions.configure(FabriktExtension::class.java) { ext ->
                ext.generate("api") {
                    it.apiFile.set(apiFile)
                    it.basePackage.set(basePackage)
                }
            }

            project.tasks.findByName("fabriktGenerate")
                .shouldNotBeNull()
                .shouldBeInstanceOf<FabriktGenerateTask>()
                .configurations.get().shouldHaveSize(1)
                .first().run {
                    this.apiFile shouldContain apiFile
                    this.apiFragments.files should beEmpty()
                    this.externalReferenceResolution.option shouldBe ExternalReferencesResolutionOption.targeted
                    this.basePackage shouldContainString basePackage
                    this.outputDirectory shouldContain outputDirectory
                    this.sourcesPath shouldContain "src/main/kotlin"
                    this.resourcesPath shouldContain "src/main/resources"
                    this.validationLibrary.option shouldBe ValidationLibraryOption.Jakarta
                    this.quarkusReflectionConfig shouldContain false
                    this.addFileDisclaimer shouldContain false
                    this.visibility.option shouldBe VisibilityOption.public
                    this.additionalProperties.option shouldBe AdditionalPropertiesOption.onlyWhenRequested
                    with(operationIdTransform) {
                        regex shouldContain null
                        replacement shouldContain null
                    }
                    with(typeOverrides) {
                        datetime.option shouldBe DateTimeOverrideOption.OffsetDateTime
                        byte.option shouldBe ByteOverrideOption.ByteArray
                        binary.option shouldBe BinaryOverrideOption.ByteArray
                        uri.option shouldBe UriOverrideOption.URI
                        uuid.option shouldBe UuidOverrideOption.UUID
                        date.option shouldBe DateOverrideOption.LocalDate
                        time.option shouldBe TimeOverrideOption.String
                        untyped.option shouldBe UntypedOverrideOption.Any
                    }
                    with(client) {
                        generate shouldContain false
                        target.option shouldBe ClientTargetOption.OkHttp
                        suspendModifier shouldContain false
                        springResponseEntityWrapper shouldContain false
                        springCloudOpenFeignStarterAnnotation shouldContain false
                        springUriBuilderFactory shouldContain false
                        groupByTag shouldContain false
                        aggregateClient shouldContain false
                        aggregateClientName shouldContain null
                        okHttpNonNullResponsePayloads shouldContain false
                        responseMediaTypeFunctions shouldContain false
                        dynamicBaseUrl shouldContain false
                        openApiSecurity shouldContain false
                        openFeignClientName shouldContain "fabrikt-client"
                    }
                    with(controller) {
                        generate shouldContain false
                        target.option shouldBe ControllerTargetOption.Spring
                        authentication shouldContain false
                        groupByTag shouldContain false
                        suspendModifier shouldContain false
                        completionStage shouldContain false
                        ktorOperationMetadata shouldContain false
                        ktorWrapRoute shouldContain false
                    }
                    with(model) {
                        generate shouldContain true
                        sharedCompositionContracts shouldContain false
                        extensibleEnums shouldContain false
                        javaSerialization shouldContain false
                        quarkusReflection shouldContain false
                        micronautIntrospection shouldContain false
                        micronautReflection shouldContain false
                        micronautSerdeable shouldContain false
                        includeCompanionObject shouldContain false
                        nonNullMapValues shouldContain false
                        faultTolerantEnums shouldContain false
                        excludeReadOnly shouldContain false
                        excludeWriteOnly shouldContain false
                        requestResponseModels shouldContain false
                        suffix shouldContain null
                        serializationLibrary.option shouldBe SerializationLibraryOption.Jackson3
                        jacksonNullabilityMode.option shouldBe JacksonNullabilityModeOption.None
                        instantLibrary.option shouldBe InstantLibraryOption.Kotlin
                        allOfInheritance.option shouldBe AllOfInheritanceOption.sealed
                    }
                }
        }

        "register the tasks fabriktGenerate<Name>" {
            val project = ProjectBuilder.builder().withProjectDir(tempdir("project")).build()
            val apiFile = tempfile("apiSpec", ".yaml")
            val basePackage = "ch.acanda"

            project.pluginManager.apply("ch.acanda.gradle.fabrikt")
            project.extensions.configure(FabriktExtension::class.java) { ext ->
                ext.generate("dog") {
                    it.apiFile.set(apiFile)
                    it.basePackage.set(basePackage)
                    it.skip.set(true)
                }
                ext.generate("cat") {
                    it.apiFile.set(apiFile)
                    it.basePackage.set(basePackage)
                    it.skip.set(true)
                }
            }

            project.evaluate()

            with(project.tasks) {
                names shouldContainAll listOf("fabriktGenerate", "fabriktGenerateDog", "fabriktGenerateCat")
                named("fabriktGenerateDog", FabriktGenerateTask::class.java).get().apply {
                    description shouldBe "Generates the classes for the configuration \"dog\"."
                    configurations.get().apply {
                        this shouldHaveSize 1
                        first().skip.get() shouldBe false
                    }
                }
                named("fabriktGenerate", FabriktGenerateTask::class.java).get().apply {
                    description shouldBe "Generates the classes for all Fabrikt configurations."
                    configurations.get().apply {
                        this shouldHaveSize 2
                        this.forEach { it.skip.get() shouldBe true }
                    }
                }
                named("fabriktGenerateCat", FabriktGenerateTask::class.java).get().apply {
                    description shouldBe "Generates the classes for the configuration \"cat\"."
                    configurations.get().apply {
                        this shouldHaveSize 1
                        first().skip.get() shouldBe false
                    }
                }
            }
        }

    }

    "toTaskNameSuffix()" should {
        "keep and upper case non-ascii characters" {
            "älg".toTaskNameSuffix() shouldBe "Älg"
        }
        "remove special characters" {
            "älg-rådjur#2".toTaskNameSuffix() shouldBe "ÄlgRådjur2"
        }
        "convert a string containing only non-alphanumeric characters to an empty string" {
            "+¦\"@*#%&¬/|()='?´^`~<> ,;.:-_[]{}".toTaskNameSuffix() shouldBe ""
        }
    }

}) {

    companion object {
        private fun Project.evaluate() {
            (this as ProjectInternal).evaluate()
        }
    }

}
