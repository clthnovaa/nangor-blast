# Makefile Nangor Blast - singkatan perintah build & run (memanggil Gradle).
# Pemakaian: make build | make run | make run-gui | make test | make clean

ifeq ($(OS),Windows_NT)
	GRADLE := gradlew.bat
	APP := build\install\nangor-blast\bin\nangor-blast.bat
else
	GRADLE := sh ./gradlew
	APP := ./build/install/nangor-blast/bin/nangor-blast
endif

.PHONY: all build run run-gui test clean

all: build

build:
	$(GRADLE) build installDist

run: build
	$(APP)

run-gui: build
	$(APP) --gui

test:
	$(GRADLE) test

clean:
	$(GRADLE) clean