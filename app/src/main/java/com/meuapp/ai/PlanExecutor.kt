package com.meuapp.ai

/**
 * Plan → act → observe loop: the agent pattern behind Claude Code and
 * Codex for multi-step work.
 *
 * The model writes a short numbered plan (max [MAX_STEPS] steps); each
 * step is either one tool call or a short note. [execute] runs the steps
 * in order, observes each result, retries a failed step exactly once
 * with its simpler variant ([PlanStep.simplified]), and keeps going —
 * one failed step never aborts the whole plan. The caller (ViewModel)
 * shows progress and asks the model for a final summary of the outcomes.
 *
 * Pure Kotlin, no Android classes, so it runs in local JVM unit tests.
 * [runStep] is supplied by the caller: for tool steps it runs
 * [ToolExecutor], for note steps it just records the note.
 */
sealed class PlanStep {
    abstract val description: String

    data class Tool(val call: ToolCall) : PlanStep() {
        override val description: String
            get() = "Usar ${call.name}" +
                if (call.args.isEmpty()) "" else
                    " (${call.args.entries.joinToString(", ") { "${it.key}=${it.value}" }})"
    }

    data class Note(val text: String) : PlanStep() {
        override val description: String get() = text
    }

    /** Simpler variant used on the single retry (open_app: first word only). */
    fun simplified(): PlanStep = when (this) {
        is Tool -> {
            if (call.name == "open_app") {
                val name = call.stringArg("appName").orEmpty()
                val first = name.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
                if (first.isNotBlank() && first != name) {
                    Tool(ToolCall(call.name, call.args + ("appName" to first)))
                } else this
            } else this
        }
        is Note -> this
    }
}

data class StepOutcome(val ok: Boolean, val summary: String)

object PlanExecutor {

    const val MAX_STEPS = 6

    private val stepStartRegex =
        Regex("^\\s*(passo\\s+)?\\d+[.)]\\s+", RegexOption.IGNORE_CASE)

    /**
     * Splits "1. ..." numbered lines into their bodies (number prefix
     * removed), keeping multi-line bodies together. Used both for plans
     * and for the research mode's sub-questions.
     */
    fun parseNumberedItems(text: String, maxItems: Int = MAX_STEPS): List<String> {
        val items = mutableListOf<String>()
        val current = StringBuilder()
        var inItem = false
        for (line in text.lines()) {
            if (stepStartRegex.containsMatchIn(line)) {
                if (inItem) items.add(current.toString().trim())
                current.clear()
                current.append(stepStartRegex.replaceFirst(line, ""))
                inItem = true
            } else if (inItem) {
                current.append("\n").append(line)
            }
        }
        if (inItem) items.add(current.toString().trim())
        return items.filter { it.isNotEmpty() }.take(maxItems)
    }

    /** A plan step with a ```tool block is a tool step; anything else is a note. */
    fun parsePlan(text: String): List<PlanStep> =
        parseNumberedItems(text).map { body ->
            val parsed = ToolCallParser.parse(body)
            if (parsed.calls.isNotEmpty()) PlanStep.Tool(parsed.calls.first())
            else PlanStep.Note(body.trim())
        }

    /**
     * Runs the steps in order. [onProgress] is called before each step
     * (the caller shows "Passo i/N: ..."). A failed step is retried
     * exactly once with [PlanStep.simplified]; the final outcome is kept
     * either way and execution continues to the next step.
     */
    suspend fun execute(
        steps: List<PlanStep>,
        onProgress: suspend (index: Int, total: Int, step: PlanStep) -> Unit,
        runStep: suspend (PlanStep) -> StepOutcome
    ): List<StepOutcome> {
        val outcomes = mutableListOf<StepOutcome>()
        steps.forEachIndexed { index, step ->
            onProgress(index + 1, steps.size, step)
            var outcome = runStep(step)
            if (!outcome.ok) {
                outcome = runStep(step.simplified())
            }
            outcomes.add(outcome)
        }
        return outcomes
    }
}
