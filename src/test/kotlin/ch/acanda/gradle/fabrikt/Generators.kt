package ch.acanda.gradle.fabrikt

import io.kotest.property.Arb
import io.kotest.property.arbitrary.Codepoint
import io.kotest.property.arbitrary.alphanumeric
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.of
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.pattern
import io.kotest.property.arbitrary.set
import io.kotest.property.arbitrary.string
import org.gradle.testfixtures.ProjectBuilder
import java.io.File
import java.net.URI
import java.nio.file.Paths

internal val generateTaskExtGen: Arb<GenerateTaskExtension> = arbitrary {
    val objects = ProjectBuilder.builder().build().objects
    objects.newInstance(GenerateTaskExtension::class.java, "api").apply {
        apiFile.set(pathGen.orNull(0.2).bind())
        apiFragments.setFrom(Arb.set(pathGen, 0..3).bind())
        remoteApiFile.apiFile.set(uriGen.orNull(0.2).bind())
        remoteApiFile.apiFragments.set(Arb.list(uriGen, 0..2).bind())
        remoteApiFile.auth.set(Arb.map(Arb.pattern("[a-z]{1,5}"), Arb.pattern("[a-z]{1,5}"), 0, 2).bind())
        jsonSchema.file.set(pathGen.bind())
        jsonSchema.schemaPointer.set(Arb.string().orNull(0.2).bind())
        jsonSchema.rootName.set(Arb.string().orNull(0.2).bind())
        externalReferenceResolution.set(Arb.of(IExternalReferencesResolutionOption.options).orNull(0.2).bind())
        basePackage.set(Arb.pattern("[a-z]{1,5}(\\.[a-z]{1,5}){0,3}").bind())
        outputDirectory.set(pathGen.bind())
        sourcesPath.set(Arb.pattern("[a-z]{1,5}(/[a-z]{1,5}){0,3}").orNull(0.2).bind())
        resourcesPath.set(Arb.pattern("[a-z]{1,5}(/[a-z]{1,5}){0,3}").orNull(0.2).bind())
        quarkusReflectionConfig.set(Arb.boolean().orNull(0.2).bind())
        addFileDisclaimer.set(Arb.boolean().orNull(0.2).bind())
        addGeneratedAnnotation.set(Arb.boolean().orNull(0.2).bind())
        visibility.set(Arb.of(IVisibilityOption.options).bind())
        additionalProperties.set(Arb.of(IAdditionalPropertiesOption.options).bind())
        val operationIdTransformRegex = Arb.string(1..5, Codepoint.alphanumeric()).orNull(0.2).bind()
        operationIdTransform.regex.set(operationIdTransformRegex)
        operationIdTransform.replacement.set(if (operationIdTransformRegex != null) Arb.string().bind() else null)
        typeOverrides.datetime.set(Arb.of(IDateTimeOverrideOption.options).orNull(0.2).bind())
        typeOverrides.byte.set(Arb.of(IByteOverrideOption.options).orNull(0.2).bind())
        typeOverrides.binary.set(Arb.of(IBinaryOverrideOption.options).orNull(0.2).bind())
        typeOverrides.uri.set(Arb.of(IUriOverrideOption.options).orNull(0.2).bind())
        typeOverrides.uuid.set(Arb.of(IUuidOverrideOption.options).orNull(0.2).bind())
        typeOverrides.date.set(Arb.of(IDateOverrideOption.options).orNull(0.2).bind())
        typeOverrides.time.set(Arb.of(ITimeOverrideOption.options).orNull(0.2).bind())
        typeOverrides.untyped.set(Arb.of(IUntypedOverrideOption.options).orNull(0.2).bind())
        typeOverrides.custom.set(Arb.list(customTypeOverrideGen, 0..3).orNull(0.2).bind())
        validationLibrary.set(Arb.of(IValidationLibraryOption.options).orNull(0.2).bind())
        client.generate.set(Arb.boolean().orNull(0.2).bind())
        client.target.set(Arb.of(IClientTargetOption.options).orNull(0.2).bind())
        client.suspendModifier.set(Arb.boolean().orNull(0.2).bind())
        client.springResponseEntityWrapper.set(Arb.boolean().orNull(0.2).bind())
        client.springCloudOpenFeignStarterAnnotation.set(Arb.boolean().orNull(0.2).bind())
        client.springUriBuilderFactory.set(Arb.boolean().orNull(0.2).bind())
        client.groupByTag.set(Arb.boolean().orNull(0.2).bind())
        client.aggregateClient.set(Arb.boolean().orNull(0.2).bind())
        client.aggregateClientName.set(Arb.string().orNull(0.2).bind())
        client.okHttpNonNullResponsePayloads.set(Arb.boolean().orNull(0.2).bind())
        client.responseMediaTypeFunctions.set(Arb.boolean().orNull(0.2).bind())
        client.dynamicBaseUrl.set(Arb.boolean().orNull(0.2).bind())
        client.openApiSecurity.set(Arb.boolean().orNull(0.2).bind())
        client.openFeignClientName.set(Arb.string().orNull(0.2).bind())
        controller.generate.set(Arb.boolean().orNull(0.2).bind())
        controller.authentication.set(Arb.boolean().orNull(0.2).bind())
        controller.groupByTag.set(Arb.boolean().orNull(0.2).bind())
        controller.suspendModifier.set(Arb.boolean().orNull(0.2).bind())
        controller.ktorOperationMetadata.set(Arb.boolean().orNull(0.2).bind())
        controller.ktorWrapRoute.set(Arb.boolean().orNull(0.2).bind())
        controller.target.set(Arb.of(IControllerTargetOption.options).orNull(0.2).bind())
        model.generate.set(Arb.boolean().orNull(0.2).bind())
        model.sharedCompositionContracts.set(Arb.boolean().orNull(0.2).bind())
        model.extensibleEnums.set(Arb.boolean().orNull(0.2).bind())
        model.javaSerialization.set(Arb.boolean().orNull(0.2).bind())
        model.quarkusReflection.set(Arb.boolean().orNull(0.2).bind())
        model.micronautIntrospection.set(Arb.boolean().orNull(0.2).bind())
        model.micronautReflection.set(Arb.boolean().orNull(0.2).bind())
        model.micronautSerdeable.set(Arb.boolean().orNull(0.2).bind())
        model.includeCompanionObject.set(Arb.boolean().orNull(0.2).bind())
        model.nonNullMapValues.set(Arb.boolean().orNull(0.2).bind())
        model.faultTolerantEnums.set(Arb.boolean().orNull(0.2).bind())
        model.faultTolerantOpenEnums.set(Arb.boolean().orNull(0.2).bind())
        model.excludeReadOnly.set(Arb.boolean().orNull(0.2).bind())
        model.excludeWriteOnly.set(Arb.boolean().orNull(0.2).bind())
        model.requestResponseModels.set(Arb.boolean().orNull(0.2).bind())
        model.suffix.set(Arb.string(0..3).orNull(0.2).bind())
        model.serializationLibrary.set(Arb.of(ISerializationLibraryOption.options).orNull(0.2).bind())
        model.jacksonNullabilityMode.set(Arb.of(IJacksonNullabilityModeOption.options).orNull(0.2).bind())
        model.instantLibrary.set(Arb.of(IInstantLibraryOption.options).orNull(0.2).bind())
        model.allOfInheritance.set(Arb.of(IAllOfInheritanceOption.options).orNull(0.2).bind())
        skip.set(Arb.boolean().orNull(0.2).bind())
    }
}

internal val generateTaskConfigGen: Arb<GenerateTaskConfiguration> = generateTaskExtGen.map { extConfig ->
    val project = ProjectBuilder.builder().build()
    val taskConfig = project.objects.newInstance(GenerateTaskConfiguration::class.java, "api")
    val defaults = project.objects.newInstance(GenerateTaskDefaults::class.java)
    initializeGenerateTaskConfiguration(project.objects).invoke(taskConfig, extConfig, defaults)
    taskConfig
}

private val pathGen: Arb<File> = arbitrary {
    Paths.get(Arb.pattern("[A-Za-z0-9]{1,5}(/[A-Za-z0-9]{1,5}){0,3}").bind()).toFile()
}

private val customTypeOverrideGen: Arb<CustomTypeMappingExtension> = arbitrary {
    val project = ProjectBuilder.builder().build()
    project.objects.newInstance(CustomTypeMappingExtension::class.java).apply {
        openApiType.set(Arb.pattern("[a-z]{1,5}").bind())
        format.set(Arb.pattern("[a-z]{1,5}").bind())
        kotlinType.set(Arb.pattern("[A-Za-z]{1,5}").bind())
        kotlinxSerializer.set(Arb.pattern("[A-Za-z]{1,5}").orNull(0.2).bind())
    }
}

private val uriGen: Arb<URI> = arbitrary {
    URI(Arb.pattern("https?://[a-z]{1,5}(\\.[a-z]{1,5}){0,3}(/[a-z]{1,5}){0,3}").bind())
}
