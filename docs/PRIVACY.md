# Privacy

Convalidare è un progetto locale per quadrante e notifiche. Non richiede un account del progetto e non ha un server proprio.

## Accesso alle notifiche

Il permesso Android di accesso notifiche è tecnicamente ampio e va concesso consapevolmente. Il codice di questo progetto usa solo:

- pacchetto dell'app che pubblica la notifica;
- categoria della notifica;
- flag di riepilogo/persistenza e presenza nell'elenco attivo;
- conteggi aggregati e orari degli aggiornamenti.

Il codice non legge né memorizza titoli, corpi dei messaggi, mittenti, numeri telefonici o codici di autenticazione. Non richiede accesso SMS, contatti, microfono, posizione o registro chiamate.

Il registro locale conserva al massimo 12 righe di metadati. Il pulsante Cancella registro locale lo elimina. Preferenze e conteggi sono salvati nel contenitore privato dell'app; la configurazione disabilita backup e trasferimento dei dati dell'app.

## Collegamento opzionale telefono–Watch

Vengono condivisi solo tre conteggi, stato del listener e timestamp. Il trasporto è il Data Layer Wear OS gestito da Google Play Services, soggetto alle condizioni del servizio Google e alle impostazioni dei dispositivi. Nessun contenuto delle notifiche è inviato dal codice del progetto.

Gli APK della release sono build di prova debuggable. Conservare il debug ADB attivo e autorizzare un PC permette a quel PC attività diagnostiche: spegnere Debug wireless e Debug ADB al termine dell'installazione. Questo non disattiva il quadrante o l'accesso notifiche già concesso.

## Revoca e rimozione

Revocare Convalidare dalla pagina Accesso notifiche del dispositivo. Per il Watch è disponibile anche il comando ADB `cmd notification disallow_listener it.convalidare.bridge/it.convalidare.bridge.NotificationProbe`.

Disinstallare l'app su entrambi i dispositivi rimuove le preferenze e il registro locali. Se si disinstalla il quadrante, selezionarne prima un altro.
