package com.siwanonts.apphub.data

/** STORE = Play Store, TESTING = Closed Testing (opt-in), GITHUB = แอปที่ไม่ได้อยู่บน Play: เก็บ URL ของ repo ใน [AppEntry.customUrl] */
enum class LinkType { STORE, TESTING, GITHUB }

data class AppEntry(
    val packageName: String,
    val name: String,
    val note: String = "",
    val linkType: LinkType = LinkType.STORE,
    val customUrl: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)
