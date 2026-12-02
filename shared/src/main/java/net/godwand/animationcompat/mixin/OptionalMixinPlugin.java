package net.godwand.animationcompat.mixin;

import net.godwand.animationcompat.Platform;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class OptionalMixinPlugin implements IMixinConfigPlugin {
    @Override
    public List<String> getMixins() {
        var mixins = new ArrayList<String>();
        if (Platform.clientModDiscovered("betterthirdperson")) {
            mixins.add("betterthirdperson.CameraManagerMixin");
            mixins.add("betterthirdperson.CustomCameraMixin");
        }
        if (Platform.clientModDiscovered("shouldersurfing")) mixins.add("shouldersurfing.ShoulderSurfingMixin");
        if (Platform.clientModDiscovered("bettercombat")) mixins.add("bettercombat.WeaponRegistryMixin");
        if (Platform.clientModDiscovered("yes_steve_model")) mixins.add("ysm.YsmBuiltinPoseMixin");
        if (Platform.clientModDiscovered("epicfight")) {
            mixins.add("epicfight.EpicCameraMixin");
            mixins.add("epicfight.EpicPlayerRenderMixin");
        }
        return mixins;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
