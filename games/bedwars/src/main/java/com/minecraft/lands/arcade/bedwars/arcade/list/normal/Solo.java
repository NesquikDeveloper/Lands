package com.minecraft.lands.arcade.bedwars.arcade.list.normal;

import com.minecraft.lands.arcade.bedwars.arcade.Arcade;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;

public class Solo extends Arcade {

    public Solo(String mapsDirectory, Integer minRooms, Integer maxRooms) {
        super(mapsDirectory, minRooms, maxRooms, ArcadeCategory.BEDWARS_SOLO);
    }
}
