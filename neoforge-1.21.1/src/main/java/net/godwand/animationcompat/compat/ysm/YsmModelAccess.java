package net.godwand.animationcompat.compat.ysm;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.lang.reflect.Method;
import java.util.function.Consumer;
import java.util.Optional;

final class YsmModelAccess {
    private static final String YSM = "com.elfmcys.yesstevemodel.";
    private final Method available;
    private final ModConfigSpec.BooleanValue renderDisabled;
    private final ModConfigSpec.BooleanValue localPlayerDisabled;
    private final ModConfigSpec.BooleanValue otherPlayersDisabled;
    private final Method getModel;
    private final Method getPlayerModel;
    private final Method playerHasModel;
    private final Method modelEnabled;
    private final Method modelReady;
    private final Method eval;
    private final Object[] poseAssignments;
    private final Object[] phaseAssignments;

    static YsmBuiltinRender builtinRenderer(boolean customArmsEnabled) throws ReflectiveOperationException {
        return new YsmBuiltinRender(Class.forName(YSM + "o0o0OO0O00000oOo00o0oOOO"),
                "ooo00OoO00OOOO0oOooOo0Oo", "O000OOo000oOOo0OO0oo0o0O", "O00OOOo00Oo0OO0000oOo0oo",
                "OOo0o0000Ooo0o00OO0oOOoO", "oOo0OO0O0o000OO0O000oo0o", "oOo0OO0O0o000OO0O000oo0o",
                "oOo0OO0O0o000OO0O000oo0o", Class.forName(YSM + "O0o0OoO0O0ooo0o0ooo0OOOo"), "oOoo00O0o0oO0o0oO00OO0O0",
                new String[]{"O0o0OoOOooOo0O0OOoo0Oo00", "OoooO0OO0000O00oo0Oo00OO", "oOOO00ooO0oOOoOOo0OoOOOo",
                        "ooOooOO0oO00o00o0o0oOOoO", "OOo0O00Ooo00O0Ooo0OoOo0o", "OO0Oo0O00OOOo0oOo0oooooO"},
                "oOoo00O0o0oO0o0oO00OO0O0", "OOo0o0000Ooo0o00OO0oOOoO", "O0OO0O0o00o0o00oOoO0o0oO", customArmsEnabled);
    }

    YsmModelAccess(int poseCount) throws ReflectiveOperationException {
        available = Class.forName(YSM + "YesSteveModel").getMethod("isAvailable");
        // YSM 2.6.5 uses separate model attachments for players and other entities.
        Class<?> config = Class.forName(YSM + "oOOoO0O0ooOo00O0o0OOOo0O");
        renderDisabled = (ModConfigSpec.BooleanValue) config.getField("OoooO0OO0000O00oo0Oo00OO").get(null);
        localPlayerDisabled = (ModConfigSpec.BooleanValue) config.getField("OO000o0ooOooooOOOOO0Ooo0").get(null);
        otherPlayersDisabled = (ModConfigSpec.BooleanValue) config.getField("OOo0o0000Ooo0o00OO0oOOoO").get(null);
        Class<?> playerModel = Class.forName(YSM + "OoooO0OO0000O00oo0Oo00OO");
        getPlayerModel = playerModel.getMethod("oOoo00O0o0oO0o0oO00OO0O0", Player.class);
        playerHasModel = playerModel.getMethod("oOooO00OOooOO0ooo000o0o0");
        Class<?> model = Class.forName(YSM + "OoOO0o0O00o00OoOO0OO0OOo");
        getModel = model.getMethod("oOoo00O0o0oO0o0oO00OO0O0", Entity.class);
        modelEnabled = model.getMethod("OoO0ooo0Ooo0Oo0oooo00ooo");
        modelReady = model.getMethod("OOO0oooOOo00OOooo0OooOOo");
        Method parse = Class.forName(YSM + "OoOOo0O0o0Oo0oOOOO0oO0oO").getMethod("oOo0OO0O0o000OO0O000oo0o", String.class);
        eval = model.getMethod("oOo0OO0O0o000OO0O000oo0o", parse.getReturnType(), boolean.class, boolean.class, Consumer.class);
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
            Object model = ((Optional<?>) getPlayerModel.invoke(null, player)).orElse(null);
            return model != null && (boolean) playerHasModel.invoke(model) ? model : null;
        }
        if (renderDisabled.get()) return null;
        Object model = ((Optional<?>) getModel.invoke(null, entity)).orElse(null);
        return model != null && (boolean) modelEnabled.invoke(model) && (boolean) modelReady.invoke(model) ? model : null;
    }

    void publish(Object model, int pose, int phase) throws ReflectiveOperationException {
        eval.invoke(model, phaseAssignments[phase], true, false, (Consumer<String>) ignored -> {});
        eval.invoke(model, poseAssignments[pose], true, false, (Consumer<String>) ignored -> {});
    }
}
