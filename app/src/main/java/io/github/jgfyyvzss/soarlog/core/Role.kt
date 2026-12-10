package io.github.jgfyyvzss.soarlog.core

/** Every flight lands in exactly one role bucket. Stored and exported as the enum name; the UI shows a translated label. */
enum class Role {
    PIC,
    STUDENT,
    INSTRUCTOR,
    COACH,
    MUTUAL;

    val isDual: Boolean get() = this != PIC

    /** The pilot in command is someone else, so the profile name is not the default. */
    val picIsSomeoneElse: Boolean get() = this == STUDENT || this == MUTUAL

    companion object {
        val dualRoles = listOf(STUDENT, INSTRUCTOR, COACH, MUTUAL)
    }
}

/** Who was pilot in command on a Dual flight, as the flight form's toggle says. Never stored: it only fills the field. */
enum class PicChoice { ME, OTHER }

/** Rules for the Pilot in command field on the flight form (spec: Pilot in command, reworked 2026-12-10). */
object PicName {
    /** The initial value for a new flight with the given role. */
    fun initial(role: Role, profileName: String): String =
        if (role.picIsSomeoneElse) "" else profileName.trim()

    /**
     * The toggle's starting value for a role: the other pilot for Student, Me for Instructor and Coach, and none for
     * Mutual, where either pilot may be in command. PIC has no toggle.
     */
    fun startingChoice(role: Role): PicChoice? = when (role) {
        Role.STUDENT -> PicChoice.OTHER
        Role.INSTRUCTOR, Role.COACH -> PicChoice.ME
        Role.MUTUAL, Role.PIC -> null
    }

    /** Pilot in command is filled by the app, not typed, while the profile has a name. */
    fun readOnly(profileName: String): Boolean = profileName.isNotBlank()

    /**
     * The Pilot in command field after the role, the toggle or the other pilot changes. On a Dual flight with Other
     * pilot chosen it is the other pilot. Otherwise, with a profile name, it is that name for PIC and Me, and empty
     * while the toggle is unset, so the pilot chooses. Without a profile name the field is typed, so [current] stays.
     */
    fun fill(current: String, role: Role, choice: PicChoice?, profileName: String, otherPilot: String): String {
        val profile = profileName.trim()
        return when {
            role.isDual && choice == PicChoice.OTHER -> otherPilot.trim()
            profile.isEmpty() -> current
            !role.isDual || choice == PicChoice.ME -> profile
            else -> ""
        }
    }
}

/** Suggestions for the flight form's Other pilot field (spec: Pilot in command). */
object OtherPilots {
    const val MAX_SUGGESTIONS = 10

    /** A name for matching: trimmed, inner spaces collapsed, in lower case. */
    fun key(name: String): String = name.trim().replace(Regex("\\s+"), " ").lowercase()

    /**
     * Up to ten distinct names from [recent], newest first as given, each in the spelling seen first. Blank names and
     * the pilot's own profile name are left out, and names that differ only in capitals or spaces count as one.
     */
    fun suggestions(recent: List<String>, profileName: String): List<String> {
        val own = key(profileName)
        val seen = mutableSetOf<String>()
        return recent.asSequence()
            .map { it.trim().replace(Regex("\\s+"), " ") }
            .filter { it.isNotEmpty() && key(it) != own && seen.add(key(it)) }
            .take(MAX_SUGGESTIONS)
            .toList()
    }

    /** The suggestions that contain [typed], ignoring capitals; all of them while nothing is typed. */
    fun matching(suggestions: List<String>, typed: String): List<String> =
        typed.trim().let { t -> if (t.isEmpty()) suggestions else suggestions.filter { it.contains(t, ignoreCase = true) } }
}
