package com.archimede.drivelink

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothHeadset
import android.content.BroadcastReceiver
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Do not request fullscreen or change OEM windowing mode. Let Android resize for IME.
        setContent { DriveLinkApp() }
    }
}

private enum class Page(val label: String, val icon: Int) {
    BLUETOOTH("Bluetooth",R.drawable.gt_bluetooth), MUSIC("Musica",R.drawable.gt_music),
    PHONE("Telefono",R.drawable.gt_phone), SETTINGS("Impostazioni",R.drawable.gt_settings)
}

@Composable
private fun DriveLinkApp() {
    val context = LocalContext.current
    val app = context.applicationContext
    val media = remember(app) { ForegroundMedia(app) }
    val scope = rememberCoroutineScope()
    val prefs = remember { app.getSharedPreferences("appearance", Context.MODE_PRIVATE) }
    var mode by remember { mutableStateOf(prefs.getString("theme","system") ?: "system") }
    val dark = when(mode) { "day" -> false; "night" -> true; else -> isSystemInDarkTheme() }
    var pageName by rememberSaveable { mutableStateOf(Page.BLUETOOTH.name) }
    val page = Page.valueOf(pageName)
    var diagnostic by rememberSaveable { mutableStateOf(false) }
    var themeDialog by rememberSaveable { mutableStateOf(false) }
    var infoDialog by rememberSaveable { mutableStateOf("") }
    var revision by remember { mutableIntStateOf(0) }
    var report by remember { mutableStateOf<Report?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var copied by remember { mutableStateOf(false) }
    var probeRequest by remember { mutableStateOf<MediaCandidate?>(null) }
    var probeResults by remember { mutableStateOf<List<MediaProbeResult>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { revision++ }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var resumed by remember { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if(event == Lifecycle.Event.ON_RESUME) { resumed = true; revision++ }
            if(event == Lifecycle.Event.ON_PAUSE) { resumed = false; media.close(); report = null; copied = false; probeRequest = null; probeResults = emptyList() }
            if(event == Lifecycle.Event.ON_STOP) { media.close(); report = null; copied = false }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); media.close() }
    }
    val allowed = hasConnectPermission(context)
    DisposableEffect(resumed,allowed) {
        // Bluetooth can run in a privileged process outside the system UID.
        // Intents are only refresh hints: never read identity/state extras or issue commands.
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) { if(resumed) revision++ }
        }
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
            addAction(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED)
        }
        val registered = resumed && allowed && runCatching {
            ContextCompat.registerReceiver(app,receiver,filter,ContextCompat.RECEIVER_EXPORTED); true
        }.getOrDefault(false)
        onDispose { if(registered) runCatching { app.unregisterReceiver(receiver) } }
    }
    LaunchedEffect(revision,resumed,allowed) {
        if(!resumed) return@LaunchedEffect
        loading = true; report = null; error = null; copied = false
        delay(250)
        val result = withContext(Dispatchers.IO) { runCatching { collectReport(app) } }
        if(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) && allowed == hasConnectPermission(context)) {
            report = result.getOrNull()
            if(result.isFailure) error = "Rilevamento non riuscito. Riprova."
        }
        loading = false
    }
    LaunchedEffect(probeRequest,resumed,diagnostic,page) {
        val selected = probeRequest ?: return@LaunchedEffect
        if(!resumed || !diagnostic || page != Page.SETTINGS) { probeRequest = null; return@LaunchedEffect }
        val outcome = probeMediaService(app,selected)
        if(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) && probeRequest == selected) {
            probeResults = probeResults.filterNot { it.candidate == selected } + outcome
            copied = false
            probeRequest = null
        }
    }
    val refresh = { revision++; Unit }
    val openBluetooth = {
        if(runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }.isFailure)
            error = "Impostazioni Bluetooth non disponibili."
        Unit
    }
    val request = { if(Build.VERSION.SDK_INT >= 31) permission.launch(Manifest.permission.BLUETOOTH_CONNECT) }
    BackHandler(enabled = diagnostic || page != Page.BLUETOOTH) {
        if(diagnostic) { diagnostic = false; probeRequest = null } else { media.close(); pageName = Page.BLUETOOTH.name }
    }
    val pageStates = rememberSaveableStateHolder()
    GtTheme(dark) {
        val activity = context as? ComponentActivity
        SideEffect {
            activity?.window?.let { window ->
                androidx.core.view.WindowCompat.getInsetsController(window,window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
        Surface(color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize().background(if(dark) Brush.verticalGradient(listOf(Color.Black,Color(0xFF050507),Color.Black)) else Brush.verticalGradient(listOf(Color(0xFFF1F3F6),Color(0xFFE1E5EA)))).safeDrawingPadding().padding(horizontal=8.dp)) {
                val policy = viewportPolicy(maxWidth.value,maxHeight.value,LocalDensity.current.fontScale)
                val header: @Composable () -> Unit = {
                    GtHeader(Modifier.fillMaxWidth(),dark)
                    if(loading) LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp))
                    error?.let { Text(it,color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(6.dp)) }
                }
                val dock: @Composable () -> Unit = {
                    GtDock(Page.entries.map { it.label to it.icon },page.ordinal) { i -> if(Page.entries[i] != page) media.close(); pageName=Page.entries[i].name;diagnostic=false;probeRequest=null }
                }
                Column(Modifier.fillMaxSize()) {
                    if(!policy.scrollHeader) header()
                    pageStates.SaveableStateProvider("${page.name}:${diagnostic}") {
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top=8.dp,bottom=12.dp),
                            verticalArrangement=Arrangement.spacedBy(10.dp)) {
                            if(policy.scrollHeader) header()
                            val r = report
                            when(page) {
                                Page.BLUETOOTH -> BluetoothPage(r,loading,policy.wideBluetooth,refresh,request,openBluetooth)
                                Page.MUSIC -> MusicPage(media.snapshot, r?.legacyMedia.orEmpty(), loading || !resumed, { candidate ->
                                    if(resumed && page == Page.MUSIC && candidate in report?.legacyMedia.orEmpty()) scope.launch { if(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) && pageName == Page.MUSIC.name) media.connect(candidate) }
                                }, { media.close() }, { command ->
                                    if(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) && pageName == Page.MUSIC.name) media.command(command)
                                })
                                Page.PHONE -> PhonePage { if(runCatching { context.startActivity(Intent(Intent.ACTION_DIAL)) }.isFailure) error = "Telefono Android non disponibile." }
                                Page.SETTINGS -> if(diagnostic) DiagnosticsPage(r,loading,copied,refresh,request,openBluetooth,probeRequest,probeResults,{ candidate ->
                                    if(probeRequest == null && !loading && r != null && isEligibleMediaProbe(candidate,r.legacyMedia)) { probeRequest = candidate; copied = false }
                                },{ probeRequest = null }) {
                                    val value = report ?: return@DiagnosticsPage
                                    context.getSystemService(ClipboardManager::class.java)?.let {
                                        it.setPrimaryClip(ClipData.newPlainText("DriveLink diagnostica",value.export()+mediaProbeReport(probeResults)))
                                        copied = true
                                    }
                                } else SettingsPage(r,mode,{themeDialog=true},{diagnostic=true},{infoDialog=it},openBluetooth)
                            }
                            if(policy.scrollDock) dock()
                        }
                    }
                    if(!policy.scrollDock) dock()
                }
            }
        }
        if(themeDialog) AlertDialog(onDismissRequest={themeDialog=false},title={Text("Tema")},text={
            Column(Modifier.verticalScroll(rememberScrollState())) {
                listOf("night" to "Notte", "day" to "Giorno", "system" to "Automatico · segue Android").forEach { (key,label) ->
                    Row(Modifier.fillMaxWidth().clickable { mode=key;prefs.edit().putString("theme",key).apply();themeDialog=false }.heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically) {
                        RadioButton(selected=mode==key,onClick=null);Spacer(Modifier.width(10.dp));Text(label,Modifier.weight(1f))
                    }
                }
                Text("Nessuna localizzazione richiesta. Alba e tramonto non verificati.",style=MaterialTheme.typography.bodySmall)
            }
        },confirmButton={TextButton(onClick={themeDialog=false}){Text("Chiudi")}})
        if(infoDialog.isNotEmpty()) AlertDialog(onDismissRequest={infoDialog=""},title={Text(if(infoDialog=="privacy") "Privacy" else "DriveLink")},text={
            Text(if(infoDialog=="privacy") "Diagnostica di sola lettura. Nomi Bluetooth esclusi dal report. Musica: connessione e comandi solo su richiesta, senza titoli esportati o memorizzati. DriveLink non invia dati online, non accede a contatti o posizione." else "Versione ${BuildConfig.VERSION_NAME} · Archimede Projects\nGT Premium · prerelease diagnostica. Profili smartphone e firmware NWD G5 non ancora verificati.",modifier=Modifier.verticalScroll(rememberScrollState()))
        },confirmButton={TextButton(onClick={infoDialog=""}){Text("Chiudi")}})
    }
}
