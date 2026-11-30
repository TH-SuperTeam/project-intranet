# Databasschema

Databasen `school-intranet` (MySQL 8.4, hostad på Enzonic) används för att hantera användare, nyheter, utbildningar, klasser och scheman i skolans intranät.

## Diagram

```mermaid
erDiagram
    SCHOOLS ||--o{ PROGRAMS : har
    PROGRAMS ||--o{ CLASSES : har
    PROGRAMS |o--o{ USERS : tillhor
    CLASSES |o--o{ USERS : tillhor
    USERS ||--o{ NEWS : publicerar
    NEWS ||--o{ NEWS_TARGET_AUDIENCES : riktas_till
    USERS ||--o{ PASSWORD_RESET_TOKENS : har
    CLASSES ||--o{ WEEKLY_SCHEDULE : schemalaggs
    CLASSROOMS ||--o{ WEEKLY_SCHEDULE : bokas
    WEEKLY_SCHEDULE ||--o{ SCHEDULE_OVERRIDES : avviker
    CLASSROOMS |o--o{ SCHEDULE_OVERRIDES : byte_av_sal

    SCHOOLS {
        bigint id PK
        enum name UK
    }

    PROGRAMS {
        bigint id PK
        string name
        bigint school_id FK
        boolean is_active
    }

    CLASSES {
        bigint id PK
        string name
        date start_date
        date end_date
        bigint program_id FK
        boolean is_active
    }

    USERS {
        bigint id PK
        string first_name
        string last_name
        string email UK
        string password_hash
        enum user_type
        enum access_role
        enum status
        string bio
        string profile_image_url
        bigint program_id FK
        bigint class_id FK
        datetime created_at
        datetime updated_at
    }

    NEWS {
        bigint id PK
        string title
        string content
        bigint user_id FK
        boolean is_published
        string news_image_url
        datetime created_at
        datetime updated_at
    }

    NEWS_TARGET_AUDIENCES {
        bigint news_id PK, FK
        enum target_audience PK
    }

    PASSWORD_RESET_TOKENS {
        bigint id PK
        bigint user_id FK
        string token_hash UK
        datetime expires_at
        boolean used
        datetime created_at
    }

    CLASSROOMS {
        bigint id PK
        string name UK
    }

    WEEKLY_SCHEDULE {
        bigint id PK
        bigint class_id FK
        bigint classroom_id FK
        int weekday
        time start_time
        time end_time
        date valid_from
        date valid_until
    }

    SCHEDULE_OVERRIDES {
        bigint id PK
        bigint weekly_schedule_id FK
        enum override_type
        bigint classroom_id FK
        time start_time
        time end_time
        date valid_from
        date valid_until
        string note
    }
```

## Tabeller

| Tabell | Innehåll |
| ------ | -------- |
| `schools` | Skolorna i systemet (`TH`, `VH`). |
| `programs` | Utbildningar/program, kopplade till en skola. |
| `classes` | Klasser, kopplade till ett program, med start- och slutdatum. |
| `users` | Personuppgifter, inloggning, användartyp, behörighet, status samt program och klass. |
| `news` | Nyheter, inklusive författare, publiceringsstatus och bild. |
| `news_target_audiences` | Vilka målgrupper en nyhet riktas till (en nyhet kan ha flera). |
| `password_reset_tokens` | Hashade engångstokens för återställning av lösenord. |
| `classrooms` | Klassrum som kan bokas i scheman. |
| `weekly_schedule` | Återkommande veckoschema per klass och klassrum. |
| `schedule_overrides` | Avvikelser från veckoschemat (inställt, ändrad tid, extra sal). |

## Relationer

| Relation | Beskrivning | Vid radering |
| -------- | ----------- | ------------ |
| `programs.school_id` → `schools.id` | Ett program tillhör en skola. | Blockeras (RESTRICT) |
| `classes.program_id` → `programs.id` | En klass tillhör ett program. | Blockeras (RESTRICT) |
| `users.program_id` → `programs.id` | En användare tillhör ett program (valfritt). | Blockeras (RESTRICT) |
| `users.class_id` → `classes.id` | En student tillhör en klass (valfritt). | Blockeras (RESTRICT) |
| `news.user_id` → `users.id` | En nyhet har en författare. | Blockeras (RESTRICT) |
| `news_target_audiences.news_id` → `news.id` | Målgrupper hör till en nyhet. | Raderas med nyheten (CASCADE) |
| `password_reset_tokens.user_id` → `users.id` | Token hör till en användare. | Raderas med användaren (CASCADE) |
| `weekly_schedule.class_id` → `classes.id` | Schemarad tillhör en klass. | Blockeras (RESTRICT) |
| `weekly_schedule.classroom_id` → `classrooms.id` | Schemarad bokar ett klassrum. | Blockeras (RESTRICT) |
| `schedule_overrides.weekly_schedule_id` → `weekly_schedule.id` | Avvikelse gäller en schemarad. | Blockeras (RESTRICT) |
| `schedule_overrides.classroom_id` → `classrooms.id` | Alternativt klassrum vid avvikelse (valfritt). | Blockeras (RESTRICT) |

`news.user_id` har även `ON UPDATE CASCADE`.

## Användartyper, behörigheter och status

### users.user_type

| Värde | Beskrivning |
| ----- | ----------- |
| `STUDENT` | Student på skolan. Måste tillhöra en klass. |
| `TEACHER` | Lärare eller personal. Kan inte tillhöra en klass. |

### users.access_role

| Värde | Beskrivning |
| ----- | ----------- |
| `USER` | Vanlig användare. |
| `ADMIN` | Administratör. Studenter kan inte vara admin (regel i backend). |

### users.status

| Värde | Beskrivning |
| ----- | ----------- |
| `ACTIVE` | Aktivt konto. Endast aktiva konton kan logga in. |
| `SUSPENDED` | Avstängd. |
| `GRADUATED` | Examinerad. |
| `WITHDRAWN` | Avbruten utbildning. |
| `TERMINATED` | Avslutad. |
| `ON_LEAVE` | Tjänstledig. |
| `PAUSED` | Pausad. |

## Nyheternas målgrupp

Målgrupper lagras i `news_target_audiences` (tidigare fältet `news.target_audience`, som är borttaget). En nyhet kan ha flera målgrupper.

| Värde | Beskrivning |
| ----- | ----------- |
| `STUDENT` | Nyheten riktar sig till studenter. |
| `TEACHER` | Nyheten riktar sig till lärare och personal. |
| `PUBLIC_DASHBOARD` | Nyheten visas på den publika dashboarden. |

Fältet `news.is_published` avgör om en nyhet är publicerad eller ett utkast.

## Scheman

- `weekly_schedule.weekday` är 1–7.
- `schedule_overrides.override_type`:

| Värde | Beskrivning |
| ----- | ----------- |
| `CANCEL` | Lektionen är inställd. |
| `MODIFY` | Tid och/eller sal ändras. |
| `ADD_ROOM` | Ytterligare sal läggs till. |

## Databasregler

- `users.email` är unikt.
- `users.user_type` har standardvärdet `STUDENT`, `access_role` standardvärdet `USER` och `status` standardvärdet `ACTIVE`.
- `news.is_published` har standardvärdet `FALSE`.
- `schools.name` är unikt.
- Ett programnamn är unikt per skola (`uq_program_school`).
- Ett klassnamn är unikt per program (`uq_class_program_name`).
- `classrooms.name` är unikt.
- `password_reset_tokens.token_hash` är unikt. Token lagras som SHA-256-hash, aldrig i klartext.
- Lösenord lagras som hashvärden, inte i klartext.
- Check-constraints:
  - `classes`: `end_date >= start_date`
  - `weekly_schedule`: `weekday` mellan 1 och 7, `end_time > start_time`, `valid_until >= valid_from`
  - `schedule_overrides`: `valid_until >= valid_from`
- Varje nyhet måste ha en giltig författare, och en användare med nyheter kan inte raderas.
- Program med klasser och klasser med användare eller scheman kan inte raderas.

## Index

| Index | Tabell | Kolumner | Syfte |
| ----- | ------ | -------- | ----- |
| `idx_news_user_id` | `news` | `user_id` | Sökning av nyheter per användare. |
| `idx_news_published_created` | `news` | `is_published`, `created_at` | Hämtning och sortering av publicerade nyheter. |
| `idx_reset_token_user_id` | `password_reset_tokens` | `user_id` | Hitta en användares tokens. |
| `uq_reset_token_hash` | `password_reset_tokens` | `token_hash` | Unik uppslagning av token. |
| `uq_program_school` | `programs` | `school_id`, `name` | Förhindrar dubbletter av program per skola. |
| `uq_class_program_name` | `classes` | `program_id`, `name` | Förhindrar dubbletter av klassnamn per program. |
| `email` | `users` | `email` | Unik e-postadress. |

## Versioner

| Version | Datum | Ändring | Varför |
| ------- | ----- | ------- | ------ |
| 1 | 2026-10-22 | Dokumenterade databasschemat med tabellerna `users` och `news`. | Stöd för användarhantering och nyhetspublicering. |
| 2 | 2026-10-22 | Lade till `target_audience` i tabellen `news`. | Möjliggöra målgruppsanpassade nyheter för studenter och lärare. |
| 3 | 2026-11-12 | Ersatte `news.target_audience` med `news_target_audiences`. | Gör den publika dashboarden till en egen målgrupp, men behåller möjligheten att välja flera målgrupper till samma nyhet. |
| 4 | 2026-11-17 | Lade till `schools`, `programs`, `classes`, `classrooms`, `weekly_schedule`, `schedule_overrides`. Lade till `status`, `program_id` och `class_id` i `users`. | Stöd för användarstatus, utbildningsstruktur och scheman. |
| 5 | 2026-11-17 | Lade till `news_image_url` i `news`. | Stöd för bilder i nyheter. |
| 6 | 2026-11-27 | Lade till `password_reset_tokens`. | Stöd för återställning av lösenord. |
