// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.android.library) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

abstract class ExportWebsiteApksTask : org.gradle.api.DefaultTask() {
  @get:org.gradle.api.tasks.InputFile
  abstract val appApk: org.gradle.api.file.RegularFileProperty

  @get:org.gradle.api.tasks.InputFile
  abstract val scannerApk: org.gradle.api.file.RegularFileProperty

  @get:org.gradle.api.tasks.InputFile
  abstract val watchApk: org.gradle.api.file.RegularFileProperty

  @get:org.gradle.api.tasks.OutputDirectory
  abstract val outputDir: org.gradle.api.file.DirectoryProperty

  @org.gradle.api.tasks.TaskAction
  fun copyApks() {
    val dest = outputDir.get().asFile.apply { mkdirs() }
    val appFile = appApk.get().asFile
    val scannerFile = scannerApk.get().asFile
    val watchFile = watchApk.get().asFile
    if (appFile.exists()) {
      appFile.copyTo(java.io.File(dest, "skoolzz-hs-haupt-app-tablet.apk"), overwrite = true)
      appFile.copyTo(java.io.File(dest, "skoolzz-hs-haupt-app-smartphone.apk"), overwrite = true)
    }
    if (scannerFile.exists()) {
      scannerFile.copyTo(java.io.File(dest, "skoolzz-hs-scanner-app.apk"), overwrite = true)
    }
    if (watchFile.exists()) {
      watchFile.copyTo(java.io.File(dest, "skoolzz-hs-smartwatch-app.apk"), overwrite = true)
    }
  }
}

tasks.register<ExportWebsiteApksTask>("exportWebsiteApks") {
  group = "distribution"
  description = "Baut alle Android-Apps und kopiert signierte Debug-APKs in web/downloads/."
  dependsOn(":app:assembleDebug", ":apps:scanner-app:assembleDebug", ":apps:smartwatch-app:assembleDebug")
  appApk.set(layout.projectDirectory.file("app/build/outputs/apk/debug/app-debug.apk"))
  scannerApk.set(layout.projectDirectory.file("apps/scanner-app/build/outputs/apk/debug/scanner-app-debug.apk"))
  watchApk.set(layout.projectDirectory.file("apps/smartwatch-app/build/outputs/apk/debug/smartwatch-app-debug.apk"))
  outputDir.set(layout.projectDirectory.dir("web/downloads"))
}
