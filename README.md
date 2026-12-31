<p align="center">
  <img src="base/app/src/main/res/drawable/alen_music_logo.png" alt="Alen Music" width="96" height="96">
</p>

<h1 align="center">Alen Music</h1>

<p align="center">
  <strong>Modern, egyedi dizájnú Android zenelejátszó Spotify-alapokon — Liquid Glass Studio felülettel, magyar nyelvvel, YouTube kevert lejátszási listákkal és automatikus frissítéssel.</strong>
</p>

<p align="center">
  <a href="https://github.com/alen6265899/Alen-Music/releases/latest"><img src="https://img.shields.io/github/v/release/alen6265899/Alen-Music?label=Release&color=22c55e" alt="Latest Release"></a>
  <img src="https://img.shields.io/badge/Package-alen.music-0ea5e9" alt="Package alen.music">
  <img src="https://img.shields.io/badge/Platform-Android%2010%2B-3DDC84" alt="Android 10+">
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF" alt="Kotlin">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-blue" alt="GPL-3.0 License"></a>
</p>

<p align="center">
  <strong>Magyar</strong> · <a href="README.en.md">English</a><br>
  <a href="#főbb-funkciók">Funkciók</a> ·
  <a href="#telepítés">Telepítés</a> ·
  <a href="#frissítés-és-bejelentkezés">Frissítés · Bejelentkezés</a> ·
  <a href="#részletes-tudnivalók">Részletek</a> ·
  <a href="#fordítás-és-automatikus-release">Build · CI</a> ·
  <a href="#felelősségkizárás">Felelősségkizárás</a> ·
  <a href="#forrás-és-licenc">Licenc</a>
</p>

---

Az **Alen Music** a nyílt forráskódú [Myspoti](https://github.com/kota-zo/myspoti) (GPL-3.0) Android kliens testreszabott kiadása. Önálló alkalmazásként működik PC vagy külön szerver nélkül, jelenlegi verziója: **`2.4.2-alen.2`** (`versionCode: 1105`).

Az eredeti Myspoti alapfunkcióiról a [README_UPSTREAM.md](README_UPSTREAM.md) fájlban találsz részletes leírást.

<p align="center">
  <img src="docs/screenshots/banner.jpg" alt="Alen Music felület előnézet" width="100%">
</p>
<p align="center">
  <sub>Alapfelület előnézet — az Alen Music saját logóval, egyedi indítóképernyővel (splash icon), választható betűtípusokkal, újragondolt Prism / Liquid Glass Studio megjelenéssel és magyar fordítással érkezik.</sub>
</p>

> [!WARNING]
> **Nem hivatalos, hobbi projekt**: A karbantartás és a frissítések nem garantáltak. Az alkalmazás tartalmazza az eredeti Myspoti hirdetésblokkoló és letöltő bővítményeit is, amelyek sérthetik a Spotify felhasználási feltételeit. Használat előtt olvasd el a [Felelősségkizárás](#felelősségkizárás) részt.

## Főbb funkciók

- **Alen Music teljes arculat & Liquid Glass Studio**: Újragondolt Prism/Immersive felület (továbbfejlesztett mini lejátszó, home chip-ek, fülsáv és beállítások), saját ikon, egyedi splash screen, alkotói névjegy és **Alen Music** név minden nyelven.
- **Választható betűtípusok**: Beépített tipográfia-választó a beállításokban — *Outfit*, *Plus Jakarta Sans*, *Space Grotesk*, *Lora*, *JetBrains Mono* (valamint rendszerbetűtípus).
- **Teljes magyar támogatás**: Magyar nyelvű felület (`values-hu`) a telefon nyelvéhez igazodva (több mint 12 támogatott nyelvvel együtt).
- **Önálló telepítés & ingyenes fiók**: Saját csomagnévvel (**`alen.music`**) települ Android 10+ rendszerre, így más Spotify-alapú appok mellé is feltehető. Ingyenes Spotify fiókkal is működik.
- **Beépített frissítésellenőrzés**: Közvetlenül a [`alen6265899/Alen-Music`](https://github.com/alen6265899/Alen-Music/releases) kiadásait figyeli, és automatikusan felismeri az `Alen-Music-*-signed.apk` fájlokat.
- **YouTube kevert lejátszási listák**: YouTube és YouTube Music linkek keverése Spotify-listákba vagy helyi telefonos listákba, helyi sorrendszerkesztéssel és JSON export/import lehetőséggel.
- **Dalszöveg szinkronizálás & kiejtés**: Dalonkénti dalszöveg-szinkronállítás (±60 mp, 0.25 mp / 1 mp lépésekben), hosszú nyomással másolható dalcím, valamint opcionális japán→koreai (Hangul) olvasat és offline szótári támogatás.

## Telepítés

1. Töltsd le a legfrissebb aláírt APK-t (pl. **`Alen-Music-2.4.2-alen.2-signed.apk`**) a [GitHub Releases](https://github.com/alen6265899/Alen-Music/releases/latest) oldalról.
2. *(Opcionális)* Ellenőrizd a fájl sértetlenségét a kiadásban található **`.sha256`** fájllal.
3. Nyisd meg az APK-t, engedélyezd az ismeretlen forrásból történő telepítést, ha az Android kéri.
4. Jelentkezz be a **Log in with Spotify** gombbal.

## Frissítés és bejelentkezés

### Automatikus frissítés

- Az app a **`alen6265899/Alen-Music`** repó kiadásait ellenőrzi (`2.4.2-alen.1` és újabb verziók).
- Beállításokban bármikor kézzel is lefuttatható a frissítésellenőrzés (**Check now**).
- Minden új kiadás ugyanazzal a release kulccsal készül, így a későbbi APK-k adatvesztés nélkül ráfrissíthetők a telepített appra.

### Bejelentkezés

> [!TIP]
> Ha a közösségi bejelentkezés (Google / Apple / Facebook) nem működik, használj **e-mail címet + Spotify jelszót**.

- Google bejelentkezésnél előfordult hiba; az Apple és Facebook belépés nincs külön tesztelve.
- A Spotify fiókod jelszava kell (nem a Google/Apple jelszavad). Ha még nincs, a [Spotify jelszó-visszaállító oldalán](https://www.spotify.com/password-reset/) állíthatsz be egyet.
- Ha Apple „E-mail elrejtése” funkciót használtál, a generált továbbító e-mail címmel lépj be.

## Részletes tudnivalók

<details>
<summary><strong>YouTube linkek és kevert lejátszási listák</strong></summary>

**Hozzáadás:**
- Spotify lejátszási lista `+` vagy `⋮` menü → YouTube link hozzáadása
- Könyvtár `+` vagy helyi lista `⋮` menü → YouTube link hozzáadása

YouTube és YouTube Music URL-ek is használhatók. A dalcím és előadó opcionálisan megadható a pontosabb dalszövegkereséshez (üresen hagyva a videó címét és csatornáját használja).

**Sorrend és lejátszás:**
- A hozzáadott YouTube linkek és helyi fájlok egyetlen listaként játszhatók le a Spotify-dalokkal együtt.
- A rendezési menüben (`⇅`) a helyi sorrend szabadon szerkeszthető (a Spotify szerverén lévő lista sorrendje **nem** változik).
- A YouTube csak hangot játszik le (videó nélkül). A Következő / Előző / Keverés / Ismétlés gombok a képernyőn lévő sorrendet követik.
- A helyi listák JSON fájlba exportálhatók és importálhatók.

</details>

<details>
<summary><strong>Ismert problémák</strong></summary>

- Google bejelentkezés esetenként sikertelen lehet (lásd [Bejelentkezés](#bejelentkezés)).
- A YouTube linkek és az egyéni sorrend csak az adott készüléken tárolódnak, nem szinkronizálódnak a hivatalos Spotify appba.
- Bejelentkezést igénylő vagy korhatáros YouTube videók nem biztos, hogy lejátszhatók.
- Hálózati szakadás után a Spotify-dalok lejátszása ritkán megállhat vagy újraindítást igényelhet.

</details>

## Fordítás és automatikus release

### Automatikus APK build GitHub Actions-szel

A repó tartalmaz egy kész CI/CD workflow-t: [`.github/workflows/build-release.yml`](.github/workflows/build-release.yml).

- **Automatikusan lefut**, amikor új `v*` taget pusholsz (pl. `v2.4.2-alen.2`).
- **Kézzel is indítható**: **Actions → Build & Release APK → Run workflow**.
- Kiolvassa a verziót a [`release.json`](release.json) fájlból, lefordítja a `:app:assembleRelease` APK-t, kiszámolja a SHA-256 ellenőrzőösszeget, és feltölti a GitHub Release-hez.

Az éles aláíráshoz szükséges **Repository Secrets** (*Settings → Secrets and variables → Actions*):

- `MYSPOTI_KEYSTORE_BASE64` — a `.jks` keystore fájl base64 kódolt tartalma
- `MYSPOTI_KEYSTORE_PASSWORD` — keystore jelszó
- `MYSPOTI_KEY_ALIAS` — kulcs alias neve
- `MYSPOTI_KEY_PASSWORD` — privát kulcs jelszó

*(Ha ezek nincsenek beállítva, a workflow automatikusan debug kulccsal írja alá az APK-t.)*

### Helyi build

Szükséges: **JDK 17+** (CI-n JDK 21) és **Android SDK 37** (`build-tools;36.0.0`).

```bash
cd base
./gradlew :app:assembleRelease
```

Windows PowerShell alatt a `build-hangul.ps1` segédszkript is elérhető.

### Főbb könyvtárak

| Útvonal | Szerep |
|---|---|
| `release.json` | Verzió (`2.4.2-alen.2`), `versionCode`, `applicationId` (`alen.music`), `updateRepository` |
| `.github/workflows/build-release.yml` | Automatikus APK fordítás, aláírás és GitHub Release közzététel |
| `base/app/build.gradle.kts` | Android build konfiguráció, csomagnév, verzió, aláírás, `UPDATE_REPO` |
| `base/app/src/main/java/com/music/spotui/data/api/UpdateChecker.kt` | GitHub Releases frissítésellenőrző |
| `base/app/src/main/res/values-hu/` | Magyar felületi szövegek |
| `scripts/test_maintenance.py` | Csomag- és repóazonosságot ellenőrző tesztek |

## Felelősségkizárás

- Ez egy nem hivatalos, egyéni hobbi projekt, garancia nélkül („ahogy van” alapon). A Spotify változásai miatt bármely funkció bármikor leállhat.
- A projekt nem áll kapcsolatban a Spotify AB-val, nem hivatalos és nem élvezi a támogatását. A Spotify a Spotify AB védjegye.
- A hirdetésblokkolás és egyes bővítmények sérthetik a [Spotify felhasználási feltételeit](https://www.spotify.com/hu/legal/end-user-agreement/). A használat saját felelősségre történik.
- A dalszövegek és külső tartalmak a jogtulajdonosokéi; az app kizárólag a készüléken kéri le és tárolja őket.
- A YouTube lejátszásra a YouTube felhasználási feltételei vonatkoznak.
- Jogtulajdonosi kérés esetén az érintett rész eltávolításra kerül — jelezd [Issues](https://github.com/alen6265899/Alen-Music/issues) alatt.

## Forrás és licenc

A projekt az eredeti [Myspoti](https://github.com/kota-zo/myspoti) mintájára [**GPL-3.0**](LICENSE) licenc alatt érhető el. A harmadik féltől származó komponensek (Kuromoji, jsoup, Beat This!, ONNX Runtime, Spotui, BitChord stb.) részleteit a [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) és a [README_UPSTREAM.md](README_UPSTREAM.md) fájlokban találod.
