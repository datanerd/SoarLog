package io.github.jgfyyvzss.soarlog

import java.io.File
import org.junit.Assume.assumeTrue

/** The files in `testdata`, found from the module directory (Gradle) or the project root. */
object TestFixtures {
    private val dir: File = listOf(File("../testdata"), File("testdata")).first { it.isDirectory }

    /**
     * A logger IGC file. These name the pilot, so `.gitignore` keeps them out of the public repository: a test that
     * needs one is skipped where the file is absent (such as CI) and runs in full where it is present.
     */
    fun loggerIgc(name: String): File =
        dir.resolve(name).also { assumeTrue("$name is not in testdata (logger files are not committed)", it.isFile) }
}
