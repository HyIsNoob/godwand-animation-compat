package net.godwand.animationcompat;

import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CompatTest {
    @TempDir
    Path configDirectory;

    @Test
    void keepsTheFugaRitualUntilTheArrowStartsForming() {
        assertTrue(CastClips.isFugaRitual(cast(CastPose.FUGA_DRAW, 38f)));
        assertTrue(CastClips.isFugaRitual(cast(CastPose.FUGA_DRAW, 144f)));
        assertFalse(CastClips.isFugaRitual(cast(CastPose.FUGA_DRAW, 144.25f)));
        assertFalse(CastClips.isFugaRitual(cast(CastPose.FUGA_FIRE, 0f)));
        assertFalse(CastClips.isFugaRitual(cast(CastPose.CHARGING_GENERIC, 38f)));
    }

    @Test
    void keepsGodWandsArmsDuringTheBlendIntoTheBowStance() {
        assertTrue(CastClips.usesNativeFugaChargePose(cast(CastPose.FUGA_DRAW, 38f)));
        assertTrue(CastClips.usesNativeFugaChargePose(cast(CastPose.FUGA_DRAW, 149f)));
        assertTrue(CastClips.usesNativeFugaChargePose(cast(CastPose.FUGA_DRAW, 189.75f)));
        assertFalse(CastClips.usesNativeFugaChargePose(cast(CastPose.FUGA_DRAW, 190f)));
        assertFalse(CastClips.usesNativeFugaChargePose(cast(CastPose.FUGA_FIRE, 0f)));
    }

    private static EntityCastState cast(CastPose pose, float age) {
        return new EntityCastState(null, pose, 0, age, true, true);
    }

    @Test
    void mapsEachPoseToItsOwnClipAndKeepsNoneIdle() {
        Set<String> paths = new HashSet<>();
        assertNull(CastClips.path(CastPose.NONE));
        for (CastPose pose : CastPose.values()) {
            if (pose == CastPose.NONE) continue;
            String clip = CastClips.path(pose);
            assertNotNull(clip, pose.name());
            assertTrue(paths.add(clip), clip);
        }
        assertEquals("atomic_charge", CastClips.path(CastPose.ATOMIC_CHARGE));
        assertEquals("fuga_fire", CastClips.path(CastPose.FUGA_FIRE));
        assertEquals("block_dominion_flying", CastClips.path(CastPose.BLOCK_DOMINION_FLYING));
    }

    @Test
    void loadsDefaultsAndWritesEveryToggle() throws Exception {
        Path file = configDirectory.resolve("compat.properties");
        ClientConfig config = ClientConfig.load(file);
        assertTrue(Files.readString(file).contains("bettercombat=true"));
        assertTrue(Files.readString(file).contains("player_animation_library=true"));
        for (Integration integration : Integration.values()) {
            assertTrue(config.enabled(integration));
            assertTrue(Files.readString(file).contains(integration.id() + "=true"));
        }
    }

    @Test
    void activatesNothingWhenNoOptionalModsAreLoaded() {
        ClientCompat.configure(configDirectory, id -> false);
        for (Integration integration : Integration.values()) {
            assertFalse(ClientCompat.enabled(integration));
            ClientCompat.install(integration, () -> fail("Attempted to install " + integration));
        }
    }

    @Test
    void honorsIndependentTogglesAndFirstPersonAlias() throws Exception {
        Path file = configDirectory.resolve("compat.properties");
        Files.writeString(file, "epicfight=false\nshouldersurfing=false\nbettercombat=false\n");
        ClientConfig config = ClientConfig.load(file);
        assertFalse(Integration.EPIC_FIGHT.active(config, id -> true));
        assertFalse(Integration.SHOULDER_SURFING.active(config, id -> true));
        assertFalse(Integration.BETTER_COMBAT.active(config, "bettercombat"::equals));
        assertTrue(Integration.FIRST_PERSON.active(config, "firstpersonmod"::equals));
        assertTrue(Integration.PLAYER_ANIMATOR.active(config, "playeranimator"::equals));
        assertTrue(Integration.PLAYER_ANIMATION_LIBRARY.active(config, "player_animation_library"::equals));
        assertFalse(Integration.PLAYER_ANIMATOR.active(config, "player_animation_library"::equals));
    }
}
