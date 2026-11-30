package com.siwanonts.apphub.data

enum class LinkType { STORE, TESTING }

data class AppEntry(
    val packageName: String,
    val name: String,
    val note: String = "",
    val linkType: LinkType = LinkType.STORE,
    val customUrl: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)
