package net.godwand.animationcompat.compat.ysm;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.ForgeConfigSpec;

import java.lang.reflect.Method;
import java.util.function.Consumer;


final class YsmModelAccess {
    private static final String YSM = "com.elfmcys.yesstevemodel.";
    private final Method available;
    private final ForgeConfigSpec.BooleanValue renderDisabled;
    private final ForgeConfigSpec.BooleanValue localPlayerDisabled;
    private final ForgeConfigSpec.BooleanValue otherPlayersDisabled;
    private final Capability<?> capability;
    private final Capability<?> playerCapability;
    private final Method playerHasModel;
    private final Method modelEnabled;
    private final Method modelReady;
    private final Method eval;
    private final Object[] poseAssignments;
    private final Object[] phaseAssignments;

    static YsmBuiltinRender builtinRenderer(boolean customArmsEnabled) throws ReflectiveOperationException {
        return new YsmBuiltinRender(Class.forName(YSM + "oOo00OoOO00O000ooO0Oo00o"),
                "OO00OOOOo0Ooo0oo0o0Oo0OO", "ooooO0o00oO0Oo0OOo0O0O0o", "OOOoOO000000o0o0oOooo0o0",
                "oOOOo0OOO0ooooo0O00OO0o0", "Oo0Oo0o00O00Oo0OOoOOoooo", "Oo0Oo0o00O00Oo0OOoOOoooo",
                "Oo0Oo0o00O00Oo0OOoOOoooo", Class.forName(YSM + "oO0OO0OooO0Oo0OoO0oOooo0"), "o0OOooo0o0OO00OoOOOo0o0O",
                new String[]{"Ooooo0oooO0oooOOOoO0000O", "oo0OoO00oOoo000O0000o0oo", "oooooooOOoOOoO00OooOo00O",
                        "Oo00o0OooOOo0ooOoo0oO0o0", "o0OOO0o0o0OOo000oO00o00O", "O0OooOo0oOOoOoOoOooO000o"},
                "o0OOooo0o0OO00OoOOOo0o0O", "oOOOo0OOO0ooooo0O00OO0o0", "OO0ooO00OoO00o0OO0OOooO0", customArmsEnabled);
    }

    YsmModelAccess(int poseCount) throws ReflectiveOperationException {
        available = Class.forName(YSM + "YesSteveModel").getMethod("isAvailable");
        // YSM 2.6.5 uses separate model capabilities for players and other entities.
        Class<?> config = Class.forName(YSM + "OoOoOOoOOoOo0OooOOoO00Oo");
        renderDisabled = (ForgeConfigSpec.BooleanValue) config.getField("oo0OoO00oOoo000O0000o0oo").get(null);
        localPlayerDisabled = (ForgeConfigSpec.BooleanValue) config.getField("O00OOOooOoooOoo0o0o0oO0O").get(null);
        otherPlayersDisabled = (ForgeConfigSpec.BooleanValue) config.getField("oOOOo0OOO0ooooo0O00OO0o0").get(null);
        playerCapability = (Capability<?>) Class.forName(YSM + "O0OooOo0oOOoOoOoOooO000o")
                .getField("Oo0Oo0o00O00Oo0OOoOOoooo").get(null);
        playerHasModel = Class.forName(YSM + "o0OOO0o0o0OOo000oO00o00O").getMethod("o0ooooOo0o000OOo0oO00OoO");
        Class<?> model = Class.forName(YSM + "oOOo0Ooo0oOoo0O0OOOOo0oo");
        capability = (Capability<?>) Class.forName(YSM + "O0o00oO0O0ooOOOo0oo0Oo00")
                .getField("Oo0Oo0o00O00Oo0OOoOOoooo").get(null);
        modelEnabled = model.getMethod("ooo0o0OoOooOOOo0OOOo00oO");
        modelReady = model.getMethod("oOOo0Ooo0oOoo0O0OOOOo0oo");
        Method parse = Class.forName(YSM + "O00o0ooOoo00o00o0OOOO0o0").getMethod("Oo0Oo0o00O00Oo0OOoOOoooo", String.class);
        eval = model.getMethod("Oo0Oo0o00O00Oo0OOoOOoooo", parse.getReturnType(), boolean.class, boolean.class, Consumer.class);
        poseAssignments = new Object[poseCount];
        for (int pose = 0; pose < poseCount; pose++) {
            poseAssignments[pose] = parse.invoke(null, "v.godwand_cast_pose = " + pose + ";");
        }
        phaseAssignments = new Object[YsmCastPose.DOMAIN_PHASE_COUNT];
        for (int phase = 0; phase < phaseAssignments.length; phase++) {
            phaseAssignments[phase] = parse.invoke(null, "v.godwand_cast_phase = " + phase + ";");
        }
    }

    Object activeModel(Entity entity) throws ReflectiveOperationException {
        if (!(boolean) available.invoke(null)) return null;
        if (entity instanceof Player player) {
            var disabled = player == Minecraft.getInstance().player ? localPlayerDisabled : otherPlayersDisabled;
            if (player.isSpectator() || disabled.get()) return null;
            Object model = player.getCapability(playerCapability).orElse(null);
            return model != null && (boolean) playerHasModel.invoke(model) ? model : null;
        }
        if (renderDisabled.get()) return null;
        Object model = entity.getCapability(capability).orElse(null);
        return model != null && (boolean) modelEnabled.invoke(model) && (boolean) modelReady.invoke(model) ? model : null;
    }

    void publish(Object model, int pose, int phase) throws ReflectiveOperationException {
        eval.invoke(model, phaseAssignments[phase], true, false, (Consumer<String>) ignored -> {});
        eval.invoke(model, poseAssignments[pose], true, false, (Consumer<String>) ignored -> {});
    }
}
