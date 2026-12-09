# DriveLink — Smart Bluetooth & Phone Hub
Native Android Bluetooth and phone integration hub for automotive head units. Smart media controls, hands-free calls, contacts, automatic reconnection and seamless DriveHome integration.

Archimede Projects / FordFiesta. Obiettivi condizionati alla compatibilità reale; app autonoma, nessuna duplicazione di DriveWave/DriveNav/DriveRoad/OBD. Prima prerelease diagnostica v0.1.0 pubblicata; 0.1.1 candidato GT Premium B.
- [Contesto](PROJECT_CONTEXT.md) · [Roadmap](ROADMAP.md) · [Changelog](CHANGELOG.md)
- [Architettura](docs/ARCHITECTURE.md) · [Bluetooth](docs/BLUETOOTH_COMPATIBILITY.md) · [Hardware](docs/HARDWARE_MATRIX.md)
- [DriveHome](docs/DRIVEHOME_INTEGRATION.md) · [Test](docs/TEST_PLAN.md) · [Privacy](docs/PRIVACY.md) · [Design](docs/design/FIESTA_NIGHT_COCKPIT.md)

## 0.1.0 — Diagnostic foundation (development)
[Releases](https://github.com/Archimede-Automotive/DriveLink/releases) · [Firma](docs/signing.md). Solo diagnostica Bluetooth e report; nessuna Home. CI e firma permanente v0.1.0 verificate.

## 0.1.1 — GT Premium B
Interfaccia nativa approvata, quattro sezioni, diagnostica e temi. Elenco associati locale, nessuna conferma di connessione attiva; profili media/telefono non verificati. Verificare CI e asset prima di installare; collaudo grafico e QS8 pendenti.

## 0.1.2 — GT Premium B refinement
Correzioni visive sulla base dei quattro screenshot reali. Funzioni, privacy e firma invariate. Verificare CI, release e screenshot prima di dichiarare completato il collaudo.

## 0.2.0 — Smart Bluetooth Connection
Candidato: connessioni osservabili nei profili Android locali e aggiornamento foreground, design 0.1.2 approvato. Profili smartphone riceventi e QS8 non ancora verificati. Nessun nuovo permesso; pairing gestito da Android. Verificare CI e asset.

## 0.2.1 — Media access diagnostic gate
In Impostazioni → Diagnostica, scegliere e confermare un MediaBrowser legacy visibile per verificare accesso in sola lettura. Nessun controllo di riproduzione; origine smartphone non ancora verificata. Candidato, verificare CI e release.
