package com.anthonyahellman.gluttony.wrath;

import com.anthonyahellman.gluttony.GluttonyMod;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = GluttonyMod.MOD_ID)
public final class WrathFluid {
    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, GluttonyMod.MOD_ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, GluttonyMod.MOD_ID);
    public static final RegistryObject<FluidType> TYPE = TYPES.register("blood", () -> new FluidType(FluidType.Properties.create().descriptionId("fluid_type.demonsbountygluttony.blood").density(1100).viscosity(2000)) {
        @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions> consumer) {
            consumer.accept(new net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions() {
                @Override public ResourceLocation getStillTexture() { return new ResourceLocation("minecraft", "block/water_still"); }
                @Override public ResourceLocation getFlowingTexture() { return new ResourceLocation("minecraft", "block/water_flow"); }
                @Override public int getTintColor() { return 0xffa51629; }
            });
        }
    });
    public static final RegistryObject<Fluid> BLOOD = FLUIDS.register("blood", () -> new ForgeFlowingFluid.Source(properties()));
    public static final RegistryObject<Fluid> FLOWING = FLUIDS.register("flowing_blood", () -> new ForgeFlowingFluid.Flowing(properties()));
    private static ForgeFlowingFluid.Properties properties() { return new ForgeFlowingFluid.Properties(TYPE, BLOOD, FLOWING); }
    private static final ResourceLocation EVILCRAFT = new ResourceLocation("evilcraft", "blood");
    private WrathFluid() {}
    public static void register(IEventBus bus) { TYPES.register(bus); FLUIDS.register(bus); }
    /** Use EvilCraft's registered source when present; no hard dependency. */
    public static Fluid fluid() {
        Fluid external = ForgeRegistries.FLUIDS.getValue(EVILCRAFT);
        return external != null && external != Fluids.EMPTY ? external : BLOOD.get();
    }
    private static int whole(double amount) { return (int)Math.min(Integer.MAX_VALUE, Math.max(0, Math.floor(amount))); }

    public static final class Tank implements IFluidHandler {
        private final ServerPlayer p;
        public Tank(ServerPlayer p) { this.p = p; }
        private boolean active() { return WrathEvents.active(p) && WrathEvents.playable(p); }
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int tank) {
            return tank == 0 && active() ? new FluidStack(fluid(), whole(WrathData.of(p).blood())) : FluidStack.EMPTY;
        }
        @Override public int getTankCapacity(int tank) { return tank == 0 && active() ? whole(WrathEvents.capacity(p)) : 0; }
        @Override public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && active() && !stack.isEmpty() &&
                    (stack.getFluid() == fluid() || stack.getFluid() == BLOOD.get());
        }
        @Override public int fill(FluidStack stack, FluidAction action) {
            if (!isFluidValid(0,stack)) return 0;
            WrathData d = WrathData.of(p);
            double cap = WrathEvents.capacity(p);
            int count = Math.min(stack.getAmount(), whole(cap - d.blood()));
            if (action.execute() && count > 0) d.addBlood(count, cap);
            return count;
        }
        @Override public FluidStack drain(FluidStack stack, FluidAction action) {
            return !stack.isEmpty() && stack.getFluid() == fluid() ? drain(stack.getAmount(),action) : FluidStack.EMPTY;
        }
        @Override public FluidStack drain(int max, FluidAction action) {
            if (!active() || max <= 0) return FluidStack.EMPTY;
            WrathData d = WrathData.of(p);
            int count = Math.min(max, whole(d.blood()));
            if (count <= 0) return FluidStack.EMPTY;
            if (action.execute() && !d.spend(count)) return FluidStack.EMPTY;
            return new FluidStack(fluid(), count);
        }
    }
    @SubscribeEvent public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof ServerPlayer p)) return;
        LazyOptional<IFluidHandler> tank = LazyOptional.of(() -> new Tank(p));
        event.addCapability(new ResourceLocation(GluttonyMod.MOD_ID, "wrath_blood"), new ICapabilityProvider() {
            @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
                return cap == ForgeCapabilities.FLUID_HANDLER ? tank.cast() : LazyOptional.empty();
            }
        });
        event.addListener(tank::invalidate);
    }
    /** Sneak-use a compatible held tank/container; normal item use remains unchanged otherwise. */
    @SubscribeEvent public static void transfer(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isShiftKeyDown() || !WrathEvents.active(p)
                || !WrathEvents.playable(p)) return;
        if (!FluidUtil.getFluidHandler(p.getItemInHand(event.getHand())).isPresent()) return;
        if (FluidUtil.interactWithFluidHandler(p,event.getHand(),new Tank(p))) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            WrathEvents.sync(p);
        }
    }
}
