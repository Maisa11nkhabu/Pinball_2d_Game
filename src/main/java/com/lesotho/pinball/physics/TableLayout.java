package com.lesotho.pinball.physics;

import com.lesotho.pinball.entity.BonusZone;
import com.lesotho.pinball.entity.Bumper;
import com.lesotho.pinball.entity.Obstacle;
import com.lesotho.pinball.entity.Target;
import com.lesotho.pinball.entity.Wall;
import java.util.ArrayList;
import java.util.List;

public final class TableLayout {
    public final List<Wall> walls = new ArrayList<>();
    public final List<Bumper> bumpers = new ArrayList<>();
    public final List<Obstacle> obstacles = new ArrayList<>();
    public final List<Target> targets = new ArrayList<>();
    public final List<BonusZone> bonusZones = new ArrayList<>();
    public double playfieldX;
    public double playfieldY;
    public double playfieldWidth;
    public double playfieldHeight;
    public double shooterLaneX;
    public double shooterLaneY;
    public double shooterLaneWidth;
    public double shooterLaneHeight;
    public double shooterSpawnX;
    public double shooterSpawnY;
}
