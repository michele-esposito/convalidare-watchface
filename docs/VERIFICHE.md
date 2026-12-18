# Verifiche e limiti della prima release

Release del progetto: v0.3.0. App Android/Wear OS: 0.3-test (versionCode 3). Quadrante WFF: 0.2-test (versionCode 2).

## Verifiche software

- Compilazione dei tre APK con Android Gradle Plugin 8.7.3, SDK 35 e JDK 17.
- Quattro test JVM: categorie e filtri notifiche, rifiuto del vecchio payload non valido, validazione Wear OS di tutti i sei stati acceso/spento delle tre sorgenti LED.
- Android Lint sulla variante Watch senza errori; restano avvisi su versioni librerie, configurazione backup e localizzazione italiana.
- Documento XML verificato contro la specifica ufficiale WFF versione 1 con Xerces XSD 1.1.
- Firme APK controllate con apksigner.

## Prova su dispositivo

Su Galaxy Watch6 Classic 47 mm SM-R960 sono stati installati quadrante e app. Durante la sessione di prova l'utente ha confermato:

- visualizzazione del quadrante;
- accensione individuale di rosso, giallo e verde tramite simulazione;
- corretto funzionamento di una notifica reale dopo la configurazione di Galaxy Wearable.

Il listener locale è stato autorizzato e il processo dell'app è rimasto attivo dopo la correzione del crash nei dati delle complicazioni.

## Limiti

Questa è una build di prova, non una certificazione per ogni versione firmware o applicazione. Non sono stati verificati sistematicamente tutti i modelli, ogni app di messaggistica, ogni tipo di chiamata o la durata della batteria.

La classificazione dipende da Notification.category. Un messaggio può risultare tra le altre notifiche se l'app non fornisce la categoria prevista. I LED seguono le notifiche presenti, non uno stato universale letto/non letto.

Gli aggiornamenti delle complicazioni dipendono da Wear OS e possono essere differiti. Le telefonate molto brevi potrebbero terminare prima dell'aggiornamento; la schermata di chiamata può coprire il quadrante. Lo stato remoto del telefono può restare l'ultimo noto se il collegamento è interrotto.

Il debug wireless è richiesto per installare gli APK dal PC, non per usarli quotidianamente. Gli aggiornamenti devono mantenere la stessa firma della precedente installazione.
