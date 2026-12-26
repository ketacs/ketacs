package dev.ketacs.api

import java.nio.file.Files
import java.nio.file.Path

/**
 * How a program ended that [CommandContext.runProcess] ran.
 *
 * @property command the program and its arguments, as text for a message.
 * @property exitCode the exit code; 0 usually means success.
 * @property output everything the program wrote to its standard output.
 * @property errorOutput everything the program wrote to its error output.
 */
data class ProcessResult(
    val command: String,
    val exitCode: Int,
    val output: String,
    val errorOutput: String,
) {
    /** Whether the exit code is 0. */
    val succeeded: Boolean get() = exitCode == 0

    /** The lines of [output], without an empty last one. */
    val lines: List<String> get() = output.trimEnd('\n', '\r').let { if (it.isEmpty()) emptyList() else it.lines() }

    /** This result, or the end of the command with the last error line as message when the program failed. */
    fun orAbort(): ProcessResult {
        if (succeeded) return this
        val reason = errorOutput.ifBlank { output }.lines().lastOrNull { it.isNotBlank() }?.trim()
        throw CommandAbortException("$command failed: ${reason ?: "exit code $exitCode"}")
    }
}

/**
 * Runs git in the project and returns what it printed, for example
 * `git("branch", "--show-current")`. The command ends with git's message
 * when git fails.
 */
suspend fun CommandContext.git(vararg arguments: String): String =
    runProcess("git", *arguments).orAbort().output.trimEnd()

/**
 * Runs Gradle in the project, for example `gradle("test")`, with its output
 * live in the tab `Gradle` and a progress bar. It uses the wrapper of the
 * project when there is one. Look at the result to see whether it succeeded.
 */
suspend fun CommandContext.gradle(vararg arguments: String): ProcessResult {
    val wrapper = project?.basePath?.resolve(if (isWindows) "gradlew.bat" else "gradlew")
    val program = wrapper?.takeIf(Files::isRegularFile)?.toString() ?: "gradle"
    val panel = output("Gradle")
    return progress("gradle ${arguments.joinToString(" ")}") {
        runProcess(program, *arguments, output = panel)
    }
}

/**
 * Runs adb and returns what it printed, for example `adb("devices")`. It
 * uses the Android SDK of `ANDROID_HOME`, or else the adb on the path. The
 * command ends with adb's message when adb fails.
 */
suspend fun CommandContext.adb(vararg arguments: String): String {
    val program = System.getenv("ANDROID_HOME")
        ?.let { Path.of(it, "platform-tools", if (isWindows) "adb.exe" else "adb") }
        ?.takeIf(Files::isRegularFile)?.toString() ?: "adb"
    return runProcess(program, *arguments).orAbort().output.trimEnd()
}

/**
 * Runs [line] in the shell of the system, so pipes and wildcards work. Never
 * put text from a file or a prompt in it that you don't trust; give it to
 * [CommandContext.runProcess] as an argument instead.
 */
suspend fun CommandContext.shell(line: String, output: OutputPanel? = null): ProcessResult =
    if (isWindows) {
        runProcess("cmd", "/c", line, output = output)
    } else {
        runProcess("sh", "-c", line, output = output)
    }

private val isWindows: Boolean get() = System.getProperty("os.name").startsWith("Windows")
