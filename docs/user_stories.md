## Krav

Alle minimumskrav (F1–F14) er lavet. Af udvidelserne er U8 og U9 lavet. Hver story er et issue med label
[`story`](https://github.com/mwnDK1402/Delfinen/issues?q=label%3Astory) og acceptkriterier i beskrivelsen.

### Minimumskrav

| Krav | Hvad                                                              | Status | Stories       |
|------|-------------------------------------------------------------------|--------|---------------|
| F1   | Formanden opretter medlem med navn, fødselsdato og aktivitetsform | ✅     | #10, #11      |
| F2   | Konkurrencesvømmer oprettes med mindst én disciplin               | ✅     | #11           |
| F3   | Systemet giver hvert medlem et unikt medlemsnummer                | ✅     | #10, #11      |
| F4   | Formanden ser en liste over alle medlemmer                        | ✅     | #12           |
| F5   | Kassereren ser hvert medlems årlige kontingent                    | ✅     | #4            |
| F6   | Kassereren ser den forventede samlede kontingentindtægt           | ✅     | #5            |
| F7   | Kassereren registrerer, at et medlem har betalt                   | ✅     | #5, #86       |
| F8   | Kassereren ser en liste over medlemmer i restance                 | ✅     | #6            |
| F9   | Træneren ser junior- og seniorholdet hver for sig                 | ✅     | #7            |
| F10  | Træneren registrerer en træningstid; ny bedste tid opdateres      | ✅     | #8, #9        |
| F11  | Træneren registrerer et stævneresultat                            | ✅     | #13           |
| F12  | Træneren ser én konkurrencesvømmers resultater                    | ✅     | #14           |
| F13  | Træneren ser top 5 for juniorer og seniorer i en disciplin        | ✅     | #15           |
| F14  | Medlemmer, betalinger og resultater gemmes i filer og indlæses    | ✅     | #63, #69, #86 |

### Udvidelser

| Krav | Hvad                                                      | Status | Stories |
|------|-----------------------------------------------------------|--------|---------|
| U1   | Ret et medlems oplysninger                                | ❌     |         |
| U2   | Meld et medlem ud                                         | ❌     |         |
| U3   | Start et nyt kontingentår                                 | ❌     |         |
| U4   | Træner på holdoversigten                                  | ❌     |         |
| U5   | Top 5 ud fra både trænings- og stævnetider                | ❌     |         |
| U6   | Søg efter medlem på navn                                  | ❌     | #16     |
| U7   | Sortér medlemslisten                                      | ❌     |         |
| U8   | Vælg rolle ved opstart og se kun sin egen menu            | ✅     | #18     |
| U9   | Se hvor meget der er indbetalt, og hvor meget der mangler | ✅     | #86     |

### Kendte mangler

- Registrerer man det samme stævneresultat to gange (samme svømmer, stævne, dato og disciplin), afvises den
  anden ikke som dublet (#13, #69).
