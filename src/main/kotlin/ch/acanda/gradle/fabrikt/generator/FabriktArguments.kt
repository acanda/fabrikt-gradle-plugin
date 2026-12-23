package ch.acanda.gradle.fabrikt.generator

import ch.acanda.gradle.fabrikt.GenerateTaskConfiguration
import ch.acanda.gradle.fabrikt.withOptionName
import com.cjbooms.fabrikt.cli.ClientCodeGenOptionType
import com.cjbooms.fabrikt.cli.CodeGenerationType
import com.cjbooms.fabrikt.cli.ControllerCodeGenOptionType
import com.cjbooms.fabrikt.cli.ModelCodeGenOptionType
import com.cjbooms.fabrikt.cli.OutputOptionType
import org.gradle.api.provider.Provider

internal const val ARG_API_FILE = "--api-file"
internal const val ARG_API_FRAGMENT = "--api-fragment"
internal const val ARG_AUTH = "--auth"
internal const val ARG_JSON_SCHEMA_FILE = "--json-schema-file"
internal const val ARG_JSON_SCHEMA_ROOT_NAME = "--json-schema-root-name"
internal const val ARG_EXT_REF_RESOLUTION = "--external-ref-resolution"
internal const val ARG_BASE_PACKAGE = "--base-package"
internal const val ARG_OUT_DIR = "--output-directory"
internal const val ARG_SRC_PATH = "--src-path"
internal const val ARG_RESOURCES_PATH = "--resources-path"
internal const val ARG_OPERATION_ID_TRANSFORM = "--operation-id-transform"
internal const val ARG_TYPE_OVERRIDES = "--type-overrides"
internal const val ARG_CUSTOM_TYPE_MAPPING = "--custom-type-mapping"
internal const val ARG_VALIDATION_LIB = "--validation-library"
internal const val ARG_TARGETS = "--targets"
internal const val ARG_CLIENT_OPTS = "--http-client-opts"
internal const val ARG_CLIENT_TARGET = "--http-client-target"
internal const val ARG_CONTROLLER_OPTS = "--http-controller-opts"
internal const val ARG_CONTROLLER_TARGET = "--http-controller-target"
internal const val ARG_MODEL_OPTS = "--http-model-opts"
internal const val ARG_MODEL_SUFFIX = "--http-model-suffix"
internal const val ARG_OPENFEIGN_CLIENT_NAME = "--openfeign-client-name"
internal const val ARG_AGGREGATE_CLIENT_NAME = "--aggregate-client-name"
internal const val ARG_MODEL_SERIALIZATION_LIB = "--serialization-library"
internal const val ARG_MODEL_JACKSON_NULLABILITY_MODE = "--jackson-nullability-mode"
internal const val ARG_MODEL_INSTANT_LIB = "--instant-library"
internal const val ARG_OUTPUT_OPTS = "--output-opts"
internal const val ARG_VISIBILITY = "--visibility"
internal const val ARG_ADDITIONAL_PROPERTIES = "--additional-properties"

internal data class FabriktArguments(private val config: GenerateTaskConfiguration) {

    fun getCliArgs(): Arguments = with(config) {
        val problems = mutableListOf<ValidationProblem>()

        @Suppress("ArgumentListWrapping")
        val args = mutableListOf<String>(
            ARG_BASE_PACKAGE, basePackage.get().toString(),
            ARG_OUT_DIR, outputDirectory.asFile.get().absolutePath,
        )
        apiFile.asFile.orNull?.let { file ->
            args.add(ARG_API_FILE)
            args.add(file.absolutePath)
        }
        apiFragments.forEach { fragment ->
            args.add(ARG_API_FRAGMENT)
            args.add(fragment.absolutePath)
        }
        addRemoteApiArgs(args)
        addJsonSchemaArgs(args)
        externalReferenceResolution.withOptionName { resolution ->
            args.add(ARG_EXT_REF_RESOLUTION)
            args.add(resolution)
        }
        sourcesPath.orNull?.let { path ->
            args.add(ARG_SRC_PATH)
            args.add(path.toString())
        }
        resourcesPath.orNull?.let { path ->
            args.add(ARG_RESOURCES_PATH)
            args.add(path.toString())
        }
        validationLibrary.withOptionName { library ->
            args.add(ARG_VALIDATION_LIB)
            args.add(library)
        }
        args.addIfEnabled(quarkusReflectionConfig, ARG_TARGETS, CodeGenerationType.QUARKUS_REFLECTION_CONFIG)
        args.addIfEnabled(addFileDisclaimer, ARG_OUTPUT_OPTS, OutputOptionType.ADD_FILE_DISCLAIMER)
        args.addIfEnabled(addGeneratedAnnotation, ARG_OUTPUT_OPTS, OutputOptionType.ADD_GENERATED_ANNOTATION)
        visibility.withOptionName { option ->
            args.add(ARG_VISIBILITY)
            args.add(option)
        }
        additionalProperties.withOptionName { option ->
            args.add(ARG_ADDITIONAL_PROPERTIES)
            args.add(option)
        }
        operationIdTransform.validate(problems).convertOperationIdTransform()?.let {
            args.add(ARG_OPERATION_ID_TRANSFORM)
            args.add(it)
        }
        addTypeOverridesArgs(args)
        addClientArgs(args)
        addControllerArgs(args)
        addModelArgs(args)
        return Arguments(args.toTypedArray(), problems)
    }

    private fun GenerateTaskConfiguration.addRemoteApiArgs(args: MutableList<String>) = with(remoteApiFile) {
        apiFile.orNull?.let { uri ->
            args.add(ARG_API_FILE)
            args.add(uri.toString())
        }
        apiFragments.get().forEach { uri ->
            args.add(ARG_API_FRAGMENT)
            args.add(uri.toString())
        }
        auth.get().asSequence().map { it.convertAuth() }.forEach { auth ->
            args.add(ARG_AUTH)
            args.add(auth)
        }
    }

    private fun GenerateTaskConfiguration.addJsonSchemaArgs(args: MutableList<String>) = with(jsonSchema) {
        convertJsonSchemaFile()?.let { file ->
            args.add(ARG_JSON_SCHEMA_FILE)
            args.add(file)
        }
        rootName.orNull?.let { name ->
            args.add(ARG_JSON_SCHEMA_ROOT_NAME)
            args.add(name.toString())
        }
    }

    private fun GenerateTaskConfiguration.addTypeOverridesArgs(args: MutableList<String>) = with(typeOverrides) {
        datetime.withOptionName { override ->
            args.add(ARG_TYPE_OVERRIDES)
            args.add(override)
        }
        byte.withOptionName { override ->
            args.add(ARG_TYPE_OVERRIDES)
            args.add(override)
        }
        binary.withOptionName { override ->
            args.add(ARG_TYPE_OVERRIDES)
            args.add(override)
        }
        uri.withOptionName { override ->
            args.add(ARG_TYPE_OVERRIDES)
            args.add(override)
        }
        uuid.withOptionName { override ->
            args.add(ARG_TYPE_OVERRIDES)
            args.add(override)
        }
        date.withOptionName { override ->
            args.add(ARG_TYPE_OVERRIDES)
            args.add(override)
        }
        time.withOptionName { override ->
            args.add(ARG_TYPE_OVERRIDES)
            args.add(override)
        }
        untyped.withOptionName { override ->
            args.add(ARG_TYPE_OVERRIDES)
            args.add(override)
        }
        custom.get().forEach { override ->
            override.convertCustomTypeMapping()?.let { mapping ->
                args.add(ARG_CUSTOM_TYPE_MAPPING)
                args.add(mapping)
            }
        }
    }

    private fun GenerateTaskConfiguration.addClientArgs(args: MutableList<String>) = with(client) {
        if (generate.get()) {
            args.add(ARG_TARGETS)
            args.add(CodeGenerationType.CLIENT.name)
            target.withOptionName { clientTarget ->
                args.add(ARG_CLIENT_TARGET)
                args.add(clientTarget)
            }
            args.addIfEnabled(suspendModifier, ARG_CLIENT_OPTS, ClientCodeGenOptionType.SUSPEND_MODIFIER)
            args.addIfEnabled(
                springResponseEntityWrapper,
                ARG_CLIENT_OPTS,
                ClientCodeGenOptionType.SPRING_RESPONSE_ENTITY_WRAPPER
            )
            args.addIfEnabled(
                springCloudOpenFeignStarterAnnotation,
                ARG_CLIENT_OPTS,
                ClientCodeGenOptionType.SPRING_CLOUD_OPENFEIGN_STARTER_ANNOTATION
            )
            args.addIfEnabled(
                springUriBuilderFactory,
                ARG_CLIENT_OPTS,
                ClientCodeGenOptionType.SPRING_URI_BUILDER_FACTORY
            )
            args.addIfEnabled(groupByTag, ARG_CLIENT_OPTS, ClientCodeGenOptionType.GROUP_BY_TAG)
            args.addIfEnabled(aggregateClient, ARG_CLIENT_OPTS, ClientCodeGenOptionType.AGGREGATE_CLIENT)
            aggregateClientName.orNull?.let {
                args.add(ARG_AGGREGATE_CLIENT_NAME)
                args.add(it.toString())
            }
            args.addIfEnabled(
                okHttpNonNullResponsePayloads,
                ARG_CLIENT_OPTS,
                ClientCodeGenOptionType.OKHTTP_NON_NULL_RESPONSE_PAYLOADS
            )
            args.addIfEnabled(
                responseMediaTypeFunctions,
                ARG_CLIENT_OPTS,
                ClientCodeGenOptionType.RESPONSE_MEDIA_TYPE_FUNCTIONS
            )
            args.addIfEnabled(dynamicBaseUrl, ARG_CLIENT_OPTS, ClientCodeGenOptionType.DYNAMIC_BASE_URL)
            args.addIfEnabled(
                openApiSecurity,
                ARG_CLIENT_OPTS,
                ClientCodeGenOptionType.OPENAPI_SECURITY
            )
            openFeignClientName.orNull?.let {
                args.add(ARG_OPENFEIGN_CLIENT_NAME)
                args.add(it.toString())
            }
        }
    }

    private fun GenerateTaskConfiguration.addControllerArgs(args: MutableList<String>) = with(controller) {
        if (generate.get()) {
            args.add(ARG_TARGETS)
            args.add(CodeGenerationType.CONTROLLERS.name)
            args.addIfEnabled(authentication, ARG_CONTROLLER_OPTS, ControllerCodeGenOptionType.AUTHENTICATION)
            args.addIfEnabled(groupByTag, ARG_CONTROLLER_OPTS, ControllerCodeGenOptionType.GROUP_BY_TAG)
            args.addIfEnabled(suspendModifier, ARG_CONTROLLER_OPTS, ControllerCodeGenOptionType.SUSPEND_MODIFIER)
            args.addIfEnabled(completionStage, ARG_CONTROLLER_OPTS, ControllerCodeGenOptionType.COMPLETION_STAGE)
            args.addIfEnabled(
                ktorOperationMetadata,
                ARG_CONTROLLER_OPTS,
                ControllerCodeGenOptionType.KTOR_OPERATION_METADATA_ON
            )
            args.addIfEnabled(
                ktorWrapRoute,
                ARG_CONTROLLER_OPTS,
                ControllerCodeGenOptionType.KTOR_WRAP_ROUTE_ON
            )
            target.withOptionName { controllerTarget ->
                args.add(ARG_CONTROLLER_TARGET)
                args.add(controllerTarget)
            }
        }
    }

    private fun GenerateTaskConfiguration.addModelArgs(args: MutableList<String>) = with(model) {
        if (generate.get()) {
            args.add(ARG_TARGETS)
            args.add(CodeGenerationType.HTTP_MODELS.name)
            args.addIfEnabled(
                sharedCompositionContracts,
                ARG_MODEL_OPTS,
                ModelCodeGenOptionType.SHARED_COMPOSITION_CONTRACTS
            )
            args.addIfEnabled(extensibleEnums, ARG_MODEL_OPTS, ModelCodeGenOptionType.X_EXTENSIBLE_ENUMS)
            args.addIfEnabled(javaSerialization, ARG_MODEL_OPTS, ModelCodeGenOptionType.JAVA_SERIALIZATION)
            args.addIfEnabled(quarkusReflection, ARG_MODEL_OPTS, ModelCodeGenOptionType.QUARKUS_REFLECTION)
            args.addIfEnabled(micronautIntrospection, ARG_MODEL_OPTS, ModelCodeGenOptionType.MICRONAUT_INTROSPECTION)
            args.addIfEnabled(micronautReflection, ARG_MODEL_OPTS, ModelCodeGenOptionType.MICRONAUT_REFLECTION)
            args.addIfEnabled(micronautSerdeable, ARG_MODEL_OPTS, ModelCodeGenOptionType.MICRONAUT_SERDEABLE)
            args.addIfEnabled(includeCompanionObject, ARG_MODEL_OPTS, ModelCodeGenOptionType.INCLUDE_COMPANION_OBJECT)
            args.addIfEnabled(nonNullMapValues, ARG_MODEL_OPTS, ModelCodeGenOptionType.NON_NULL_MAP_VALUES)
            args.addIfEnabled(faultTolerantEnums, ARG_MODEL_OPTS, ModelCodeGenOptionType.FAULT_TOLERANT_ENUMS)
            args.addIfEnabled(faultTolerantOpenEnums, ARG_MODEL_OPTS, ModelCodeGenOptionType.FAULT_TOLERANT_OPEN_ENUMS)
            args.addIfEnabled(excludeReadOnly, ARG_MODEL_OPTS, ModelCodeGenOptionType.EXCLUDE_READ_ONLY)
            args.addIfEnabled(excludeWriteOnly, ARG_MODEL_OPTS, ModelCodeGenOptionType.EXCLUDE_WRITE_ONLY)
            args.addIfEnabled(requestResponseModels, ARG_MODEL_OPTS, ModelCodeGenOptionType.REQUEST_RESPONSE_MODELS)
            suffix.orNull?.let {
                args.add(ARG_MODEL_SUFFIX)
                args.add(it.toString())
            }
            serializationLibrary.withOptionName { library ->
                args.add(ARG_MODEL_SERIALIZATION_LIB)
                args.add(library)
            }
            jacksonNullabilityMode.withOptionName { mode ->
                args.add(ARG_MODEL_JACKSON_NULLABILITY_MODE)
                args.add(mode)
            }
            instantLibrary.withOptionName { library ->
                args.add(ARG_MODEL_INSTANT_LIB)
                args.add(library)
            }
            allOfInheritance.withOptionName { mode ->
                args.add(ARG_MODEL_OPTS)
                args.add(mode)
            }
        }
    }

    private fun MutableList<String>.addIfEnabled(provider: Provider<Boolean>, argName: String, argValue: Enum<*>) {
        if (provider.getOrElse(false)) {
            this.add(argName)
            this.add(argValue.name)
        }
    }

}

internal class Arguments(
    val args: Array<String>,
    val problems: List<ValidationProblem>
) {
    fun hasValidationProblems(): Boolean = problems.isNotEmpty()
    fun hasValidationErrors(): Boolean = problems.any { it.severity == ValidationSeverity.ERROR }
}
