package io.github.jgfyyvzss.soarlog

import org.junit.Assume.assumeTrue
import java.io.File

/**
 * A file from `testdata`. The pilot's IGC files are kept out of git (`.gitignore`), so a test that needs one is
 * skipped, not failed, where the file is not present, for example on GitHub Actions (pilot's decision, 2026-12-02).
 */
fun igcFixture(name: String): File {
    val dir = listOf(File("../testdata"), File("testdata")).firstOrNull { it.isDirectory }
    val file = dir?.resolve(name)
    assumeTrue("testdata/$name is not present (IGC files are not committed)", file != null && file.isFile)
    return file!!
}
