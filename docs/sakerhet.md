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
