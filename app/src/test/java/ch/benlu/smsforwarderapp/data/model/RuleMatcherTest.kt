package ch.benlu.smsforwarderapp.data.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleMatcherTest {

    private fun filteredRule(
        sender: String? = null,
        content: String? = null,
        senderType: SenderMatchType = SenderMatchType.CONTAINS,
        contentType: ContentMatchType = ContentMatchType.CONTAINS,
        exclude: String? = null,
        logic: FilterLogic = FilterLogic.AND
    ) = Rule(
        name = "test",
        forwardingMode = ForwardingMode.SMS,
        recipients = listOf("+15557654321"),
        filterAllMessages = false,
        filterBySender = sender,
        filterByContent = content,
        filterBySenderMatchType = senderType,
        filterByContentMatchType = contentType,
        excludeContent = exclude,
        filterLogic = logic
    )

    @Test
    fun lowercaseOtpFilterMatchesUppercaseMessage_contains() {
        val rule = filteredRule(content = "otp")
        assertTrue(RuleMatcher.matches(rule, "+15551234567", "Your OTP is 123456. Do not share it."))
        assertTrue(RuleMatcher.matches(rule, "+15551234567", "Your Otp is 123456"))
    }

    @Test
    fun commaSeparatedKeywords_matchAny() {
        val rule = filteredRule(content = "otp, verification, code")
        assertTrue(RuleMatcher.matches(rule, "BANK", "123456 is your verification code"))
        assertFalse(RuleMatcher.matches(rule, "BANK", "Your monthly statement is ready"))
    }

    @Test
    fun exactMessage_requiresWholeNormalizedBody() {
        val rule = filteredRule(content = "your otp is 123456", contentType = ContentMatchType.EXACT_MESSAGE)
        assertTrue(RuleMatcher.matches(rule, "BANK", "  Your   OTP is 123456 "))
        assertFalse(RuleMatcher.matches(rule, "BANK", "Your OTP is 123456. Do not share."))
    }

    @Test
    fun wholeWord_doesNotMatchSubstringInsideWord() {
        val rule = filteredRule(content = "otp", contentType = ContentMatchType.WHOLE_WORD)
        assertTrue(RuleMatcher.matches(rule, "BANK", "Your OTP is 123456"))
        assertTrue(RuleMatcher.matches(rule, "BANK", "OTP: 123456"))
        assertFalse(RuleMatcher.matches(rule, "BANK", "This is myotpcode message"))
    }

    @Test
    fun startsWithAndEndsWith_ignoreCase() {
        val startsRule = filteredRule(content = "your otp", contentType = ContentMatchType.STARTS_WITH)
        assertTrue(RuleMatcher.matches(startsRule, "BANK", "YOUR OTP is 123456"))
        assertFalse(RuleMatcher.matches(startsRule, "BANK", "Use your OTP now"))

        val endsRule = filteredRule(content = "do not share", contentType = ContentMatchType.ENDS_WITH)
        assertTrue(RuleMatcher.matches(endsRule, "BANK", "Your OTP is 123456. DO NOT SHARE"))
        assertFalse(RuleMatcher.matches(endsRule, "BANK", "Do not share this with anyone"))
    }

    @Test
    fun regexContent_isCaseInsensitiveAndHandlesInvalidPattern() {
        val rule = filteredRule(content = "\\botp\\b\\s*\\d{6}", contentType = ContentMatchType.REGEX)
        assertTrue(RuleMatcher.matches(rule, "BANK", "Your OTP 654321 is ready"))
        assertFalse(RuleMatcher.matches(rule, "BANK", "No code here"))

        val invalidRule = filteredRule(content = "[unclosed", contentType = ContentMatchType.REGEX)
        assertFalse(RuleMatcher.matches(invalidRule, "BANK", "Your OTP is 123456"))
        assertFalse(RuleMatcher.isValidRegex("[unclosed"))
    }

    @Test
    fun singleContentFilterWithOrLogic_doesNotForwardEverything() {
        // Regression: a missing sender filter must not count as "true" for OR logic.
        val rule = filteredRule(content = "otp", logic = FilterLogic.OR)
        assertTrue(RuleMatcher.matches(rule, "+15551234567", "Your OTP is 123456"))
        assertFalse(RuleMatcher.matches(rule, "+15551234567", "What's for dinner?"))
    }

    @Test
    fun filteredRuleWithNoConditions_doesNotForward() {
        assertFalse(RuleMatcher.matches(filteredRule(), "+15551234567", "Your OTP is 123456"))
    }

    @Test
    fun forwardAllRule_matchesEverything() {
        val rule = Rule(
            name = "all",
            forwardingMode = ForwardingMode.SMS,
            recipients = listOf("+15557654321"),
            filterAllMessages = true
        )
        assertTrue(RuleMatcher.matches(rule, "Anyone", "Anything"))
    }

    @Test
    fun senderExact_matchesNormalizedPhoneAndContactWithNumber() {
        val rule = filteredRule(sender = "+91 98765 43210", senderType = SenderMatchType.EXACT)
        assertTrue(RuleMatcher.matches(rule, "+919876543210", "hi"))
        assertTrue(RuleMatcher.matches(rule, "9876543210", "hi"))
        assertTrue(RuleMatcher.matches(rule, "Amit Sharma (+91 98765 43210)", "hi"))
        assertFalse(RuleMatcher.matches(rule, "+9198765432109", "hi"))
        assertFalse(RuleMatcher.matches(rule, "+911234567890", "hi"))
    }

    @Test
    fun senderContains_matchesNameAndMultipleSenders() {
        val rule = filteredRule(sender = "icici, HDFC")
        assertTrue(RuleMatcher.matches(rule, "VM-ICICI", "message"))
        assertTrue(RuleMatcher.matches(rule, "hdfc bank", "message"))
        assertFalse(RuleMatcher.matches(rule, "SBI", "message"))
    }

    @Test
    fun senderStartsEndsRegex_work() {
        val starts = filteredRule(sender = "+9198", senderType = SenderMatchType.STARTS_WITH)
        assertTrue(RuleMatcher.matches(starts, "+91 98765 43210", "x"))
        assertFalse(RuleMatcher.matches(starts, "+15551234567", "x"))

        val ends = filteredRule(sender = "3210", senderType = SenderMatchType.ENDS_WITH)
        assertTrue(RuleMatcher.matches(ends, "+91 98765 43210", "x"))
        assertFalse(RuleMatcher.matches(ends, "+91 98765 43211", "x"))

        val regex = filteredRule(sender = "^\\+?91\\d{10}$", senderType = SenderMatchType.REGEX)
        assertTrue(RuleMatcher.matches(regex, "+91 98765 43210", "x"))
        assertFalse(RuleMatcher.matches(regex, "+1 555 123 4567", "x"))
    }

    @Test
    fun andOrLogic_combineSenderAndContent() {
        val andRule = filteredRule(sender = "HDFC", content = "otp", logic = FilterLogic.AND)
        assertTrue(RuleMatcher.matches(andRule, "HDFC Bank", "Your OTP is 123456"))
        assertFalse(RuleMatcher.matches(andRule, "HDFC Bank", "Your statement is ready"))
        assertFalse(RuleMatcher.matches(andRule, "ICICI", "Your OTP is 123456"))

        val orRule = filteredRule(sender = "HDFC", content = "otp", logic = FilterLogic.OR)
        assertTrue(RuleMatcher.matches(orRule, "HDFC Bank", "Your statement is ready"))
        assertTrue(RuleMatcher.matches(orRule, "ICICI", "Your OTP is 123456"))
        assertFalse(RuleMatcher.matches(orRule, "ICICI", "Your statement is ready"))
    }

    @Test
    fun excludeContent_overridesMatchingFiltersCaseInsensitively() {
        val rule = filteredRule(content = "otp", exclude = "promo, loan")
        assertTrue(RuleMatcher.matches(rule, "BANK", "Your OTP is 123456"))
        assertFalse(RuleMatcher.matches(rule, "BANK", "PROMO: Your OTP offer is here"))
        assertFalse(RuleMatcher.matches(rule, "BANK", "Loan OTP is 123456"))
    }
}
