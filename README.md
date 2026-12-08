# Delfinen

[![Java CI with Maven](https://github.com/mwnDK1402/Delfinen/actions/workflows/ci.yml/badge.svg)](https://github.com/mwnDK1402/Delfinen/actions/workflows/ci.yml)
[![Stale TODO check](https://github.com/mwnDK1402/Delfinen/actions/workflows/todo-stale.yml/badge.svg)](https://github.com/mwnDK1402/Delfinen/actions/workflows/todo-stale.yml)

## [Project Board](https://github.com/users/mwnDK1402/projects/4)

## Gruppe 8

| Fornavn  | GitHub                                              |
|----------|-----------------------------------------------------|
| Mathias  | [mwnDK1402](https://github.com/mwnDK1402)           |
| Isabella | [isapkl](https://github.com/isapkl)                 |
| Simon    | [Simongroendahl](https://github.com/Simongroendahl) |

## Sådan kører man programmet

> [!IMPORTANT]
> Programmet kræver Java 25+.

### IntelliJ IDEA

Kør `src/main/java/dk/ek/stud/group8/delfinen/Main.java`.

### Maven

Kør:

```bash
mvn compile exec:java
```

### JAR-fil

Vi har også udgivet en JAR-fil, du kan bruge til at køre programmet.

Download den nyeste version i [Release](https://github.com/mwnDK1402/Delfinen/releases) og kør den:

```bash
java -jar Delfinen-1.0-SNAPSHOT.jar
```

## Eksempeldata

Første gang programmet kører, laver det en `data/`-mappe med eksempeldata.
Denne mappe bliver altid genereret, hvis den ikke eksisterer,
men hvis du ønsker at starte uden eksempeldata kan du slette filerne i mappen
uden at slette selve `data/`-mappen.

## Krav

Se [user_stories.md](docs/user_stories.md).

## Sprog og konventioner

Vi bruger to sprog i projektet, afhængigt af hvem der læser det:

| Hvad                               | Sprog   | Eksempel                        |
|------------------------------------|---------|---------------------------------|
| Kode (klasser, metoder, variabler) | Engelsk | `Competition`, `calculateFee()` |
| UI-tekster og fejlbeskeder         | Dansk   | `"Indtast et helt tal."`        |
| GitHub issues (stories og tasks)   | Dansk   | "Opret et medlem"               |
| Dokumentation i `docs/`            | Dansk   | "Som kasserer vil jeg…"         |
| Commit-beskeder og PR-titler       | Engelsk | `Fix unreachable kill branch`   |

**Domæneord:** Når et dansk domæneord oversættes til en engelsk klasse (fx *stævne* → `Competition`), skal det danske
ord fremgå af Javadoc'en på klassen. Søger man efter *stævne* i koden, finder man altså klassen med det samme.

```java
/**
 * Et svømmestævne (Danish: <i>stævne</i>).
 * Repræsenterer en konkurrence, hvor medlemmer deltager.
 */
public class Competition {
    // ...
}
```

**Hvorfor:** Koden er teknisk og følger engelske standarder for at fungere i IDE'er og værktøjer. Kommentarer,
dokumentation og UI er på dansk, fordi de beskriver domænet for mennesker.