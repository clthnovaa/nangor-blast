package com.nangorblast.entity.enemy;

import com.nangorblast.core.GameConfig;
import com.nangorblast.util.Position;

/** Boss utama map Green Garden dengan 4 pola serangan dan 2 fase pertarungan. */
public class Draco extends BossEnemy {
    private static final double BASE_SPEED = 1.2;

    public Draco(Position position) {
        super(position, GameConfig.DRACO_HEALTH, BASE_SPEED, GameConfig.SCORE_DRACO);
        initPatterns();
    }

    protected void initPatterns() {
        availablePatterns.clear();
        availablePatterns.add(new BiteAttack());
        availablePatterns.add(new FireBreathAttack());
        availablePatterns.add(new WingGustAttack());
        availablePatterns.add(new SwoopAttack());
    }

    @Override
    protected void enterPhaseTwo() {
        super.enterPhaseTwo();
        setSpeed(BASE_SPEED * 1.4);
    }
}
