package net.godwand.animationcompat.compat.playeranimationlibrary;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.godwand.animationcompat.CastClips;
import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.animationcompat.Platform;
import net.godwand.api.client.GodWandClientApi;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;

public final class PlayerAnimationLibraryCompat {
    private static final Integration MOD = Integration.PLAYER_ANIMATION_LIBRARY;
    private static final Identifier HOLD_LAYER = Platform.id("wand_hold");
    private static final Identifier CAST_LAYER = Platform.id("wand_cast");
    private static final int HOLD_PRIORITY = 1000;
    private static final int CAST_PRIORITY = 5000;

    private PlayerAnimationLibraryCompat() {}

    public static void install() {
        var factory = PlayerAnimationFactory.ANIMATION_DATA_FACTORY;
        // Keep passive holding below Better Combat's melee layer (priority 2000).
        factory.registerFactory(HOLD_LAYER, HOLD_PRIORITY, PlayerAnimationLibraryCompat::createController);
        factory.registerFactory(CAST_LAYER, CAST_PRIORITY, PlayerAnimationLibraryCompat::createController);
        GodWandClientApi.registerPoseSuppressor((entity, cast) -> {
            if (!ClientCompat.enabled(MOD) || CastClips.usesNativeFugaChargePose(cast)
                    || !(entity instanceof AbstractClientPlayer player)) return false;
            try {
                return PlayerAnimationAccess.getPlayerAnimManager(player).isActive();
            } catch (RuntimeException | LinkageError failure) {
                ClientCompat.disable(MOD, failure);
                return false;
            }
        });
        ClientCompat.addFrameHook(MOD, PlayerAnimationLibraryCompat::update);
    }

    private static PoseController createController(Avatar avatar) {
        return avatar instanceof AbstractClientPlayer ? new PoseController(avatar) : null;
    }

    private static void update(AbstractClientPlayer player, float partialTick) {
        var state = GodWandClientApi.getEntityCastState(player, partialTick);
        var pose = CastClips.usesNativeFugaChargePose(state) ? CastPose.NONE : state.pose();
        boolean holding = pose == CastPose.HOLDING_WAND;
        if (PlayerAnimationAccess.getPlayerAnimationLayer(player, HOLD_LAYER) instanceof PoseController layer) {
            layer.update(holding ? pose : CastPose.NONE);
        }
        if (PlayerAnimationAccess.getPlayerAnimationLayer(player, CAST_LAYER) instanceof PoseController layer) {
            layer.update(holding ? CastPose.NONE : pose);
        }
    }

    private static final class PoseController extends PlayerAnimationController {
        private CastPose pose = CastPose.NONE;

        PoseController(Avatar avatar) {
            super(avatar, (controller, state, animation) -> PlayState.STOP);
        }

        @Override
        public boolean isActive() {
            return ClientCompat.enabled(MOD) && super.isActive();
        }

        void update(CastPose nextPose) {
            if (pose == nextPose) return;
            pose = nextPose;
            stopTriggeredAnimation();
            stop();
            String clip = CastClips.path(pose);
            if (clip != null) triggerAnimation(Platform.id(clip));
        }
    }
}
