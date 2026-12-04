package com.siwanonts.apphub

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.GoogleAuthProvider
import com.siwanonts.apphub.data.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// สีแบรนด์ของแอป
private val Blue = Color(48, 111, 199)
private val Yellow = Color(246, 194, 74)
private val Green = Color(67, 147, 143)
private val Red = Color(218, 56, 50)

class MainActivity : ComponentActivity() {
    private lateinit var repo: AppRepository
    private var shared by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = AppRepository(applicationContext)
        repo.startSync()
        shared = sharedText(intent)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Blue, secondary = Green, tertiary = Yellow, error = Red)) {
                HubScreen(repo, shared) { shared = null }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        shared = sharedText(intent)
    }

    private fun sharedText(i: Intent?) =
        if (i?.action == Intent.ACTION_SEND) i.getStringExtra(Intent.EXTRA_TEXT) else null
}

private fun isInstalled(ctx: Context, pkg: String) = ctx.packageManager.getLaunchIntentForPackage(pkg) != null

private fun open(ctx: Context, e: AppEntry) {
    fun go(url: String) = ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    try { go(LinkBuilder.primaryUrl(e)) } catch (_: ActivityNotFoundException) { go(LinkBuilder.webFallbackUrl(e)) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HubScreen(repo: AppRepository, sharedText: String?, onSharedHandled: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val apps by repo.apps.collectAsState()
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<AppEntry?>(null) }
    var signedIn by remember { mutableStateOf(repo.signedIn) }
    val snack = remember { SnackbarHostState() }
    var menu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { repo.syncErrors.collect { snack.showSnackbar(it) } }

    // เปิด dialog เพิ่มแอปจากลิงก์ที่แชร์เข้ามา
    LaunchedEffect(sharedText) {
        sharedText?.let { t ->
            val github = LinkBuilder.normalizeGithub(t)
            val play = LinkBuilder.parseShared(t)
            when {
                play != null -> editing = AppEntry(play.first, "", linkType = play.second)
                // ลิงก์ GitHub ไม่มี package name: เปิดฟอร์มให้กรอกเอง (ชื่อเริ่มต้นเป็นชื่อ repo)
                github != null -> editing = AppEntry("", github.substringAfterLast('/'), linkType = LinkType.GITHUB, customUrl = github)
                else -> snack.showSnackbar("ไม่พบ package name หรือลิงก์ GitHub ในข้อความที่แชร์")
            }
            onSharedHandled()
        }
    }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { ctx.contentResolver.openOutputStream(it)?.use { o -> o.write(repo.exportJson().toByteArray()) } }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { scope.launch {
            val n = runCatching { repo.importJson(ctx.contentResolver.openInputStream(it)!!.bufferedReader().readText()) }.getOrNull()
            snack.showSnackbar(if (n == null) "ไฟล์ไม่ถูกต้อง" else "นำเข้า $n รายการ")
        } }
    }

    suspend fun googleToken(): String {
        val req = GetCredentialRequest.Builder()
            .addCredentialOption(GetGoogleIdOption.Builder().setServerClientId(BuildConfig.WEB_CLIENT_ID).setFilterByAuthorizedAccounts(false).build()).build()
        val cred = CredentialManager.create(ctx).getCredential(ctx, req).credential
        check(cred is CustomCredential)
        return GoogleIdTokenCredential.createFrom(cred.data).idToken
    }

    fun signIn() = scope.launch {
        if (BuildConfig.WEB_CLIENT_ID.isBlank()) { snack.showSnackbar("ยังไม่ได้ตั้งค่า webClientId"); return@launch }
        runCatching {
            FirebaseAuth.getInstance().signInWithCredential(GoogleAuthProvider.getCredential(googleToken(), null)).await()
            repo.startSync(); signedIn = true
        }.onFailure {
            // แสดงสาเหตุจริง (ชนิด exception + ข้อความ) เพื่อไล่ปัญหา เช่น SHA-1 ไม่ตรง, ไม่มีบัญชี Google, webClientId ผิด
            android.util.Log.e("AppHub", "Google sign-in failed", it)
            val detail = "${it::class.java.simpleName}: ${it.message ?: "-"}".take(160)
            snack.showSnackbar("ล็อกอินไม่สำเร็จ ($detail)", duration = SnackbarDuration.Long)
        }
    }

    var confirmDelete by remember { mutableStateOf(false) }
    fun deleteAccount() = scope.launch {
        var result = runCatching { repo.deleteAccount() }
        if (result.exceptionOrNull() is FirebaseAuthRecentLoginRequiredException) {
            // ต้องยืนยันตัวตนใหม่ก่อนลบบัญชี (ข้อมูลใน cloud ถูกลบไปแล้วในรอบแรก)
            result = runCatching {
                FirebaseAuth.getInstance().currentUser!!.reauthenticate(GoogleAuthProvider.getCredential(googleToken(), null)).await()
                repo.deleteAccount()
            }
        }
        result.onSuccess { signedIn = false; snack.showSnackbar("ลบบัญชีและข้อมูล sync แล้ว (รายการในเครื่องยังอยู่)") }
            .onFailure { signedIn = repo.signedIn; snack.showSnackbar("ลบบัญชีไม่สำเร็จ: ${it.message ?: "ลองใหม่อีกครั้ง"}") }
    }

    val shown = apps.filter { query.isBlank() || it.name.contains(query, true) || it.packageName.contains(query, true) }

    Scaffold(
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            TopAppBar(
                title = { Text("AppHub") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Blue, titleContentColor = Color.White, actionIconContentColor = Color.White),
                actions = {
                    if (repo.syncAvailable) {
                        IconButton(onClick = { if (signedIn) { repo.signOut(); signedIn = false } else signIn() }) {
                            Icon(if (signedIn) Icons.Default.CloudDone else Icons.Default.CloudOff, if (signedIn) "ออกจากระบบ sync" else "ล็อกอินเพื่อ sync")
                        }
                    }
                    IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "เมนู") }
                    DropdownMenu(menu, { menu = false }) {
                        DropdownMenuItem(text = { Text("Export JSON") }, onClick = { menu = false; exporter.launch("apphub.json") })
                        DropdownMenuItem(text = { Text("Import JSON") }, onClick = { menu = false; importer.launch(arrayOf("application/json")) })
                        if (signedIn) DropdownMenuItem(text = { Text("ลบบัญชีและข้อมูล sync", color = Red) }, onClick = { menu = false; confirmDelete = true })
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = AppEntry("", "") }, containerColor = Yellow) { Icon(Icons.Default.Add, "เพิ่มแอป") }
        },
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(vertical = 8.dp), singleLine = true, placeholder = { Text("ค้นหา") })
            if (shown.isEmpty()) Text(if (apps.isEmpty()) "ยังไม่มีแอป กด + หรือแชร์ลิงก์จาก Play Store / GitHub มาที่นี่" else "ไม่พบ", Modifier.padding(24.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shown, key = { it.packageName }) { e ->
                    val installed = isInstalled(ctx, e.packageName)
                    Card(Modifier.fillMaxWidth().clickable { open(ctx, e) }) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(e.name, style = MaterialTheme.typography.titleMedium)
                                Text(e.packageName, style = MaterialTheme.typography.bodySmall)
                                if (e.note.isNotBlank()) Text(e.note, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    (when (e.linkType) { LinkType.TESTING -> "Closed Testing · "; LinkType.GITHUB -> "GitHub · "; LinkType.STORE -> "Play Store · " }) +
                                        if (installed) "ติดตั้งแล้ว" else "ยังไม่ติดตั้ง",
                                    color = if (installed) Green else Red, style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            if (installed) IconButton(onClick = { ctx.packageManager.getLaunchIntentForPackage(e.packageName)?.let(ctx::startActivity) }) {
                                Icon(Icons.Default.PlayArrow, "เปิดแอป", tint = Green)
                            }
                            IconButton(onClick = { editing = e }) { Icon(Icons.Default.Edit, "แก้ไข") }
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("ลบบัญชีและข้อมูล sync?") },
        text = { Text("จะลบรายการแอปทั้งหมดของบัญชีนี้บน cloud และบัญชีที่ใช้ sync ออกถาวร กู้คืนไม่ได้\n\nรายการที่อยู่ในเครื่องนี้จะยังอยู่ และบัญชี Google ของคุณไม่ถูกลบ") },
        confirmButton = { TextButton(onClick = { confirmDelete = false; deleteAccount() }) { Text("ลบถาวร", color = Red) } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("ยกเลิก") } },
    )

    editing?.let { e -> EditDialog(e, isNew = apps.none { it.packageName == e.packageName },
        onDismiss = { editing = null },
        onSave = { repo.upsert(it); editing = null },
        onDelete = { repo.delete(e.packageName); editing = null; scope.launch {
            if (snack.showSnackbar("ลบ ${e.name} แล้ว", "เลิกทำ") == SnackbarResult.ActionPerformed) repo.upsert(e)
        } })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditDialog(init: AppEntry, isNew: Boolean, onDismiss: () -> Unit, onSave: (AppEntry) -> Unit, onDelete: () -> Unit) {
    var pkg by remember { mutableStateOf(init.packageName) }
    var name by remember { mutableStateOf(init.name) }
    var note by remember { mutableStateOf(init.note) }
    var type by remember { mutableStateOf(init.linkType) }
    var url by remember { mutableStateOf(init.customUrl) }
    val githubUrl = LinkBuilder.normalizeGithub(url)
    val urlOk = type != LinkType.GITHUB || githubUrl != null          // GitHub ต้องเป็น URL ของ repo
    val pkgOk = LinkBuilder.isValidPackage(pkg.trim())
    val valid = pkgOk && urlOk
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "เพิ่มแอป" else "แก้ไขแอป") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(pkg, { pkg = it }, label = { Text("Package name") }, enabled = isNew, singleLine = true, isError = pkg.isNotBlank() && !pkgOk)
                OutlinedTextField(name, { name = it }, label = { Text("ชื่อ") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("โน้ต") })
                // ชิปขึ้นบรรทัดใหม่ได้เมื่อ dialog แคบ (ไม่ให้ข้อความถูกบีบเป็นแนวตั้ง)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(type == LinkType.STORE, { type = LinkType.STORE }, { Text("Play Store") })
                    FilterChip(type == LinkType.TESTING, { type = LinkType.TESTING }, { Text("Closed Testing") })
                    FilterChip(type == LinkType.GITHUB, { type = LinkType.GITHUB }, { Text("GitHub") })
                }
                if (type == LinkType.GITHUB) {
                    OutlinedTextField(url, { url = it }, label = { Text("GitHub repo URL") }, singleLine = true,
                        placeholder = { Text("https://github.com/owner/repo") }, isError = url.isNotBlank() && githubUrl == null,
                        supportingText = { Text("กดที่รายการแล้วเปิดหน้า Release ล่าสุดเพื่อโหลดไฟล์ .apk") })
                } else {
                    OutlinedTextField(url, { url = it }, label = { Text("ลิงก์กำหนดเอง (ไม่บังคับ)") }, singleLine = true)
                }
            }
        },
        confirmButton = { TextButton(enabled = valid, onClick = {
            onSave(AppEntry(pkg.trim(), name.trim().ifBlank { pkg.trim() }, note.trim(), type, if (type == LinkType.GITHUB) githubUrl!! else url.trim()))
        }) { Text("บันทึก") } },
        dismissButton = { Row {
            if (!isNew) TextButton(onClick = onDelete) { Text("ลบ", color = Red) }
            TextButton(onClick = onDismiss) { Text("ยกเลิก") }
        } },
    )
}
