package ru.bankmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/** Сотрудник банка: стоит за стойкой, ИИ отключается при постройке. */
public final class BankerEntity extends PathfinderMob {
    public BankerEntity(EntityType<BankerEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
