# Nangor Blast - Kelompok K02-A

Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026.

**Nangor Blast** adalah permainan Bomberman berbasis CLI (terminal) yang dibuat dengan Java.
Map yang dimainkan: **Green Garden**, dengan boss **Draco**.

> README ini masih versi awal dan akan dilengkapi sebelum release (Milestone 2).

## Anggota & Pembagian Tugas

| Anggota | Nama | NIM | Peran |
|---|---|---|---|
| 1 | Daviandra Atharrayhan | 18225094 | Core Engine, Game Flow, Concurrency & Map |
| 2 | Clithina Lanova Fatin | 18225120 | Player, Input & Tampilan; repo, asistensi, buklet & README |
| 3 | Zaidan Dhiyaurrahman | 18225026 | Bomb, Explosion & Block |
| 4 | Anindita Sayla Safira | 18225110 | Boss Draco |
| 5 | Zafran Abqary Faisal | 18225084 | Normal Enemy, Power-Up & Validasi Map |

## Cara Menjalankan

Butuh **JDK 21** atau lebih baru (cek dengan `java -version`).
Build pertama butuh internet (Gradle mengunduh dirinya & library otomatis).

Dengan `make`:

```bash
make build # compile program
make run # compile lalu jalankan game
make test # jalankan unit test
make clean # hapus hasil build
```

Tanpa `make` (Windows):

```bat
gradlew.bat build installDist
build\install\nangor-blast\bin\nangor-blast.bat
```

Tanpa `make` (macOS / Linux):

```bash
sh gradlew build installDist
./build/install/nangor-blast/bin/nangor-blast
```

## Daftar Fitur

Status: ✅ selesai · 🚧 dikerjakan · ⬜ belum

| Kode | Fitur | Status |
|---|---|---|
| F00 | Inisialisasi permainan, validasi map, restart | ⬜ |
| F01 | Player: gerak, nyawa, respawn, interaksi bomb | ⬜ |
| F02 | Bomb: Normal, Pumped, Remote | ⬜ |
| F03 | Explosion & chain reaction | ⬜ |
| F04 | Block: Indestructible, Destructible, Reinforced | ⬜ |
| F05 | Enemy: Patrol, Chase, Boss Draco | ⬜ |
| F06 | Power-Up | ⬜ |
| F07 | Map Green Garden | ⬜ |
| F08 | Score | ⬜ |
| F09 | Game flow: menu, state, proses paralel, game over, pause | ⬜ |
| B01 | Bonus: GUI | ⬜ |
| B02 | Bonus: Bomb Kick | ⬜ |
| B03 | Bonus: Map Maker | ⬜ |
| B05 | Bonus: Design Pattern | ⬜ |

## Struktur Repository

```
├── src/main/java/   kode program (.java)
├── src/test/java/   unit test
├── config/          file konfigurasi yang dimuat program (mis. map)
├── doc/             dokumen PDF (pembagian tugas, class diagram, buklet)
├── build.gradle.kts pengaturan build Gradle & library
├── gradlew          Gradle Wrapper (gradlew.bat untuk Windows)
├── Makefile         singkatan perintah build & run
├── context.md       rencana proyek & aturan kode kelompok
└── README.md
```
