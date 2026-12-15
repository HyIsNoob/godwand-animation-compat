package net.godwand.animationcompat;

import dev.kosmx.playerAnim.core.data.gson.AnimationSerializing;
import dev.kosmx.playerAnim.core.util.Ease;
import net.godwand.api.client.GodWandClientApi.CastPose;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PlayerAnimatorAssetsTest {
    @Test
    @SuppressWarnings("removal") // This deserializer is shared by PlayerAnimator 1.x and 2.x.
    void everyMappedClipParsesWithBothArmTracks() throws Exception {
        try (InputStream asset = animationAsset()) {
            assertNotNull(asset);
            var clips = AnimationSerializing.deserializeAnimation(asset);
            var names = clips.stream()
                    .map(clip -> clip.extraData.get("name"))
                    .collect(Collectors.toSet());
            var mapped = Arrays.stream(CastPose.values()).map(CastClips::path)
                    .filter(Objects::nonNull).collect(Collectors.toSet());
            assertEquals(mapped, names);
            assertEquals(mapped.size(), clips.size());
            assertTrue(names.containsAll(Set.of("ice_domain_cast", "ice_domain_dive",
                    "ice_domain_aura", "ice_domain_slash")));
            for (var clip : clips) {
                assertTrue(clip.getPart("rightArm").isEnabled(), clip.toString());
                assertTrue(clip.getPart("leftArm").isEnabled(), clip.toString());
                if ("ice_domain_slash".equals(clip.extraData.get("name"))) {
                    assertTrue(clip.getPart("head").pitch.getKeyFrames().size() > 2);
                }
                for (String arm : new String[]{"rightArm", "leftArm"}) {
                    var part = clip.getPart(arm);
                    for (var axis : java.util.List.of(part.pitch, part.yaw, part.roll)) {
                        for (var frame : axis.getKeyFrames()) {
                            assertEquals(Ease.LINEAR, frame.ease, clip.extraData.get("name") + " " + arm);
                        }
                    }
                }
            }
        }
    }

    private InputStream animationAsset() {
        String root = "/assets/godwand_anim_compat/";
        InputStream modern = getClass().getResourceAsStream(root + "player_animations/casts.json");
        return modern != null ? modern : getClass().getResourceAsStream(root + "player_animation/casts.json");
    }
}
