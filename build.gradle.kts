// Put this file at: <project-root>/build.gradle.kts
// Top-level build file with a clean task
tasks.register<Delete>("clean") {
    delete(rootProject.buildDir)
}