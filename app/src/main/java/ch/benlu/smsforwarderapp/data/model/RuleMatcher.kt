package ch.benlu.smsforwarderapp.data.model

/**
 * Pure, side-effect-free rule evaluation used by [ch.benlu.smsforwarderapp.services.SmsProcessor].
 *
 * All text comparisons are case-insensitive by default, so a content filter of "otp"
 * matches "OTP", "Otp", and "Your OTP is 123456". Phone-number comparisons normalize
 * formatting (spaces, dashes, +country code) where possible.
 */
object RuleMatcher {

    fun matches(rule: Rule, sender: String, body: String): Boolean {
        if (rule.filterAllMessages) {
            return true
        }

        if (matchesExclude(rule.excludeContent, body)) {
            return false
        }

        val conditions = mutableListOf<Boolean>()

        rule.filterBySender?.takeIf { it.isNotBlank() }?.let { pattern ->
            conditions.add(matchesSender(sender, pattern, rule.filterBySenderMatchType))
        }
        rule.filterByContent?.takeIf { it.isNotBlank() }?.let { pattern ->
            conditions.add(matchesContent(body, pattern, rule.filterByContentMatchType))
        }

        // A filtered rule with no active condition should not forward everything.
        if (conditions.isEmpty()) {
            return false
        }

        return when (rule.filterLogic) {
            FilterLogic.AND -> conditions.all { it }
            FilterLogic.OR -> conditions.any { it }
        }
    }

    /** Returns false when any comma-separated exclude keyword is found in the body. */
    fun matchesExclude(excludeContent: String?, body: String): Boolean {
        if (excludeContent.isNullOrBlank()) return false
        return matchesContent(body, excludeContent, ContentMatchType.CONTAINS)
    }

    fun matchesSender(
        sender: String,
        patternList: String,
        matchType: SenderMatchType
    ): Boolean {
        val patterns = splitPatterns(patternList, matchType == SenderMatchType.REGEX)
        if (patterns.isEmpty()) return true

        if (matchType == SenderMatchType.REGEX) {
            val regex = runCatching {
                Regex(patterns.first(), RegexOption.IGNORE_CASE)
            }.getOrNull() ?: return false
            val senderDigits = digitsOnly(sender)
            return regex.containsMatchIn(sender.trim()) ||
                (senderDigits.isNotEmpty() && regex.containsMatchIn(senderDigits))
        }

        val trimmedSender = sender.trim()
        val senderDigits = digitsOnly(trimmedSender)

        return patterns.any { rawPattern ->
            val pattern = rawPattern.trim()
            if (pattern.isEmpty()) return@any false
            val patternDigits = digitsOnly(pattern)

            when (matchType) {
                SenderMatchType.CONTAINS -> {
                    trimmedSender.contains(pattern, ignoreCase = true) ||
                        digitVariantMatches(senderDigits, patternDigits) { a, b ->
                            a.contains(b) || b.contains(a)
                        }
                }

                SenderMatchType.EXACT -> {
                    trimmedSender.equals(pattern, ignoreCase = true) ||
                        digitVariantMatches(senderDigits, patternDigits) { a, b -> a == b }
                }

                SenderMatchType.STARTS_WITH -> {
                    trimmedSender.startsWith(pattern, ignoreCase = true) ||
                        digitVariantMatches(senderDigits, patternDigits) { a, b ->
                            a.startsWith(b) || b.startsWith(a)
                        }
                }

                SenderMatchType.ENDS_WITH -> {
                    trimmedSender.endsWith(pattern, ignoreCase = true) ||
                        digitVariantMatches(senderDigits, patternDigits) { a, b ->
                            a.endsWith(b) || b.endsWith(a)
                        }
                }

                SenderMatchType.REGEX -> false
            }
        }
    }

    fun matchesContent(
        body: String,
        patternList: String,
        matchType: ContentMatchType
    ): Boolean {
        val patterns = splitPatterns(patternList, matchType == ContentMatchType.REGEX)
        if (patterns.isEmpty()) return true

        if (matchType == ContentMatchType.REGEX) {
            val regex = runCatching {
                Regex(
                    patterns.first(),
                    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
                )
            }.getOrNull() ?: return false
            return regex.containsMatchIn(body)
        }

        val normalizedBody = normalizeText(body)

        return patterns.any { rawPattern ->
            val pattern = normalizeText(rawPattern)
            if (pattern.isEmpty()) return@any false

            when (matchType) {
                ContentMatchType.CONTAINS ->
                    normalizedBody.contains(pattern, ignoreCase = true)

                ContentMatchType.EXACT_MESSAGE ->
                    normalizedBody.equals(pattern, ignoreCase = true)

                ContentMatchType.WHOLE_WORD ->
                    wholeWordRegex(pattern).containsMatchIn(normalizedBody)

                ContentMatchType.STARTS_WITH ->
                    normalizedBody.startsWith(pattern, ignoreCase = true)

                ContentMatchType.ENDS_WITH ->
                    normalizedBody.endsWith(pattern, ignoreCase = true)

                ContentMatchType.REGEX -> false
            }
        }
    }

    fun isValidRegex(pattern: String): Boolean =
        runCatching { Regex(pattern) }.isSuccess

    private fun splitPatterns(input: String, isRegex: Boolean): List<String> {
        if (isRegex) {
            return listOf(input.trim()).filter { it.isNotBlank() }
        }
        return input.split(',').map { it.trim() }.filter { it.isNotBlank() }
    }

    private fun normalizeText(text: String): String =
        text.trim().replace(Regex("\\s+"), " ")

    private fun digitsOnly(text: String): String =
        text.replace(Regex("[^0-9]"), "")

    /**
     * Applies [test] to the raw digit strings and, when different, to their last 10 digits
     * so "+91 98765 43210" and "9876543210" are treated as the same number.
     */
    private inline fun digitVariantMatches(
        a: String,
        b: String,
        test: (String, String) -> Boolean
    ): Boolean {
        if (a.isEmpty() || b.isEmpty()) return false
        if (test(a, b)) return true
        val a10 = a.takeLast(10)
        val b10 = b.takeLast(10)
        return (a10 != a || b10 != b) && test(a10, b10)
    }

    private fun wholeWordRegex(pattern: String): Regex =
        Regex(
            "(?<![\\p{L}\\p{N}])${Regex.escape(pattern)}(?![\\p{L}\\p{N}])",
            RegexOption.IGNORE_CASE
        )
}
