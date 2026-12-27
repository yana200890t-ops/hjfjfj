package ru.bankmod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.function.Predicate;

/** Постройка банка по плану: проверка места и ресурсов, блоки и банкир. */
public final class BankBuilder {
    public static final String BANKER = "bankerOf";
    private static final int START_CAPITAL = 32;
    private static final int HALF = 8;
    private static final int DEPTH = 12;

    private record Cost(String name, int amount, Predicate<ItemStack> match) {}

    private static final Cost[] COSTS = {
            new Cost("булыжник", 256, s -> s.is(Items.COBBLESTONE)),
            new Cost("доски", 128, s -> s.is(ItemTags.PLANKS)),
            new Cost("стекло", 48, s -> s.is(Items.GLASS)),
            new Cost("железные слитки", 24, s -> s.is(Items.IRON_INGOT)),
            new Cost("изумруды (стартовая касса)", START_CAPITAL, s -> s.is(Items.EMERALD))};

    private static void say(ServerPlayer p, String text, ChatFormatting color) {
        p.sendSystemMessage(Component.literal("[План банка] " + text).withStyle(color));
    }

    private static BlockPos at(BlockPos origin, Direction front, int right, int up, int forward) {
        return origin.relative(front.getClockWise(), right).above(up).relative(front, forward);
    }

    public static boolean build(ServerPlayer p, BlockPos origin) {
        ServerLevel level = p.serverLevel();
        String id = p.getStringUUID();
        if (BankData.bank(p.server, id) != null) {
            say(p, "У вас уже есть банк.", ChatFormatting.RED);
            return false;
        }
        Direction front = p.getDirection();
        for (int r = -HALF; r <= HALF; r++) {
            for (int u = 0; u <= 7; u++) {
                for (int f = -1; f <= DEPTH; f++) {
                    BlockPos pos = at(origin, front, r, u, f);
                    if (!level.getBlockState(pos).canBeReplaced() || !level.mayInteract(p, pos)
                            || level.isOutsideBuildHeight(pos)) {
                        say(p, "Мало места: нужна свободная площадка 17x14 и 8 блоков в высоту.",
                                ChatFormatting.RED);
                        return false;
                    }
                }
            }
        }
        if (!p.isCreative() && !pay(p)) return false;

        for (int r = -HALF; r <= HALF; r++) {
            for (int f = 0; f <= DEPTH; f++) {
                boolean side = Math.abs(r) == HALF;
                boolean end = f == 0 || f == DEPTH;
                set(level, at(origin, front, r, 0, f), Content.FLOOR.get());
                boolean lamp = Math.abs(r) % 4 == 2 && f % 4 == 2;
                set(level, at(origin, front, r, 6, f), lamp ? Content.LAMP.get() : Content.WALL.get());
                if (!side && !end) continue;
                set(level, at(origin, front, r, 7, f), Content.PANEL.get()); // парапет
                boolean pillar = (side && end) || (end && Math.abs(r) == 3) || (side && f % 4 == 0);
                for (int u = 1; u <= 5; u++) {
                    if (f == 0 && Math.abs(r) <= 1 && u <= 3) continue; // вход 3x3
                    Block block = u == 5 || pillar ? Content.PANEL.get()
                            : u == 1 ? Content.WALL.get() : Content.GLASS.get();
                    set(level, at(origin, front, r, u, f), block);
                }
            }
        }
        // козырёк и эмблема над входом
        for (int r = -3; r <= 3; r++) set(level, at(origin, front, r, 4, -1), Content.PANEL.get());
        for (int r = -1; r <= 1; r++) set(level, at(origin, front, r, 5, -1), Content.SIGN.get());
        set(level, at(origin, front, 0, 6, -1), Content.SIGN.get());
        // стойка на три окна
        for (int r = -6; r <= 6; r++) set(level, at(origin, front, r, 1, 8), Content.COUNTER.get());

        BlockPos spot = at(origin, front, 0, 1, 9);
        float yaw = front.getOpposite().toYRot();
        for (int r = -4; r <= 4; r += 4) {
            BankerEntity banker = Content.BANKER.get().create(level);
            if (banker == null) continue;
            BlockPos place = at(origin, front, r, 1, 9);
            banker.moveTo(place.getX() + 0.5, place.getY(), place.getZ() + 0.5, yaw, 0);
            banker.setYHeadRot(yaw);
            banker.setYBodyRot(yaw);
            banker.setNoAi(true);
            banker.setInvulnerable(true);
            banker.setPersistenceRequired();
            banker.setCustomName(Component.literal("Банкир (" + p.getGameProfile().getName() + ")"));
            banker.setCustomNameVisible(true);
            banker.getPersistentData().putString(BANKER, id);
            level.addFreshEntity(banker);
        }

        CompoundTag bank = new CompoundTag();
        bank.putString("name", p.getGameProfile().getName());
        bank.putInt("treasury", p.isCreative() ? 256 : START_CAPITAL);
        bank.putLong("pos", spot.asLong());
        bank.putString("dim", level.dimension().location().toString());
        BankData.addBank(p.server, id, bank);
        say(p, "Банк открыт! Вы его владелец. Подойдите к банкиру и нажмите ПКМ.", ChatFormatting.GREEN);
        return true;
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        level.setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(block.defaultBlockState(), level, pos));
    }

    private static int count(ServerPlayer p, Predicate<ItemStack> match, int remove) {
        return p.getInventory().clearOrCountMatchingItems(match, remove, p.inventoryMenu.getCraftSlots());
    }

    private static boolean pay(ServerPlayer p) {
        boolean enough = true;
        for (Cost c : COSTS) {
            int have = count(p, c.match(), 0);
            if (have < c.amount()) {
                say(p, "Не хватает: " + c.name() + " (" + have + "/" + c.amount() + ")", ChatFormatting.RED);
                enough = false;
            }
        }
        if (!enough) return false;
        for (Cost c : COSTS) count(p, c.match(), c.amount());
        p.inventoryMenu.broadcastChanges();
        return true;
    }

    private BankBuilder() {}
}
