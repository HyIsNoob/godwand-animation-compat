package net.godwand.animationcompat.compat.shouldersurfing;

import com.github.exopandora.shouldersurfing.api.client.event.handler.ComputePlayerAimStateEventHandler;
import com.github.exopandora.shouldersurfing.api.event.IEventBus;
import com.github.exopandora.shouldersurfing.api.plugin.IShoulderSurfingPlugin;
import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.client.GodWandClientApi;
import net.minecraft.client.Minecraft;

public final class ShoulderPlugin implements IShoulderSurfingPlugin {
    @Override
    public void register(IEventBus bus) {
        bus.register((ComputePlayerAimStateEventHandler) event -> {
            if (ClientCompat.enabled(Integration.SHOULDER_SURFING)
                    && event.getEntity() == Minecraft.getInstance().player
                    && !GodWandClientApi.isCameraHijacked()
                    && GodWandClientApi.isThirdPersonAimActive()) {
                event.setResult(true);
            }
        });
    }
}
