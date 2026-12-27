package ru.bankmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Блоки банка и два вида NPC. */
public final class Content {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BankMod.ID);
    private static final DeferredRegister<Item> BLOCK_ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BankMod.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BankMod.ID);
    public static final List<RegistryObject<Item>> TAB_ITEMS = new ArrayList<>();

    public static final RegistryObject<Block> WALL = block("bank_wall", () -> new Block(stone()));
    public static final RegistryObject<Block> PANEL = block("bank_panel", () -> new Block(stone()));
    public static final RegistryObject<Block> FLOOR = block("bank_floor", () -> new Block(stone()));
    public static final RegistryObject<Block> COUNTER = block("bank_counter", () -> new Block(stone()));
    public static final RegistryObject<Block> SIGN = block("bank_sign",
            () -> new Block(stone().lightLevel(s -> 10)));
    public static final RegistryObject<Block> LAMP = block("bank_lamp",
            () -> new Block(stone().lightLevel(s -> 15)));
    public static final RegistryObject<Block> GLASS = block("bank_glass",
            () -> new GlassBlock(BlockBehaviour.Properties.of().strength(0.6F)
                    .sound(SoundType.GLASS).noOcclusion()));

    public static final RegistryObject<EntityType<BankerEntity>> BANKER = ENTITIES.register("banker",
            () -> EntityType.Builder.of(BankerEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).build("banker"));
    public static final RegistryObject<EntityType<CollectorEntity>> COLLECTOR = ENTITIES.register("collector",
            () -> EntityType.Builder.of(CollectorEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).build("collector"));

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of().strength(1.5F, 6F).sound(SoundType.STONE);
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> supplier) {
        RegistryObject<Block> block = BLOCKS.register(name, supplier);
        TAB_ITEMS.add(BLOCK_ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties())));
        return block;
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ITEMS.register(bus);
        ENTITIES.register(bus);
    }

    private Content() {}
}
