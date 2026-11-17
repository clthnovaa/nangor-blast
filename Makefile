# Makefile Nangor Blast - singkatan perintah build & run (memanggil Gradle).
# Pemakaian: make build | make run | make test | make clean

ifeq ($(OS),Windows_NT)
	GRADLE := gradlew.bat
	APP := build\install\nangor-blast\bin\nangor-blast.bat
else
	GRADLE := sh ./gradlew
	APP := ./build/install/nangor-blast/bin/nangor-blast
endif

.PHONY: all build run test clean

all: build

build:
	$(GRADLE) build installDist

run: build
	$(APP)

test:
	$(GRADLE) test

clean:
	$(GRADLE) clean