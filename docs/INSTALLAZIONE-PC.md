# Installazione da PC Windows

Questa procedura installa il quadrante CONVALIDARE e l'app che ne gestisce le spie su Galaxy Watch. È stata provata su Galaxy Watch6 Classic SM-R960.

## 1. Scarica ed estrai il pacchetto

Dalla [release v0.3.0](https://github.com/michele-esposito/convalidare-watchface/releases/tag/v0.3.0) scarica **Convalidare-v0.3-PC-Windows.zip**, clic destro → **Estrai tutto**. Apri la cartella estratta `Convalidare-installazione`.

Devono essere presenti `Installa-Orologio.ps1`, i tre APK, `GUIDA-PC.md` e la sottocartella `platform-tools`. Non eseguire lo script direttamente dentro lo ZIP. Android Studio non è necessario.

## 2. Prepara il Watch

1. Apri **Impostazioni → Informazioni sull'orologio → Informazioni software**.
2. Tocca **Versione software** cinque volte, fino all'attivazione della modalità sviluppatore.
3. Torna in **Impostazioni → Opzioni sviluppatore**.
4. Attiva **Debug ADB**, se presente, e **Debug wireless**.
5. Collega PC e Watch alla stessa rete Wi-Fi, preferibilmente una rete privata non ospiti. Indossa l'orologio oppure tieni la schermata accesa durante abbinamento e installazione.

Se il Watch disattiva il Wi-Fi quando è collegato al telefono, spegni temporaneamente il Bluetooth del telefono e riconnetti il Watch al Wi-Fi. Puoi tenerlo sul caricatore e disattivare temporaneamente il risparmio energetico.

## 3. Avvia l'installazione guidata

Nella cartella estratta, scrivi `powershell` nella barra degli indirizzi di Esplora file e premi Invio. Esegui:

```powershell
powershell.exe -NoProfile -File .\Installa-Orologio.ps1
```

Sul Watch apri **Debug wireless → Abbina nuovo dispositivo**. Lo script prova a rilevare automaticamente l'indirizzo di abbinamento; controlla che corrisponda al Watch. Inserisci il codice a sei cifre mostrato dall'orologio senza chiudere quella schermata.

Dopo l'abbinamento torna alla pagina principale **Debug wireless**. Lo script chiede l'indirizzo di connessione e propone quello rilevato quando disponibile.

**Le due porte sono diverse:**

| Schermata del Watch | Uso |
| --- | --- |
| Abbina nuovo dispositivo | `adb pair` + codice a sei cifre |
| Pagina principale Debug wireless | `adb connect` |

Non riutilizzare automaticamente il numero della prima porta per il secondo passaggio. IP, porte e codice possono cambiare dopo una riconnessione.

Lo script controlla che il dispositivo sia un Watch, installa i due APK destinati all'orologio e apre **Convalidare · Test LED**. Se il PC era già abbinato, puoi saltare il nuovo abbinamento come indicato dallo script.

Se PowerShell blocca lo script per i criteri locali, usa i comandi manuali sotto. Non è necessario modificare permanentemente i criteri di sistema.

## 4. Seleziona il quadrante

Torna all'ora, tieni premuto il quadrante attuale, tocca **Aggiungi quadrante** e seleziona **CONVALIDARE**. Le tre spie sono collegate automaticamente alle sorgenti corrette; non occorre scegliere le complicazioni.

Apri **Convalidare · Test LED**. Premi **Prova ROSSO** e torna al quadrante: la simulazione dura 30 secondi. Ripeti per giallo e verde. **Termina prova** ripristina subito i dati reali. Queste prove confermano le spie, non i permessi notifiche.

## 5. Autorizza le notifiche locali

Nell'app sul Watch lascia disattivato **Usa notifiche del telefono**. Premi **Apri accesso notifiche**, abilita **Convalidare · Accesso notifiche** se disponibile e poi **Ricollega e aggiorna**.

Devono comparire entrambe le condizioni:

- **Accesso locale: CONCESSO**.
- **Listener locale: COLLEGATO**.

Se il firmware non mostra la pagina del permesso, puoi concederlo esplicitamente dal PC. Usa l'indirizzo di connessione del tuo Watch al posto di `192.168.1.50:PORTA_CONNESSIONE`:

```powershell
.\platform-tools\adb.exe -s 192.168.1.50:PORTA_CONNESSIONE shell cmd notification allow_listener it.convalidare.bridge/it.convalidare.bridge.NotificationProbe
```

Il permesso consente tecnicamente accesso alle notifiche; il codice del progetto usa solo i metadati descritti in [PRIVACY.md](https://github.com/michele-esposito/convalidare-watchface/blob/main/docs/PRIVACY.md).

## 6. Prova un messaggio reale

Riattiva il Bluetooth del telefono e verifica che **Galaxy Wearable** mostri il Watch connesso. Sul telefono apri **Galaxy Wearable → Impostazioni orologio → Notifiche → Notifiche applicazioni**, poi abilita **WhatsApp** e/o **Messaggi**. Se necessario, abilita anche **Mostra avvisi con smartphone in uso** o **Mostra sempre su entrambi**.

Indossa il Watch, blocca il telefono e fatti inviare un messaggio. Prima verifica che arrivi la normale notifica sul Watch, poi controlla il rosso. Il giallo può restare acceso insieme al rosso se ci sono anche altre notifiche.

Elimina la notifica per verificare lo spegnimento del rosso. Leggere il messaggio produce lo stesso effetto soltanto se l'app rimuove anche la notifica. Per il verde prova una chiamata reale: il riconoscimento dipende dalla notifica pubblicata dal sistema o dall'app e la schermata della telefonata può coprire il quadrante.

Se il messaggio compare sul Watch ma non viene rilevato, configura l'app telefono come indicato in [NOTIFICHE.md](https://github.com/michele-esposito/convalidare-watchface/blob/main/docs/NOTIFICHE.md).

## 7. Disattiva il debug

Al termine, sul Watch apri **Impostazioni → Opzioni sviluppatore** e spegni **Debug wireless** e **Debug ADB**, se presente. Quadrante e LED continuano a funzionare. Per aggiornare in futuro gli APK, riattiva il debug e riconnetti il PC.

## Installazione manuale

Da PowerShell, nella cartella estratta:

```powershell
.\platform-tools\adb.exe start-server
.\platform-tools\adb.exe pair 192.168.1.50:PORTA_ABBINAMENTO CODICE_6_CIFRE
.\platform-tools\adb.exe connect 192.168.1.50:PORTA_CONNESSIONE
.\platform-tools\adb.exe -s 192.168.1.50:PORTA_CONNESSIONE install -r .\Convalidare-Test-LED.apk
.\platform-tools\adb.exe -s 192.168.1.50:PORTA_CONNESSIONE install -r .\Convalidare-Quadrante.apk
```

Gli indirizzi sono esempi da sostituire, non vanno copiati così. `Convalidare-Telefono.apk` si installa eventualmente sullo smartphone, non sul Watch.

## Problemi frequenti

| Problema | Controllo |
| --- | --- |
| `protocol fault (couldn't read status message)` durante `pair` | Controlla che la porta sia quella di **Abbina nuovo dispositivo**, non quella di connessione. Riapri la schermata per un codice attuale. |
| Watch non raggiungibile | Stessa rete, Wi-Fi effettivamente connesso, rete non isolata/ospiti, indirizzo corrente. Se necessario disattiva temporaneamente il Bluetooth del telefono. |
| Tutti i LED spenti | Verifica che la prova non sia scaduta, che il listener sia collegato e che la sorgente telefono sia spenta se non configurata. |
| LED resta acceso | Controlla le notifiche ancora presenti della stessa categoria; più messaggi mantengono acceso il medesimo LED. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | L'app installata ha una firma diversa. Vedi la nota sulle firme prima di disinstallarla: la disinstallazione elimina le impostazioni. |
| In modalità sempre accesa il LED è poco luminoso | È attenuato intenzionalmente. Risveglia lo schermo per la luminosità normale. |

Per revocare il permesso locale, usa la pagina Accesso notifiche o sostituisci `allow_listener` con `disallow_listener` nel comando sopra. Per rimuovere il quadrante selezionane prima un altro, poi disinstallalo insieme all'app Test LED.

## Riferimenti ufficiali

- [Samsung: collegamento del Watch e opzioni sviluppatore](https://developer.samsung.com/health/sensor/guide/connect-watch.html)
- [Android: debug Wear OS via Wi-Fi](https://developer.android.com/training/wearables/get-started/debug-wifi)
- [Samsung: notifiche sul Galaxy Watch](https://www.samsung.com/it/support/mobile-devices/manage-notifications-on-galaxy-watch/)
- [Samsung: problemi di connessione Wi-Fi](https://www.samsung.com/uk/support/mobile-devices/galaxy-watch-cannot-connect-to-wifi/)
