package net.godwand.animationcompat;

import net.godwand.animationcompat.compat.epicfight.EpicFightCompat;
import net.godwand.animationcompat.compat.firstperson.FirstPersonCompat;
import net.godwand.animationcompat.compat.playeranimator.PlayerAnimatorCompat;
import net.godwand.animationcompat.compat.ysm.YsmCompat;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(ClientCompat.MOD_ID)
public final class AnimationCompatMod {
    public AnimationCompatMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(AnimationCompatMod::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientCompat.configure(FMLPaths.CONFIGDIR.get(), ModList.get()::isLoaded);
            ClientCompat.install(Integration.EPIC_FIGHT, () -> EpicFightCompat.install());
            ClientCompat.install(Integration.YSM, () -> YsmCompat.install());
            ClientCompat.install(Integration.PLAYER_ANIMATOR, () -> PlayerAnimatorCompat.install());
            ClientCompat.install(Integration.FIRST_PERSON, () -> FirstPersonCompat.install());
            MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent frame) -> {
                if (frame.phase == TickEvent.Phase.START) ClientCompat.frame(frame.renderTickTime);
            });
        });
    }
}
