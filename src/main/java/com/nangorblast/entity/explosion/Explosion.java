package com.nangorblast.entity.explosion;

import com.nangorblast.core.GameContext;
import com.nangorblast.entity.Entity;
import com.nangorblast.entity.Tickable;
import com.nangorblast.util.Position;

/** PLACEHOLDER dari A1 (agar core compile). Milik A3: ganti isinya dengan Explosion (F03). */
public class Explosion extends Entity implements Tickable {
    public Explosion(Position origin) { super(origin); }

    @Override
    public void update(long deltaMs, GameContext ctx) { }
}
