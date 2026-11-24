package com.nangorblast.entity;

import com.nangorblast.util.Position;
import java.util.Objects;

/** Induk semua objek di dunia game. State diubah hanya di dalam {@code ctx.write(...)}. */
public abstract class Entity {
    protected Position position;
    protected boolean active = true;

    protected Entity(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    public Position getPosition() { return position; }

    public void setPosition(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    /** False kalau entity sudah mati/hancur/meledak dan boleh dibuang dari dunia. */
    public boolean isActive() { return active; }

    public void setActive(boolean active) { this.active = active; }
}
