# context.md — Nangor Blast · Kelompok K02-A (Tubes IF2010 OOP 2026)

> **Untuk AI agent (Claude Code, dll.):** file ini adalah *single source of truth* tim.
> Baca seluruh file ini sebelum menulis kode. Ikuti struktur folder, nama kelas,
> konvensi penamaan, dan kontrak interface di bawah. Tanyakan dulu ke user **siapa dia**,
> cocokkan dengan tabel peran di §0, lalu hanya ubah file milik modul anggota itu (lihat §4). Kalau perlu
> mengubah interface bersama (§6), JANGAN langsung ubah — tulis usulan supaya dibahas di grup.
> Kelompok ini **hanya** mengerjakan map **Green Garden** dan boss **Draco**; abaikan
> map/boss lain di spesifikasi. Kalau file ini dan spesifikasi PDF bertentangan,
> **spesifikasi PDF yang menang**.

---

## 0. Identitas kelompok

| Item | Nilai |
|---|---|
| Kelompok | **K02-A** |
| Tipe map | **MAP TYPE A — Green Garden** |
| Boss | **Draco** |
| Mekanisme lingkungan | **Reinforced Block (`R`)** — hanya hancur oleh Pumped Bomb |
| Asisten pembimbing | Kak Benedict (kode: Null Cipher) — GitHub **`BP04`** (wajib di-invite ke repo) |
| Repo GitHub | https://github.com/clthnovaa/nangor-blast (private sampai Milestone 2) |

### Pembagian peran

| Peran | Lingkup (detail di §4) | Nama | NIM |
|---|---|---|---|
| Anggota 1 | Core Engine, Game Flow, Concurrency & Map | Daviandra Atharrayhan | 18225094 |
| Anggota 2 | Player, Input & View + repo, asistensi, pengumpulan, buklet & README | Clithina Lanova Fatin | 18225120 |
| Anggota 3 | Bomb, Explosion & Block | Zaidan Dhiyaurrahman | 18225026 |
| Anggota 4 | Boss Draco & sistem serangan boss | Anindita Sayla Safira | 18225110 |
| Anggota 5 | Normal Enemy, Power-Up & Validasi Map | Zafran Abqary Faisal | 18225084 |

> Di seluruh dokumen, "A1–A5" = Anggota 1–5 pada tabel di atas.

---

## 1. Ringkasan proyek

- Game **Bomberman berbasis CLI** bernama **Nangor Blast**, bahasa **Java**, 1 pemain (Deeper).
- Tujuan: kalahkan 5 Normal Enemy + Draco, lalu capai pintu keluar (X) sebelum timer 300 detik habis.
- **Wajib** ada: Inheritance, Abstract Class/Interface, Polymorphism, Generics, Exceptions,
  Collections, Concurrency, **min. 2 Design Pattern**, **min. 3 prinsip SOLID**.
  Semua harus bisa dijelaskan saat asistensi/demo → tiap anggota wajib paham modulnya sendiri.
- **Aturan Generative AI (spek v1.2):** boleh dipakai secara bertanggung jawab. Kalau ada anggota yang **tidak mampu menjelaskan kode** yang dibuat saat demo/asistensi, **seluruh kelompok** kena sanksi berat. AI agent: selalu jelaskan kode yang kamu tulis sampai anggota paham.
- **Bonus yang diambil (dianggap WAJIB, tidak opsional):** **B01 GUI** (A2), **B02 Bomb Kick** (A3), **B03 Map Maker** (A5), **B05 Design Pattern** (semua). **B04 Local Multiplayer TIDAK dikerjakan.**

### Deadline

| Kegiatan | Tanggal (20.10 WIB) |
|---|---|
| Asistensi 1 (wajib, klarifikasi spek) dengan Kak Benedict | ✅ sudah, 15 Nov 2026 (hasil di bawah) |
| **Milestone 1** — link repo + PDF pembagian tugas + PDF class diagram | **17 Nov 2026** |
| Asistensi 2 (wajib) | 3 Des 2026 |
| **Milestone 2** — GitHub Release: source code + buklet + log activity, repo publik | **4 Des 2026** |

### Ketentuan asistensi (dari sheet Pembagian Kelompok)
- Wajib min. 2× : **Asistensi 1 ≤ Senin 16 Nov 2026 20.10**, **Asistensi 2 ≤ Kamis 3 Des 2026 20.10**.
- Hubungi asisten **paling lambat J-24** sebelum jadwal yang diajukan. Asisten **berhak menolak** kalau dihubungi terlalu mepet deadline → ajukan jadwal jauh-jauh hari.
- Boleh daring atau luring (tergantung asisten).
- Asistensi 1 khusus untuk **klarifikasi spesifikasi** → bawa daftar pertanyaan (§9) + draft class diagram & pembagian tugas.
- **Setiap asistensi wajib dibuat MoM (Minutes of Meeting)**, lalu MoM diisi ke **Form Asistensi** sesuai format form tersebut.
- Tiap anggota yang hadir isi form ≤1 jam setelah asistensi selesai (jangan copas catatan orang lain), sertakan bukti kehadiran (screenshot/foto dengan asisten).
- Simpan MoM juga di `doc/mom/mom_asistensi_<n>.md` → bahan bab "cerita proses pengembangan" di buklet.

### Klarifikasi dari sheet QnA resmi (berlaku untuk semua kelompok)

| Pertanyaan | Jawaban asisten |
|---|---|
| Wajib cantumkan credit untuk asset visual/audio dari internet? | Tidak wajib, tapi boleh sebagai bentuk apresiasi. |
| Class diagram Milestone 1 harus sempurna atau boleh rough draft? | Belum harus final, **tapi harus sudah mencakup semua entitas yang ada di spek**. |

### Hasil Asistensi 1 (15 Nov 2026, Kak Benedict)
- **Build tool:** siapkan Gradle/Maven **sebelum** mulai implementasi → kelompok memilih **Gradle** (lihat §2).
- **Bonus:** jangan ditulis "opsional"; tentukan dari sekarang dan anggap wajib. Disarankan Design Pattern & GUI → lihat daftar bonus di §1.
- **Remote Detonator** (layout Green Garden tidak punya `r`): representasi bebas asal intuitif, jelas, dan tidak melanggar spek, **tetapi harus tampil di map (tidak disembunyikan di balik block)**. Kelompok memakai simbol **`r`** sesuai legenda F07.2 (lihat §9).
- **Aturan class diagram** (lihat juga §4 "Tugas bersama"):
  - Parameter method **tidak perlu ditulis** (cukup `+ takeDamage() : void`); tipe kembalian tetap ditulis.
  - Class generic cukup namanya, mis. `Grid` (tanpa `<T>`).
  - Constraint boleh ditulis atau tidak. Enum boleh dibiarkan sebagai kotak sendiri.
  - Setiap class wajib punya garis pemisah antara atribut dan method.
  - Class diagram final **digabung** jadi satu dan harus menjelaskan hubungan antar-entitas seluruh proyek (boleh dikelompokkan per package). Boleh dibuat otomatis dengan IntelliJ dari kode, atau tetap draw.io.

### Revisi spesifikasi yang perlu diperhatikan
- **v1.2 (15 Nov) — F02.3 poin 10:** setiap jenis Bomb (Normal, Pumped, Remote) **harus punya tampilan berbeda** di layar → simbol disepakati A2 (renderer) & A3 (bomb), lalu dicatat di §9.

### Format Log Activity (dari spek, minimal)
Satu dokumen gabungan, satu tabel per anggota:

| Nama / NIM | Kegiatan | Hasil |
|---|---|---|
| *(baris berikutnya: tanggal)* | Kegiatan yang dilakukan | Status, mis. "Fitur A lancar tanpa bug" / "Class B masih ada bug X" |

---

## 2. Tech stack (disepakati, jangan diganti tanpa diskusi)

| Hal | Pilihan |
|---|---|
| Java | **JDK 21** (LTS). Jangan pakai fitur di atas Java 21 (`build.gradle.kts` mengunci `release = 21`). |
| Build | **Gradle 9.9.1 lewat Gradle Wrapper** (`gradlew` / `gradlew.bat`, tidak perlu install Gradle), Kotlin DSL `build.gradle.kts`. **Makefile** (wajib di spek) hanya memanggil Gradle. |
| Terminal I/O real-time | **Lanterna 3.1.3** (`com.googlecode.lanterna:lanterna`), sudah ada di `build.gradle.kts`. |
| GUI (**bonus B01, wajib**) | **Java Swing** (bawaan Java, tanpa library). Dipegang A2. Arsitektur MVC: GUI = `Renderer` lain (`GuiRenderer`), logika game tidak berubah. |
| Logging | `java.util.logging` (bawaan Java), log ke file `logs/game.log` (jangan `System.out.println` untuk debug — ganggu tampilan map) |
| Test | **JUnit 5** (sudah ada di `build.gradle.kts`), test di `src/test/java`. |

Library baru **hanya** ditambahkan lewat `dependencies { ... }` di `build.gradle.kts`, setelah dibahas di grup (A1 yang merawat build). Jangan menaruh file `.jar` manual.

Target Makefile:
- `make build` → `gradlew build installDist` (compile + test + siapkan program di `build/install/`)
- `make run` → build, lalu jalankan `build/install/nangor-blast/bin/nangor-blast` (bukan `gradlew run`, karena input real-time Lanterna sering tidak jalan di dalam Gradle)
- `make test` → `gradlew test`
- `make clean` → `gradlew clean`

Tanpa `make`: Windows `gradlew.bat build installDist` lalu `build\install\nangor-blast\bin\nangor-blast.bat`; macOS/Linux `sh gradlew build installDist` lalu `./build/install/nangor-blast/bin/nangor-blast`.

---

## 3. Struktur repository

```
nangor-blast/
├── Makefile                  # build / run / test / clean → memanggil Gradle (lihat §2)
├── README.md                 # deskripsi, cara build & run, pembagian tugas, daftar fitur + status
├── context.md                # file ini
├── build.gradle.kts          # dependency (Lanterna, JUnit), Java 21, mainClass
├── settings.gradle.kts       # nama proyek: nangor-blast
├── gradlew, gradlew.bat      # Gradle Wrapper
├── gradle/wrapper/           # versi Gradle (9.9.1) + checksum
├── .gitignore                # build/, .gradle/, logs/, folder IDE
├── .gitattributes            # akhir baris (gradlew = LF)
├── config/                   # file yang dimuat program (ikut jadi resource lewat build.gradle.kts)
│   └── maps/
│       └── green_garden.txt  # layout §9 (dibuat A1 saat implementasi MapLoader)
├── custom_maps/              # map buatan pemain dari Map Maker B03 (dibuat saat program jalan)
├── doc/                      # PDF: pembagian tugas, class diagram, buklet, log activity
└── src/
    ├── main/java/com/nangorblast/
    │   ├── Main.java         # A1 — titik masuk (mainClass di build.gradle.kts)
    │   ├── core/             # A1
    │   ├── entity/           # base class bersama (A1, review semua)
    │   ├── exception/        # A1 (semua boleh tambah exception baru)
    │   ├── controller/       # A2
    │   ├── view/             # A2 (TerminalRenderer + GUI Swing)
    │   ├── entity/player/    # A2
    │   ├── entity/bomb/      # A3 (termasuk Bomb Kick)
    │   ├── entity/explosion/ # A3
    │   ├── entity/block/     # A3
    │   ├── entity/boss/      # A4
    │   ├── entity/enemy/     # A5 (Enemy base: A1)
    │   ├── entity/powerup/   # A5
    │   ├── map/              # A1 (MapValidator: A5)
    │   ├── mapmaker/         # A5 (bonus B03 Map Maker)
    │   └── util/             # bersama (Position, Direction, Grid<T>) — PathFinder milik A5
    └── test/java/com/nangorblast/...   # unit test, struktur folder mengikuti main
```

Struktur `src/main/java` dan `src/test/java` adalah **aturan baku Gradle**, jangan diubah. Folder package dibuat oleh pemiliknya saat mulai menulis kode; `.gitkeep` boleh dihapus setelah folder berisi file. Kode di `src/main/java/com/nangorblast/...` memakai deklarasi `package com.nangorblast...;` yang sesuai foldernya.

---

## 4. Pembagian tugas & PIC

> PIC = penanggung jawab: dia yang menulis, menguji, dan menjelaskan modul itu saat demo.
> Anggota lain boleh bantu lewat PR.

> **Prinsip pembagian:** jalur utama game (map dimuat → player bergerak → bomb meledak → block
> hancur) dipegang A1, A2, A3. Modul A4 dan A5 dirancang **terpisah** — bisa dikerjakan dan
> diuji sendiri, lalu "dicolokkan" belakangan tanpa menghambat modul lain. Tenggat internal
> A4 & A5 lebih awal (lihat §11) supaya ada jeda kalau perlu dibantu anggota lain.

### Anggota 1 (A1) — Daviandra · Core Engine, Game Flow, Concurrency & Map
Package: `core`, `entity` (base), `exception`, `map` (kecuali `MapValidator`).
- Menjaga build tetap jalan: membuat `src/main/java/com/nangorblast/Main.java` dan merawat `build.gradle.kts` + `Makefile` setelah kerangka Gradle dipasang A2. Library baru ditambahkan di `dependencies` `build.gradle.kts` setelah dibahas di grup.
- `GameEngine`: inisialisasi (F00.2), restart (F00.4), menjalankan semua thread (§7), cek WIN/LOSE (F09.4).
- `GameContext`: pemegang seluruh state dunia + lock (§7).
- `GameState` (MENU, PLAYING, PAUSED, WIN, LOSE) + transisi, pause/resume (F09.5).
- `GameTimer` (300 detik, berhenti saat PAUSED), `ScoreManager` (F08).
- `GameConfig`: semua konstanta angka (§8).
- `EventBus` (Observer) untuk event lintas modul (enemy mati → skor, block hancur → power-up, dll.).
- Base class/interface bersama: `Entity`, `Tickable`, `Damageable`, `Obstacle` (§6), serta `Enemy` (abstract) yang jadi induk `NormalEnemy` (A5) dan `BossEnemy` (A4) — supaya A4 & A5 tidak saling menunggu.
- `MapLoader`: baca `config/maps/green_garden.txt` → `GameMap` + entitas awal (pakai `EntityFactory`, Factory). Harus bisa memuat map dari **file mana pun** (dipakai juga untuk map buatan Map Maker B03), dan mengenali simbol power-up legenda F07.2 (minimal `r` untuk Remote Detonator, lihat §9).
- **B05:** menyusun penjelasan design pattern seluruh anggota untuk buklet.
- `GameMap` + `Tile`/`TileType`: query `isWalkable`, `blocksExplosion`, `getBlockAt`, `removeBlock`, dll.
- **Dokumen:** memperbarui bagian cara build & run di README kalau ada perubahan; **buklet:** menyusun bagian Design Pattern (kumpulkan & rapikan penjelasan pattern dari tiap anggota).

### Anggota 2 (A2) — Clithina · Player, Input (Controller) & Tampilan (View) + Repo, Asistensi & Dokumen
Package: `entity/player`, `controller`, `view`.
- `Player` (F01): atribut, gerak 4 arah + speed, nyawa, invulnerable 1,5 dtk, respawn + cari tile kosong terdekat, pilihan jenis bomb, `remoteUnlocked`.
- `InputHandler` (thread `user-input`, Lanterna) → hasilkan `Command` ke `BlockingQueue<Command>`.
- Command pattern: `MoveCommand`, `PlaceBombCommand`, `SelectBombTypeCommand`, `DetonateCommand`, `PauseCommand`.
- Kontrol default: `W/A/S/D` gerak, `B` pasang bomb, `E` toggle Normal/Pumped, `Q` detonate, `P` pause.
- `Renderer` (interface) + `TerminalRenderer` (Lanterna): gambar map, entitas, `*` explosion, `!` warning, HUD (nyawa, skor, timer, jenis bomb terpilih, kapasitas). **Tiap jenis bomb tampil beda** (spek v1.2 F02.3 poin 10, simbol di §9).
- `MenuView` (Start Game / How to Play / Exit, validasi input F09.1), `PauseView` (resume / restart / menu), `GameOverView` (skor akhir). `MenuOption` ditambah **`MAP_MAKER`** dan **`PLAY_CUSTOM_MAP`** untuk bonus B03.
- **Bomb Kick (B02, bersama A3):** di `Player.move()`, kalau tile tujuan berisi bomb aktif → panggil `bomb.kick(arah)` dan player tetap di tempat (kontrak lengkap di §6).
- **Bonus B01 GUI (Java Swing):** `GuiRenderer` (implementasi `Renderer`) + input keyboard GUI yang menghasilkan `Command` yang sama ke queue. Logika game tidak boleh bergantung pada GUI/terminal. Anggota yang modulnya selesai lebih dulu membantu GUI.
- **Repo & pengumpulan:** membuat repository GitHub + **kerangka build Gradle** (wrapper, `build.gradle.kts`, struktur `src/main/java`, Makefile, README, `.gitignore`), invite semua anggota + asisten (`BP04`); mengumpulkan Milestone 1 & Milestone 2 (GitHub Release).
- **Asistensi:** menghubungi Kak Benedict untuk jadwal; memastikan MoM & Form Asistensi diisi.
- **Class diagram:** menggabungkan bagian semua anggota menjadi satu PDF (Milestone 1 & versi final).
- **Buklet:** template & layout (A5, ≤15 halaman), cover, nama–peran–pembagian tugas, cerita proses pengembangan, menyatukan tulisan anggota, finalisasi PDF.
- **README.md:** deskripsi program, pembagian tugas, daftar fitur + status termasuk cara build & run (A1 memperbarui kalau ada perubahan).
- **Log Activity:** menggabungkan log semua anggota menjadi satu dokumen.

### Anggota 3 (A3) — Zaidan · Bomb, Explosion & Block
Package: `entity/bomb`, `entity/explosion`, `entity/block`.
- `Bomb` (abstract) → `NormalBomb` (3 dtk), `PumpedBomb` (4,5 dtk, range +2 maks 7, **hancurkan Reinforced**, 2 dmg boss), `RemoteBomb` (tanpa fuse, meledak via DETONATE). `BombType` enum, `BombFactory` (Factory).
- Aturan F02.3: tile valid, tidak bisa ditumpuk, kapasitas dikembalikan setelah meledak, fuse real-time & ikut pause.
- `Explosion` (0,5 dtk) + `ExplosionCalculator`: penyebaran 4 arah + tengah, aturan berhenti F03.2 poin 7–11, chain reaction **dengan batas** (pakai `Set` bomb yang sudah terpicu supaya tidak loop).
- `Block` (abstract) → `IndestructibleBlock`, `DestructibleBlock` (30% menjatuhkan 1 power-up acak saat hancur; **tidak** menyembunyikan Remote Detonator, lihat §9), **`ReinforcedBlock`** (mekanisme utama Green Garden: menahan semua explosion, hanya hancur oleh Pumped, explosion tetap berhenti di tile itu).
- **Bonus B02 Bomb Kick (wajib):** `Bomb` punya `moving`, `kickDirection`, `kick(Direction)`; gerakan bomb diproses di `update()` (thread `bomb-map-loop`). Kontrak dengan A2 di §6.
- Bersama A2: tentukan **simbol berbeda** untuk Normal, Pumped, dan Remote Bomb (spek v1.2 F02.3 poin 10), catat di §9.
- **Dokumen (buklet):** user manual — cara menjalankan program, kontrol, menu (bahan kontrol & menu dari A2); deskripsi gameplay — tujuan permainan & map Green Garden.

### Anggota 4 (A4) — Anindita · Boss Draco & Sistem Serangan Boss
Package: `entity/boss`.
- `BossEnemy` (abstract): health 8, 2 fase (fase 2 saat health ≤ 4), siklus **WARNING (1 dtk) → ACTIVE (durasi pola) → COOLDOWN (5 dtk)**; rentan di 4 dtk pertama cooldown **hanya** setelah Fire Breath atau Swoop.
- Pemilihan pola acak dari pola yang `isUsable`, tidak sama 2× berturut-turut kalau masih ada pilihan lain. Arah & target dikunci saat WARNING mulai.
- `AttackPattern` (interface, Strategy) + 4 pola Draco (§9): `FireBreathAttack`, `BiteAttack`, `SwoopAttack`, `WingGustAttack`.
- `Draco extends BossEnemy`. Serangan berhenti di Block & tidak merusak block. Damage ke player via kontak juga.
- Integrasi dengan `TerminalRenderer` (A2) untuk menampilkan tile `!` saat WARNING.
- **Dokumen (buklet):** deskripsi gameplay boss Draco (pola serangan, cara mengalahkan).

### Anggota 5 (A5) — Zafran · Normal Enemy, Power-Up & Validasi Map
Package: `entity/enemy` (kecuali `Enemy` base), `entity/powerup`, `map/MapValidator`, `util/PathFinder`.
- `NormalEnemy` (abstract, extends `Enemy`, 1 health, 100 poin) → `PatrolEnemy`, `ChaseEnemy` (state PATROL ↔ CHASE, deteksi 3 tile, kembali ke jalur patrol). Total tepat 5.
- `PathFinder` (BFS) — dipakai `ChaseEnemy` & `MapValidator`.
- `MapValidator` (F00.3): ukuran 14×10, tepat 1 P / 5 E / 1 B / 1 X, spawn di tile walkable & tidak bertumpuk, jalur ke boss & exit ada (BFS; anggap `D` dan `R` bisa dibuka). Gagal → `InvalidMapException`. Dipanggil `MapLoader` (A1).
- `PowerUp` + `PowerUpType` (BOMB_UP, FIRE_UP, SPEED_UP, REMOTE_DETONATOR, HEART) + efek (Strategy `PowerUpEffect`). **Min. 1 Remote Detonator dijamin ada dan terlihat di map** sebagai `r` (lihat §9).
- **Bonus B03 Map Maker (wajib), package `mapmaker`:** pemain menyusun map, divalidasi `MapValidator`, disimpan ke `custom_maps/<nama>.txt` dengan **format sama persis** seperti `green_garden.txt`, lalu dimainkan lewat `MapLoader` (A1). Dibuka dari menu (A2: `MAP_MAKER`, `PLAY_CUSTOM_MAP`). Tampilan disamakan gayanya dengan terminal/GUI milik A2. Kontrak di §6.
- **Dokumen (buklet):** deskripsi gameplay — Normal Enemy & Power-Up.

### Tugas bersama (semua)
- Class diagram bagian sendiri (Milestone 1), lalu perbarui lagi sesuai kode akhir untuk class diagram final (Milestone 2). Kirim ke A2 untuk digabung. Ikuti aturan dari asistensi (§1): **tanpa parameter method**, generic tanpa `<T>`, ada garis pemisah atribut–method; style draw.io: bentuk **Class** bawaan, satu baris per atribut/method; extends = garis penuh + segitiga kosong, implements = putus-putus (Pattern: dashed, bukan Flow Animation) + segitiga kosong, association = garis penuh + panah terbuka, dependency = putus-putus + panah terbuka.
- **B05:** terapkan design pattern di modul sendiri (§10) dan tulis 1 paragraf penjelasannya (pattern apa, kenapa dipilih, class mana) → kirim ke A1.
- Unit test modul sendiri + ikut integration test sebelum demo.
- Isi **Log Activity** sendiri tiap kali kerja (format: Waktu | Kegiatan | Hasil) → A2 menggabungkan.
- Hadir asistensi & isi Form Asistensi masing-masing.
- Paham konsep OOP yang ada di modul sendiri (untuk demo).

### Pembagian buklet (Milestone 2 — A5, ≤15 halaman, PDF)

| Bagian buklet (wajib menurut spek) | Penulis |
|---|---|
| Template, layout & cover (nama/nomor kelompok, nama & NIM anggota) | A2 |
| User manual (cara menjalankan, kontrol, menu, **Bomb Kick, Map Maker, mode GUI**) | A3 (bahan Map Maker dari A5, GUI dari A2) |
| Deskripsi gameplay — tujuan permainan & map Green Garden | A3 |
| Deskripsi gameplay — Normal Enemy & Power-Up | A5 |
| Deskripsi gameplay — boss Draco | A4 |
| Nama, peran & pembagian tugas | A2 |
| Struktur final objek (class diagram final) | Semua (bagian masing-masing) → digabung A2 |
| Design pattern yang digunakan | Semua (paragraf masing-masing) → disusun A1 |
| Cerita proses pengembangan (rancangan awal, perubahan & alasannya) | A2 (bahan: MoM, log activity), A1 bantu bagian teknis |
| Finalisasi & export PDF | A2 |

Tenggat tulisan anggota ke A2: **30 Nov 2026** (supaya ada waktu menyusun sebelum 4 Des).

---

## 5. Konvensi penamaan & kode

| Elemen | Gaya | Contoh |
|---|---|---|
| Package | lowercase, tanpa underscore | `com.nangorblast.entity.bomb` |
| Class / Interface / Enum | **PascalCase** | `PumpedBomb`, `AttackPattern`, `GameState` |
| Interface | kata sifat/kemampuan, tanpa prefix `I` | `Tickable`, `Damageable` |
| Method & variabel | **camelCase** | `placeBomb()`, `blastRange`, `isWalkable()` |
| Konstanta (`static final`) | **UPPER_SNAKE_CASE** | `NORMAL_FUSE_MS`, `MAP_WIDTH` |
| Nilai enum | UPPER_SNAKE_CASE | `REMOTE_DETONATOR`, `PLAYING` |
| Boolean | awali `is` / `has` / `can` | `isActive()`, `hasRemote()`, `canPlaceBomb()` |
| File map / config | snake_case | `config/maps/green_garden.txt` |
| Test class | `<NamaKelas>Test` | `ExplosionCalculatorTest` |

Aturan kode:
- Atribut `private` (atau `protected` kalau memang untuk subclass) + getter/setter seperlunya. Tidak ada field `public` non-final.
- Waktu internal pakai **milidetik `long`** (`fuseRemainingMs`), bukan `Thread.sleep` per objek.
- Koordinat: `Position(x, y)` **0-indexed**, `x` = kolom (0..13), `y` = baris (0..9). (Layout di spek 1-indexed → kurangi 1.)
- Jangan hardcode angka gameplay — ambil dari `GameConfig`.
- Exception kustom turunan `GameException` (checked untuk error yang bisa ditangani, mis. `InvalidMapException`).
- Logging: `private static final Logger log = Logger.getLogger(NamaKelas.class.getName());` (`java.util.logging.Logger`)
- Javadoc singkat untuk tiap class & method public.

### Git workflow
- Branch utama: `main` (selalu bisa build), `dev` (integrasi).
- Branch kerja: `feature/<modul>-<deskripsi>`, contoh `feature/bomb-pumped-bomb`, `fix/enemy-chase-stuck`.
- Commit: Conventional Commits — `feat(bomb): add PumpedBomb`, `fix(map): ...`, `test(...)`, `docs(...)`.
- Merge ke `dev` lewat **Pull Request**, minimal 1 reviewer dari anggota lain. `dev` → `main` oleh A1 setelah integration test.
- Jangan commit `build/`, `.gradle/`, file `.class`, `logs/`, atau folder pengaturan IDE (`.vscode/`, `.idea/`). Semua sudah ada di `.gitignore`, tapi tetap **cek daftar file di GitHub Desktop sebelum commit**.
- Sebelum mulai kerja: ambil `main` terbaru (Fetch → Pull), lalu di branch sendiri **Branch → Update from main**.

---

## 6. Kontrak interface bersama (jangan diubah sepihak)

```java
// util
public record Position(int x, int y) { Position move(Direction d); int manhattan(Position o); }
public enum Direction { UP, DOWN, LEFT, RIGHT; int dx(); int dy(); }
public class Grid<T> { T get(Position p); void set(Position p, T v); boolean inBounds(Position p); } // GENERICS

// entity (base)
public interface Tickable   { void update(long deltaMs, GameContext ctx); }
public interface Damageable { void takeDamage(int amount, DamageSource source); boolean isAlive(); }
public interface Obstacle   { boolean blocksMovement(); boolean blocksExplosion(); }
public abstract class Entity { protected Position position; protected boolean active; /* getter */ }

// DamageSource menyimpan activationId unik per serangan/ledakan,
// supaya player tidak kena damage berulang dari aktivasi yang sama (F01.2.2).
public record DamageSource(DamageType type, long activationId, Entity origin) {}

// core
public class GameContext {             // satu-satunya pemegang state dunia
    GameMap getMap(); Player getPlayer();
    List<Enemy> getEnemies(); List<Bomb> getBombs(); List<Explosion> getExplosions();
    List<PowerUp> getPowerUps(); EventBus getEventBus(); ScoreManager getScore();
    <R> R read(Supplier<R> action);    // ambil read-lock
    void write(Runnable action);       // ambil write-lock
}
public enum GameEventType { ENEMY_KILLED, BOSS_KILLED, BLOCK_DESTROYED, PLAYER_HIT, PLAYER_DIED,
                            BOMB_EXPLODED, POWERUP_TAKEN, EXIT_REACHED }

// controller
public interface Command { void execute(GameContext ctx); }

// view
public interface Renderer { void render(GameSnapshot snapshot); void showMessage(String msg); }

// boss
public interface AttackPattern {
    String getName();
    boolean isUsable(BossEnemy boss, GameContext ctx);
    Set<Position> computeTargetTiles(BossEnemy boss, GameContext ctx); // dipanggil saat WARNING mulai
    long getDurationMs(int phase);
    boolean makesBossVulnerable();
}

// bomb (bonus B02 Bomb Kick) — tambahan di class Bomb milik A3
public abstract class Bomb extends Entity implements Tickable {
    // ... atribut lain milik A3 ...
    protected boolean moving;
    protected Direction kickDirection;
    public void kick(Direction d);      // dipanggil Player.move() (A2)
    public boolean isMoving();
}

// map (bonus B03 Map Maker)
public class MapLoader { GameContext load(Path mapFile) throws InvalidMapException; } // A1, file mana pun
public class MapValidator { void validate(char[][] layout) throws InvalidMapException; } // A5
```

### Kontrak Bomb Kick (A2 ↔ A3)
1. Player menendang bomb dengan **bergerak ke tile yang berisi bomb aktif**. Player **tetap di tempat** (F01.2.5 poin 2: player tidak bisa masuk tile bomb), lalu bomb bergerak ke arah gerakan player.
2. **A2** (`Player.move()`, di dalam `ctx.write(...)`): kalau tile tujuan berisi bomb → `bomb.kick(arah)`; selain itu gerak biasa.
3. **A3** (`Bomb.kick()` + `update()` di thread `bomb-map-loop`): bomb bergerak 1 tile per langkah sampai menabrak block, batas map, bomb lain, enemy, atau player (spek B02). **Fuse tetap berjalan**, bomb yang bergerak tetap bisa meledak berantai. Semua jenis bomb (termasuk Remote) bisa ditendang.
4. Kemampuan menendang **selalu tersedia sejak awal** (spek B02 tidak menyebut power-up). ⚠️ Asumsi kelompok, konfirmasi ke asisten kalau ragu.

### Kontrak Map Maker (A5 ↔ A1, A2)
1. Format map buatan pemain **sama persis** dengan `config/maps/green_garden.txt` (14×10, simbol legenda F07.2), disimpan di `custom_maps/<nama>.txt`.
2. Sebelum disimpan **dan** sebelum dimainkan, map dicek `MapValidator.validate(...)` (A5). Gagal → `InvalidMapException` + pesan ke pemain.
3. Map dimuat lewat `MapLoader.load(path)` (A1) yang sama dengan map Green Garden.
4. Menu utama (A2) menyediakan pilihan **Map Maker** dan **Main map buatan**; tampilan Map Maker (A5) mengikuti gaya terminal/GUI milik A2.

---

## 7. Desain concurrency (A1 PIC, semua wajib patuh)

Mengikuti flowchart F09.3 di spek: **GAME PROCESS → (paralel: USER INPUT → PLAYER ACTION | ENEMY LOOP | BOMB & MAP LOOP) → PRINT MAP → IS GAME OVER? → (NO: ulang / YES: STOP)**.
Nama thread sengaja disamakan dengan kotak di flowchart supaya gampang dijelaskan saat demo.

| Thread (diberi nama) | Kotak flowchart | PIC | Tugas |
|---|---|---|---|
| `user-input` | USER INPUT | A2 | baca keyboard → `BlockingQueue<Command>` |
| `player-action` (tick ±50 ms) | PLAYER ACTION | A2 | ambil command dari queue → `command.execute(ctx)` |
| `enemy-loop` (tick ±100 ms) | ENEMY LOOP | A5 + A4 | update Normal Enemy (A5) & Draco (A4) |
| `bomb-map-loop` (tick ±50 ms) | BOMB & MAP LOOP | A3 | update fuse bomb, explosion, block hancur |
| `print-map` (±30 fps) | PRINT MAP | A2 | ambil `GameSnapshot` (read-lock) → `Renderer.render()` |
| `game-timer` (1 dtk) | — | A1 | kurangi timer saat PLAYING |

`GameEngine` (A1) menjalankan semua thread di atas lewat `ScheduledExecutorService`, lalu setiap tick
mengecek **IS GAME OVER?** (WIN/LOSE, F09.4). Kalau YES: hentikan semua loop (`shutdown()`), tampilkan skor akhir.

Aturan:
1. **Satu lock saja**: `ReentrantReadWriteLock` di `GameContext`. Semua perubahan state lewat `ctx.write(...)`, semua baca untuk render lewat `ctx.read(...)`. Satu lock = tidak mungkin deadlock karena urutan lock.
2. Jangan ambil lock lain di dalam callback EventBus.
3. Semua timer objek (fuse, durasi explosion, warning/cooldown boss, dll.) dihitung lewat `update(deltaMs)`. Saat PAUSED, loop tidak memanggil `update` → otomatis semua berhenti (F09.5).
4. Koleksi bersama pakai `CopyOnWriteArrayList` atau hanya dimodifikasi di dalam write-lock.
5. Tidak boleh `Thread.sleep` di dalam lock.

---

## 8. Konstanta gameplay (`GameConfig`)

| Konstanta | Nilai |
|---|---|
| `MAP_WIDTH` × `MAP_HEIGHT` | 14 × 10 |
| `GAME_DURATION_S` | 300 |
| Player: nyawa awal / maks | 3 / 5 |
| Player: kapasitas bomb awal / maks | 1 / 3 |
| Player: blast range awal / maks | 1 / 5 |
| Speed Up | +50% per item, maks +100% |
| `INVULNERABLE_MS` setelah respawn | 1500 |
| `NORMAL_FUSE_MS` / `PUMPED_FUSE_MS` | 3000 / 4500 |
| Pumped range | blastRange + 2, maks 7 |
| `EXPLOSION_DURATION_MS` | 500 |
| Damage ke boss rentan | Normal/Remote 1, Pumped 2 |
| Chase detection | 3 tile |
| Draco health | 8; fase 2 saat health ≤ 4 |
| Boss warning / cooldown / rentan | 1000 / 5000 / 4000 ms pertama cooldown |
| Power-up drop dari Destructible | 30%, pilih 1 jenis acak |
| Skor | Normal Enemy 100, Draco 500, sisa nyawa 100/nyawa, sisa timer 10/dtk (bonus hanya saat WIN) |

---

## 9. Map Green Garden & Boss Draco

### Layout — isi `config/maps/green_garden.txt`
Disalin persis dari spek F07.3.1 (simbol legenda F07.2: `#` indestructible, `D` destructible, `R` reinforced, `.` walkable, `P` player, `E` normal enemy, `B` boss, `X` exit).

```
##############
#P..D...D...X#
#.#.###.#.D..#
#.#...#..E##.#
#D..R...R....#
###.###.###E.#
#.E.D...#....#
#.###.#...B..#
#E....D.....E#
##############
```

Posisi penting (0-indexed `x,y`): Player `(1,1)`, Exit `(12,1)`, Draco `(10,7)`,
Normal Enemy `(9,3)`, `(11,5)`, `(2,6)`, `(1,8)`, `(12,8)`, Reinforced `(4,4)`, `(8,4)`.

**Remote Detonator (F06.3 poin 9) — sudah dijawab asisten (Asistensi 1):** layout tidak punya `r`, jadi kelompok menaruh **1 Remote Detonator yang terlihat di map** dengan simbol **`r`** (legenda F07.2) pada satu tile walkable. **Tidak boleh disembunyikan di dalam block.** Posisi tile-nya ditentukan A1 (layout map) bersama A5 (power-up), lalu dicatat di sini. Susunan block dari spek **tidak diubah** (F07.1 poin 5); `r` hanya menempati satu tile `.` yang bisa dicapai player. Karena F06.3 poin 9 berlaku untuk **setiap map**, `MapValidator` juga memastikan map buatan Map Maker punya minimal satu `r`.

**Simbol tampilan** (diisi setelah disepakati):
| Objek | Simbol |
|---|---|
| Normal Bomb / Pumped Bomb / Remote Bomb | *belum disepakati — harus berbeda (spek v1.2 F02.3 poin 10), ditentukan A2 & A3* |
| Explosion / Warning | `*` / `!` (legenda F07.2) |
| Power-up | `+` Bomb Up, `f` Fire Up, `s` Speed Up, `r` Remote Detonator, `h` Heart (legenda F07.2) |

**Masih belum jelas:** apakah area pertarungan Draco dibatasi (F05.3.1 poin 6 menyebut "batas area pertarungan", tapi layout tidak menandainya), atau Draco boleh bergerak (Swoop) ke seluruh map? → A4 tanyakan ke asisten lewat chat.

### Pola serangan Draco (A4)
Draco **rentan setelah Fire Breath dan Swoop**.

| Pola | Area | Fase 1 | Fase 2 |
|---|---|---|---|
| Fire Breath | garis lurus ke arah player (satu baris/kolom), berhenti di block | 1 dtk | 0,5 dtk |
| Bite | 1 tile tepat di depan Draco; hanya dipakai jika player dalam jangkauan | 0,75 dtk | jangkauan 2 tile di depan |
| Swoop | Draco bergerak lurus ke posisi player; hanya jika satu baris/kolom; berhenti saat sampai target/terhalang | 1 dtk | 0,5 dtk |
| Wing Gust | 8 tile di sekeliling Draco (termasuk diagonal) | 1 dtk | 24 tile (radius 2) |

---

## 10. Pemetaan konsep OOP wajib → lokasi kode (untuk demo)

| Konsep | Di mana |
|---|---|
| Inheritance | `Bomb`→`NormalBomb/PumpedBomb/RemoteBomb`, `Block`→3 jenis, `Enemy`→`NormalEnemy`/`BossEnemy`→`Draco` |
| Abstract class / Interface | `Entity`, `Bomb`, `Block`, `Enemy`, `BossEnemy`; `Tickable`, `Damageable`, `Command`, `AttackPattern`, `Renderer` |
| Polymorphism | `List<Tickable>` di-`update()` seragam; `bomb.explode()` beda per jenis; `pattern.computeTargetTiles()` |
| Generics | `Grid<T>`, `EventBus.subscribe(Class<E>, Consumer<E>)`, `PathFinder` |
| Exceptions | `GameException`, `InvalidMapException`, `InvalidMoveException`, `BombPlacementException`, `InvalidMenuInputException` |
| Collections | `List`, `Set` (chain explosion, target tile), `Map<Position, Tile>`, `BlockingQueue<Command>`, `EnumMap` |
| Concurrency | §7 — thread bernama, `ScheduledExecutorService`, `ReentrantReadWriteLock`, `BlockingQueue` |

### Design pattern (min. 2; 5 pattern untuk bonus B05 — wajib)
1. **Command** — input player (`controller`, A2).
2. **Factory** — `BombFactory` (A3), `EntityFactory` (A1).
3. **Strategy** — `AttackPattern` Draco (A4), `PowerUpEffect` (A5).
4. **State** — `GameState` (A1), `ChaseEnemy` PATROL/CHASE (A5), fase serangan boss WARNING/ACTIVE/COOLDOWN (A4).
5. **Observer** — `EventBus` (A1).
Arsitektur keseluruhan: **MVC** (model = `entity`/`map`/`core`, view = `view`, controller = `controller`).

### SOLID (min. 3)
- **S**: `ExplosionCalculator` hanya menghitung area, `ScoreManager` hanya skor, `Renderer` hanya menggambar.
- **O**: tambah pola serangan/power-up baru = tambah class baru, tidak ubah `BossEnemy`.
- **L**: semua subclass `Bomb`/`Block`/`Enemy` bisa dipakai lewat tipe induknya.
- **I**: interface kecil terpisah (`Tickable`, `Damageable`, `Obstacle`).
- **D**: `GameEngine` bergantung pada interface `Renderer`, bukan `TerminalRenderer` (memudahkan GUI).

---

## 11. Timeline internal

| Tanggal | Target |
|---|---|
| 13–14 Nov | ✅ A2 buat repo + invite anggota & `BP04`; class diagram bagian masing-masing |
| 15 Nov | ✅ **Asistensi 1** dengan Kak Benedict (hasil di §1) |
| 16–17 Nov | Revisi class diagram sesuai asistensi → A2 gabung; **Milestone 1** submit 17 Nov 20.10 |
| 18 Nov | A2 pasang kerangka **Gradle** di repo (lewat Pull Request); semua ambil `main` terbaru. **Jangan mulai ngoding sebelum ini.** |
| 18–24 Nov | Fitur inti per modul + unit test; game sudah bisa jalan: gerak, bomb, ledakan, block (termasuk Reinforced) |
| 25–29 Nov | Normal enemy & power-up (A5) dan Draco (A4) **selesai maks 26 Nov**; skor, pause/restart; integration test 27–29 Nov |
| 25 Nov–1 Des | **Bonus (wajib):** B02 Bomb Kick (A3), B03 Map Maker (A5, setelah modul inti selesai 26 Nov), B01 GUI (A2, dibantu anggota yang sudah selesai), B05 design pattern sudah diterapkan sejak awal |
| 30 Nov–2 Des | Bug fixing, buklet, log activity |
| 3 Des | **Asistensi 2** |
| 4 Des | **Milestone 2** — GitHub Release, repo publik |

---

## 12. Checklist sebelum PR (untuk manusia & agent)

- [ ] `make build` (atau `gradlew build`) dan `make test` lulus.
- [ ] Tidak ada `build/`, `.gradle/`, `.class`, `logs/`, atau folder IDE yang ikut ter-commit.
- [ ] Anggota pemilik modul bisa menjelaskan semua kode di PR ini (aturan Generative AI spek v1.2).
- [ ] Hanya menyentuh file modul sendiri (atau sudah izin PIC modul lain).
- [ ] Angka gameplay diambil dari `GameConfig`.
- [ ] Mutasi state di dalam `ctx.write(...)`.
- [ ] Nama class/method sesuai §5, ada Javadoc singkat.
- [ ] README bagian "daftar fitur + status" di-update.
- [ ] Log Activity pribadi di-update.
