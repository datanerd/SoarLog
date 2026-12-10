package io.github.jgfyyvzss.soarlog.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Pilot in command field and the other pilot (spec: Pilot in command, reworked 2026-12-10). Names are made up. */
class PicNameTest {
    private val profile = "Pat Pilot"
    private val other = "Sam Jones"

    @Test fun initialValueFollowsRole() {
        assertEquals(profile, PicName.initial(Role.PIC, profile))
        assertEquals(profile, PicName.initial(Role.INSTRUCTOR, profile))
        assertEquals(profile, PicName.initial(Role.COACH, profile))
        assertEquals("", PicName.initial(Role.STUDENT, profile))
        assertEquals("", PicName.initial(Role.MUTUAL, profile))
    }

    @Test fun noProfileNameStartsBlank() {
        Role.entries.forEach { assertEquals("", PicName.initial(it, "")) }
    }

    @Test fun theToggleStartsFromTheRole() {
        assertEquals(PicChoice.OTHER, PicName.startingChoice(Role.STUDENT))
        assertEquals(PicChoice.ME, PicName.startingChoice(Role.INSTRUCTOR))
        assertEquals(PicChoice.ME, PicName.startingChoice(Role.COACH))
        assertNull("either pilot may be in command", PicName.startingChoice(Role.MUTUAL))
        assertNull("PIC has no toggle", PicName.startingChoice(Role.PIC))
    }

    @Test fun pilotInCommandFollowsTheToggle() {
        assertEquals(profile, PicName.fill("", Role.PIC, null, profile, ""))
        assertEquals(profile, PicName.fill(other, Role.INSTRUCTOR, PicChoice.ME, profile, other))
        assertEquals(other, PicName.fill(profile, Role.STUDENT, PicChoice.OTHER, profile, "  $other  "))
        assertEquals("unset: the pilot must choose", "", PicName.fill(profile, Role.MUTUAL, null, profile, other))
        // The toggle may disagree with the role; it is allowed.
        assertEquals(profile, PicName.fill("", Role.STUDENT, PicChoice.ME, profile, other))
        assertEquals(other, PicName.fill("", Role.INSTRUCTOR, PicChoice.OTHER, profile, other))
    }

    @Test fun withoutAProfileNameTheFieldIsTyped() {
        assertTrue(PicName.readOnly(profile))
        assertFalse(PicName.readOnly("  "))
        assertEquals("a typed name stays for PIC", "Typed", PicName.fill("Typed", Role.PIC, null, "", ""))
        assertEquals("Me fills nothing", "Typed", PicName.fill("Typed", Role.COACH, PicChoice.ME, "", other))
        assertEquals("Typed", PicName.fill("Typed", Role.MUTUAL, null, "", other))
        assertEquals("Other pilot still copies", other, PicName.fill("Typed", Role.STUDENT, PicChoice.OTHER, "", other))
    }

    @Test fun suggestionsAreTheTenMostRecentDistinctOtherPeople() {
        val recent = listOf("Sam Jones", "sam  jones ", "Pat Pilot", "Lee Kim", "", "  ", "Dana Ross") +
            (1..12).map { "Pilot $it" }
        val s = OtherPilots.suggestions(recent, " pat pilot ")
        assertEquals(10, s.size)
        assertEquals(listOf("Sam Jones", "Lee Kim", "Dana Ross"), s.take(3))
        assertFalse("the profile name is left out", s.any { OtherPilots.key(it) == "pat pilot" })
        assertEquals("names that differ only in capitals or spaces count as one", 1, s.count { OtherPilots.key(it) == "sam jones" })
        assertEquals("Pilot 7", s.last())
    }

    @Test fun suggestionsNarrowAsThePilotTypes() {
        val s = listOf("Sam Jones", "Lee Kim", "Samira Ali")
        assertEquals(s, OtherPilots.matching(s, " "))
        assertEquals(listOf("Sam Jones", "Samira Ali"), OtherPilots.matching(s, "sam"))
        assertEquals(listOf("Lee Kim"), OtherPilots.matching(s, "KIM"))
    }
}
