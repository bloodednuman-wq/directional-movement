package directionalmovement.modid.movement;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;

/**
 * Shared math and rules for 8-axis (45°) mob movement.
 *
 * <p>Yaw follows Minecraft's convention: 0° faces +Z (south), 90° faces -X (west),
 * so the yaw of a horizontal vector (dx, dz) is {@code atan2(-dx, dz)}.
 */
public final class AxisSnap {
	/** Angular size of one movement axis step. */
	public static final double STEP_DEGREES = 45.0;

	/** Squared horizontal distance per tick above which a mob counts as moving (Stage 2). */
	public static final double MOVING_THRESHOLD_SQR = 1.0E-5;

	/** Maximum body rotation per tick, in degrees, while turning onto a new axis. */
	public static final float BODY_TURN_SPEED = 30.0F;

	/** Below this squared horizontal distance the target is straight up/down and has no heading. */
	private static final double NO_HEADING_SQR = 1.0E-7;

	private AxisSnap() {
	}

	/** Rounds a yaw in degrees to the nearest multiple of 45°, wrapped to [-180, 180]. */
	public static float snapYaw(float yawDegrees) {
		double wrapped = Mth.wrapDegrees((double) yawDegrees);
		return (float) (Math.round(wrapped / STEP_DEGREES) * STEP_DEGREES);
	}

	/** Returns true if the horizontal offset is long enough to have a direction. */
	public static boolean hasHeading(double dx, double dz) {
		return dx * dx + dz * dz >= NO_HEADING_SQR;
	}

	/** The yaw of the horizontal offset (dx, dz), snapped to the nearest 45° axis. */
	public static float snappedYawToward(double dx, double dz) {
		double yaw = Math.toDegrees(Math.atan2(-dx, dz));
		return (float) (Math.round(yaw / STEP_DEGREES) * STEP_DEGREES);
	}

	/**
	 * Whether this mob's body should be locked to its snapped movement axis.
	 *
	 * <p>Only mobs that use the plain {@link MoveControl} are snapped by Stage 1, so the lock is
	 * restricted to them; flying, swimming and other custom move controls keep vanilla bodies.
	 * Mobs steered by a rider or with AI disabled are left alone too. Every input here is
	 * available on the client as well as the server.
	 */
	public static boolean locksBody(Mob mob) {
		return !mob.isNoAi()
			&& mob.getControllingPassenger() == null
			&& mob.getMoveControl().getClass() == MoveControl.class;
	}
}
