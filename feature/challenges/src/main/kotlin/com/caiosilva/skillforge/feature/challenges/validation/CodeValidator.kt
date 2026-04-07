package com.caiosilva.skillforge.feature.challenges.validation

import com.caiosilva.skillforge.core.model.CodeValidationRule
import com.caiosilva.skillforge.core.model.CriterionResult
import com.caiosilva.skillforge.core.model.ValidationResult

object CodeValidator {

    private const val PASS_THRESHOLD = 70

    fun validate(userCode: String, rules: List<CodeValidationRule>): ValidationResult {
        if (rules.isEmpty()) {
            return ValidationResult(
                passed = false,
                score = 0,
                criteria = listOf(
                    CriterionResult(
                        name = "No validation rules",
                        passed = false,
                        message = "This challenge does not have validation rules defined yet.",
                    ),
                ),
            )
        }

        val trimmedCode = userCode.trim()
        if (trimmedCode.isEmpty() || trimmedCode == rules.firstOrNull()?.hint) {
            return ValidationResult(
                passed = false,
                score = 0,
                criteria = rules.map { rule ->
                    CriterionResult(
                        name = rule.name,
                        passed = false,
                        message = "No code submitted. ${rule.hint}",
                    )
                },
            )
        }

        var passedWeight = 0
        var totalWeight = 0
        val criteria = rules.map { rule ->
            totalWeight += rule.weight
            val regex = try {
                Regex(rule.pattern, setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL))
            } catch (_: Exception) {
                null
            }

            val matches = regex?.containsMatchIn(trimmedCode) ?: false
            val passed = if (rule.required) matches else !matches

            if (passed) passedWeight += rule.weight

            CriterionResult(
                name = rule.name,
                passed = passed,
                message = if (passed) {
                    "Correct"
                } else if (rule.required) {
                    "Not found. ${rule.hint}"
                } else {
                    "Forbidden pattern detected. ${rule.hint}"
                },
            )
        }

        val score = if (totalWeight > 0) (passedWeight * 100) / totalWeight else 0
        return ValidationResult(
            passed = score >= PASS_THRESHOLD,
            score = score,
            criteria = criteria,
        )
    }
}
