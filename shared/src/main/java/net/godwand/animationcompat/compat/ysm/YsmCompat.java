package net.godwand.animationcompat.compat.ysm;

import net.godwand.animationcompat.CastClips;
import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.client.GodWandClientApi;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

public final class YsmCompat {
    private static final Integration MOD = Integration.YSM;
    private static final int FUGA_RITUAL_MOLANG = 17;
    private static YsmModelAccess modelAccess;

    private YsmCompat() {}

    public static void install() throws ReflectiveOperationException {
        modelAccess = new YsmModelAccess(Math.max(CastPose.values().length + 1, FUGA_RITUAL_MOLANG + 1));
        GodWandClientApi.registerPoseSuppressor((entity, state) -> isModelActive(entity));
        Map<AbstractClientPlayer, PublishedPose> published = new WeakHashMap<>();
        ClientCompat.addFrameHook(MOD, (player, partialTick) -> {
            Object model = modelAccess.activeModel(player);
            if (model == null) {
                published.remove(player);
                return;
            }
            var cast = GodWandClientApi.getEntityCastState(player, partialTick);
            int pose = cast.pose().ordinal();
            if (pose >= FUGA_RITUAL_MOLANG) pose++;
            if (CastClips.isFugaRitual(cast)) pose = FUGA_RITUAL_MOLANG;
            PublishedPose last = published.get(player);
            if (last == null || last.pose() != pose || player.tickCount - last.tick() >= 20) {
                modelAccess.publish(model, pose);
                published.put(player, new PublishedPose(pose, player.tickCount));
            }
        });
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

    private record PublishedPose(int pose, int tick) {}
}
