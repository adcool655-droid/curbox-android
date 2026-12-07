package neth.iecal.curbox.utils

import neth.iecal.curbox.data.models.AppBlockerWarningScreenConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestrictionComparatorHoldTest {
    private val base = AppBlockerWarningScreenConfig()

    @Test
    fun enablingHoldIsStricter() {
        assertTrue(
            RestrictionComparator.warningConfig(base, base.copy(isHoldRequirementEnabled = true))
        )
    }

    @Test
    fun disablingHoldIsWeaker() {
        val old = base.copy(isHoldRequirementEnabled = true)
        assertFalse(
            RestrictionComparator.warningConfig(old, old.copy(isHoldRequirementEnabled = false))
        )
    }

    @Test
    fun longerHoldIsStricter() {
        val old = base.copy(isHoldRequirementEnabled = true, holdDurationSecs = 5)
        assertTrue(RestrictionComparator.warningConfig(old, old.copy(holdDurationSecs = 10)))
    }

    @Test
    fun shorterHoldIsWeaker() {
        val old = base.copy(isHoldRequirementEnabled = true, holdDurationSecs = 10)
        assertFalse(RestrictionComparator.warningConfig(old, old.copy(holdDurationSecs = 5)))
    }

    @Test
    fun anyTaskCanBecomeNeverLetMeIn() {
        val tasks = listOf(
            base.copy(isTypingRequirementEnabled = true),
            base.copy(isHoldRequirementEnabled = true),
            base.copy(isAdaptiveMathRequirementEnabled = true),
            base.copy(isIntentRequirementEnabled = true),
            base.copy(isQrUnlockRequirementEnabled = true, qrKeys = mapOf("key" to 5L)),
            base
        )
        tasks.forEach { old ->
            assertTrue(RestrictionComparator.warningConfig(old, base.copy(isProceedDisabled = true)))
        }
    }

    @Test
    fun neverLetMeInCannotBeRelaxed() {
        val old = base.copy(isProceedDisabled = true)
        assertFalse(RestrictionComparator.warningConfig(old, base.copy(isTypingRequirementEnabled = true)))
        assertFalse(RestrictionComparator.warningConfig(old, base.copy(isHoldRequirementEnabled = true)))
        assertFalse(RestrictionComparator.warningConfig(old, base))
    }
}
