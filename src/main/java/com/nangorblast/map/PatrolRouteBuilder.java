package com.nangorblast.map;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import com.nangorblast.entity.enemy.PatrolRoute;
import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.util.Direction;
import com.nangorblast.util.Position;

public class PatrolRouteBuilder {
    private static final int JARAK_MAKS = 4;
    private static final String BISA_DILEWATI = ".PE+fsrh";

    private final List<String> baris;

    public PatrolRouteBuilder(List<String> baris) {
        this.baris = baris;
    }

    public static PatrolRouteBuilder dariFile(String path) throws InvalidMapException {
        try {
            return new PatrolRouteBuilder(Files.readAllLines(Path.of(path), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new InvalidMapException("Tidak bisa membaca file map: " + path, e);
        }
    }

    public PatrolRoute buat(Position awal) {
        Queue<Position> antrian = new ArrayDeque<>();
        Map<Position, Integer> jarak = new HashMap<>();
        antrian.add(awal);
        jarak.put(awal, 0);
        Position terjauh = awal;

        while (!antrian.isEmpty()) {
            Position p = antrian.poll();
            if (jarak.get(p) > jarak.get(terjauh)) {
                terjauh = p;
            }
            if (jarak.get(p) == JARAK_MAKS) {
                continue;
            }
            for (Direction d : Direction.values()) {
                Position tetangga = p.move(d);
                if (bisaDilewati(tetangga) && !jarak.containsKey(tetangga)) {
                    jarak.put(tetangga, jarak.get(p) + 1);
                    antrian.add(tetangga);
                }
            }
        }
        if (terjauh.equals(awal)) {
            return new PatrolRoute(List.of(awal));
        }
        return new PatrolRoute(List.of(awal, terjauh));
    }

    private boolean bisaDilewati(Position p) {
        if (p.y() < 0 || p.y() >= baris.size()) {
            return false;
        }
        String row = baris.get(p.y());
        if (p.x() < 0 || p.x() >= row.length()) {
            return false;
        }
        return BISA_DILEWATI.indexOf(row.charAt(p.x())) >= 0;
    }
}