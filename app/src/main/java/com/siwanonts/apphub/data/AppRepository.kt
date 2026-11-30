package com.siwanonts.apphub.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.siwanonts.apphub.BuildConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

/** เก็บในเครื่อง (JSON) เป็นหลัก; ถ้าล็อกอิน Google แล้ว sync กับ Firestore users/{uid}/apps */
class AppRepository(context: Context) {
    private val prefs = context.getSharedPreferences("apphub", Context.MODE_PRIVATE)
    private val _apps = MutableStateFlow(load())
    val apps: StateFlow<List<AppEntry>> = _apps

    private val _syncErrors = MutableSharedFlow<String>(extraBufferCapacity = 4)
    /** ข้อความแจ้งเตือนเมื่อ sync ไม่สำเร็จ (UI แสดงเป็น snackbar) */
    val syncErrors: SharedFlow<String> = _syncErrors
    private var lastErrorAt = 0L

    private fun reportSyncError(e: Exception?) {
        val now = System.currentTimeMillis()
        if (now - lastErrorAt < 10_000) return   // กันแจ้งซ้ำรัว ๆ
        lastErrorAt = now
        val code = (e as? FirebaseFirestoreException)?.code
        _syncErrors.tryEmit(when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> "sync ไม่สำเร็จ: ไม่มีสิทธิ์เขียนข้อมูล (ตรวจ Firestore rules)"
            FirebaseFirestoreException.Code.UNAVAILABLE -> "sync ไม่สำเร็จ: ออฟไลน์ จะลองใหม่เมื่อมีเน็ต"
            else -> "sync ไม่สำเร็จ: ${e?.message ?: "ไม่ทราบสาเหตุ"}"
        })
    }

    private val firebaseReady = BuildConfig.FIREBASE && FirebaseApp.getApps(context).isNotEmpty()
    private var listener: ListenerRegistration? = null
    val syncAvailable get() = firebaseReady
    val signedIn get() = firebaseReady && FirebaseAuth.getInstance().currentUser != null

    /** รายการที่ยังไม่ได้ยืนยันว่าขึ้น cloud สำเร็จ — เก็บถาวรและไม่ให้ snapshot จาก cloud เขียนทับ */
    private val dirty: MutableSet<String> = (prefs.getStringSet("dirty", emptySet()) ?: emptySet()).toMutableSet()
    private fun saveDirty() = prefs.edit().putStringSet("dirty", dirty.toSet()).apply()

    private fun push(e: AppEntry) {
        col().document(e.packageName).set(e.toMap())
            .addOnSuccessListener { if (dirty.remove(e.packageName)) saveDirty() }
            .addOnFailureListener(::reportSyncError)
    }

    private fun col() = FirebaseFirestore.getInstance()
        .collection("users").document(FirebaseAuth.getInstance().currentUser!!.uid).collection("apps")

    fun upsert(e: AppEntry) {
        val x = e.copy(updatedAt = System.currentTimeMillis())
        persist(_apps.value.filter { it.packageName != x.packageName } + x)
        if (signedIn) { dirty.add(x.packageName); saveDirty(); push(x) }
    }

    fun delete(pkg: String) {
        persist(_apps.value.filter { it.packageName != pkg })
        if (dirty.remove(pkg)) saveDirty()
        if (signedIn) col().document(pkg).delete().addOnFailureListener(::reportSyncError)
    }

    /** เริ่มฟังการเปลี่ยนแปลงจาก Firestore (เรียกหลังล็อกอิน); อัปโหลดรายการในเครื่องที่ remote ยังไม่มีก่อน */
    fun startSync() {
        if (!signedIn) return
        listener?.remove()
        var first = true
        listener = col().addSnapshotListener { snap, err ->
            if (snap == null) { reportSyncError(err); return@addSnapshotListener }
            val remote = snap.documents.mapNotNull { d -> d.data?.toEntry(d.id) }
            val local = _apps.value
            val remoteKeys = remote.map { it.packageName }.toSet()
            // รายการที่ต้องส่งขึ้น cloud: ที่ยังค้าง (dirty) และตอนเริ่มครั้งแรก ที่ cloud ยังไม่มี
            // ตอนเริ่มครั้งแรกเท่านั้น: ส่งรายการที่ค้าง (dirty) หรือที่ cloud ยังไม่มีขึ้นไปใหม่
            // (ไม่ส่งซ้ำทุก snapshot เพื่อกันวนลูปเมื่อเขียนไม่ผ่านอย่างถาวร)
            if (first) {
                val toPush = local.filter { it.packageName in dirty || it.packageName !in remoteKeys }
                toPush.forEach { dirty.add(it.packageName) }
                if (toPush.isNotEmpty()) { saveDirty(); toPush.forEach(::push) }
                first = false
            }
            // ฝั่ง cloud เป็นหลัก ยกเว้นรายการที่ค้างอยู่ ให้ใช้ฉบับในเครื่อง
            persist(remote.filter { it.packageName !in dirty } + local.filter { it.packageName in dirty })
        }
    }

    /**
     * ลบข้อมูล sync ทั้งหมดของบัญชี (users/{uid}/apps) แล้วลบบัญชี Firebase
     * รายการในเครื่องยังอยู่ (ไม่ถูกลบ) โยน FirebaseAuthRecentLoginRequiredException ถ้าต้องยืนยันตัวตนใหม่ก่อน
     */
    suspend fun deleteAccount() {
        check(signedIn) { "not signed in" }
        listener?.remove(); listener = null
        val docs = col().get().await().documents
        docs.chunked(400).forEach { chunk ->
            FirebaseFirestore.getInstance().batch().also { b -> chunk.forEach { b.delete(it.reference) } }.commit().await()
        }
        FirebaseAuth.getInstance().currentUser!!.delete().await()
        dirty.clear(); saveDirty()
    }

    fun signOut() { listener?.remove(); listener = null; if (firebaseReady) FirebaseAuth.getInstance().signOut() }

    fun exportJson(): String = JSONArray(_apps.value.map { JSONObject(it.toMap()) }).toString(2)

    fun importJson(text: String): Int {
        val arr = JSONArray(text)
        val items = (0 until arr.length()).mapNotNull { i ->
            val o = arr.getJSONObject(i)
            o.keys().asSequence().associateWith { o.get(it) }.toEntry(o.optString("packageName"))
        }
        items.forEach { upsert(it) }
        return items.size
    }

    private fun persist(list: List<AppEntry>) {
        _apps.value = list.sortedBy { it.name.lowercase() }
        prefs.edit().putString("apps", JSONArray(_apps.value.map { JSONObject(it.toMap()) }).toString()).apply()
    }

    private fun load(): List<AppEntry> = runCatching {
        val arr = JSONArray(prefs.getString("apps", "[]"))
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.getJSONObject(i)
            o.keys().asSequence().associateWith { o.get(it) }.toEntry(o.optString("packageName"))
        }.sortedBy { it.name.lowercase() }
    }.getOrDefault(emptyList())
}

private fun AppEntry.toMap(): Map<String, Any> = mapOf(
    "packageName" to packageName, "name" to name, "note" to note,
    "linkType" to linkType.name, "customUrl" to customUrl, "updatedAt" to updatedAt,
)

private fun Map<String, Any?>.toEntry(id: String): AppEntry? {
    if (!LinkBuilder.isValidPackage(id)) return null
    return AppEntry(
        packageName = id,
        name = (this["name"] as? String)?.ifBlank { null } ?: id,
        note = this["note"] as? String ?: "",
        linkType = runCatching { LinkType.valueOf(this["linkType"] as String) }.getOrDefault(LinkType.STORE),
        customUrl = this["customUrl"] as? String ?: "",
        updatedAt = (this["updatedAt"] as? Number)?.toLong() ?: 0L,
    )
}
