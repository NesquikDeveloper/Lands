// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.data.list.user.arcade.list;

import com.minecraft.lands.core.backend.database.DocumentStore;
import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.backend.data.list.user.arcade.MemberData;
import com.minecraft.lands.core.backend.database.redis.RedisDatabase;
import com.minecraft.lands.core.member.list.aquatic.AquaticMember;

public class AquaticData extends MemberData<AquaticMember> {

    public AquaticData(DocumentStore store, RedisDatabase redis) {
        super(store, redis, Constant.STORAGE_MEMBER_AQUATIC_COLLECTION);
    }
}
