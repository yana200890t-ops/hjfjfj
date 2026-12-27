package ru.bankmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(BankMod.ID)
public final class BankMod {
    public static final String ID = "bankmod";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final RegistryObject<Item> CARD = ITEMS.register("bank_card",
            () -> new CardItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> PLAN = ITEMS.register("bank_plan",
            () -> new PlanItem(new Item.Properties().stacksTo(1)));

    public BankMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        Content.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(Content.BANKER.get(), Mob.createMobAttributes().build());
            e.put(Content.COLLECTOR.get(), Vindicator.createAttributes().build());
        });
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                e.accept(CARD);
                e.accept(PLAN);
                Content.TAB_ITEMS.forEach(e::accept);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.PlayerTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer p && p.tickCount % 20 == 0) {
                Bank.second(p);
            }
        });
        // банкир открывает банк вместо торговли, коллектор принимает оплату
        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            var data = e.getTarget().getPersistentData();
            String bank = data.getString(BankBuilder.BANKER);
            boolean collector = data.hasUUID(Bank.OWNER) && e.getTarget() instanceof Vindicator
                    && data.getUUID(Bank.OWNER).equals(p.getUUID());
            if (bank.isEmpty() && !collector) return;
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
            if (e.getHand() == InteractionHand.MAIN_HAND) Bank.send(p, true, bank);
        });
        Net.register();
    }

    private static final class PlanItem extends Item {
        PlanItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            if (context.getPlayer() instanceof ServerPlayer p) {
                if (!BankBuilder.build(p, context.getClickedPos().above())) return InteractionResult.FAIL;
                if (!p.isCreative()) context.getItemInHand().shrink(1);
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
    }

    private static final class CardItem extends Item {
        CardItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer p) Bank.send(p, true, "");
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }
    }
}
