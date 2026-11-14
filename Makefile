# Makefile Nangor Blast - singkatan perintah compile & jalankan program.
# Pemakaian: make build | make run | make clean

SRC  := src
OUT  := bin
MAIN := com.nangorblast.Main

.PHONY: all build run clean

all: build

# Compile mulai dari Main.java; class lain yang dipakai ikut di-compile otomatis (-sourcepath).
build:
	javac -encoding UTF-8 -d $(OUT) -sourcepath $(SRC) $(SRC)/com/nangorblast/Main.java

run: build
	java -cp $(OUT) $(MAIN)

# Hapus hasil compile (Windows pakai rmdir, Mac/Linux pakai rm).
clean:
ifeq ($(OS),Windows_NT)
	if exist $(OUT) rmdir /s /q $(OUT)
else
	rm -rf $(OUT)
endif