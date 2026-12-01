package net.godwand.animationcompat;

import net.godwand.animationcompat.compat.epicfight.EpicFightCompat;
import net.godwand.animationcompat.compat.firstperson.FirstPersonCompat;
import net.godwand.animationcompat.compat.playeranimator.PlayerAnimatorCompat;
import net.godwand.animationcompat.compat.ysm.YsmCompat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = ClientCompat.MOD_ID, dist = Dist.CLIENT)
public final class AnimationCompatMod {
    public AnimationCompatMod(IEventBus modBus) {
        modBus.addListener(AnimationCompatMod::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientCompat.configure(FMLPaths.CONFIGDIR.get(), ModList.get()::isLoaded);
            ClientCompat.install(Integration.EPIC_FIGHT, () -> EpicFightCompat.install());
            ClientCompat.install(Integration.YSM, () -> YsmCompat.install());
            ClientCompat.install(Integration.PLAYER_ANIMATOR, () -> PlayerAnimatorCompat.install());
            ClientCompat.install(Integration.FIRST_PERSON, () -> FirstPersonCompat.install());
            NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre frame) ->
                    ClientCompat.frame(frame.getPartialTick().getGameTimeDeltaPartialTick(false)));
        });
    }
}
