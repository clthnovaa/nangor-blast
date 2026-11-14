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

### Deadline

| Kegiatan | Tanggal (20.10 WIB) |
|---|---|
| Asistensi 1 (wajib, klarifikasi spek) dengan Kak Benedict | 16 Nov 2026 |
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

### Format Log Activity (dari spek, minimal)
Satu dokumen gabungan, satu tabel per anggota:

| Nama / NIM | Kegiatan | Hasil |
|---|---|---|
| *(baris berikutnya: tanggal)* | Kegiatan yang dilakukan | Status, mis. "Fitur A lancar tanpa bug" / "Class B masih ada bug X" |

---

## 2. Tech stack (disepakati, jangan diganti tanpa diskusi)

| Hal | Pilihan |
|---|---|
| Java | **JDK 21** (LTS). Jangan pakai fitur di atas Java 21. |
| Build | **Makefile** yang memanggil `javac`/`java` langsung (**tanpa Gradle/Maven**). Hasil compile ke `bin/`. |
| Terminal I/O real-time | **Rencana: Lanterna**. Library luar tidak dibundel otomatis: kalau dipakai, A1 menaruh `.jar`-nya di `lib/` lalu memperbarui Makefile (`-cp`). Diskusikan dulu di grup sebelum menambah library apa pun. |
| Logging | `java.util.logging` (bawaan Java, tanpa library), log ke file `logs/game.log` (jangan `System.out.println` untuk debug — ganggu tampilan map) |
| Test | Opsional. Kalau pakai JUnit, `.jar` di `lib/` dan target `test` ditambahkan ke Makefile oleh A1. |
| GUI (bonus, opsional) | Java Swing — hanya kalau inti sudah selesai. Arsitektur MVC sudah disiapkan supaya View bisa diganti. |

Makefile saat ini punya target `build`, `run`, `clean`:
- `make build` → `javac -encoding UTF-8 -d bin -sourcepath src src/com/nangorblast/Main.java` (class lain yang dipakai `Main` ikut ter-compile otomatis lewat `-sourcepath`)
- `make run` → build lalu `java -cp bin com.nangorblast.Main`
- `make clean` → hapus `bin/`

Selain 5 item wajib spek (src, config, doc, Makefile, README.md) dan file ini, **jangan menambah file konfigurasi build** (Gradle, Maven, dll.) tanpa kesepakatan grup.

---

## 3. Struktur repository

```
nangor-blast/
├── Makefile                  # build / run / clean (lihat §2)
├── README.md                 # deskripsi, cara build & run, pembagian tugas, daftar fitur + status
├── context.md                # file ini
├── config/                   # file yang dimuat program
│   └── maps/
│       └── green_garden.txt  # layout §9 (dibuat A1 saat implementasi MapLoader)
├── doc/                      # PDF: pembagian tugas, class diagram, buklet, log activity
└── src/
    └── com/nangorblast/
        ├── Main.java         # A1 — titik masuk; WAJIB di path ini karena dipanggil Makefile
        ├── core/             # A1
        ├── entity/           # base class bersama (A1, review semua)
        ├── exception/        # A1 (semua boleh tambah exception baru)
        ├── controller/       # A2
        ├── view/             # A2
        ├── entity/player/    # A2
        ├── entity/bomb/      # A3
        ├── entity/explosion/ # A3
        ├── entity/block/     # A3
        ├── entity/boss/      # A4
        ├── entity/enemy/     # A5 (Enemy base: A1)
        ├── entity/powerup/   # A5
        ├── map/              # A1 (MapValidator: A5)
        └── util/             # bersama (Position, Direction, Grid<T>) — PathFinder milik A5
```

Saat Milestone 1, `src/`, `config/`, `doc/` masih kosong (hanya `.gitkeep`, karena git tidak menyimpan folder kosong). Folder package di atas dibuat oleh pemiliknya saat mulai menulis kode; `.gitkeep` boleh dihapus setelah folder berisi file. Kode di `src/com/nangorblast/...` memakai deklarasi `package com.nangorblast...;` yang sesuai foldernya.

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
- Menjaga build tetap jalan: membuat `src/com/nangorblast/Main.java` dan memelihara `Makefile`. Kalau butuh library baru, taruh `.jar` di `lib/`, perbarui Makefile, lalu kabari grup (Makefile awal sudah disiapkan A2).
- `GameEngine`: inisialisasi (F00.2), restart (F00.4), menjalankan semua thread (§7), cek WIN/LOSE (F09.4).
- `GameContext`: pemegang seluruh state dunia + lock (§7).
- `GameState` (MENU, PLAYING, PAUSED, WIN, LOSE) + transisi, pause/resume (F09.5).
- `GameTimer` (300 detik, berhenti saat PAUSED), `ScoreManager` (F08).
- `GameConfig`: semua konstanta angka (§8).
- `EventBus` (Observer) untuk event lintas modul (enemy mati → skor, block hancur → power-up, dll.).
- Base class/interface bersama: `Entity`, `Tickable`, `Damageable`, `Obstacle` (§6), serta `Enemy` (abstract) yang jadi induk `NormalEnemy` (A5) dan `BossEnemy` (A4) — supaya A4 & A5 tidak saling menunggu.
- `MapLoader`: baca `config/maps/green_garden.txt` → `GameMap` + entitas awal (pakai `EntityFactory`, Factory).
- `GameMap` + `Tile`/`TileType`: query `isWalkable`, `blocksExplosion`, `getBlockAt`, `removeBlock`, dll.
- **Dokumen:** memperbarui bagian cara build & run di README kalau ada perubahan; **buklet:** menyusun bagian Design Pattern (kumpulkan & rapikan penjelasan pattern dari tiap anggota).

### Anggota 2 (A2) — Clithina · Player, Input (Controller) & Tampilan (View) + Repo, Asistensi & Dokumen
Package: `entity/player`, `controller`, `view`.
- `Player` (F01): atribut, gerak 4 arah + speed, nyawa, invulnerable 1,5 dtk, respawn + cari tile kosong terdekat, pilihan jenis bomb, `remoteUnlocked`.
- `InputHandler` (thread `user-input`, Lanterna) → hasilkan `Command` ke `BlockingQueue<Command>`.
- Command pattern: `MoveCommand`, `PlaceBombCommand`, `SelectBombTypeCommand`, `DetonateCommand`, `PauseCommand`.
- Kontrol default: `W/A/S/D` gerak, `B` pasang bomb, `E` toggle Normal/Pumped, `Q` detonate, `P` pause.
- `Renderer` (interface) + `TerminalRenderer` (Lanterna): gambar map, entitas, `*` explosion, `!` warning, HUD (nyawa, skor, timer, jenis bomb terpilih, kapasitas).
- `MenuView` (Start Game / How to Play / Exit, validasi input F09.1), `PauseView` (resume / restart / menu), `GameOverView` (skor akhir).
- **Repo & pengumpulan:** membuat repository GitHub berisi 5 item wajib spek (folder src/config/doc, Makefile, README.md) + context.md, invite semua anggota + asisten (`BP04`), isi link repo di §0; mengumpulkan Milestone 1 & Milestone 2 (GitHub Release).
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
- `Block` (abstract) → `IndestructibleBlock`, `DestructibleBlock` (bisa simpan power-up, 30% drop), **`ReinforcedBlock`** (mekanisme utama Green Garden: menahan semua explosion, hanya hancur oleh Pumped, explosion tetap berhenti di tile itu).
- Bonus (opsional, kalau inti beres): **B02 Bomb Kick**.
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
- `PowerUp` + `PowerUpType` (BOMB_UP, FIRE_UP, SPEED_UP, REMOTE_DETONATOR, HEART) + efek (Strategy `PowerUpEffect`). **Min. 1 Remote Detonator dijamin ada** (lihat §9).
- Bonus (opsional): **B03 Map Maker**.
- **Dokumen (buklet):** deskripsi gameplay — Normal Enemy & Power-Up.

### Tugas bersama (semua)
- Class diagram bagian sendiri (Milestone 1), lalu perbarui lagi sesuai kode akhir untuk class diagram final (Milestone 2). Kirim ke A2 untuk digabung.
- Untuk buklet: tulis 1 paragraf penjelasan design pattern yang ada di modul sendiri (pattern apa, kenapa dipilih, class mana) → kirim ke A1.
- Unit test modul sendiri + ikut integration test sebelum demo.
- Isi **Log Activity** sendiri tiap kali kerja (format: Waktu | Kegiatan | Hasil) → A2 menggabungkan.
- Hadir asistensi & isi Form Asistensi masing-masing.
- Paham konsep OOP yang ada di modul sendiri (untuk demo).

### Pembagian buklet (Milestone 2 — A5, ≤15 halaman, PDF)

| Bagian buklet (wajib menurut spek) | Penulis |
|---|---|
| Template, layout & cover (nama/nomor kelompok, nama & NIM anggota) | A2 |
| User manual (cara menjalankan, kontrol, menu) | A3 |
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
- Jangan commit `bin/`, file `.class`, `logs/`, atau folder pengaturan IDE (`.vscode/`, `.idea/`). Repo tidak memakai `.gitignore`, jadi **cek daftar file di GitHub Desktop sebelum commit** dan jangan centang file-file tersebut.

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
```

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

**Belum jelas dari spek → tanyakan ke Kak Benedict saat Asistensi 1:**
- Layout tidak punya simbol `r`, padahal F06.3 poin 9 mewajibkan minimal 1 Remote Detonator yang dijamin bisa didapat. Usulan sementara: Remote Detonator disembunyikan di **satu Destructible Block tertentu** (mis. `(4,1)`), sedangkan block lain tetap 30% acak.
- Apakah area pertarungan Draco dibatasi, atau Draco boleh bergerak (Swoop) ke seluruh map?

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

### Design pattern (min. 2, target 5 untuk bonus B05)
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
| 13 Nov | Konfirmasi peran ke grup; A2 buat repo + invite anggota & `BP04` |
| 13–14 Nov | A2 upload repo (folder src/config/doc, Makefile, README, context.md); semua kirim username GitHub; class diagram bagian masing-masing → maks Sab 14 Nov 21.00 |
| 15 Nov | A2 gabung class diagram + finalisasi PDF pembagian tugas; semua mulai skeleton class (boleh method kosong) |
| 16 Nov | **Asistensi 1** dengan Kak Benedict — bawa pertanyaan di §9 |
| 17 Nov | **Milestone 1** submit |
| 18–24 Nov | Fitur inti per modul + unit test; game sudah bisa jalan: gerak, bomb, ledakan, block (termasuk Reinforced) |
| 25–29 Nov | Normal enemy & power-up (A5) dan Draco (A4) **selesai maks 26 Nov**; skor, pause/restart; integration test 27–29 Nov |
| 30 Nov–2 Des | Bug fixing, bonus (kalau sempat), buklet, log activity |
| 3 Des | **Asistensi 2** |
| 4 Des | **Milestone 2** — GitHub Release, repo publik |

---

## 12. Checklist sebelum PR (untuk manusia & agent)

- [ ] `make build` lulus (dan `make test`, kalau target test sudah ada).
- [ ] Tidak ada `bin/`, `.class`, `logs/`, atau folder IDE yang ikut ter-commit.
- [ ] Hanya menyentuh file modul sendiri (atau sudah izin PIC modul lain).
- [ ] Angka gameplay diambil dari `GameConfig`.
- [ ] Mutasi state di dalam `ctx.write(...)`.
- [ ] Nama class/method sesuai §5, ada Javadoc singkat.
- [ ] README bagian "daftar fitur + status" di-update.
- [ ] Log Activity pribadi di-update.
