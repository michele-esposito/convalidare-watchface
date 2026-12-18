# CONVALIDARE

Quadrante per Samsung Galaxy Watch ispirato al display di una validatrice: LCD verde, caratteri a matrice e tre spie luminose associate alle notifiche.

![Anteprima del quadrante](anteprima-quadrante.png)

**[Scarica software e pacchetto PC Windows](https://github.com/michele-esposito/convalidare-watchface/releases/tag/v0.3.0)** · **[Installazione guidata da PC](docs/INSTALLAZIONE-PC.md)**

## Funzionamento

| LED | Evento rilevato |
| --- | --- |
| Rosso | Messaggi ed email, comprese le notifiche SMS/WhatsApp quando esposte dal sistema con la categoria appropriata |
| Verde | Chiamate e chiamate perse che pubblicano una notifica riconoscibile |
| Giallo | Altre notifiche |

Le spie sono già collegate alle rispettive sorgenti: non occorre personalizzare le complicazioni. Più colori possono essere accesi contemporaneamente. In modalità sempre accesa sono attenuati.

Una spia si spegne quando non rimangono notifiche di quella categoria. Leggere un messaggio la spegne soltanto se l'app rimuove anche la notifica; è possibile eliminare la notifica manualmente. Gli aggiornamenti possono richiedere qualche secondo. Le chiamate di sistema possono coprire il quadrante.

## Download e installazione

Nella [release v0.3.0](https://github.com/michele-esposito/convalidare-watchface/releases/tag/v0.3.0) trovi:

- **Convalidare-v0.3-PC-Windows.zip**: APK, ADB, installazione guidata PowerShell e procedura completa. È il pacchetto consigliato per Windows.
- **Convalidare-Quadrante.apk**: quadrante WFF 1, versione 0.2-test, da installare sul Watch.
- **Convalidare-Test-LED.apk**: app Wear OS, versione 0.3-test, da installare sul Watch.
- **Convalidare-Telefono.apk**: collegamento opzionale per smartphone Android, versione 0.3-test.
- **SHA256SUMS.txt**: impronte degli APK e degli archivi.

Il progetto è stato provato su **Galaxy Watch6 Classic 47 mm, SM-R960**: quadrante, tre prove colore, accesso notifiche locale e ricezione reale di un messaggio confermati durante la prova sul dispositivo. Altri modelli compatibili richiedono una verifica dedicata. Il quadrante richiede Wear OS 4 o successivo; l'app telefono richiede Android 9 o successivo e Google Play Services per il collegamento al Watch.

Questi APK sono build di prova installabili tramite ADB, non app pubblicate sul Play Store. L'installazione dal PC richiede il debug wireless sul Watch; al termine può essere disattivato. [Procedura dettagliata](docs/INSTALLAZIONE-PC.md).

## Diagnostica

L'app distingue **Accesso locale CONCESSO** da **Listener locale COLLEGATO**. Le prove rosso/giallo/verde durano 30 secondi e verificano il collegamento app-quadrante, non la ricezione di notifiche reali. Con **Termina prova** si torna subito ai dati reali.

Usare inizialmente la sorgente locale, lasciando spento **Usa notifiche del telefono**. Se il firmware non espone le notifiche specchiate, installare anche l'app telefono e configurare il collegamento: [notifiche e risoluzione problemi](docs/NOTIFICHE.md).

## Sorgenti e build

- `watchface/`: pacchetto WFF senza codice, `it.convalidare.watchface`.
- `bridge/`: varianti `phone` e `wear`, stesso applicationId `it.convalidare.bridge`, listener notifiche e tre sorgenti complicazione.
- `scripts/`: installazione da PC e creazione del pacchetto Windows.
- `docs/`: procedure, privacy e verifiche.
- `artwork/`, `tools/`: texture e strumenti per rigenerare font e risorse.

Aprire il progetto in Android Studio oppure usare **JDK 17**, SDK Platform 35 e Build Tools 35.0.0. Il wrapper usa Gradle 8.9 e Android Gradle Plugin 8.7.3. Configurare il percorso dell'SDK con Android Studio, `ANDROID_HOME` o un `local.properties` personale.

```powershell
.\gradlew.bat assembleDebug :bridge:testPhoneDebugUnitTest :bridge:lintPhoneDebug :bridge:lintWearDebug
```

Su Linux/macOS usare `./gradlew`. Gli APK vengono generati in `watchface/build/outputs/apk/debug/` e `bridge/build/outputs/apk/{phone,wear}/debug/`.

Le chiavi della distribuzione non sono incluse nel repository. Le build locali usano la propria firma debug Android: [firma e aggiornamenti](signing-README.md). Non possono aggiornare direttamente un APK firmato con una chiave diversa.

Il font Convalidare Matrix è originale e incluso. Per rigenerarlo: `npm install`, poi `node tools/generate-font.cjs`. Per esportare le immagini: `java tools/ProductionAssets.java` dalla radice del progetto.

## Privacy e limiti

Il codice usa pacchetto, categoria e presenza delle notifiche, senza leggere titoli, contenuti, mittenti o codici. Il permesso Android di accesso notifiche è comunque ampio. Il registro conserva al massimo 12 eventi di metadati. Il collegamento opzionale sincronizza solo tre conteggi, stato e orario tramite Google Play Services. Nessun server del progetto. [Dettagli](docs/PRIVACY.md).

Le spie indicano notifiche presenti, non uno stato universale letto/non letto nelle app. La classificazione dipende dai metadati forniti dalle app e dal firmware. Lo stato del telefono può restare l'ultimo noto se il collegamento è interrotto. [Verifiche e limiti](docs/VERIFICHE.md).

## Licenze

Codice e font originale: [MIT](LICENSE). Texture del progetto incluse. ADB è distribuito nel pacchetto Windows con il relativo `NOTICE.txt`; non è necessario compilarlo per usare il progetto. Il progetto non è affiliato a Samsung, Google o WhatsApp.
