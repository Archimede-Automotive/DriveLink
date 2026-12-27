# Roadmap condizionata ai gate
- 0.0 — audit e mockup; approvazione grafica e congelamento reference.
- 0.1.0 — Bluetooth Diagnostic & Hardware Foundation: inventario SDK/ABI, stack e servizi visibili, permessi, export anonimizzato, test fisico QS8 + Galaxy S25 FE.
- 0.2.0 — Smart Bluetooth Connection: pairing pubblico o OEM, stato e priorità solo se controllabili.
- 0.3.0 — Bluetooth Media Player: servizio media realmente accessibile, metadata e comandi provati.
- 0.4.0 — Hands-Free Phone: HFP/OEM verificato; altrimenti apertura dialer nativo.
- 0.5.0 — Contacts & Favorites: PBAP o fonte autorizzata; consenso, revoca e cancellazione.
- 0.6.0 — DriveHome Integration: contratto autenticato v1, integrazione sorella solo previa autorizzazione.
- 0.7.0 — Reconnection & Audio Management: cold boot/sleep/wake, audio focus, chiamate e navigazione.
- 0.8.0 — Fiesta Night Cockpit Refinement: confronto screenshot reale/reference approvato.
- 0.9.0 — Automotive Optimization: RAM/CPU, lifecycle, comandi grandi.
- 1.0.0 — Stable: CI + hardware verificati, limiti espliciti.
Ogni gate può ridurre o rinviare scope; non fabbricare funzioni. Companion telefono opzionale solo come progetto separato e approvato.

Unico target autoradio: Hizpo QS8 8/128; nessun gate per altri modelli.

- 0.1.1 — GT Premium B UI, mockup approvato; collaudo visivo prima di ulteriori funzioni. Nomi associati locali, nessuna connessione dedotta. Nessun nuovo permesso.

## 0.2.0 — Smart Bluetooth Connection, prima tappa (2026-12-08)
Utente approva esplicitamente grafica 0.1.2 su Samsung: freeze layout B, palette, header, dock e quattro sezioni. Rifiniture residuali dopo QS8. Sorgente 0.2.0 candidato: osservazioni positive per A2DP uscita e HEADSET locali via API pubbliche getProfileConnectionState/getProfileProxy/getConnectedDevices, timeout e chiusura proxy anche se callback tardiva. Nessun risultato negativo dedotto da lista vuota; associazione distinta, punto verde solo prova positiva. Refresh su resume, pulsante e broadcast Bluetooth in foreground (payload ignorato, solo nuovo rilevamento, debounce 250ms); report cancellato alla pausa. Nessun pairing forzato, reconnect automatico o controllo profili riceventi, nessun nuovo permesso, nessun dato sensibile esportato o persistito. A2DP Sink, AVRCP Controller, HFP Client, PBAP ancora non verificati: QS8 e report fisico necessari. Non modifica DriveHome o stile congelato, eccetto stato dati reale. CI, release e collaudo 0.2.0 da verificare.

## 0.2.1 — Media access diagnostic gate (2026-12-09)
Utente autorizza prosecuzione. 0.2.0 ha prova positiva profili locali sul Samsung e aggiornamento al ritorno da impostazioni Android; refresh in primo piano e QS8 non provati. Nuova tappa prima di 0.3.0: test MediaBrowser legacy esplicitamente selezionato e confermato in Impostazioni/Diagnostica, revalidazione exported/enabled, timeout 5 s, annullamento e disconnessione su uscita/pausa; nessun comando, subscription, focus, titolo/artista, token persistito o permesso nuovo. Lettura presenza metadati/stato e bit azioni dichiarate; esito positivo non certifica audio smartphone né comando funzionante. Report include snapshot volontari e componenti, no contenuto media. Test solo a veicolo fermo; il servizio esterno può avviarsi in seguito al bind. Nessuna prova per servizi Media3-only o API proprietarie. Design congelato salvo nuova sottosezione diagnostica riusando componenti GT; nessun cambio nelle quattro schermate principali. Connessione/disconnessione diretta non implementata: documentazione Android recente prevede API con requisiti SDK/privilegi/Companion Device, da valutare su QS8; baseline compile35 mantenuta. Nessun root, reflection, DriveHome change. CI, release e collaudo da verificare.

## Gate di sospensione — 2026-12-09
0.2.1 pubblicata, CI verde (48245346692); installazione/collaudo non confermati. PAUSA sviluppo funzionale per decisione utente fino a disponibilità QS8 e diagnosi reale. Conservare grafica B approvata. Nessuna 0.3.0 prima di verifica servizio OEM/media e origine audio; nessuna promessa compatibilità HFP/PBAP/connessione diretta. Vedi PROJECT_CONTEXT.md per procedura ripresa.

## 0.2.3 — conditional generic Android support (2026-12-27)
User requests implementation. Explicit foreground legacy media selection and advertised transport actions, Android dialer fallback; no new permissions. Not 0.3.0: NWD G5 OEM service and actual smartphone routing remain unverified. No automatic reconnect, PBAP, proprietary HFP or DriveHome changes before evidence. NWD G5 4/64 API33 now primary hardware reference; earlier QS8-only line historical.
