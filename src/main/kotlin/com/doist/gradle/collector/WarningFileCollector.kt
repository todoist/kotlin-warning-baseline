package com.doist.gradle.collector

import com.doist.gradle.convertor.PathSeparatorConvertor
import com.doist.gradle.ext.create
import org.gradle.api.Task
import org.gradle.api.execution.TaskExecutionListener
import org.gradle.api.logging.StandardOutputListener
import org.gradle.api.tasks.TaskState
import java.io.File
import java.net.URI

class WarningFileCollector(
    private val task: Task,
    private val file: File,
    private val pathConvertor: PathSeparatorConvertor,
    sourceSets: Set<File>
) : TaskExecutionListener {
    private val prefixes = sourceSets.flatMapTo(mutableSetOf()) {
        val parent = File(it.parent)
        setOf(
            "w: $parent${File.separatorChar}",
            "w: ${parent.toPath().toUri().toString().removeSuffix("/")}/"
        )
    }

    private val outputListener = StandardOutputListener { rawLine ->
        val line = rawLine.toString()
        val prefix = prefixes.firstOrNull { line.startsWith(it) } ?: return@StandardOutputListener
        val warning = if (prefix.startsWith("w: file:")) {
            normalizeFileUriWarning(line.removePrefix(prefix))
        } else {
            pathConvertor.toUnix(line.removePrefix(prefix)).toString()
        }
        file.takeIf { !it.exists() }?.create()
        file.appendText("$warning\n")
    }

    override fun beforeExecute(task: Task) {
        if (task == this.task) {
            task.logging.addStandardOutputListener(outputListener)
        }
    }

    override fun afterExecute(task: Task, state: TaskState) {
        if (task == this.task) {
            task.logging.removeStandardOutputListener(outputListener)
        }
    }
}

private val fileUriWarningPattern = Regex("""^(\S+?)(?::(\d+):(\d+))? (.*)$""")

internal fun normalizeFileUriWarning(warning: String): String {
    val match = fileUriWarningPattern.matchEntire(warning) ?: return URI(warning).path
    val (path, line, column, message) = match.destructured
    val decodedPath = URI(path).path
    return if (line.isEmpty()) {
        "$decodedPath: $message"
    } else {
        "$decodedPath: ($line, $column): $message"
    }
}
