package com.siwanonts.apphub.data

object LinkBuilder {
    private val PKG = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")

    fun isValidPackage(s: String) = PKG.matches(s)

    /** ลิงก์หลักที่ใช้เปิด (market:// สำหรับ store; https สำหรับ testing เพราะ market:// ไม่รองรับหน้า opt-in) */
    fun primaryUrl(e: AppEntry): String = when {
        e.customUrl.isNotBlank() -> e.customUrl
        e.linkType == LinkType.TESTING -> "https://play.google.com/apps/testing/${e.packageName}"
        else -> "market://details?id=${e.packageName}"
    }

    fun webFallbackUrl(e: AppEntry): String = when (e.linkType) {
        LinkType.TESTING -> "https://play.google.com/apps/testing/${e.packageName}"
        LinkType.STORE -> "https://play.google.com/store/apps/details?id=${e.packageName}"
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
