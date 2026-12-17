package net.godwand.animationcompat.compat.ysm;

import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.GodWandApi;
import net.godwand.api.client.GodWandClientApi;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.WeakHashMap;

public final class YsmCompat {
    private static final Integration MOD = Integration.YSM;
    private static final ThreadLocal<LivingEntity> vanillaSample = new ThreadLocal<>();
    private static YsmModelAccess modelAccess;
    private static YsmBuiltinRender builtin;

    private YsmCompat() {}

    public static void install(boolean customArmsEnabled) throws ReflectiveOperationException {
        modelAccess = new YsmModelAccess(YsmCastPose.slotCount());
        try {
            builtin = YsmModelAccess.builtinRenderer(customArmsEnabled);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ClientCompat.LOGGER.warn("YSM automatic cast animations are unavailable", failure);
        }
        GodWandClientApi.registerPoseSuppressor((entity, state) -> !isSamplingVanillaPose(entity) && isModelActive(entity));
        Map<AbstractClientPlayer, PublishedPose> published = new WeakHashMap<>();
        ClientCompat.addFrameHook(MOD, (player, partialTick) -> {
            Object model = modelAccess.activeModel(player);
            if (model == null) {
                published.remove(player);
                return;
            }
            var cast = GodWandClientApi.getEntityCastState(player, partialTick);
            int pose = YsmCastPose.molang(cast);
            int phase = YsmCastPose.phase(cast);
            PublishedPose last = published.get(player);
            if (last == null || last.pose() != pose || last.phase() != phase || player.tickCount - last.tick() >= 20) {
                modelAccess.publish(model, pose, phase);
                published.put(player, new PublishedPose(pose, phase, player.tickCount));
            }
        });
    }

    public static boolean isSamplingVanillaPose(LivingEntity entity) {
        return vanillaSample.get() == entity;
    }

    static YsmVanillaSampler.Snapshot sampleVanillaPose(YsmVanillaSampler sampler, AbstractClientPlayer player, float partialTick) {
        vanillaSample.set(player);
        try {
            return sampler.sample(player, partialTick);
        } finally {
            vanillaSample.remove();
        }
    }

    public static void applyBuiltinPose(Object context, float partialTick) {
        if (builtin == null || !ClientCompat.enabled(MOD)) return;
        try {
            builtin.apply(modelAccess, context, partialTick);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            builtin.restore(context);
            builtin = null;
            ClientCompat.LOGGER.warn("Disabled YSM automatic cast animations because their hook failed", failure);
        }
    }

    public static void restoreBuiltinPose(Object context) {
        if (builtin != null) builtin.restore(context);
    }

    public static boolean hideHeldWand(LivingEntity entity, ItemStack stack) {
        return ClientCompat.enabled(MOD) && GodWandApi.isGodWand(stack)
                && HeldItemVisibility.AVAILABLE && GodWandClientApi.shouldHideHeldItem(entity);
    }

    private static final class HeldItemVisibility {
        private static final boolean AVAILABLE = hasApi();

        private static boolean hasApi() {
            try {
                GodWandClientApi.class.getMethod("shouldHideHeldItem", LivingEntity.class);
                return true;
            } catch (NoSuchMethodException | LinkageError ignored) {
                return false;
            }
        }
    }

    public static boolean isModelActive(LivingEntity entity) {
        if (!ClientCompat.enabled(MOD) || modelAccess == null) return false;
        try {
            return modelAccess.activeModel(entity) != null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ClientCompat.disable(MOD, failure);
            return false;
        }
    }

    private record PublishedPose(int pose, int phase, int tick) {}
}
