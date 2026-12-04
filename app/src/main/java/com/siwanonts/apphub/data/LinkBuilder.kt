package com.siwanonts.apphub.data

object LinkBuilder {
    private val PKG = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")

    fun isValidPackage(s: String) = PKG.matches(s)

    private val GITHUB = Regex("(?<![A-Za-z0-9.@-])(?:https?://)?(?:www\\.)?github\\.com/([A-Za-z0-9][A-Za-z0-9-]{0,38})/([A-Za-z0-9._-]{1,100})", RegexOption.IGNORE_CASE)
    /** path ระดับบนสุดของ github.com ที่ไม่ใช่ชื่อผู้ใช้/องค์กร */
    private val RESERVED_OWNERS = setOf(
        "orgs", "settings", "topics", "marketplace", "sponsors", "features", "about", "login", "notifications",
        "explore", "search", "pulls", "issues", "collections", "enterprise", "apps", "new", "organizations",
    )

    /** แปลงลิงก์/ข้อความที่มี URL ของ GitHub repo เป็นรูปแบบมาตรฐาน `https://github.com/owner/repo` (null ถ้าไม่ใช่ repo) */
    fun normalizeGithub(text: String): String? {
        val m = GITHUB.find(text.trim()) ?: return null
        val owner = m.groupValues[1]
        val repo = m.groupValues[2].removeSuffix(".git")
        if (owner.lowercase() in RESERVED_OWNERS || repo.isEmpty() || repo == "." || repo == "..") return null
        return "https://github.com/$owner/$repo"
    }

    /** หน้า Release ล่าสุดของ repo: GitHub redirect ไปยัง release ล่าสุดที่มีไฟล์ให้ดาวน์โหลด (.apk) */
    fun githubLatestUrl(repoUrl: String): String =
        normalizeGithub(repoUrl)?.let { "$it/releases/latest" } ?: "https://github.com/"

    /** ลิงก์หลักที่ใช้เปิด (market:// สำหรับ store; https สำหรับ testing เพราะ market:// ไม่รองรับหน้า opt-in; GitHub = release ล่าสุด) */
    fun primaryUrl(e: AppEntry): String = when {
        e.linkType == LinkType.GITHUB -> githubLatestUrl(e.customUrl)
        e.customUrl.isNotBlank() -> e.customUrl
        e.linkType == LinkType.TESTING -> "https://play.google.com/apps/testing/${e.packageName}"
        else -> "market://details?id=${e.packageName}"
    }

    fun webFallbackUrl(e: AppEntry): String = when (e.linkType) {
        LinkType.TESTING -> "https://play.google.com/apps/testing/${e.packageName}"
        LinkType.STORE -> "https://play.google.com/store/apps/details?id=${e.packageName}"
        LinkType.GITHUB -> githubLatestUrl(e.customUrl)
    }

    /** ดึง package name จากข้อความที่แชร์ (ลิงก์ Play Store / opt-in / market://) */
    fun parseShared(text: String): Pair<String, LinkType>? {
        Regex("play\\.google\\.com/apps/testing/([A-Za-z0-9_.]+)").find(text)?.let {
            return it.groupValues[1] to LinkType.TESTING
        }
        Regex("[?&]id=([A-Za-z0-9_.]+)").find(text)?.let {
            return it.groupValues[1] to LinkType.STORE
        }
        return null
    }
}
