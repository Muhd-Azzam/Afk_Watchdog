# 🐕 Afk WatchDog — Minecraft Fabric Mod (1.21.11)

A **client-side Minecraft Fabric mod** untuk monitor siapa yang datang dekat kawasan korang masa tengah AFK dekat mob farm, raid farm, atau grinder. Kalau korang pernah balik AFK tengok trident dalam kill chamber tiba-tiba hilang atau ada orang campak barang sampah dalam inventory, mod ni memang dibuat untuk tangkap siapa pelakunya — termasuk dekat **offline-mode / cracked servers**.

> **100% client-side** — pakai je terus dekat mana-mana multiplayer server tanpa perlu install apa-apa dekat server.

---

## ✨ Features

1. **Nearby Player Detection & Proximity Radar**
   - Automatically scan dan detect mana-mana player yang masuk dalam detection radius korang (boleh adjust dari **8m hingga 128m**).
   - **Cracked / Offline-Mode Friendly**: Terus read username player dan render skin muka diorang *(termasuk 3D hat layer)* terus daripada client cache.
   - **Inspect Suspect Gear**: Tunjuk apa item yang player tu tengah pegang dekat *main-hand* serta *armor* yang diorang pakai.
   - **Dwell Time & Closest Distance**: Record berapa lama player tu lepak dekat kawasan korang dan jarak paling dekat diorang pernah datang.

2. **Inventory Tamper Monitor**
   - Monitor inventory korang setiap 0.5 saat masa tengah AFK.
   - Kalau ada item tiba-tiba bertambah *(contohnya orang saja campak dirt/junk untuk penuhkan inventory)* atau berkurang *(barang hilang)*, mod ni terus flag alert dan link dengan player paling dekat waktu kejadian.
   - Boleh toggle **ON / OFF** bila-bila masa dalam menu Settings.

3. **Close Contact Alert (< 6m) & Sound Alarm**
   - Bunyikan alarm note-block bell + hantar private alert dekat chat bila ada player baru masuk range, atau bila ada orang datang rapat dalam jarak **6 blocks** dari korang.

4. **Multi-Tab Interactive Control Panel (GUI)**
   Tekan <kbd>HOME</kbd> atau taip `/watchdog` untuk open menu dengan 3 tab:
   - **Radar & Players**: Live cards tunjuk semua player yang ada dekat sekitar korang sekarang — lengkap dengan gambar skin muka, jarak semasa & jarak paling dekat, held item, armor, dan dwell time.
   - **Incident Log**: "Black box" untuk session AFK korang. Record semua event (`ARRIVAL`, `DEPARTURE`, `CLOSE CONTACT`, `INVENTORY`) dengan timestamp & muka player. Ada button **Open Log** untuk terus buka file `logs/afk_watchdog.log`.
   - **Settings**: Senang nak enable/disable setiap feature — **Afk WatchDog**, **Sound Alarm**, **Chat Alerts**, **Close Contact (<6m)**, **Inventory Monitor**, **Screen HUD**, **Radius Slider** (`8m–128m`), **Log to File**, dan button **Change Keybinds...**.

5. **On-Screen HUD & Persistent Logs**
   - HUD overlay ringkas dekat bahagian *Top-Left* skrin tunjuk status kawasan selamat atau senarai player terdekat.
   - Semua kejadian disave automatik dalam `.minecraft/logs/afk_watchdog.log`, so even kalau korang disconnect atau game crash, bukti masih ada.
   - *Whitelist support*: Boleh tambah nama kawan dalam `config/afk_watchdog.json` (`"whitelist": ["NamaKawan"]`) supaya diorang tak trigger alarm.

---

## ⌨️ Controls & Commands

| Key / Command | Action |
|---|---|
| <kbd>HOME</kbd> | Open **Afk WatchDog Control Panel (GUI)** |
| <kbd>END</kbd> | Quick toggle **Afk WatchDog ON / OFF** |
| `/watchdog` atau `/watchdog gui` | Open Control Panel GUI |
| `/watchdog toggle` | Toggle monitoring ON / OFF |
| `/watchdog radius <8-256>` | Set detection radius (in blocks) |
| `/watchdog clear` | Clear incident history untuk session sekarang |

*(Keybind boleh ubah bila-bila masa dekat `Options → Controls → Key Binds` bawah kategori **Afk WatchDog**).*

---

## 📦 Installation

1. Pastikan korang dah install **Fabric Loader** (`>=0.19.0`) dan **Fabric API** untuk Minecraft `1.21.11`.
2. Download `afk_watchdog-1.0.0.jar` daripada bahagian [Releases](https://github.com/Muhd-Azzam/Afk_Watchdog/releases).
3. Copy je file `.jar` tu masuk dalam folder `.minecraft/mods/` korang (atau folder `mods/` instance Prism Launcher), lepas tu launch game.

---

## 🛠️ Tech Stack & Build

- **Language**: Java 21
- **Platform**: Minecraft `1.21.11` (Fabric Loader `0.19.5` + Fabric API `0.141.5+1.21.11`)
- **Build Tool**: Gradle + Fabric Loom `1.13.6`
- **Config Persistence**: JSON via Gson (`config/afk_watchdog.json`)
- **Log Output**: `logs/afk_watchdog.log`

### Build from Source
Ensure `JAVA_HOME` points to **JDK 21**, then run:
```powershell
.\gradlew.bat build
```
Output JAR akan generate dekat `build/libs/afk_watchdog-1.0.0.jar`. Copy je file `.jar` tu masuk dalam folder `mods/` Minecraft (Fabric) korang.

---

## 👤 Author & License

- **Author**: Azzam — [github.com/Muhd-Azzam](https://github.com/Muhd-Azzam)
- **License**: [MIT License](LICENSE)
