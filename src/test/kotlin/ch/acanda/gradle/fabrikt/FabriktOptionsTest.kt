package ch.acanda.gradle.fabrikt

import com.cjbooms.fabrikt.cli.AdditionalPropertiesMode
import com.cjbooms.fabrikt.cli.ClientCodeGenTargetType
import com.cjbooms.fabrikt.cli.CodeGenTypeOverride
import com.cjbooms.fabrikt.cli.ControllerCodeGenTargetType
import com.cjbooms.fabrikt.cli.ExternalReferencesResolutionMode
import com.cjbooms.fabrikt.cli.InstantLibrary
import com.cjbooms.fabrikt.cli.JacksonNullabilityMode
import com.cjbooms.fabrikt.cli.SerializationLibrary
import com.cjbooms.fabrikt.cli.ValidationLibrary
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.JsonNodeType
import com.fasterxml.jackson.databind.node.ObjectNode
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.reflect.KClass

class FabriktOptionsTest : StringSpec({

    "ExternalReferencesResolution" {
        ExternalReferencesResolutionOption::class shouldMatch ExternalReferencesResolutionMode::class
    }

    "ValidationLibrary" {
        ValidationLibraryOption::class shouldMatch ValidationLibrary::class
    }

    "ClientTarget" {
        ClientTargetOption::class shouldMatch ClientCodeGenTargetType::class
    }

    "ControllerTarget" {
        ControllerTargetOption::class shouldMatch ControllerCodeGenTargetType::class
    }

    "AdditionalProperties" {
        AdditionalPropertiesOption::class shouldMatch AdditionalPropertiesMode::class
    }

    "SerializationLibrary" {
        SerializationLibraryOption::class.shouldMatchWithout(SerializationLibrary::class, SerializationLibrary.JACKSON)
    }

    "JacksonNullabilityMode" {
        JacksonNullabilityModeOption::class shouldMatch JacksonNullabilityMode::class
    }

    "InstantLibrary" {
        InstantLibraryOption::class shouldMatch InstantLibrary::class
    }

    "TypeOverrides" {
        val options = loadOptions()
            .filter { it.get("source").textValue() == "com.cjbooms.fabrikt.cli.CodeGenTypeOverride" }
            .flatMap { option ->
                option.withObject("mapping")
                    .valueStream()
                    .filter { it.nodeType != JsonNodeType.NULL }
                    .map { it.textValue() }
                    .toList()
            }
            .toSet()

        options shouldContainExactlyInAnyOrder CodeGenTypeOverride.entries.map { it.name }.toSet()
    }

    "At most one option should map to null" {
        loadOptions().propertyStream().forEachOrdered { (name, option) ->
            val mapping = option.withObject("mapping")
            val nullCount = mapping.valueStream().filter { it.nodeType == JsonNodeType.NULL }.count()
            withClue({ "$name has more than one value mapping to null." }) {
                nullCount shouldBeLessThanOrEqualTo 1
            }
        }
    }

}) {

    companion object {
        private infix fun KClass<out FabriktOption>.shouldMatch(that: KClass<out Enum<*>>) {
            this.shouldMatchWithout(that)
        }

        private fun <T : Enum<*>> KClass<out FabriktOption>.shouldMatchWithout(that: KClass<T>, vararg ignored: T) {
            withClue({ "${this.simpleName} should have the same number of enum values as ${that.simpleName}." }) {
                val actual = this.java.enumConstants.map { it.fabriktOption }.toSet().size
                val expected = that.java.enumConstants.toSet().minus(ignored).size
                actual shouldBe expected
            }
        }

        private fun loadOptions(): ObjectNode {
            val schema: ObjectNode =
                ObjectMapper(YAMLFactory()).registerKotlinModule()
                    .readTree(File("src/main/schema/configuration.yaml")) as ObjectNode

            return schema.withObject("options")
        }
    }

}
