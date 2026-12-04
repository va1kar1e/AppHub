package com.siwanonts.apphub

import com.siwanonts.apphub.data.*
import org.junit.Assert.*
import org.junit.Test

class LinkBuilderTest {
    private val e = AppEntry("com.foo.bar", "Foo")

    @Test fun storeUrl() = assertEquals("market://details?id=com.foo.bar", LinkBuilder.primaryUrl(e))
    @Test fun testingUrl() = assertEquals(
        "https://play.google.com/apps/testing/com.foo.bar",
        LinkBuilder.primaryUrl(e.copy(linkType = LinkType.TESTING)),
    )
    @Test fun customWins() = assertEquals("https://x.y", LinkBuilder.primaryUrl(e.copy(customUrl = "https://x.y")))
    @Test fun parseStore() = assertEquals(
        "com.foo.bar" to LinkType.STORE,
        LinkBuilder.parseShared("ลองดู https://play.google.com/store/apps/details?id=com.foo.bar&hl=th"),
    )
    @Test fun parseTesting() = assertEquals(
        "com.foo.bar" to LinkType.TESTING,
        LinkBuilder.parseShared("https://play.google.com/apps/testing/com.foo.bar"),
    )
    @Test fun parseNone() = assertNull(LinkBuilder.parseShared("hello"))
    @Test fun githubNormalize() {
        val want = "https://github.com/va1kar1e/lookcam"
        for (t in listOf("https://github.com/va1kar1e/lookcam", "http://github.com/va1kar1e/lookcam/", "github.com/va1kar1e/lookcam",
            "https://www.github.com/va1kar1e/lookcam.git", "https://github.com/va1kar1e/lookcam/releases/tag/v1.0",
            "ดูที่ https://github.com/va1kar1e/lookcam/releases นะ", "HTTPS://GITHUB.COM/va1kar1e/lookcam"))
            assertEquals(t, want, LinkBuilder.normalizeGithub(t)?.let { it.replace("GITHUB.COM", "github.com") })
    }
    @Test fun githubRejectsNonRepo() {
        for (t in listOf("", "hello", "https://github.com/", "https://github.com/va1kar1e", "https://gitlab.com/a/b",
            "https://evilgithub.com/a/b", "https://github.com/orgs/foo", "https://github.com/settings/profile", "https://github.com/a/.."))
            assertNull(t, LinkBuilder.normalizeGithub(t))
    }
    @Test fun githubUrlsGoToLatestRelease() {
        val g = e.copy(linkType = LinkType.GITHUB, customUrl = "https://github.com/foo/bar.git")
        assertEquals("https://github.com/foo/bar/releases/latest", LinkBuilder.primaryUrl(g))
        assertEquals("https://github.com/foo/bar/releases/latest", LinkBuilder.webFallbackUrl(g))
    }
    @Test fun githubInvalidUrlNeverOpensArbitraryLink() {
        assertEquals("https://github.com/", LinkBuilder.primaryUrl(e.copy(linkType = LinkType.GITHUB, customUrl = "https://evil.example/x")))
        assertEquals("https://github.com/", LinkBuilder.primaryUrl(e.copy(linkType = LinkType.GITHUB, customUrl = "")))
    }
    @Test fun validate() {
        assertTrue(LinkBuilder.isValidPackage("com.siwanonts.apphub"))
        assertFalse(LinkBuilder.isValidPackage("nodots"))
        assertFalse(LinkBuilder.isValidPackage("com..x"))
    }
}
