package com.minecraft.lands.arcade.bedwars.arcade.list.versus;

import com.minecraft.lands.arcade.bedwars.arcade.Arcade;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;

public class DuoVersus extends Arcade {

    public DuoVersus(String mapsDirectory, Integer minRooms, Integer maxRooms) {
        super(mapsDirectory, minRooms, maxRooms, ArcadeCategory.BEDWARS_VERSUS_DUO);
    }
}
