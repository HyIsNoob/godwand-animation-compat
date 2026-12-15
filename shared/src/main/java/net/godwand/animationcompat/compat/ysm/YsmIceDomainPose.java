package net.godwand.animationcompat.compat.ysm;

import net.godwand.api.client.GodWandClientApi.EntityCastState;

final class YsmIceDomainPose {
    private YsmIceDomainPose() {}

    // Used only when the sampled vanilla model has no authored arm movement for this pose.
    static Arms fallback(EntityCastState cast) {
        float age = cast.ageTicks();
        return switch (cast.pose()) {
            case ICE_DOMAIN_CAST -> {
                float lift = ease(age / 10);
                float plant = ease((age - 10) / 14);
                float settle = ease((age - 28) / 14);
                yield new Arms((-128 * lift + 60 * plant) * (1 - settle),
                        -10 * lift * (1 - settle), 14 * lift * (1 - settle), -30 * lift * (1 - settle), 10 * lift * (1 - settle));
            }
            case ICE_DOMAIN_DIVE -> {
                float form = ease(age / 16);
                float fall = ease((age - 24) / 20);
                float settle = ease((age - 52) / 22);
                yield new Arms((-122 * form + 39 * fall) * (1 - settle),
                        -12 * form * (1 - settle), 12 * form * (1 - settle), -38 * form * (1 - settle), 16 * form * (1 - settle));
            }
            case ICE_DOMAIN_AURA -> {
                float charge = ease(age / 10);
                float breath = (float) Math.sin(Math.max(0, age - 10) * .23f) * 2;
                yield new Arms((-78 + breath) * charge, -30 * charge, 19 * charge,
                        (-78 - breath) * charge, 30 * charge);
            }
            default -> null;
        };
    }

    private static float ease(float value) {
        float t = Math.max(0, Math.min(1, value));
        return t * t * (3 - 2 * t);
    }

    record Arms(float mainPitch, float mainYaw, float roll, float offPitch, float offYaw) {}
}
