package ru.bankmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Счета игроков и построенные банки, сохраняются вместе с миром. */
public final class BankData extends SavedData {
    private final CompoundTag players;
    private final CompoundTag banks;

    private BankData(CompoundTag players, CompoundTag banks) {
        this.players = players;
        this.banks = banks;
    }

    private static BankData get(MinecraftServer server) {
        BankData data = server.overworld().getDataStorage().computeIfAbsent(
                tag -> new BankData(tag.getCompound("players"), tag.getCompound("banks")),
                () -> new BankData(new CompoundTag(), new CompoundTag()),
                "bankmod");
        data.setDirty();
        return data;
    }

    public static CompoundTag account(MinecraftServer server, String id) {
        CompoundTag players = get(server).players;
        CompoundTag account = players.getCompound(id);
        players.put(id, account);
        return account;
    }

    /** Банк по id владельца или null, если такого нет. */
    public static CompoundTag bank(MinecraftServer server, String id) {
        CompoundTag banks = get(server).banks;
        return banks.contains(id) ? banks.getCompound(id) : null;
    }

    public static void addBank(MinecraftServer server, String id, CompoundTag bank) {
        get(server).banks.put(id, bank);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("players", players);
        tag.put("banks", banks);
        return tag;
    }
}
