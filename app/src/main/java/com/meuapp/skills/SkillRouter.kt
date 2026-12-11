package com.meuapp.skills

import com.meuapp.ai.AiRouter

/**
 * Automatic skill activation: no manual on/off toggles. The router scores
 * every routable skill against the user's message (keyword matches, plus a
 * small bonus when the skill's category fits the task type) and returns at
 * most [MAX_SKILLS] — the token budget for skill bodies per request.
 *
 * The core skill (honest-feedback / Modo Real) is never routed: it is
 * always in the base system prompt while its toggle is on.
 */
enum class TaskType { CODE, RESEARCH, PLAN, CHAT }

data class ScoredSkill(val skill: Skill, val score: Int)

object SkillRouter {

    /** Token budget: at most 2 skill bodies injected per request. */
    const val MAX_SKILLS = 2

    /** Max characters of a skill body injected into the system prompt. */
    const val MAX_BODY_CHARS = 1800

    private val categoryForTask: Map<TaskType, String> = mapOf(
        TaskType.CODE to "Programação",
        TaskType.RESEARCH to "Pesquisa",
        TaskType.PLAN to "Estratégia"
    )

    /** Classify the request using the same task detection as AiRouter. */
    fun taskTypeFor(text: String): TaskType = when {
        AiRouter.isResearchTask(text) -> TaskType.RESEARCH
        AiRouter.isMultiStepRequest(text) -> TaskType.PLAN
        AiRouter.isCodeTask(text) -> TaskType.CODE
        else -> TaskType.CHAT
    }

    /**
     * Score skills by keyword hits in the message (case-insensitive,
     * Portuguese + English keywords from the registry), plus +1 when the
     * skill's category fits the task type. Returns the top [MAX_SKILLS]
     * skills with a score above zero, best first. Empty when nothing
     * matches — the chat then runs with the base prompt only.
     */
    fun route(
        message: String,
        taskType: TaskType,
        skills: List<Skill> = SkillRegistry.routable()
    ): List<ScoredSkill> {
        val lower = message.lowercase()
        val bonusCategory = categoryForTask[taskType]
        return skills
            .map { skill ->
                var score = 0
                for (keyword in skill.keywords) {
                    if (keyword.isNotBlank() && lower.contains(keyword)) score++
                }
                if (bonusCategory != null && skill.category == bonusCategory && score > 0) score++
                ScoredSkill(skill, score)
            }
            .filter { it.score > 0 }
            .sortedWith(compareByDescending<ScoredSkill> { it.score }.thenBy { it.skill.slug })
            .take(MAX_SKILLS)
    }

    /** Truncate a skill body to the injection budget, cutting at a line break when possible. */
    fun truncateBody(body: String): String {
        if (body.length <= MAX_BODY_CHARS) return body
        val cut = body.take(MAX_BODY_CHARS)
        val lastBreak = cut.lastIndexOf('\n')
        val trimmed = if (lastBreak > MAX_BODY_CHARS / 2) cut.substring(0, lastBreak) else cut
        return "$trimmed\n\n[...trecho resumido para caber no prompt...]"
    }

    /** Format routed skills as a system-prompt block (bodies already truncated). */
    fun formatSkillsBlock(routed: List<Pair<Skill, String>>): String {
        if (routed.isEmpty()) return ""
        return buildString {
            append("Skills ativas nesta resposta (siga as instruções de cada uma):\n")
            for ((skill, body) in routed) {
                append("\n[Skill: ${skill.name}]\n")
                append(truncateBody(body))
                append("\n[/Skill]\n")
            }
        }
    }
}
