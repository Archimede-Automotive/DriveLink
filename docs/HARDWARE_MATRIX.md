# Hardware matrix — 2026-12-08
| Target | Evidenza | SDK/ABI | A2DP/AVRCP/HFP/PBAP accessibili |
|---|---|---|---|
| Hizpo QS8 8/128 verticale | configurazione utente, altre Hizpo non identificano esemplare | ignoto | tutti da verificare |
| Galaxy S25 FE | Samsung dichiara Bluetooth 5.4 | da rilevare | sorgente telefono da collaudare |
https://www.samsung.com/it/smartphones/galaxy-s/galaxy-s25-fe-icyblue-256gb-sm-s731blbgeue/
Diagnostica in app: Build.MODEL/MANUFACTURER/SDK_INT/SUPPORTED_ABIS, RAM classe, densità/risoluzione, feature BT/BLE, adapter presence, permessi; elenco paired solo con consenso, verificare servizio pubblico con package visibility mirata, bind solo con consenso e senza comandi. OEM app scelta utente, capacità per funzione con fonte e stato. ADB opzionale: getprop ro.build.version.sdk, ro.product.cpu.abilist; dumpsys bluetooth_manager, media_session, audio (filtrare localmente nomi/MAC/contatti, non caricare dump grezzi); firmware/MCU da schermata impostazioni. Nessun change settings. Prove a veicolo fermo: BT originale, riproduzione, chiamata, import contatti, sleep/wake, volume, coesistenza OBD; distinguere capacità OEM e accessibilità DriveLink. MinSdk26 provvisorio.

QS8 è l'unico target autoradio; Galaxy S25 FE è lo smartphone di riferimento. Nessun requisito di compatibilità con altre autoradio.
