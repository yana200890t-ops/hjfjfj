package ru.bankmod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Net {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BankMod.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Action(int action, int amount, String bank) {}
    public record State(boolean open, String bank, String ownerName, int treasury, boolean owner,
                        int savings, int debt, int limit, int left) {}
    public record Call(String text) {}

    public static void register() {
        CHANNEL.registerMessage(0, Action.class,
                (m, b) -> {
                    b.writeVarInt(m.action());
                    b.writeVarInt(m.amount());
                    b.writeUtf(m.bank());
                },
                b -> new Action(b.readVarInt(), b.readVarInt(), b.readUtf(64)),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer p = ctx.get().getSender();
                        if (p != null) Bank.handle(p, m.action(), m.amount(), m.bank());
                    });
                    ctx.get().setPacketHandled(true);
                });
        CHANNEL.registerMessage(1, State.class,
                (m, b) -> {
                    b.writeBoolean(m.open());
                    b.writeUtf(m.bank());
                    b.writeUtf(m.ownerName());
                    b.writeInt(m.treasury());
                    b.writeBoolean(m.owner());
                    b.writeInt(m.savings());
                    b.writeInt(m.debt());
                    b.writeInt(m.limit());
                    b.writeInt(m.left());
                },
                b -> new State(b.readBoolean(), b.readUtf(), b.readUtf(), b.readInt(), b.readBoolean(),
                        b.readInt(), b.readInt(), b.readInt(), b.readInt()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                            Dist.CLIENT, () -> () -> BankScreen.accept(m)));
                    ctx.get().setPacketHandled(true);
                });
        CHANNEL.registerMessage(2, Call.class,
                (m, b) -> b.writeUtf(m.text()),
                b -> new Call(b.readUtf()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                            Dist.CLIENT, () -> () -> CallScreen.open(m.text())));
                    ctx.get().setPacketHandled(true);
                });
    }

    public static void toPlayer(ServerPlayer p, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), message);
    }

    public static void toServer(int action, int amount, String bank) {
        CHANNEL.sendToServer(new Action(action, amount, bank));
    }

    private Net() {}
}
