package ch.acanda.gradle.fabrikt

import ch.acanda.gradle.fabrikt.matchers.shouldContain
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import org.gradle.testfixtures.ProjectBuilder
import java.io.File

class ConfigurationInitializerTest : StringSpec({

    "should apply default when config is not set" {
        val project = ProjectBuilder.builder().build()
        val extension = FabriktExtension(project)
        extension.defaults {
            it.sourcesPath.set("src/defaults")
            it.remoteApiFile.auth.set(mapOf("Default-Header" to "default"))
        }
        extension.generate("dog") {
            it.apiFile.set(File("src/main/kotlin/Dog.kt"))
            it.basePackage.set("ch.acanda.dog")
        }

        val taskConfig = project.objects.newInstance(GenerateTaskConfiguration::class.java, "Dog")
        val config = extension.getGenerateExtensions().get().single()
        val defaults = extension.getDefaults().get()

        initializeGenerateTaskConfiguration(project.objects).invoke(taskConfig, config, defaults)

        taskConfig.sourcesPath shouldContain "src/defaults"
        taskConfig.remoteApiFile.auth.get() shouldBe mapOf("Default-Header" to "default")
    }

    "should apply convention when neither default nor config are set" {
        val project = ProjectBuilder.builder().build()
        val extension = FabriktExtension(project)
        extension.generate("dog") {
            it.apiFile.set(File("src/main/kotlin/Dog.kt"))
            it.basePackage.set("ch.acanda.dog")
        }

        val taskConfig = project.objects.newInstance(GenerateTaskConfiguration::class.java, "Dog")
        val config = extension.getGenerateExtensions().get().single()
        val defaults = extension.getDefaults().get()

        initializeGenerateTaskConfiguration(project.objects).invoke(taskConfig, config, defaults)

        taskConfig.sourcesPath shouldContain "src/main/kotlin"
        taskConfig.remoteApiFile.auth.get() shouldBe emptyMap()
    }

    "should apply config when default is not set and config is set" {
        val project = ProjectBuilder.builder().build()
        val extension = FabriktExtension(project)
        extension.generate("dog") {
            it.apiFile.set(File("src/main/kotlin/Dog.kt"))
            it.basePackage.set("ch.acanda.dog")
            it.sourcesPath.set("src/config")
            it.remoteApiFile.auth.set(mapOf("Config-Header" to "configured"))
        }

        val taskConfig = project.objects.newInstance(GenerateTaskConfiguration::class.java, "Dog")
        val config = extension.getGenerateExtensions().get().single()
        val defaults = extension.getDefaults().get()

        initializeGenerateTaskConfiguration(project.objects).invoke(taskConfig, config, defaults)

        taskConfig.sourcesPath shouldContain "src/config"
        taskConfig.remoteApiFile.auth.get() shouldBe mapOf("Config-Header" to "configured")
    }

    "should apply config when both default and config are set" {
        val project = ProjectBuilder.builder().build()
        val extension = FabriktExtension(project)
        extension.defaults {
            it.sourcesPath.set("src/defaults")
        }
        extension.generate("dog") {
            it.apiFile.set(File("src/main/kotlin/Dog.kt"))
            it.basePackage.set("ch.acanda.dog")
            it.sourcesPath.set("src/config")
        }

        val taskConfig = project.objects.newInstance(GenerateTaskConfiguration::class.java, "Dog")
        val config = extension.getGenerateExtensions().get().single()
        val defaults = extension.getDefaults().get()

        initializeGenerateTaskConfiguration(project.objects).invoke(taskConfig, config, defaults)

        taskConfig.sourcesPath shouldContain "src/config"
    }

    "should merge config when both default and config of a map property are set" {
        val project = ProjectBuilder.builder().build()
        val extension = FabriktExtension(project)
        extension.defaults {
            it.remoteApiFile.auth.set(mapOf("A" to "default", "B" to "default"))
        }
        extension.generate("dog") {
            it.remoteApiFile.auth.set(mapOf("A" to "configured", "C" to "configured"))
        }

        val taskConfig = project.objects.newInstance(GenerateTaskConfiguration::class.java, "Dog")
        val config = extension.getGenerateExtensions().get().single()
        val defaults = extension.getDefaults().get()

        initializeGenerateTaskConfiguration(project.objects).invoke(taskConfig, config, defaults)

        taskConfig.remoteApiFile.auth.get() shouldBe mapOf(
            "A" to "configured",
            "B" to "default",
            "C" to "configured"
        )
    }

    "should apply initializer block" {
        val project = ProjectBuilder.builder().build()
        val extension = FabriktExtension(project)
        extension.generate("dog") {
            it.apiFile.set(File("src/main/kotlin/Dog.kt"))
            it.basePackage.set("ch.acanda.dog")
        }

        val taskConfig = project.objects.newInstance(GenerateTaskConfiguration::class.java, "Dog")
        val config = extension.getGenerateExtensions().get().single()
        val defaults = extension.getDefaults().get()

        initializeGenerateTaskConfiguration(project.objects) { skip.set(true) }.invoke(taskConfig, config, defaults)

        taskConfig.skip shouldContain true
    }

})
