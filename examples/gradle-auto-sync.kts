// Android Studio can also sync by itself: look for "Project Sync mode" and
// "Auto-Sync Projects" in its settings. Try those first.
onFilesChanged("gradle-auto-sync") {
    val buildFiles = setOf(
        "build.gradle.kts",
        "libs.versions.toml",
    )
    if (fileNames.any { it in buildFiles }) {
        val result = executeAction("Android.SyncProject")
        if (result != ActionDispatchResult.Dispatched) {
            message("Gradle sync did not start: $result")
        }
    }
}
