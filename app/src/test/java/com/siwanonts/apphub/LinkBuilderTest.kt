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
    @Test fun validate() {
        assertTrue(LinkBuilder.isValidPackage("com.siwanonts.apphub"))
        assertFalse(LinkBuilder.isValidPackage("nodots"))
        assertFalse(LinkBuilder.isValidPackage("com..x"))
    }
}
