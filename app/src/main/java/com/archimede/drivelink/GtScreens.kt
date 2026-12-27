package com.archimede.drivelink

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable internal fun BluetoothPage(r:Report?,loading:Boolean,wide:Boolean,refresh:()->Unit,request:()->Unit,openBluetooth:()->Unit) {
    val status=r?.adapter?.label ?: if(loading) "Rilevamento" else "Non verificabile"
    val active=r?.adapter==AdapterState.ENABLED
    val first:@Composable ()->Unit = {
        GtPanel(accent=true) {
            GtHeading(R.drawable.gt_bluetooth,"Bluetooth","Gestione dispositivi",true,status)
            GtRule()
            GtLine(R.drawable.gt_music,"Audio multimediale","Da verificare")
            GtRule()
            GtLine(R.drawable.gt_phone,"Vivavoce","Da verificare")
            if(r?.adapter==AdapterState.PERMISSION_REQUIRED) GtAction("Consenti accesso Bluetooth",R.drawable.gt_bluetooth,onClick=request)
            if(r?.adapter==AdapterState.DISABLED) GtAction("Apri Bluetooth Android",R.drawable.gt_settings,onClick=openBluetooth)
        }
    }
    val second:@Composable ()->Unit = {
        GtPanel {
            GtHeading(R.drawable.gt_devices,"Dispositivi","Associati nello stack Android",false,r?.pairedCount?.takeIf{active}?.toString())
            GtRule()
            val devices=r?.pairedDevices
            if(devices.isNullOrEmpty()) {
                GtEmpty(if(devices==null) "Elenco non verificabile" else "Nessun dispositivo associato",
                    if(devices==null) "Consenti l’accesso e attiva Bluetooth per rilevare gli associati." else "Usa le impostazioni Android per associare un dispositivo.")
            } else {
                devices.forEach { d ->
                    GtTile(icon=when(d.icon){DeviceIcon.PHONE->R.drawable.gt_device;DeviceIcon.AUDIO->R.drawable.gt_audio;DeviceIcon.OTHER->R.drawable.gt_bluetooth},
                        title=d.label,subtitle=d.connectionLabel,connected=d.confirmedConnected)
                }
            }
            if(r?.adapter!=AdapterState.DISABLED) GtAction("Gestisci in Bluetooth Android",R.drawable.gt_settings,onClick=openBluetooth)
            GtAction("Aggiorna",R.drawable.gt_refresh,enabled=!loading,onClick=refresh)
        }
    }
    if(wide) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.Top) {
        Box(Modifier.weight(1f)){first()};Box(Modifier.weight(1f)){second()}
    } else { first();second() }
    Text("Stato Bluetooth Android. I servizi dell’autoradio possono essere separati.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(horizontal=8.dp))
}

@Composable internal fun MusicPage(media: MediaSnapshot, candidates: List<MediaCandidate>, loading: Boolean, connect: (MediaCandidate)->Unit, disconnect: ()->Unit, command: (MediaCommand)->Unit) {
    var confirm by remember { mutableStateOf<MediaCandidate?>(null) }
    LaunchedEffect(loading) { if(loading) confirm = null }
    GtPanel(accent=true) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val compact=compactGtRow(maxWidth.value,LocalDensity.current.fontScale)
            val art: @Composable ()->Unit = {
                Box(Modifier.size(84.dp).background(MaterialTheme.colorScheme.background,RoundedCornerShape(14.dp)).border(1.dp,MaterialTheme.colorScheme.outline.copy(alpha=.65f),RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center) {
                    GtIcon(R.drawable.gt_music,42.dp,MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            val description: @Composable (Modifier)->Unit = { modifier ->
                Column(modifier,verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text(media.title ?: "Nessun brano disponibile",fontSize=18.sp,lineHeight=22.sp,fontWeight=FontWeight.SemiBold)
                    Text(media.artist ?: if(media.connected) "Servizio Android" else "Audio smartphone",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=13.sp,lineHeight=16.sp)
                    Text(media.status,color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=12.sp,lineHeight=15.sp)
                }
            }
            if(compact) Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                art(); description(Modifier.fillMaxWidth())
            } else Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                art(); description(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(4.dp).background(MaterialTheme.colorScheme.outline.copy(alpha=.3f),CircleShape))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("—:—",fontSize=12.sp);Text("—:—",fontSize=12.sp)}
        if(!media.connected) BoxWithConstraints(Modifier.fillMaxWidth()) {
            val slot=(maxWidth/5).coerceAtMost(56.dp)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically) {
                listOf(R.drawable.gt_shuffle,R.drawable.gt_previous,R.drawable.gt_play,R.drawable.gt_next,R.drawable.gt_repeat).forEachIndexed { i,id ->
                    Box(Modifier.size(if(i==2)slot else slot.coerceAtMost(42.dp)),contentAlignment=Alignment.Center) {
                        if(i==2) GtMedallion(id,false,slot,disabled=true) else GtIcon(id,slot.coerceAtMost(24.dp),MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=.40f))
                    }
                }
            }
        }
        if(media.connected) {
            GtAction(MediaCommand.PREVIOUS.label,R.drawable.gt_previous,enabled=media.allows(MediaCommand.PREVIOUS),onClick={command(MediaCommand.PREVIOUS)})
            GtAction(media.playCommand.label,if(media.playCommand==MediaCommand.PAUSE) R.drawable.gt_pause else R.drawable.gt_play,enabled=media.allows(media.playCommand),onClick={command(media.playCommand)})
            GtAction(MediaCommand.NEXT.label,R.drawable.gt_next,enabled=media.allows(MediaCommand.NEXT),onClick={command(MediaCommand.NEXT)})
        }
        Text(if(media.connected) "Comandi secondo le capacità dichiarate dalla sessione" else "Comandi non disponibili · sessione non verificata",fontSize=11.sp,lineHeight=15.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
    GtPanel {
        GtHeading(R.drawable.gt_device,"Smartphone","Audio Bluetooth",false,"Da verificare")
        Text("Origine Bluetooth non verificata. Seleziona un servizio solo a veicolo fermo.",fontSize=11.sp,lineHeight=15.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
        if(media.connected || media.connecting) {
            Text(media.candidate?.packageName.orEmpty(),fontSize=12.sp)
            GtAction(if(media.connecting) "Annulla connessione" else "Scollega servizio",R.drawable.gt_refresh,onClick=disconnect)
        } else {
            if(candidates.isEmpty()) GtEmpty("Nessun servizio disponibile","Verifica in Impostazioni › Diagnostica.")
            candidates.forEach { candidate ->
                GtRule()
                Text(candidate.packageName,fontSize=13.sp,fontWeight=FontWeight.SemiBold)
                Text(candidate.className,fontSize=11.sp)
                GtAction("Collega servizio audio",R.drawable.gt_music,enabled=!loading,onClick={confirm=candidate})
            }
        }
    }
    GtPanel {
        GtLine(R.drawable.gt_list,"Coda di riproduzione","Non disponibile")
        GtRule();GtLine(R.drawable.gt_music,"Libreria musicale","Non disponibile")
        GtRule();GtLine(R.drawable.gt_sliders,"Controlli audio","Non disponibili")
    }
    confirm?.let { candidate ->
        AlertDialog(onDismissRequest={confirm=null},title={Text("Collegare il servizio audio?")},
            text={Text("${candidate.packageName}\nIl servizio può avviarsi. Nessuna riproduzione automatica. Continua solo a veicolo fermo.",modifier=Modifier.verticalScroll(rememberScrollState()))},
            confirmButton={TextButton(onClick={confirm=null;connect(candidate)},enabled=!loading&&candidate in candidates){Text("Collega")}},
            dismissButton={TextButton(onClick={confirm=null}){Text("Annulla")}})
    }
}

@Composable internal fun PhonePage(openDialer: () -> Unit) {
    var section by rememberSaveable { mutableIntStateOf(1) }
    GtPanel(accent=true) {
        GtHeading(R.drawable.gt_phone,"Telefono","Gestione chiamate e contatti",true,"Da verificare")
        GtRule()
        GtSegments(listOf("Preferiti" to R.drawable.gt_star,"Recenti" to R.drawable.gt_clock,"Tastierino" to R.drawable.gt_keypad),section){section=it}
    }
    GtPanel {
        val title=listOf("Contatti preferiti","Chiamate recenti","Tastierino")[section]
        GtHeading(listOf(R.drawable.gt_star,R.drawable.gt_clock,R.drawable.gt_keypad)[section],title,"Vivavoce smartphone")
        GtRule()
        Box(Modifier.fillMaxWidth().padding(top=8.dp),contentAlignment=Alignment.Center){ GtMedallion(listOf(R.drawable.gt_star,R.drawable.gt_clock,R.drawable.gt_keypad)[section],size=54.dp) }
        GtEmpty("Funzione non disponibile",when(section){0->"Rubrica PBAP e autorizzazioni non ancora verificate.";1->"Il registro chiamate dello smartphone non è ancora accessibile.";else->"Il profilo HFP Client non è ancora verificato. Nessuna chiamata verrà avviata da DriveLink."})
        GtAction("Apri telefono Android",R.drawable.gt_phone,onClick=openDialer)
        Text("Apre il dialer locale, se disponibile; il vivavoce dello smartphone non è garantito.",fontSize=11.sp,lineHeight=15.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable internal fun SettingsPage(r:Report?,mode:String,onTheme:()->Unit,onDiagnostic:()->Unit,onInfo:(String)->Unit,onBluetooth:()->Unit) {
    GtPanel(accent=true) {
        GtHeading(R.drawable.gt_settings,"Impostazioni","Configura DriveLink",true)
        GtRule()
        GtMenu(R.drawable.gt_bluetooth,"Bluetooth","Impostazioni di sistema",onClick=onBluetooth)
        GtRule()
        GtLine(R.drawable.gt_refresh,"Riconnessione automatica","Da verificare")
        GtRule()
        GtMenu(R.drawable.gt_palette,"Tema",when(mode){"day"->"Giorno";"night"->"Notte";else->"Automatico · Android"},onClick=onTheme)
        GtRule()
        GtMenu(R.drawable.gt_shield,"Privacy","Permessi, dati e utilizzo",onClick={onInfo("privacy")})
        GtRule()
        GtMenu(R.drawable.gt_info,"Informazioni app","Versione ${BuildConfig.VERSION_NAME}",onClick={onInfo("app")})
        GtRule()
        GtMenu(R.drawable.gt_activity,"Diagnostica","Stato sistema e informazioni tecniche",highlight=true,onClick=onDiagnostic)
    }
    SystemPanel(r)
}
@Composable private fun SystemPanel(r:Report?) {
    GtPanel {
        GtHeading(R.drawable.gt_chip,"Stato sistema","Riepilogo diagnostico · sola lettura")
        GtRule()
        GtLine(R.drawable.gt_device,"Modello dispositivo",r?.let{"${it.manufacturer} ${it.model}"} ?: "—")
        GtRule();GtLine(R.drawable.gt_android,"Versione Android",r?.let{"${it.release} · SDK ${it.sdk}"} ?: "—")
        GtRule();GtLine(R.drawable.gt_layers,"ABI",r?.abis?.ifBlank{"Non rilevata"} ?: "—")
        GtRule();GtLine(R.drawable.gt_chip,"RAM rilevata",r?.ramMiB?.let{"$it MiB"} ?: "—")
    }
}
@Composable internal fun DiagnosticsPage(r:Report?,loading:Boolean,copied:Boolean,refresh:()->Unit,request:()->Unit,openBluetooth:()->Unit,probing:MediaCandidate?,results:List<MediaProbeResult>,onProbe:(MediaCandidate)->Unit,onCancel:()->Unit,copy:()->Unit) {
    SystemPanel(r)
    GtPanel {
        GtHeading(R.drawable.gt_bluetooth,"Bluetooth Android","Capacità dichiarate e stato reale")
        GtRule();GtLine(R.drawable.gt_bluetooth,"Classic",r?.let{if(it.classic)"Dichiarata" else "Non dichiarata"} ?: "—")
        GtRule();GtLine(R.drawable.gt_bluetooth,"BLE",r?.let{if(it.le)"Dichiarata" else "Non dichiarata"} ?: "—")
        GtRule();GtLine(R.drawable.gt_settings,"Adapter",r?.adapter?.label ?: "—")
        GtRule();GtLine(R.drawable.gt_devices,"Associati",r?.let{pairedLabel(it.adapter,it.pairedCount)} ?: "—")
        if(r?.adapter==AdapterState.PERMISSION_REQUIRED) GtAction("Consenti accesso Bluetooth",R.drawable.gt_bluetooth,onClick=request)
        GtAction("Apri Bluetooth Android",R.drawable.gt_settings,onClick=openBluetooth)
    }
    GtPanel {
        GtHeading(R.drawable.gt_activity,"Profili smartphone","Capacità OEM non verificate")
        GtRule();GtLine(R.drawable.gt_music,"A2DP uscita locale",r?.audioOutputObserved?.takeIf{it>0}?.let{"$it rilevati"} ?: "Non verificabile")
        GtRule();GtLine(R.drawable.gt_audio,"Headset locale",r?.headsetObserved?.takeIf{it>0}?.let{"$it rilevati"} ?: "Non verificabile")
        listOf("A2DP Sink · Audio","AVRCP Controller · Comandi","HFP Client · Chiamate","PBAP Client · Rubrica").forEach { GtRule();GtLine(R.drawable.gt_bluetooth,it,"Da verificare") }
    }
    GtPanel {
        GtHeading(R.drawable.gt_music,"Servizi multimediali","Candidati visibili nello stack Android")
        GtRule();GtLine(R.drawable.gt_list,"Candidati esportati",r?.media?.size?.toString() ?: "Non verificabile")
        if(r?.mediaPartial==true) Text("Ricerca parziale",fontSize=12.sp)
        r?.media.orEmpty().forEach { Text("${it.packageName}\n${it.className}",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    MediaProbePanel(r,loading,probing,results,onProbe,onCancel)
    GtAction("Aggiorna diagnosi",R.drawable.gt_refresh,enabled=!loading&&probing==null,onClick=refresh)
    GtAction(if(copied)"Report copiato" else "Copia report diagnostico",R.drawable.gt_copy,enabled=r!=null&&!loading&&probing==null,onClick=copy)
    Text("Nessun dato online. Eseguire i test a veicolo fermo.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable private fun MediaProbePanel(r:Report?,loading:Boolean,probing:MediaCandidate?,results:List<MediaProbeResult>,onProbe:(MediaCandidate)->Unit,onCancel:()->Unit) {
    var confirm by remember { mutableStateOf<MediaCandidate?>(null) }
    GtPanel {
        GtHeading(R.drawable.gt_activity,"Test accesso audio","MediaBrowser · test volontario")
        Text("A veicolo fermo. Scegli un servizio: verrà aperta una breve connessione di sola lettura. Nessun comando di riproduzione; il servizio esterno potrebbe avviarsi.",fontSize=12.sp,lineHeight=16.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
        val candidates = r?.legacyMedia.orEmpty()
        if(candidates.isEmpty()) GtEmpty("Nessun candidato verificabile","I servizi esclusivamente Media3 o proprietari non sono provati da questo test.")
        candidates.forEach { candidate ->
            GtRule()
            Text(candidate.packageName,fontSize=13.sp,fontWeight=FontWeight.SemiBold)
            Text(candidate.className,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
            results.lastOrNull { it.candidate==candidate }?.let { result ->
                Text(result.export().substringAfter(": "),fontSize=12.sp,lineHeight=16.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            GtAction(if(probing==candidate)"Verifica in corso…" else "Verifica accesso",R.drawable.gt_activity,enabled=!loading&&probing==null,onClick={confirm=candidate})
        }
        if(probing!=null) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            GtAction("Annulla test",R.drawable.gt_refresh,onClick=onCancel)
        }
        Text("Una sessione accessibile non dimostra l'origine Bluetooth dello smartphone. I risultati sono istantanei, non stati in tempo reale.",fontSize=11.sp,lineHeight=15.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
    confirm?.let { candidate ->
        AlertDialog(onDismissRequest={confirm=null},title={Text("Verifica servizio audio?")},
            text={Text("${candidate.packageName}\nIl test apre il servizio e legge solo la presenza di metadati/stato e azioni dichiarate, senza inviare comandi. Prosegui solo a veicolo fermo.",modifier=Modifier.verticalScroll(rememberScrollState()))},
            confirmButton={TextButton(onClick={confirm=null;onProbe(candidate)},enabled=!loading&&probing==null&&candidate in r?.legacyMedia.orEmpty()){Text("Verifica")}},
            dismissButton={TextButton(onClick={confirm=null}){Text("Annulla")}})
    }
}
