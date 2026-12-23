package com.anthonyahellman.gluttony.wrath;

import com.anthonyahellman.gluttony.GluttonyMod;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WrathRegistry {
    private static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, GluttonyMod.MOD_ID);
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, GluttonyMod.MOD_ID);

    public static final RegistryObject<Enchantment> SEED = ENCHANTMENTS.register("wrath_seed", Seed::new);
    public static final RegistryObject<Attribute> CAPACITY = ATTRIBUTES.register("blood_capacity",
            () -> new RangedAttribute("attribute.demonsbountygluttony.blood_capacity", 0, 0, Double.MAX_VALUE).setSyncable(true));
    public static final RegistryObject<Attribute> EXTRACTION = ATTRIBUTES.register("blood_extraction",
            () -> new RangedAttribute("attribute.demonsbountygluttony.blood_extraction", 0, 0, Double.MAX_VALUE).setSyncable(true));

    public static void register(IEventBus bus) {
        WrathFluid.register(bus);
        ENCHANTMENTS.register(bus);
        ATTRIBUTES.register(bus);
        bus.addListener(WrathRegistry::addAttributes);
    }
    private static void addAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, CAPACITY.get());
        event.add(EntityType.PLAYER, EXTRACTION.get());
    }

    /** Use the weapon's actual main-hand attribute instead of requiring a vanilla sword. */
    public static boolean eligible(ItemStack stack) {
        return !stack.isEmpty() && stack.getCount() == 1
                && (stack.getAttributeModifiers(EquipmentSlot.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE)
                || stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem
                || stack.getItem() instanceof TridentItem);
    }
    private static final class Seed extends Enchantment {
        private Seed() {
            super(Rarity.VERY_RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
        }
        @Override public boolean canEnchant(ItemStack stack) { return eligible(stack); }
        @Override public boolean canApplyAtEnchantingTable(ItemStack stack) { return eligible(stack); }
        @Override public boolean isDiscoverable() { return false; }
        @Override public boolean isTradeable() { return false; }
        @Override public int getMinCost(int level) { return 25; }
        @Override public int getMaxCost(int level) { return 60; }
        @Override public int getMaxLevel() { return 1; }
    }
    private WrathRegistry() {}
}
