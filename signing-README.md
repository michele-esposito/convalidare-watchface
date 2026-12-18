# Firma degli APK

Le chiavi con cui sono firmati gli APK distribuiti non sono pubblicate nel repository né negli archivi sorgenti.

Una build locale usa la normale firma debug Android. Le due varianti phone e wear devono essere compilate con la stessa chiave per comunicare tramite Data Layer. Una build fatta sullo stesso computer usa normalmente la stessa chiave debug per entrambe.

Un APK ricompilato con una chiave diversa non aggiorna quello della release: per passare alla propria build è necessario disinstallare la precedente app, perdendone le impostazioni. Conservare privatamente la propria chiave per gli aggiornamenti successivi.

Gli APK di questa prima release sono build di prova (debuggable), non applicazioni pubblicate sul Play Store. I parametri diagnostici ADB sono abilitati solo nelle build debuggable.
