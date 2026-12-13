---
name: fabrikt-add-argument
description: Add a Gradle configuration property that maps to a Fabrikt CLI argument, including schema, argument conversion, tests, and README documentation.
---

# Adding a Fabrikt argument

Use this skill when adding a new Gradle configuration property that forwards an
option to Fabrikt as a CLI argument.

## Requirements

Every property must have a Gradle property name and type, map to the correct
Fabrikt CLI argument or option, and have a concise description and documented
default in `../../../README.md`. Ask for a description if one is not provided.
A default is optional; when one exists, keep it consistent between the
configuration schema and documentation. Confirm the argument and option names
against the Fabrikt CLI types already available to this project rather than
guessing.

## Implementation

1. Find the correct configuration group (`GenerateTask`, `GenerateClient`,
   `GenerateController`, or `GenerateModel`) in
   `src/main/schema/configuration.yaml`. Add the property using the
   existing YAML style and its actual type. Add `default` only when the property
   has a default. For enum-like options, use or add the appropriate `options`
   mapping so Gradle values resolve to Fabrikt enum constants.
2. Update
   `src/main/kotlin/ch/acanda/gradle/fabrikt/generator/FabriktArguments.kt`.
   Add or reuse the CLI argument constant, then emit the property from the
   matching argument builder. Boolean options generally use the relevant
   `*_OPTS` argument and Fabrikt option enum; value-taking options should emit
   their argument and converted value only when configured. Respect existing
   generation guards (client, controller, or model) and omit disabled or unset
   options as appropriate.
3. Update
   `src/test/kotlin/ch/acanda/gradle/fabrikt/FabriktPluginTest.kt` to
   verify the property is configured and read back correctly, including its
   default when relevant.
4. Update `src/test/kotlin/ch/acanda/gradle/fabrikt/Generators.kt` so
   the generated test configuration includes values for the property. Update
   `src/test/kotlin/ch/acanda/gradle/fabrikt/generator/FabriktArgumentsTest.kt`
   to assert the correct CLI argument/value is present and that it is absent
   when its parent generator is disabled or the property is unset/disabled, as
   applicable.
5. Add the new property to all tests in
   `src/test/kotlin/ch/acanda/gradle/fabrikt/GradleTest.kt` that contain all
   properties.
6. Add a row to the Configuration table in `README.md` using the
   correct property prefix (`client.`, `controller.`, or `model.` where
   applicable). Include a user-facing description and the actual default value;
   use the table's existing representation for booleans, nullable values, and
   enum values. The `checkReadme` task requires every schema property to appear
   in this table.

The configuration schema generates the Gradle configuration classes, so do not
edit generated source files by hand. The schema currently has no per-property
description field; put the description in the README table rather than adding
unsupported schema metadata.

## Verification

Run the Gradle tests and README check, for example:

```shell
./gradlew check
```

On Windows, use `.\gradlew.bat check`. Resolve failures caused by the new
property, including compilation or generated-configuration issues.
