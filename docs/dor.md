# Definition of Ready

Et issue er **klart** (`ready`), når man kan gå i gang med det uden at spørge om, hvad det betyder.

*Definition of Ready er modstykket til [Definition of Done](dod.md): Ready
gælder* før *arbejdet, Done gælder* efter.

**Man går kun i gang med et issue, når det har labelen `ready`.** Det gælder uanset om issuet allerede ligger i
sprintens backlog. Vi kræver ikke, at hele backloggen er klar på forhånd, kun at det, man er ved at starte på, er det.

## Tjekliste

Et issue er klart, når alt dette er sandt:

- [ ] **User story:** Den er skrevet som *Som … vil jeg … så …*, og *så*-delen forklarer en reel værdi for formand,
  kasserer eller træner.
- [ ] **Acceptkriterier:** De er skrevet som *Givet … når … så …* og kan afprøves med ja eller nej. De bruger konkrete
  tal, hvor det giver mening (fx `1:05.32`, 60-års fødselsdag, 1200 kr.).
- [ ] **Krav:** Storyen angiver, hvilke krav (F1-F14, U1-U9) den dækker.

Mere skal der ikke til. Beslutninger, afhængigheder, estimat og opgaver er gode at have, men de er ikke et krav for at
gå i gang.

## Hvem sætter labelen?

- Labelen sættes af **en anden end den, der har skrevet issuet**. Så fungerer det som et hurtigt review, og der skal kun
  et kig til.
- Ændres storyen markant (fx delt op eller nye acceptkriterier), **fjernes labelen**, og den sættes først på igen, når
  en anden har kigget på den.

## Hvornår bruger vi den?

- **Når du skal vælge dit næste issue:** Filtrer boardet på `label:ready`, og tag et derfra.
- **Mangler et issue noget, når du starter:** Ret beskrivelsen med det samme, bed en anden om at give det `ready`, og
  nævn det til næste stand-up. Er der ingen at spørge, så tag et andet `ready`-issue imens.
- **Er der ikke flere `ready`-issues:** Så bruger den, der er løbet tør, tid på at gøre næste issue klart, før hun eller
  han begynder at kode.

## Labels

| Label              | Farve           | Beskrivelse                                                                       |
|--------------------|-----------------|-----------------------------------------------------------------------------------|
| `ready`            | grøn (`0E8A16`) | Beskrevet efter Definition of Ready (se `docs/`). Man kan gå i gang med det.      |
| `needs-refinement` | gul (`FBCA04`)  | Mangler beskrivelse efter Definition of Ready. Skal gøres klart, før man starter. |