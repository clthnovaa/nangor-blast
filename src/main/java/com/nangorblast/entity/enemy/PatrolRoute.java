package com.nangorblast.entity.enemy;

import com.nangorblast.util.Position;
import java.util.List;
import java.util.Objects;

/**
 * Jalur patroli berupa daftar titik (waypoint) yang dikunjungi berulang secara berurutan:
 * setelah titik terakhir, kembali ke titik pertama. Antar titik tidak harus bersebelahan;
 * enemy mencari jalannya sendiri.
 */
public class PatrolRoute {

    private final List<Position> waypoints;
    private int index;

    /**
     * @param waypoints titik-titik patroli, minimal satu
     * @throws IllegalArgumentException jika kosong
     */
    public PatrolRoute(List<Position> waypoints) {
        Objects.requireNonNull(waypoints, "waypoints");
        if (waypoints.isEmpty()) {
            throw new IllegalArgumentException("Jalur patroli minimal memiliki satu titik.");
        }
        this.waypoints = List.copyOf(waypoints);
    }

    /** @return titik patroli yang sedang dituju */
    public Position current() {
        return waypoints.get(index);
    }

    /** Berpindah ke titik berikutnya (kembali ke awal setelah titik terakhir). */
    public void advance() {
        index = (index + 1) % waypoints.size();
    }

    /** @return titik patroli terdekat (jarak Manhattan) dari {@code from}; yang pertama jika seri */
    public Position nearestWaypoint(Position from) {
        return waypoints.get(nearestIndex(from));
    }

    /** Menjadikan titik terdekat dari {@code from} sebagai titik yang sedang dituju. */
    public void alignTo(Position from) {
        index = nearestIndex(from);
    }

    /** @return seluruh titik patroli (tidak bisa diubah) */
    public List<Position> getWaypoints() {
        return waypoints;
    }

    private int nearestIndex(Position from) {
        Objects.requireNonNull(from, "from");
        int best = 0;
        for (int i = 1; i < waypoints.size(); i++) {
            if (from.manhattan(waypoints.get(i)) < from.manhattan(waypoints.get(best))) {
                best = i;
            }
        }
        return best;
    }
}
