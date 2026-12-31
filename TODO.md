- [x] Step 23: Ricetta metadati ufficiale F-Droid inclusa nel repository (`fdroid/io.github.ar3ac.c4rds.yml`).
- [x] Step 24: Tutela legale e marchi: inserito Trademark & Legal Disclaimer nominativo in README.md, Fastlane (EN/IT) e nelle Impostazioni dell'app con clausola di rimozione su richiesta.
- [x] Step 25: Allineamento ricetta F-Droid: commit SHA a 40 caratteri e rimozione di descrizioni duplicate in favore dei metadati Fastlane.
- [x] Step 26: Aggiunto icon.png (512x512) nella struttura Fastlane (globale e localizzata en-US / it-IT) per cataloghi F-Droid.
- [x] Step 27: Fix navigazione deep link / scorciatoie launcher da app già aperta in background (`navController.handleDeepLink`).
- [x] Step 28: Preparazione release `v1.5.1` (versionCode 8) per F-Droid: disabilitato blocco `dependenciesInfo` in `app/build.gradle.kts`, versione dinamica in `SettingsScreen`, rimozione cartella fallback `fastlane/metadata/android/images/` non valida e aggiornamento ricetta `fdroid/io.github.ar3ac.c4rds.yml`.
- [x] Step 29: Preparazione release `v1.5.2` (versionCode 9) per review F-Droid: abilitato R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) con regole ProGuard per Gson, configurato keystore e firma release su GitHub Actions (JDK 21) per Reproducible Builds (`Binaries` + `AllowedAPKSigningKeys`).
- [x] Step 30: Preparazione release `v1.5.3` (versionCode 10): sostituito il vecchio host deep link inesistente `c4rds.app` con `https://ar3ac.github.io/c4rds-share/create` in `AndroidManifest.xml`, `NavGraph.kt`, test e `README.md`, rimosso `autoVerify` non verificato e aggiornata la ricetta F-Droid / MR GitLab `!54026`.
- [x] Step 31: Preparazione release `v1.5.4` (versionCode 11): corretta la doppia decodifica dei codici con `+`/`%`, ordine manuale preservato (modifica, ricerca, backup), conferma eliminazione dalla home, scansione di foto grandi, scorciatoie di tessere eliminate, rotazione dopo deep link e testi mancanti in inglese.
- [x] Step 32: Preparazione release `v1.5.5` (versionCode 12), dal test di fearmikey sulla MR `!54026`: ricerca loghi solo su richiesta e testi privacy corretti, fallback Code 128 per cifra di controllo errata, titolo leggibile nel dettaglio, menu unico per il logo (con rimozione), nuove tessere in fondo, preferiti nelle scorciatoie, loghi Pam/MD/Crai solo su parola intera.
- [x] Step 33: Preparazione release `v1.5.6` (versionCode 13): dati della tessera nel frammento `#` dei link di condivisione (mai inviati al server), pagina `c4rds-share` in inglese e italiano, lettere start/stop Codabar conservate nella scansione da immagine.
- [x] Step 34: Preparazione release `v1.5.7` (versionCode 14): messaggio "Scorciatoia aggiunta alla Home!" solo dopo la conferma nel launcher (`ShortcutPinnedReceiver`), loghi Tesco, Sainsbury's, Boots, Kroger, CVS e Walgreens, nuovi testi e screenshot dello store in inglese e italiano.

---

## 💡 Idee per V2 (Roadmap Futura)

- [ ] **Idee per versioni future**: loghi ridotti a 512 px e inclusi nel backup cloud; Codabar e PDF417 nella scansione dal vivo (valutare i falsi positivi); build di debug installabile accanto alla release.
- [ ] **Apertura file `.c4rds` da Files**: rimandata, richiederebbe di proporre C4rds per ogni file di tipo sconosciuto. L'importazione dalle Impostazioni funziona.
- [ ] **Drag & Drop Manuale (UI)**:
  - Il database è già pronto (campo `displayOrder`), manca solo l'implementazione visiva dei gesture detector sulla `LazyColumn` per spostare le tessere a piacimento.
- [ ] **Wear OS Companion**:
  - Visualizzazione delle tessere fedeltà direttamente dallo smartwatch al polso.
- [ ] **Widget Android / Quick Settings Tile**:
  - Scorciatoia rapida alle carte preferite direttamente dal pannello notifiche o widget home.
