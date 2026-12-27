package ru.bankmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.Level;

/** Коллектор: поведение поборника, внешность своя. */
public final class CollectorEntity extends Vindicator {
    public CollectorEntity(EntityType<CollectorEntity> type, Level level) {
        super(type, level);
    }
}
