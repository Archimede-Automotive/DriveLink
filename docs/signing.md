# Firma permanente — DriveLink
Prima release richiede una chiave dedicata. Non usare chiavi delle altre app. Non committare keystore, Base64 o password; non inviarli in chat. Conservare backup cifrato privato.
Aprire un Codespace DriveLink e nel terminale privato eseguire (solo se non esiste già la chiave):

```bash
umask 077
mkdir -p "$HOME/.drivelink-signing"
keytool -genkeypair -keystore "$HOME/.drivelink-signing/drivelink.p12" -storetype PKCS12 -alias drivelink -keyalg RSA -keysize 4096 -validity 10950 -dname "CN=DriveLink, O=Archimede Projects"
keytool -list -v -keystore "$HOME/.drivelink-signing/drivelink.p12" -alias drivelink
```

Settings > Secrets and variables > Actions: creare DRIVELINK_KEYSTORE_BASE64 (Base64 del file, usare `base64 -w0 "$HOME/.drivelink-signing/drivelink.p12"` nel terminale privato), DRIVELINK_STORE_PASSWORD e DRIVELINK_KEY_PASSWORD (stessa password PKCS12); variable DRIVELINK_CERT_SHA256 (impronta pubblica SHA256, minuscola senza due punti). Se gh secret set autorizzato: pipe diretta dal terminale, altrimenti UI. Dopo configurazione Actions > Android CI > Run workflow > publish=true su main. Verificare CI, certificato, asset e checksum. Non rigenerare mai la chiave per aggiornamenti. L'impronta pubblica sarà fissata nel codice workflow dopo verifica iniziale. Non installare unsigned artifact.
