// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    id("com.android.dynamic-feature") version "9.4.0" apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.spotless) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.gpp) apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
    id("com.google.firebase.crashlytics") version "3.0.3" apply false
}

// Universal Gradle Line Budget Gate Task (Configuration-Cache Compatible)
abstract class CheckLineBudgetTask : DefaultTask() {
    @get:org.gradle.api.tasks.Internal
    abstract val projectDirectory: DirectoryProperty

    @get:org.gradle.api.tasks.Input
    abstract val maxLines: Property<Int>

    @get:org.gradle.api.tasks.Input
    abstract val excludedSuffixes: SetProperty<String>

    @TaskAction
    fun verifyLineBudget() {
        val rootDirFile = projectDirectory.get().asFile
        val limit = maxLines.get()
        val excluded = excludedSuffixes.get()
        val bloatedFiles =
            rootDirFile
                .walkTopDown()
                .onEnter { dir -> dir.name !in setOf("build", ".gradle", "generated", ".idea") }
                .filter { file ->
                    val normalized = file.invariantSeparatorsPath
                    file.isFile &&
                        file.extension == "kt" &&
                        normalized.contains("/src/") &&
                        excluded.none { suffix -> normalized.endsWith(suffix) }
                }.filter { it.readLines().size > limit }
                .toList()

        if (bloatedFiles.isNotEmpty()) {
            val message =
                buildString {
                    appendLine("\n" + "=".repeat(75))
                    appendLine("BUILD BLOCKED: LINE BUDGET VIOLATION (Max allowed: $limit lines)")
                    appendLine("=".repeat(75))
                    appendLine("The following files are monolithic and must be decomposed before building:\n")
                    bloatedFiles.forEach { file ->
                        val lineCount = file.readLines().size
                        val relativePath = file.relativeTo(rootDirFile).path
                        appendLine("  [FAIL] $relativePath -> $lineCount lines (+${lineCount - limit} over limit)")
                    }
                    appendLine("\nRequired Decomposition Steps:")
                    appendLine("  1. Screen files  -> Split into *Screen.kt, *Components.kt, *State.kt")
                    appendLine("  2. ViewModels    -> Offload logic to Domain UseCases or Data Mappers")
                    appendLine("  3. Composables   -> Extract sub-sections into dedicated helper composables")
                    appendLine("=".repeat(75))
                }
            throw GradleException(message)
        }
    }
}

tasks.register<CheckLineBudgetTask>("checkLineBudget") {
    group = "verification"
    description = "Enforces clean architecture line limits (max 300 lines per Kotlin file)."
    projectDirectory.set(layout.projectDirectory)
    maxLines.set(300)
    excludedSuffixes.set(
        setOf(
            "platform/PlanetWebGLRenderer.kt",
            "platform/EarthGLRenderer.kt",
        ),
    )
}

gradle.projectsEvaluated {
    allprojects {
        tasks.matching { task ->
            task.name in listOf("preBuild", "assemble", "build") ||
                task.name.startsWith("assemble") ||
                (task.name.startsWith("compile") && task.name.endsWith("Kotlin"))
        }.configureEach {
            dependsOn(":checkLineBudget")
        }
    }
}
