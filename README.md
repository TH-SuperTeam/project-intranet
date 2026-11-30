# Project Intranet

Ett webbaserat intranät för studenter och personal på Teknikhögskolan och Vårdyrkeshögskolan (Kalkstensvägen 3A i Lund). Användare kan hantera profiler, läsa nyheter, se scheman och ta del av relevant information via en gemensam dashboard. Projektet utvecklas med Java/Spring Boot och React/TypeScript enligt Scrum.

## Innehåll

- [Teamet](#teamet)
- [Teknik](#teknik)
- [Funktioner](#funktioner)
- [Kom igång](#kom-igång)
- [Demokonton](#demokonton)
- [Databas](#databas)
- [Behörigheter och API](#behörigheter-och-api)
- [Testa återställning av lösenord](#testa-återställning-av-lösenord)
- [Felsökning](#felsökning)
- [Dokumentation](#dokumentation)
- [Board](#board)

## Teamet

| Namn             | GitHub |
| ---------------- | ------ |
| Inna Kuljanac    |        |
| Caroline Enggren |        |
| Josefine Asplund |        |
| Sofie Törnqvist  |        |
| Mette Karlsson   |        |

## Teknik

<!-- Frontend, backend, databas och eventuella större bibliotek. Motivera valet i docs/beslutslogg.md. -->

| Del      | Teknik            |
| -------- | ----------------- |
| Frontend | TypeScript, React |
| Backend  | Java, Spring Boot |
| Databas  |                   |

## Kom igång

Här startar du projektet lokalt med en egen databas och demodata. Du behöver inget konto hos oss.

### Förutsättningar

- Java 21
- Node.js 24 och npm
- MySQL 8 (MySQL 5.7 och MariaDB fungerar inte, schemat använder MySQL 8-funktioner)

### 1. Klona projektet

```bash
git clone <repo-url>
cd project-intranet
```

### 2. Skapa databasen och lägg in demodata

Kör kommandona från projektets rotmapp. Du får frågan efter ditt MySQL-lösenord.

```bash
mysql -u root -p -e "CREATE DATABASE school_intranet;"
mysql -u root -p school_intranet -e "source docs/schema.sql"
mysql -u root -p school_intranet -e "source docs/seed-demo.sql"
```

- `docs/schema.sql` skapar alla tabeller.
- `docs/seed-demo.sql` lägger in skolor, utbildningar, klasser, scheman, nyheter och [demokonton](#demokonton).
  Du kan också köra filerna i MySQL Workbench via _File → Run SQL Script_.

**Viktigt:** `seed-demo.sql` innehåller konton med kända lösenord och är **endast till för lokal körning**. Kör den aldrig mot en delad eller riktig databas.

### 3. Skapa din lokala konfiguration

Backend använder profilen `local` (`spring.profiles.active=local`). Lokal konfiguration och hemligheter läggs i:

`backend/src/main/resources/application-local.properties`

Kopiera mallen `application-local.properties.example` i samma mapp, döp kopian till `application-local.properties` och fyll i dina värden. Filen är lokal och ska **inte pushas till GitHub** (den ligger i `.gitignore`).

Det du behöver ändra:

- `spring.datasource.password`: ditt eget MySQL-lösenord
- `JWT_SECRET`: se nästa steg
- `TRAFIKLAB_API_KEY`: se steg 5

### 4. Skapa en JWT-nyckel

JWT-nyckeln används för att signera och verifiera tokens. Nyckeln måste vara Base64-kodad.

Med OpenSSL:

```bash
openssl rand -base64 32
```

Alternativ för Windows (PowerShell), om OpenSSL saknas:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Kommandot genererar en slumpmässig nyckel på 32 bytes, kodad i Base64.

Kopiera resultatet och använd det i nästa steg på samma sätt som med OpenSSL.

#### 2. Konfigurera JWT-nyckeln lokalt

JWT-konfigurationen finns i backendens:

`backend/src/main/resources/application.properties`

Där finns följande inställningar:

```properties
# JWT configuration
jwt.secret=${JWT_SECRET}
jwt.expiration=3600000
```

- `jwt.secret` hämtar JWT-nyckeln från en lokal miljövariabel som heter `JWT_SECRET`.
- `jwt.expiration` anger hur länge en JWT-token är giltig, i millisekunder.

Standardinställningen är `3600000`, vilket motsvarar **1 timme**.

I din fil `backend/src/main/resources/application-local.properties` lägger du till `JWT_SECRET=DIN_JWT_NYCKEL_123456`

### 4. Konfigurera Trafiklab API

Transportwidgeten använder Trafiklabs API för att hämta aktuella bussavgångar.

Varje utvecklare utanför projektgruppen behöver skapa en egen API-nyckel via [Trafiklab](https://www.trafiklab.se/).

1. Skapa ett konto på Trafiklab.
2. Skapa ett projekt och aktivera Realtime API.
3. Generera en API-nyckel och lägg den som `TRAFIKLAB_API_KEY` i `application-local.properties`.
   `TODO: verifiera om appen startar med ett påhittat värde, och beskriv vad som visas i bussvidgeten utan riktig nyckel.`

Vädret hämtas från SMHI och kräver ingen nyckel.

### 6. Starta backend

```bash
cd backend
```

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Backend körs på `http://localhost:8080`. Backendens tester körs med `mvnw test` (`mvnw.cmd test` på Windows).

### 7. Starta frontend

Öppna en ny terminal:

```bash
cd frontend
npm install
npm run dev
```

`npm install` behöver du bara köra första gången och när beroenden ändrats. Appen öppnas på `http://localhost:5173`. Logga in med ett av [demokontona](#demokonton).

Övriga kommandon:

```bash
npm run build   # kontrollerar att koden bygger
npm run lint    # kontrollerar kodkvalitet med ESLint
```

CORS är konfigurerat för `http://localhost:5173`. Ändrar du frontendens port måste du även ändra den i backendens `SecurityConfig`.

## Demokonton

Alla demokonton har samma lösenord: `Demo-losenord-123`

| Roll                         | E-post                   | Kan                                                           |
| ---------------------------- | ------------------------ | ------------------------------------------------------------- |
| Administratör (lärare)       | `admin@example.com`      | Allt, inklusive att skapa användare, nyheter och utbildningar |
| Lärare                       | `larare@example.com`     | Läsa, samt hantera scheman                                    |
| Student (Teknikhögskolan)    | `student.th@example.com` | Läsa                                                          |
| Student (Vårdyrkeshögskolan) | `student.vh@example.com` | Läsa                                                          |

## Databas

Schemat (tabeller, relationer, index och regler) beskrivs i [Databasschema](docs/databasschema.md). Själva SQL-filerna finns i `docs/`:

| Fil                  | Innehåll                   |
| -------------------- | -------------------------- |
| `docs/schema.sql`    | Tabellstruktur, ingen data |
| `docs/seed-demo.sql` | Demodata för lokal körning |

Att tänka på:

- Backend kör `spring.jpa.hibernate.ddl-auto=validate`. Hibernate **skapar eller ändrar aldrig tabeller**. Den kontrollerar bara att entiteterna stämmer med databasen. Ändrar du en entitet måste du alltså uppdatera tabellerna manuellt, samt `docs/schema.sql` och `docs/databasschema.md`.
- Stämmer inte entiteterna med databasen vägrar backend att starta, med ett felmeddelande som pekar ut den tabell eller kolumn som saknas.

## Behörigheter och API

Användare har en **typ** (`STUDENT`, `TEACHER`) och en **behörighet** (`USER`, `ADMIN`). Endast aktiva konton kan logga in. Studenter kan inte vara administratörer.

| Område                                                 | Läsa                                                              | Skapa, ändra, ta bort |
| ------------------------------------------------------ | ----------------------------------------------------------------- | --------------------- |
| Inloggning och lösenordsåterställning (`/api/auth/**`) | Alla                                                              | Alla                  |
| Väder, bussavgångar, publika nyheter, dagens klassrum  | Alla (publikt)                                                    |                       |
| Egen profil (`/api/users/me`)                          | Inloggad                                                          | Inloggad              |
| Användare (`/api/users`)                               | Inloggad. Administratörer ser även status och inaktiva användare. | Endast ADMIN          |
| Nyheter (`/api/news`)                                  | Inloggad                                                          | Endast ADMIN          |
| Program, klasser och klassrum                          | Inloggad                                                          | Endast ADMIN          |
| Scheman och avvikelser                                 | Inloggad                                                          | ADMIN och lärare      |

## Testa återställning av lösenord

Funktionen "Glömt lösenord?" använder en **simulerad mejlsändning**. Ingen e-post skickas på riktigt. I stället skrivs återställningslänken ut i backendens konsol.

1. Starta backend och frontend.
2. Gå till `http://localhost:5173/login` och klicka på **Glömt lösenord?**.
3. Ange e-postadressen till ett aktivt konto och skicka in.
4. Leta i backendens terminal efter en rad som börjar med `Återställningslänk för ...` och kopiera länken.
5. Öppna länken i webbläsaren, välj ett nytt lösenord (minst 12 tecken) och logga in med det.
   Bra att veta:

- Länken gäller en gång. Giltighetstiden styrs av `password-reset.expiration-minutes` i `application.properties` (för närvarande 10 minuter).
- Om du begär en ny länk slutar den förra att fungera.
- Länkens adress byggs från `app.frontend-url` (som standard `http://localhost:5173`). Ändra den om frontend körs på en annan adress.
- Av säkerhetsskäl visas alltid samma bekräftelse, oavsett om e-postadressen finns eller inte. Om kontot inte finns eller inte är aktivt loggas ingen länk.
- Funktionen är inte produktionsklar, eftersom en riktig användare inte kan nå backendens konsol. Riktig mejlsändning är en framtida förbättring.

## Felsökning

| Problem                                                | Trolig orsak och lösning                                                                 |
| ------------------------------------------------------ | ---------------------------------------------------------------------------------------- |
| `Public Key Retrieval is not allowed`                  | Lägg till `?allowPublicKeyRetrieval=true` sist i `spring.datasource.url`.                |
| Backend startar inte och nämner en tabell eller kolumn | Schemat är inte importerat eller är gammalt. Kör om `docs/schema.sql` på en tom databas. |
| `Could not resolve placeholder 'JWT_SECRET'`           | `application-local.properties` saknas eller saknar `JWT_SECRET`.                         |
| Fel vid import av `schema.sql`                         | Kontrollera att du kör MySQL 8.                                                          |
| Inloggningen misslyckas                                | Kontrollera att `docs/seed-demo.sql` är importerad och att du använder rätt demokonto.   |
| `npm` känns igen inte                                  | Installera Node.js och kontrollera att du står i `frontend`-mappen.                      |

## Dokumentation

| Dokument                                         | Innehåll                                        |
| ------------------------------------------------ | ----------------------------------------------- |
| [Gruppkontrakt](docs/gruppkontrakt.md)           | Hur vi samarbetar                               |
| [Definition of Done](docs/definition-of-done.md) | När en story räknas som klar                    |
| [MVP](docs/mvp.md)                               | Vad som ingår i första versionen                |
| [Databasschema](docs/databasschema.md)           | Tabeller och relationer                         |
| [Beslutslogg](docs/beslutslogg.md)               | Viktiga beslut och varför                       |
| [Sprintar](docs/sprintar/)                       | Planning, standups, review och retro per sprint |
| [Individuella reflektioner](docs/reflektioner/)  | En per person, lämnas in vecka 8                |

## Board

[Länk till boarden](https://github.com/orgs/TH-SuperTeam/projects/1)
