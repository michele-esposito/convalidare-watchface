# Collegamento e gestione delle notifiche

## Sorgente locale: prima scelta

Sul Watch apri **Convalidare · Test LED**. Lascia spento **Usa notifiche del telefono**, autorizza l'accesso e premi **Ricollega e aggiorna**. Verifica sia **CONCESSO** sia **COLLEGATO**.

Il LED rosso richiede notifiche categorizzate `msg` o `email`; il verde `call` o `missed_call`; il giallo comprende le altre notifiche. Le categorie sono decise dalle app: una notifica social generica può quindi apparire gialla. Riepiloghi di gruppo, notifiche dell'app stessa e servizi persistenti non pertinenti sono esclusi.

Per le notifiche provenienti dal telefono, abilita WhatsApp/Messaggi in Galaxy Wearable e verifica il normale arrivo sul Watch. La modalità Non disturbare, le impostazioni del telefono, l'orologio non indossato e il firmware possono influire sulla consegna.

La prova dei colori è simulata: conferma il percorso app → complicazioni → quadrante. Dopo 30 secondi torna ai dati reali; **Termina prova** lo fa subito.

## Sorgente telefono: alternativa

Se il Watch visualizza una notifica ma il listener locale non la riceve:

1. Installa **Convalidare-Telefono.apk** sul telefono associato al Watch.
2. Apri l'app sul telefono, premi **Apri accesso notifiche**, autorizza Convalidare e premi **Ricollega e aggiorna**.
3. Verifica sul telefono accesso **CONCESSO** e listener **COLLEGATO**.
4. Sul Watch attiva **Usa notifiche del telefono**, poi premi **Ricollega e aggiorna**.
5. Controlla che il registro indichi uno stato ricevuto dal telefono, con orario recente. Prova l'arrivo e la rimozione di una notifica.

Il telefono e il Watch devono usare l'app con lo stesso applicationId e la stessa firma. Gli APK della medesima release soddisfano questo requisito. Il trasporto è il Data Layer di Google Play Services: il messaggio Stato inviato indica che il trasporto ha accettato i dati, non che il quadrante li abbia già mostrati.

Le prove colore avviate sul telefono simulano soltanto la sua anteprima; per verificare il quadrante avvia le prove nell'app sul Watch. Non occorre il debug wireless per il funzionamento quotidiano.

## Quando si spengono le spie

Ogni spia rimane accesa finché è presente almeno una notifica della sua categoria. Leggere un messaggio è sufficiente soltanto se l'app rimuove anche la notifica; cancellarla manualmente dal dispositivo sorgente rimuove il relativo contributo al conteggio. Le spie possono accendersi insieme. Lo spegnimento può richiedere qualche secondo.

Con sorgente telefono scollegata, l'ultimo stato può restare visualizzato. Controlla l'orario nell'app e risincronizza. Il verde dipende da notifiche di chiamata disponibili, non dall'accesso diretto alla linea telefonica.
