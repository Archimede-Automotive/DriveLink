# Changelog
## 0.2.1 — Media access diagnostic gate (candidate)
- Test volontario MediaBrowser legacy, snapshot di accessibilità, presenza dati e azioni dichiarate.
- Timeout/annullamento, nessun comando o permesso aggiuntivo; layout GT preservato.
- CI e hardware da verificare.
## 0.2.0 — Smart Bluetooth Connection (candidate)
- Design 0.1.2 congelato su approvazione utente; osservazione positiva profili locali A2DP uscita / headset, aggiornamenti foreground.
- Nessuna inferenza su profili OEM o connessioni non osservate; pairing via Android, nessun reconnect automatico.
- Build, firma e hardware da verificare.
## 0.1.2 — GT Premium B refinement (candidate)
- Rifiniture visive comuni, dock continuo, logo, icone, bordi e densità. Nessuna nuova capacità Bluetooth.
- Build/firma/release v0.1.2 verificati (48144251120); grafica Samsung approvata dall’utente.
## 0.1.1 — GT Premium B (candidate)
- Four native Compose sections, custom vector icons and GT gradients, compact diagnostics, theme selector.
- Real local paired list under existing permission; no connection inference, no media/phone access claims.
- Build e signed prerelease v0.1.1 verificati, run 48135213026; screenshot fisici ricevuti, rifiniture necessarie.
## Unreleased — 2026-12-08
Studio iniziale, audit mirato dell'ecosistema, proposta architettura, compatibilità, privacy, test e design. Nessun codice Android, build, firma o APK. Mockup da approvare.

- Ambito hardware ristretto alla Hizpo QS8 8/128 e Galaxy S25 FE su richiesta utente; rimosso il precedente target secondario dai requisiti e test. Nessun cambio runtime.

- Eliminata la Home interna dalla specifica UX su richiesta utente; avvio diretto gestione Bluetooth, proposta quattro sezioni. Mockup con Home superati.

## 0.1.0 — Diagnostic foundation (development)
Prima schermata tecnica, report locale, unit test e workflow di build/firma. Release v0.1.0 firmata verificata, CI 48111610060 attempt 2 success. Nessuna Home o funzionalità Bluetooth controllata.
