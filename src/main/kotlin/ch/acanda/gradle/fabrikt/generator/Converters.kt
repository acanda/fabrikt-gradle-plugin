package ch.acanda.gradle.fabrikt.generator

import ch.acanda.gradle.fabrikt.CustomTypeMappingConfiguration
import ch.acanda.gradle.fabrikt.JsonSchemaConfiguration
import ch.acanda.gradle.fabrikt.OperationIdTransformConfiguration

internal fun Map.Entry<CharSequence, CharSequence>.convertAuth(): String =
    "$key:$value"

internal fun OperationIdTransformConfiguration.convertOperationIdTransform(): String? =
    if (regex.isPresent && replacement.isPresent) {
        "${regex.get()}:${replacement.get()}"
    } else {
        null
    }

internal fun CustomTypeMappingConfiguration.convertCustomTypeMapping(): String? =
    if (openApiType.isPresent && kotlinType.isPresent) {
        val kotlinx = kotlinxSerializer.map { ";kotlinx=$it" }.getOrElse("")
        "${openApiType.get()}:${format.getOrElse("")}=${kotlinType.get()}$kotlinx"
    } else {
        null
    }

internal fun JsonSchemaConfiguration.convertJsonSchemaFile(): String? {
    val pointer = schemaPointer.orNull?.let { pointer -> "#$pointer" }.orEmpty()
    return file.asFile.orNull?.let { file -> "${file.absolutePath}$pointer" }
}
