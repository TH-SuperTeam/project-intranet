# Säkerhet och autentisering

## Behörighetsändringar under pågående session

### Nuvarande implementation

Frontend lagrar den inloggade användarens information i AuthContext.
Användarens roll, användartyp och status hämtas från backend vid
inloggning och när sessionen återställs vid omladdning av applikationen.

Backend hämtar däremot användarens aktuella status och behörigheter
från databasen vid varje autentiserat API-anrop genom
JwtAuthenticationFilter.

### Ändrad roll eller användartyp

Om en administratör ändrar en användares roll eller användartyp
under en pågående session:

- Backend tillämpar de nya behörigheterna vid nästa autentiserade API-anrop.
- Frontend kan fortfarande visa funktioner baserade på tidigare behörigheter.
- API-anrop som användaren inte längre har behörighet till nekas med HTTP 403.
- Vid omladdning av applikationen hämtas aktuella användaruppgifter.

### Ändrad kontostatus

Om en användares konto får en annan status än ACTIVE:

- Backend godkänner inte längre användarens autentisering.
- Nästa skyddade API-anrop via apiFetch resulterar i HTTP 401.
- Frontend tar bort sessionens JWT, återställer autentiseringsstate
  och tömmer TanStack Query-cachen.
- Användaren loggas därmed ut.

### Känd begränsning

Frontend synkroniserar inte användarens behörigheter kontinuerligt
under en pågående session. Tidigare behörigheter och cachad information
kan därför tillfälligt finnas kvar i gränssnittet.

Frontendens behörighetskontroller är ett komplement till backendens
säkerhetskontroller och ska inte betraktas som ett självständigt
säkerhetsskydd.

### Möjliga framtida förbättringar

- Regelbunden uppdatering av den inloggade användarens information.
- Uppdatering av användaruppgifter när webbläsarfönstret återfår fokus.
- Förnyad behörighetskontroll vid HTTP 403.
- Invalidering av relevant cache vid förändrade behörigheter.

---

## Lösenordsåterställning

### Nuvarande implementation

Lösenordsåterställningen är implementerad som ett simulerat
flöde för utveckling och demonstration inom skolprojektet.

Återställningstokens genereras slumpmässigt, lagras hashade
i databasen, har en begränsad giltighetstid och kan endast
användas en gång.

Eftersom systemet saknar integration för e-postleverans
skrivs återställningslänken ut i backendens loggar när
loggningen är aktiverad.

### Säkerhetsrisk

En återställningstoken är en känslig autentiseringsuppgift.
En person med tillgång till loggarna kan använda en giltig
återställningslänk för att byta lösenord på en annan
användares konto.

Detta innebär en risk för obehörig åtkomst till användarkonton.

Loggning av återställningslänkar ska därför endast
aktiveras i en kontrollerad utvecklingsmiljö.

### Säkerhetsåtgärd

Loggningen styrs genom konfigurationsparametern
`password-reset.log-reset-link`, som är avstängd som standard.

För lokal utveckling och demonstration kan loggningen
aktiveras genom följande konfiguration:

```properties
password-reset.log-reset-link=true
```

Denna inställning får inte aktiveras i en produktionsmiljö.

### Känd begränsning

När loggningen är avstängd saknar systemet en kanal för
att leverera återställningslänken till användaren.

Användaren kan fortfarande begära lösenordsåterställning,
men kan inte själv slutföra återställningen eftersom
ingen återställningslänk levereras.

Lösenordsåterställningen är därför inte produktionsredo.

Den simulerade implementationen är ett medvetet avgränsningsbeslut
inom ramen för skolprojektet. Innan systemet används i en verklig
produktionsmiljö behöver en säker leveransmekanism implementeras.

### Möjliga framtida förbättringar

- Implementera säker e-postleverans av återställningslänkar.
- Säkerställa att känsliga tokens aldrig exponeras i
  produktionsloggar.
- Begränsa antalet återställningsförfrågningar för att
  motverka missbruk.
- Säkerställa att användaren får korrekt återkoppling om
  återställningsfunktionen inte är tillgänglig.
