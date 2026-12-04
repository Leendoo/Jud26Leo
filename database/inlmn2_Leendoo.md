# Inlämningsuppgift 2 – Vetclinic

## Del A – Normalisera (LR 2)

### 1. Upprepning av data

Anna Bergs namn och telefonnummer upprepas tre gånger i den ursprungliga tabellen. Om Anna byter telefonnummer måste samtliga rader där hennes telefonnummer finns uppdateras. Om man glömmer någon rad kan samma person få olika telefonnummer i databasen.

Detta kallas för en Update Anomaly. Genom att normalisera databasen behöver informationen om ägaren endast lagras och uppdateras på ett ställe.

### 2. Skapa databasen

Jag skapade databasen `vetclinic` med tre tabeller:

- `owner` – information om ägarna.
- `pet` – information om djuren.
- `visit` – information om veterinärbesöken.

Samtliga tabeller har en Primary Key med AUTO_INCREMENT. Jag använde Foreign Keys för att skapa relationer mellan tabellerna.

En ägare kan ha flera djur och ett djur kan ha flera veterinärbesök.

SQL-satserna finns i den tillhörande SQL-filen.

### 3. INSERT och radantal

Jag lade in informationen från den ursprungliga tabellen utan att upprepa samma ägare eller djur. Jag lade även till mig själv som ägare och Goldie som mitt eget djur.

Radantal efter tillägget:

| Tabell | Antal |
|---|---:|
| owner | 4 |
| pet | 5 |
| visit | 6 |

Jag använde SELECT COUNT(*) för att kontrollera antalet rader i respektive tabell.

## Del B – Skydda data (LR 4)

### 4. Constraints

Jag använde tre olika constraints när jag skapade tabellerna:

- **NOT NULL:** Djurets namn får inte vara NULL.
- **UNIQUE:** Två ägare får inte ha samma telefonnummer.
- **CHECK:** Kostnaden för ett veterinärbesök måste vara större än eller lika med noll.

Dessa regler hjälper till att skydda informationen i databasen.

### 5. Testa reglerna

**FOREIGN KEY**

Jag försökte lägga till ett djur med owner_id 999, trots att det inte finns någon ägare med detta ID.

Felmeddelande:

`[23000][1452] Cannot add or update a child row: a foreign key constraint fails`

Databasen nekade min INSERT eftersom djuret inte får kopplas till en ägare som inte finns.

**CHECK**

Jag försökte lägga till ett veterinärbesök med en negativ kostnad på -100.

Felmeddelande:

`[HY000][3819] Check constraint 'visit_chk_1' is violated.`

Databasen nekade min INSERT eftersom kostnaden inte får vara negativ.

Båda testerna visar att reglerna fungerar.

### 6. Transaction

Jag använde START TRANSACTION för att lägga till en ny ägare, Johan Nilsson, med INSERT. Därefter använde jag UPDATE för att flytta Rex från Anna Berg till Johan Nilsson.

Jag avslutade transaktionen med COMMIT för att spara ändringarna.

Fördelen med en transaktion är att flera ändringar kan hanteras tillsammans. Om något går fel kan man använda ROLLBACK innan COMMIT för att ångra ändringarna.

## Del C – Java mot databasen (LR 5)

### 7. JDBC och JPA/Hibernate

Jag skapade tre Java-klasser:

- `PetJdbc` – hämtar djuren med JDBC.
- `Pet` – en Entity som representerar tabellen pet.
- `PetJpa` – hämtar djuren med Hibernate.

**SQL från JDBC:**

```sql
SELECT * FROM vetclinic.pet;
```

**SQL som Hibernate genererade före normaliseringen i fråga 9:**

```sql
SELECT p1_0.id, p1_0.name, p1_0.owner_id, p1_0.species
FROM pet p1_0;
```

Skillnaden är att jag med JDBC själv skriver SQL-satsen och hanterar resultatet med ResultSet. Med Hibernate genereras SQL-satsen automatiskt och informationen omvandlas till Java-objekt.

Hibernate anger varje kolumn separat och använder p1_0 som ett alias för tabellen. Båda metoderna hämtade samtliga fem djur från databasen.

Jag aktiverade SQL-loggning genom att använda:

```java
config.setProperty("hibernate.show_sql", "true");
```

För att undvika hårdkodade lösenord använde jag en Environment Variable med namnet MYSQL_PASSWORD.

Efter normaliseringen i fråga 9 anpassade jag Java-klasserna så att de använder species_id istället för species.

### 8. PreparedStatement

Jag skapade metoden `findPetsByName(String name)` för att kunna söka efter ett specifikt djur.

SQL-satsen som används är:

```sql
SELECT * FROM vetclinic.pet WHERE name = ?;
```

Jag använde PreparedStatement och följande kod för att skicka in namnet:

```java
statement.setString(1, name);
```

Detta gör att namnet behandlas som ett värde istället för SQL-kod, vilket skyddar mot SQL Injection. Jag använder därför inte String Concatenation för att bygga SQL-satsen.

Jag använder även try-with-resources för att automatiskt stänga anslutningen och övriga resurser.

Jag testade metoden genom att anropa:

```java
findPetsByName("Rex");
```

Resultatet visade endast Rex.

## Del D – Fördjupning (VG)

### 9. Normalisera species

Jag skapade en separat tabell med namnet species. Därefter använde jag INSERT INTO tillsammans med SELECT DISTINCT för att flytta över de unika djurarterna från pet.

Jag använde UPDATE för att koppla varje djur till rätt species_id. Därefter skapade jag en Foreign Key och tog bort den ursprungliga textkolumnen species från pet.

Resultatet blev fyra olika djurarter:

- Hund
- Katt
- Kanin
- Apa

Denna normalisering förhindrar Update Anomaly eftersom djurartens namn endast behöver uppdateras på ett ställe. Det minskar även upprepningen av information och risken för olika stavningar av samma djurart.

Jag anpassade också Java-klasserna till den nya databasstrukturen.

### 10. Denormalisering

I vissa situationer kan man medvetet välja att inte normalisera en databas för att förbättra prestandan och minska antalet JOIN-operationer.

Ett exempel är en webbutik som sparar en orders totala pris direkt i ordertabellen, trots att priset kan beräknas från orderraderna.

Fördelen är att totalpriset kan hämtas snabbare. Nackdelen är att informationen kan bli felaktig om orderraderna ändras utan att totalpriset uppdateras.