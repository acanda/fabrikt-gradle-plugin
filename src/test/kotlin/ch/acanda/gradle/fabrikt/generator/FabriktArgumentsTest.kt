package ch.acanda.gradle.fabrikt.generator

import ch.acanda.gradle.fabrikt.FabriktOption
import ch.acanda.gradle.fabrikt.generateTaskConfigGen
import ch.acanda.gradle.fabrikt.option
import com.cjbooms.fabrikt.cli.ClientCodeGenOptionType
import com.cjbooms.fabrikt.cli.CodeGenerationType
import com.cjbooms.fabrikt.cli.ControllerCodeGenOptionType
import com.cjbooms.fabrikt.cli.ModelCodeGenOptionType
import com.cjbooms.fabrikt.cli.OutputOptionType
import io.kotest.assertions.print.print
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.Matcher
import io.kotest.matchers.MatcherResult
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainInOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.collections.shouldNotContainAnyOf
import io.kotest.matchers.collections.shouldNotContainInOrder
import io.kotest.matchers.neverNullMatcher
import io.kotest.matchers.should
import io.kotest.matchers.shouldNot
import io.kotest.property.checkAll
import org.gradle.api.provider.Provider

class FabriktArgumentsTest : StringSpec({

    "should handle any combination of arguments" {
        checkAll(generateTaskConfigGen) { config ->
            val arguments = FabriktArguments(config).getCliArgs()
            arguments.problems.shouldBeEmpty()
            val cliArgs = arguments.args
            cliArgs shouldNotContain "null"
            cliArgs.shouldContainOptionally(config.apiFile.asFile.map { it.absolutePath }, ARG_API_FILE)
            config.apiFragments.forEach { fragment ->
                cliArgs shouldContainInOrder listOf(ARG_API_FRAGMENT, fragment.absolutePath)
            }
            cliArgs.shouldContainOptionally(config.remoteApiFile.apiFile.map { it.toString() }, ARG_API_FILE)
            config.remoteApiFile.apiFragments.get().forEach { fragment ->
                cliArgs shouldContainInOrder listOf(ARG_API_FRAGMENT, fragment.toString())
            }
            config.remoteApiFile.auth.get().map { it.convertAuth() }.forEach { auth ->
                cliArgs should containsArgument(ARG_AUTH, auth)
            }
            cliArgs.shouldContainOptionally(config.jsonSchema.convertJsonSchemaFile(), ARG_JSON_SCHEMA_FILE)
            cliArgs.shouldContainOptionally(config.jsonSchema.rootName, ARG_JSON_SCHEMA_ROOT_NAME)
            cliArgs.shouldContainOptionally(config.externalReferenceResolution.option, ARG_EXT_REF_RESOLUTION)
            cliArgs shouldContainInOrder listOf(ARG_BASE_PACKAGE, config.basePackage.get().toString())
            cliArgs shouldContainInOrder listOf(ARG_OUT_DIR, config.outputDirectory.asFile.get().absolutePath)
            cliArgs shouldContainInOrder listOf(ARG_SRC_PATH, config.sourcesPath.get().toString())
            cliArgs shouldContainInOrder listOf(ARG_RESOURCES_PATH, config.resourcesPath.get().toString())
            cliArgs.shouldContainOptionally(config.validationLibrary.option, ARG_VALIDATION_LIB)
            cliArgs.shouldContainOptionally(
                config.quarkusReflectionConfig,
                ARG_TARGETS,
                CodeGenerationType.QUARKUS_REFLECTION_CONFIG
            )
            cliArgs.shouldContainOptionally(
                config.addFileDisclaimer,
                ARG_OUTPUT_OPTS,
                OutputOptionType.ADD_FILE_DISCLAIMER
            )
            cliArgs.shouldContainOptionally(
                config.addGeneratedAnnotation,
                ARG_OUTPUT_OPTS,
                OutputOptionType.ADD_GENERATED_ANNOTATION
            )
            cliArgs.shouldContainOptionally(config.visibility.option, ARG_VISIBILITY)
            cliArgs.shouldContainOptionally(config.additionalProperties.option, ARG_ADDITIONAL_PROPERTIES)
            with(config.operationIdTransform) {
                val value = convertOperationIdTransform()
                if (value != null) {
                    cliArgs shouldContainInOrder listOf(ARG_OPERATION_ID_TRANSFORM, value)
                } else {
                    cliArgs shouldNotContain ARG_OPERATION_ID_TRANSFORM
                }
            }
            with(config.typeOverrides) {
                cliArgs.shouldContainOptionally(datetime.option, ARG_TYPE_OVERRIDES)
                cliArgs.shouldContainOptionally(byte.option, ARG_TYPE_OVERRIDES)
                cliArgs.shouldContainOptionally(binary.option, ARG_TYPE_OVERRIDES)
                cliArgs.shouldContainOptionally(uri.option, ARG_TYPE_OVERRIDES)
                cliArgs.shouldContainOptionally(uuid.option, ARG_TYPE_OVERRIDES)
                cliArgs.shouldContainOptionally(date.option, ARG_TYPE_OVERRIDES)
                cliArgs.shouldContainOptionally(time.option, ARG_TYPE_OVERRIDES)
                cliArgs.shouldContainOptionally(untyped.option, ARG_TYPE_OVERRIDES)
                custom.get().forEach { override ->
                    val value = override.convertCustomTypeMapping()
                    if (value != null) {
                        cliArgs shouldContainInOrder listOf(ARG_CUSTOM_TYPE_MAPPING, value)
                    } else {
                        cliArgs shouldNotContain ARG_CUSTOM_TYPE_MAPPING
                    }
                }
            }
            with(config.client) {
                if (generate.get()) {
                    cliArgs shouldContainInOrder listOf(ARG_TARGETS, CodeGenerationType.CLIENT.name)
                    cliArgs.shouldContainOptionally(
                        suspendModifier,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.SUSPEND_MODIFIER
                    )
                    cliArgs.shouldContainOptionally(
                        springResponseEntityWrapper,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.SPRING_RESPONSE_ENTITY_WRAPPER
                    )
                    cliArgs.shouldContainOptionally(
                        springCloudOpenFeignStarterAnnotation,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.SPRING_CLOUD_OPENFEIGN_STARTER_ANNOTATION
                    )
                    cliArgs.shouldContainOptionally(
                        springUriBuilderFactory,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.SPRING_URI_BUILDER_FACTORY
                    )
                    cliArgs.shouldContainOptionally(
                        groupByTag,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.GROUP_BY_TAG
                    )
                    cliArgs.shouldContainOptionally(
                        aggregateClient,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.AGGREGATE_CLIENT
                    )
                    cliArgs.shouldContainOptionally(
                        aggregateClientName,
                        ARG_AGGREGATE_CLIENT_NAME
                    )
                    cliArgs.shouldContainOptionally(
                        okHttpNonNullResponsePayloads,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.OKHTTP_NON_NULL_RESPONSE_PAYLOADS
                    )
                    cliArgs.shouldContainOptionally(
                        responseMediaTypeFunctions,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.RESPONSE_MEDIA_TYPE_FUNCTIONS
                    )
                    cliArgs.shouldContainOptionally(
                        dynamicBaseUrl,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.DYNAMIC_BASE_URL
                    )
                    cliArgs.shouldContainOptionally(
                        openApiSecurity,
                        ARG_CLIENT_OPTS,
                        ClientCodeGenOptionType.OPENAPI_SECURITY
                    )
                    cliArgs shouldContainInOrder listOf(
                        ARG_OPENFEIGN_CLIENT_NAME, config.client.openFeignClientName.get().toString()
                    )
                    cliArgs.shouldContainOptionally(target.option, ARG_CLIENT_TARGET)

                } else {
                    cliArgs shouldNotContainInOrder listOf(ARG_TARGETS, CodeGenerationType.CLIENT.name)
                    cliArgs shouldNotContainAnyOf listOf(
                        ARG_CLIENT_OPTS,
                        ARG_CLIENT_TARGET,
                        ARG_OPENFEIGN_CLIENT_NAME,
                        ARG_AGGREGATE_CLIENT_NAME
                    )
                }
            }
            with(config.controller) {
                if (generate.get()) {
                    cliArgs shouldContainInOrder listOf(ARG_TARGETS, CodeGenerationType.CONTROLLERS.name)
                    cliArgs.shouldContainOptionally(
                        authentication,
                        ARG_CONTROLLER_OPTS,
                        ControllerCodeGenOptionType.AUTHENTICATION
                    )
                    cliArgs.shouldContainOptionally(
                        groupByTag,
                        ARG_CONTROLLER_OPTS,
                        ControllerCodeGenOptionType.GROUP_BY_TAG
                    )
                    cliArgs.shouldContainOptionally(
                        suspendModifier,
                        ARG_CONTROLLER_OPTS,
                        ControllerCodeGenOptionType.SUSPEND_MODIFIER
                    )
                    cliArgs.shouldContainOptionally(
                        completionStage,
                        ARG_CONTROLLER_OPTS,
                        ControllerCodeGenOptionType.COMPLETION_STAGE
                    )
                    cliArgs.shouldContainOptionally(
                        webFluxFileParts.option,
                        ARG_CONTROLLER_OPTS,
                        ControllerCodeGenOptionType.WEBFLUX_FILE_PARTS
                    )
                    cliArgs.shouldContainOptionally(target.option, ARG_CONTROLLER_TARGET)
                } else {
                    cliArgs shouldNotContainInOrder listOf(ARG_TARGETS, CodeGenerationType.CONTROLLERS.name)
                    cliArgs shouldNotContainAnyOf listOf(ARG_CONTROLLER_OPTS, ARG_CONTROLLER_TARGET)
                }
            }
            with(config.model) {
                if (generate.get()) {
                    cliArgs shouldContainInOrder listOf(ARG_TARGETS, CodeGenerationType.HTTP_MODELS.name)
                    cliArgs.shouldContainOptionally(
                        sharedCompositionContracts,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.SHARED_COMPOSITION_CONTRACTS
                    )
                    cliArgs.shouldContainOptionally(
                        extensibleEnums,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.X_EXTENSIBLE_ENUMS
                    )
                    cliArgs.shouldContainOptionally(
                        javaSerialization,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.JAVA_SERIALIZATION
                    )
                    cliArgs.shouldContainOptionally(
                        quarkusReflection,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.QUARKUS_REFLECTION
                    )
                    cliArgs.shouldContainOptionally(
                        micronautIntrospection,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.MICRONAUT_INTROSPECTION
                    )
                    cliArgs.shouldContainOptionally(
                        micronautReflection,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.MICRONAUT_REFLECTION
                    )
                    cliArgs.shouldContainOptionally(
                        micronautSerdeable,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.MICRONAUT_SERDEABLE
                    )
                    cliArgs.shouldContainOptionally(
                        includeCompanionObject,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.INCLUDE_COMPANION_OBJECT
                    )
                    cliArgs.shouldContainOptionally(
                        nonNullMapValues,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.NON_NULL_MAP_VALUES
                    )
                    cliArgs.shouldContainOptionally(
                        faultTolerantEnums,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.FAULT_TOLERANT_ENUMS
                    )
                    cliArgs.shouldContainOptionally(
                        faultTolerantOpenEnums,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.FAULT_TOLERANT_OPEN_ENUMS
                    )
                    cliArgs.shouldContainOptionally(
                        excludeReadOnly,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.EXCLUDE_READ_ONLY
                    )
                    cliArgs.shouldContainOptionally(
                        excludeWriteOnly,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.EXCLUDE_WRITE_ONLY
                    )
                    cliArgs.shouldContainOptionally(
                        requestResponseModels,
                        ARG_MODEL_OPTS,
                        ModelCodeGenOptionType.REQUEST_RESPONSE_MODELS
                    )
                    cliArgs.shouldContainOptionally(
                        suffix,
                        ARG_MODEL_SUFFIX
                    )
                    cliArgs.shouldContainOptionally(
                        serializationLibrary.option,
                        ARG_MODEL_SERIALIZATION_LIB,
                    )
                    cliArgs.shouldContainOptionally(
                        jacksonNullabilityMode.option,
                        ARG_MODEL_JACKSON_NULLABILITY_MODE,
                    )
                    cliArgs.shouldContainOptionally(
                        instantLibrary.option,
                        ARG_MODEL_INSTANT_LIB,
                    )
                    cliArgs.shouldContainOptionally(
                        allOfInheritance.option,
                        ARG_MODEL_OPTS,
                    )
                } else {
                    cliArgs shouldNotContainInOrder listOf(ARG_TARGETS, CodeGenerationType.HTTP_MODELS.name)
                    cliArgs shouldNotContain ARG_MODEL_OPTS
                }
            }
        }
    }

}) {

    companion object {

        @Suppress("detekt:UnusedPrivateMember")
        @JvmName(name = "shouldContainBooleanProviderOptionOptionally")
        private fun Array<String>.shouldContainOptionally(
            valueProvider: Provider<Boolean>,
            argName: String,
            argValue: Enum<*>
        ) {
            val containArgument = containsArgument(argName, argValue.name)
            if (valueProvider.getOrElse(false)) {
                this should containArgument
            } else {
                this shouldNot containArgument
            }
        }

        @Suppress("UnusedPrivateMember")
        @JvmName(name = "shouldContainOptionOptionally")
        private fun Array<String>.shouldContainOptionally(
            option: FabriktOption?,
            argName: String
        ) {
            val argValue = option?.fabriktOption?.name
            if (argValue != null) {
                val containArgument = containsArgument(argName, argValue)
                this should containArgument
            }
        }

        @Suppress("UnusedPrivateMember")
        @JvmName(name = "shouldContainStringProviderOptionally")
        private fun Array<String>.shouldContainOptionally(
            valueProvider: Provider<out CharSequence>,
            argName: String
        ) {
            val argValue = valueProvider.orNull
            if (argValue != null) {
                val containArgument = containsArgument(argName, argValue.toString())
                this should containArgument
            }
        }

        @Suppress("UnusedPrivateMember")
        @JvmName(name = "shouldContainStringOptionally")
        private fun Array<String>.shouldContainOptionally(value: CharSequence?, argName: String) {
            if (value != null) {
                val containArgument = containsArgument(argName, value.toString())
                this should containArgument
            }
        }

        @Suppress("UnusedPrivateMember")
        @JvmName(name = "shouldContainFabriktOptionOptionally")
        private fun Array<String>.shouldContainOptionally(option: FabriktOption?, argName: String, argOption: Enum<*>) {
            val containArgument = containsArgument(argName, argOption.name)
            if (option?.fabriktOption == null) {
                this shouldNot containArgument
            } else {
                this should containArgument
            }
        }

        private fun containsArgument(name: String, value: String): Matcher<Array<String>> =
            neverNullMatcher { actual ->
                val actualIterator = actual.iterator()

                var contains = false
                while (actualIterator.hasNext() && !contains) {
                    if (actualIterator.next() == name && actualIterator.hasNext() && actualIterator.next() == value) {
                        contains = true
                    }
                }

                MatcherResult(
                    contains,
                    { "${actual.print().value} did not contain the argument $name $value" },
                    { "${actual.print().value} should not contain the argument $name $value" }
                )
            }

    }

}
