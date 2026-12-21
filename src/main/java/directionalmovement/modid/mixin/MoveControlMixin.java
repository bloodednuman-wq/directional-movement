package directionalmovement.modid.mixin;

import directionalmovement.modid.movement.AxisSnap;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Stage 1: snap MOVE_TO walking to 8 axes.
 *
 * <p>In the MOVE_TO branch of {@link MoveControl#tick()}, vanilla turns {@code yRot} toward the
 * wanted position (at most 90° per tick) and then drives the mob forward with {@code setSpeed},
 * which {@code LivingEntity.travel} applies along {@code yRot}. Replacing that yaw with the
 * 45°-snapped heading makes the horizontal movement vector itself follow the snapped axis. The
 * yaw is set directly instead of lerped, so it never sits between two axes. Vertical motion
 * (gravity, jumping, step-up) is untouched.
 *
 * <p>This also applies to subclasses that call {@code super.tick()}.
 */
@Mixin(MoveControl.class)
public abstract class MoveControlMixin {
	@Shadow
	@Final
	protected Mob mob;

	@Shadow
	protected double wantedX;

	@Shadow
	protected double wantedZ;

	@ModifyArg(
		method = "tick",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;setYRot(F)V", ordinal = 0)
	)
	private float directionalmovement$snapHeading(float vanillaYaw) {
		double dx = this.wantedX - this.mob.getX();
		double dz = this.wantedZ - this.mob.getZ();
		if (!AxisSnap.hasHeading(dx, dz)) {
			return vanillaYaw;
		}
		return AxisSnap.snappedYawToward(dx, dz);
	}
}
