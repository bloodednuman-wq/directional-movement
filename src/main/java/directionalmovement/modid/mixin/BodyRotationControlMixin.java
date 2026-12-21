package directionalmovement.modid.mixin;

import directionalmovement.modid.movement.AxisSnap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stage 2: lock the torso to the snapped movement axis.
 *
 * <p>{@code clientTick} runs on both sides (via {@code Mob.tickHeadTurn}). {@code yBodyRot} is not
 * synced, so the target comes from {@code yRot}, which is synced and which Stage 1 keeps on
 * a 45° axis (it encodes exactly as a multiple of 32/256 of a turn).
 *
 * <ul>
 *   <li>Moving: turn the body toward the snapped yaw at {@link AxisSnap#BODY_TURN_SPEED} and clamp
 *   the head to ±{@code getMaxHeadYRot()} (75° by default) around the body.</li>
 *   <li>Idle: fall through to vanilla, which turns the body toward the head after it settles.</li>
 * </ul>
 */
@Mixin(BodyRotationControl.class)
public abstract class BodyRotationControlMixin {
	@Shadow
	@Final
	private Mob mob;

	@Shadow
	private int headStableTime;

	@Shadow
	private float lastStableYHeadRot;

	@Shadow
	private void rotateHeadIfNecessary() {
		throw new AssertionError();
	}

	@Inject(method = "clientTick", at = @At("HEAD"), cancellable = true)
	private void directionalmovement$lockBodyToAxis(CallbackInfo ci) {
		if (!AxisSnap.locksBody(this.mob)) {
			return;
		}

		double dx = this.mob.getX() - this.mob.xo;
		double dz = this.mob.getZ() - this.mob.zo;
		if (dx * dx + dz * dz <= AxisSnap.MOVING_THRESHOLD_SQR) {
			return; // idle: vanilla's settle-toward-head logic runs
		}

		float axisYaw = AxisSnap.snapYaw(this.mob.getYRot());
		this.mob.yBodyRot = Mth.approachDegrees(this.mob.yBodyRot, axisYaw, AxisSnap.BODY_TURN_SPEED);

		// Same bookkeeping as vanilla's moving branch, so the idle logic starts fresh on stopping.
		this.rotateHeadIfNecessary();
		this.lastStableYHeadRot = this.mob.yHeadRot;
		this.headStableTime = 0;
		ci.cancel();
	}

	/**
	 * Vanilla counts a mob as moving above 2.5E-7; Stage 2 uses 1.0E-5. When the head inject
	 * falls through for a locked mob, it's idle by our threshold, so keep vanilla on its idle
	 * path instead of snapping the body to yRot during tiny drifts.
	 */
	@Inject(method = "isMoving", at = @At("HEAD"), cancellable = true)
	private void directionalmovement$useAxisThreshold(CallbackInfoReturnable<Boolean> cir) {
		if (AxisSnap.locksBody(this.mob)) {
			cir.setReturnValue(false);
		}
	}
}
