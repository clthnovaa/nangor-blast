package com.nangorblast.entity.bomb;

import com.nangorblast.entity.Entity;
import com.nangorblast.entity.Tickable;
import com.nangorblast.util.Position;

/** PLACEHOLDER dari A1 (agar core compile). Milik A3: ganti isinya dengan Bomb abstract (F02). */
public abstract class Bomb extends Entity implements Tickable {
    protected Bomb(Position position) { super(position); }
}
