package net.mcreator.mchol.sandworm;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.BlockPos;

import java.util.UUID;
import java.util.Set;
import java.util.HashSet;

/**
 * The Port Terenne sandworm ("Rust Borer"). It stands rooted where it comes out of the sand. As a boss it slams its
 * head down on whoever is close, and dives to burst out of the ground and leap at whoever it is after. A "peek" worm
 * only comes up, looks around and leaves again; it cannot be hurt and hurts nobody.
 */
public class SandwormEntity extends Monster {
	static final int EMERGE = 0, IDLE = 1, BITE = 2, SINK = 3, BURIED = 4, TUNNEL = 5, LEAP = 6;
	static final int EMERGE_TICKS = 28, BITE_TICKS = 22, SINK_TICKS = 10, DEATH_TICKS = 40;
	/** A leap is an arc from under the sand to the target, then a dive back in. */
	static final int LEAP_ARC = 22, LEAP_PLUNGE = 10;
	/** While leaping the hitbox is a 5x5x5 box around the head. */
	static final float LEAP_HALF_HEIGHT = 2.5f;
	private static final int BURIED_TICKS = 8, TUNNEL_TICKS = 16;
	private static final float LEAP_HEIGHT = 9, PLUNGE_DISTANCE = 11;
	private static final double STRIKE_RANGE = 11, STRIKE_REACH = 12, STRIKE_WIDTH = 3.5;
	private static final float BITE_DAMAGE = 14, LEAP_DAMAGE = 12, EMERGE_DAMAGE = 9;
	/** The boss gives up when nobody can be fought for this long. */
	private static final int GIVE_UP_TICKS = 200;

	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(SandwormEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<BlockPos> LEAP_FROM = SynchedEntityData.defineId(SandwormEntity.class, EntityDataSerializers.BLOCK_POS);
	private static final EntityDataAccessor<Float> LEAP_YAW = SynchedEntityData.defineId(SandwormEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> LEAP_LENGTH = SynchedEntityData.defineId(SandwormEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> LEAP_RISE = SynchedEntityData.defineId(SandwormEntity.class, EntityDataSerializers.FLOAT);

	private final ServerBossEvent bossInfo = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), ServerBossEvent.BossBarColor.YELLOW,
			ServerBossEvent.BossBarOverlay.PROGRESS);
	private boolean peek;
	private boolean leaving;
	/** Counted on both sides from the last phase change. */
	private int phaseStart;
	private int biteCooldown = 10;
	private int leapCooldown = 70;
	private int peekStay = 50;
	private int alone;
	private Vec3 dugFrom = Vec3.ZERO;
	private BlockPos leapStart = BlockPos.ZERO;
	/** Players already hit by the current attack. */
	private final Set<UUID> struck = new HashSet<>();

	public SandwormEntity(EntityType<SandwormEntity> type, Level level) {
		super(type, level);
		this.xpReward = 0;
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, BITE_DAMAGE)
				.add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 48)
				.add(Attributes.SCALE, 2);
	}

	void makePeek() {
		this.peek = true;
		this.peekStay = 40 + this.random.nextInt(30);
	}

	boolean isPeek() {
		return this.peek;
	}

	int phase() {
		return this.entityData.get(PHASE);
	}

	float phaseTicks(float partialTicks) {
		return this.tickCount - this.phaseStart + partialTicks;
	}

	private void setPhase(int phase) {
		this.entityData.set(PHASE, phase);
		this.phaseStart = this.tickCount;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(PHASE, EMERGE);
		builder.define(LEAP_FROM, BlockPos.ZERO);
		builder.define(LEAP_YAW, 0f);
		builder.define(LEAP_LENGTH, 12f);
		builder.define(LEAP_RISE, 0f);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);
		if (PHASE.equals(accessor)) {
			this.phaseStart = this.tickCount;
			this.refreshDimensions();
		}
	}

	@Override
	protected EntityDimensions getDefaultDimensions(Pose pose) {
		return phase() == LEAP ? EntityDimensions.fixed(LEAP_HALF_HEIGHT, LEAP_HALF_HEIGHT) : super.getDefaultDimensions(pose);
	}

	/** Height of the sand the current leap started from. */
	int leapGround() {
		return this.entityData.get(LEAP_FROM).getY() + 3;
	}

	float leapYaw() {
		return this.entityData.get(LEAP_YAW);
	}

	/** Where the head is {@code ticks} into the leap. */
	Vec3 leapPoint(float ticks) {
		BlockPos from = this.entityData.get(LEAP_FROM);
		float length = this.entityData.get(LEAP_LENGTH), rise = this.entityData.get(LEAP_RISE);
		double along, up;
		if (ticks <= LEAP_ARC) {
			float s = ticks / LEAP_ARC;
			along = s * length;
			up = rise * s + 4 * LEAP_HEIGHT * s * (1 - s);
		} else {
			// straight on into the sand
			double over = (ticks - LEAP_ARC) / LEAP_PLUNGE * PLUNGE_DISTANCE;
			double slope = rise - 4 * LEAP_HEIGHT, norm = Math.hypot(length, slope);
			along = length + length / norm * over;
			up = rise + slope / norm * over;
		}
		Vec3 dir = Vec3.directionFromRotation(0, leapYaw());
		return new Vec3(from.getX() + 0.5 + dir.x * along, from.getY() + up, from.getZ() + 0.5 + dir.z * along);
	}

	/** Degrees above the horizon at {@code s} (0 to 1) along the arc. */
	float leapElevation(float s) {
		return (float) (Mth.atan2(this.entityData.get(LEAP_RISE) + 4 * LEAP_HEIGHT * (1 - 2 * s), this.entityData.get(LEAP_LENGTH)) * Mth.RAD_TO_DEG);
	}

	@Override
	public void tick() {
		super.tick();
		this.yBodyRot = this.yHeadRot;
		if (this.level().isClientSide() && this.isAlive() && (phase() == EMERGE || phase() == SINK) && this.tickCount % 2 == 0)
			sand(this.level(), this.position(), 30, 3);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		int ticks = this.tickCount - this.phaseStart;
		if (this.tickCount == 1) {
			rumble(SoundEvents.RAVAGER_ROAR, 3, 0.5f);
			sand(level, this.position(), 200, 3);
		}
		Player target = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 48,
				e -> e instanceof Player player && !player.isSpectator() && (this.peek || !player.isCreative()) && player.isAlive());
		if (target != null && (phase() == EMERGE || phase() == IDLE))
			face(target);
		if (this.peek) {
			if (phase() == EMERGE && ticks >= EMERGE_TICKS)
				setPhase(IDLE);
			else if (phase() == IDLE && ticks >= this.peekStay)
				setPhase(SINK);
			else if (phase() == SINK && ticks >= SINK_TICKS)
				this.discard();
			return;
		}
		this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
		this.setTarget(target);
		this.alone = target == null ? this.alone + 1 : 0;
		if (this.alone == GIVE_UP_TICKS)
			this.leaving = true;
		// faster below half health
		int haste = this.getHealth() < this.getMaxHealth() / 2 ? 2 : 1;
		this.biteCooldown -= haste;
		this.leapCooldown -= haste;
		switch (phase()) {
			case EMERGE -> {
				if (ticks == EMERGE_TICKS / 2) {
					sand(level, this.position(), 160, 3);
					// anyone standing on top of it is thrown off
					hurtAround(level, this.position(), 4.5, EMERGE_DAMAGE, 0.25);
				}
				if (ticks >= EMERGE_TICKS)
					setPhase(IDLE);
			}
			case IDLE -> {
				double range = target == null ? 0 : Math.hypot(target.getX() - this.getX(), target.getZ() - this.getZ());
				if (range > STRIKE_RANGE)
					// does not wait long for somebody who keeps away
					this.leapCooldown -= 2;
				if (this.leaving) {
					setPhase(SINK);
				} else if (target != null && ticks >= 4 && range <= STRIKE_RANGE && this.biteCooldown <= 0) {
					face(target);
					this.struck.clear();
					setPhase(BITE);
					rumble(SoundEvents.RAVAGER_ROAR, 2, 1.1f);
				} else if (target != null && ticks >= 4 && this.leapCooldown <= 0) {
					setPhase(SINK);
					rumble(SoundEvents.WARDEN_DIG, 2, 1.2f);
				}
			}
			case BITE -> {
				if (ticks == 8)
					rumble(SoundEvents.RAVAGER_ATTACK, 3, 0.6f);
				if (ticks >= 10 && ticks <= 13)
					strike(level);
				if (ticks == 11)
					sand(level, this.position().add(Vec3.directionFromRotation(0, this.yHeadRot).scale(8)), 120, 2);
				if (ticks >= BITE_TICKS) {
					this.biteCooldown = 16;
					setPhase(IDLE);
				}
			}
			case SINK -> {
				if (ticks >= SINK_TICKS) {
					if (this.leaving) {
						this.discard();
					} else if (target != null) {
						dig(level, target);
					} else {
						setPhase(BURIED);
					}
				}
			}
			case TUNNEL -> {
				// a furrow of sand shows where it is going to come out
				Vec3 at = this.dugFrom.lerp(Vec3.atBottomCenterOf(this.leapStart), Math.min(1, ticks / (TUNNEL_TICKS - 4.0)));
				sand(level, new Vec3(at.x, ground(level, at, this.dugFrom.y), at.z), 45, 1.2);
				if (ticks % 4 == 0)
					level.playSound(null, at.x, this.dugFrom.y, at.z, SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 2, 1.4f);
				if (ticks >= TUNNEL_TICKS) {
					if (target != null)
						leap(level, target);
					else
						setPhase(BURIED);
				}
			}
			case LEAP -> {
				Vec3 head = leapPoint(ticks);
				this.setPos(head.x, head.y - LEAP_HALF_HEIGHT, head.z);
				this.setDeltaMovement(Vec3.ZERO);
				for (Player player : level.getEntitiesOfClass(Player.class, new AABB(head, head).inflate(4))) {
					if (player.getBoundingBox().distanceToSqr(head) <= 9)
						hit(level, player, LEAP_DAMAGE, Vec3.directionFromRotation(0, leapYaw()).scale(0.9).add(0, 0.05, 0));
				}
				if (ticks == LEAP_ARC) {
					sand(level, new Vec3(head.x, ground(level, head, head.y), head.z), 160, 2);
					level.playSound(null, head.x, head.y, head.z, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 2, 1.5f);
				}
				if (ticks >= LEAP_ARC + LEAP_PLUNGE) {
					this.noPhysics = false;
					this.leapCooldown = 90;
					setPhase(BURIED);
				}
			}
			case BURIED -> {
				if (ticks >= BURIED_TICKS) {
					Vec3 spot = target == null ? null : SandwormEncounters.findSpot(level, target.position(), this.random.nextFloat() * 360, 180, 7, 10);
					if (spot == null)
						spot = this.dugFrom;
					this.snapTo(spot.x, spot.y, spot.z, this.getYRot(), 0);
					if (target != null)
						face(target);
					this.biteCooldown = Math.max(this.biteCooldown, 6);
					setPhase(EMERGE);
					rumble(SoundEvents.RAVAGER_ROAR, 3, 0.5f);
					sand(level, spot, 200, 3);
				}
			}
		}
	}

	/** Sets off underground towards the place it will leap from, on its own side of the target. */
	private void dig(ServerLevel level, Player target) {
		this.dugFrom = this.position();
		Vec3 away = this.position().subtract(target.position()).multiply(1, 0, 1);
		away = away.lengthSqr() < 1 ? new Vec3(1, 0, 0) : away.normalize();
		Vec3 start = target.position().add(away.scale(Mth.clamp(this.distanceTo(target), 12, 18)));
		this.leapStart = BlockPos.containing(start.x, ground(level, start, target.getY()), start.z);
		setPhase(TUNNEL);
	}

	/** Bursts out, aimed at where the target is right now. */
	private void leap(ServerLevel level, Player target) {
		BlockPos from = this.leapStart.below(3);
		double dx = target.getX() - (from.getX() + 0.5), dz = target.getZ() - (from.getZ() + 0.5);
		float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90;
		this.entityData.set(LEAP_FROM, from);
		this.entityData.set(LEAP_YAW, yaw);
		this.entityData.set(LEAP_LENGTH, (float) Mth.clamp(Math.hypot(dx, dz), 6, 32));
		this.entityData.set(LEAP_RISE, (float) (target.getY() - from.getY()));
		this.struck.clear();
		this.noPhysics = true;
		this.setYRot(yaw);
		this.setYHeadRot(yaw);
		this.setYBodyRot(yaw);
		setPhase(LEAP);
		Vec3 head = leapPoint(0);
		this.snapTo(head.x, head.y - LEAP_HALF_HEIGHT, head.z, yaw, 0);
		rumble(SoundEvents.RAVAGER_ROAR, 3, 0.9f);
		Vec3 surface = Vec3.atBottomCenterOf(this.leapStart);
		sand(level, surface, 220, 2);
		level.playSound(null, surface.x, surface.y, surface.z, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 2, 1.3f);
	}

	/** The surface at this spot, or {@code fallback} if that is far off (cliffs, roofs, unloaded chunks). */
	private static double ground(ServerLevel level, Vec3 at, double fallback) {
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(at.x), Mth.floor(at.z));
		return Math.abs(y - fallback) > 6 ? fallback : y;
	}

	/** Everyone in the strip in front of it, where the head comes down. */
	private void strike(ServerLevel level) {
		Vec3 dir = Vec3.directionFromRotation(0, this.yHeadRot);
		for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(STRIKE_REACH, 2, STRIKE_REACH))) {
			Vec3 to = player.position().subtract(this.position());
			double forward = to.x * dir.x + to.z * dir.z, side = Math.abs(to.x * dir.z - to.z * dir.x);
			if (forward >= 0 && forward <= STRIKE_REACH && side <= STRIKE_WIDTH && Math.abs(to.y) <= 6)
				hit(level, player, BITE_DAMAGE, dir.scale(0.7).add(0, 0.05, 0));
		}
	}

	private void hit(ServerLevel level, Player player, float damage, Vec3 knock) {
		if (player.isCreative() || player.isSpectator() || this.struck.contains(player.getUUID()))
			return;
		if (player.hurtServer(level, this.damageSources().mobAttack(this), damage)) {
			this.struck.add(player.getUUID());
			player.push(knock.x, knock.y, knock.z);
			player.needsSync = true;
		}
	}

	private void face(Entity target) {
		float yaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90;
		double flat = Math.hypot(target.getX() - this.getX(), target.getZ() - this.getZ());
		this.setYRot(yaw);
		this.setYHeadRot(yaw);
		this.setYBodyRot(yaw);
		this.setXRot(Mth.clamp((float) (Mth.atan2(this.getY() + 9 - target.getEyeY(), flat) * Mth.RAD_TO_DEG), -25, 40));
	}

	private void hurtAround(ServerLevel level, Vec3 centre, double radius, float damage, double lift) {
		for (Player player : level.getEntitiesOfClass(Player.class, new AABB(centre, centre).inflate(radius, 3, radius))) {
			if (player.isCreative() || player.isSpectator() || Math.hypot(player.getX() - centre.x, player.getZ() - centre.z) > radius)
				continue;
			if (player.hurtServer(level, this.damageSources().mobAttack(this), damage)) {
				player.push(0, lift, 0);
				player.needsSync = true;
			}
		}
	}

	private static void sand(Level level, Vec3 at, int count, double spread) {
		BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RED_SAND.defaultBlockState());
		if (level instanceof ServerLevel server)
			server.sendParticles(particle, at.x, at.y + 0.2, at.z, count, spread, 0.2, spread, 0.15);
		else
			for (int i = 0; i < count; i++)
				level.addParticle(particle, at.x + (level.getRandom().nextDouble() - 0.5) * spread * 2, at.y + 0.2,
						at.z + (level.getRandom().nextDouble() - 0.5) * spread * 2, 0, 0.3, 0);
	}

	private void rumble(SoundEvent sound, float volume, float pitch) {
		this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
	}

	@Override
	public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
		if (this.peek && !source.is(DamageTypes.GENERIC_KILL) || phase() == BURIED || phase() == TUNNEL)
			return !source.is(DamageTypes.GENERIC_KILL);
		return source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FALL) || source.is(DamageTypes.DROWN) || super.isInvulnerableTo(level, source);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (this.level() instanceof ServerLevel level && phase() == LEAP) {
			// drop to the ground under the head and sink from there
			Vec3 at = this.position();
			this.noPhysics = false;
			setPhase(IDLE);
			this.snapTo(at.x, ground(level, at, this.leapStart.getY()), at.z, this.getYRot(), 0);
		}
		if (this.level() instanceof ServerLevel level && !this.peek) {
			for (ServerPlayer player : level.getPlayers(p -> p.distanceTo(this) < 64))
				SandwormEncounters.markBeaten(player);
			ExperienceOrb.award(level, this.position().add(0, 1, 0), 150);
			this.spawnAtLocation(level, new ItemStack(Items.EMERALD, 16 + this.random.nextInt(9)));
		}
	}

	@Override
	protected void tickDeath() {
		this.deathTime++;
		if (this.deathTime >= DEATH_TICKS && !this.level().isClientSide() && !this.isRemoved())
			this.remove(Entity.RemovalReason.KILLED);
	}

	@Override
	public boolean isPickable() {
		return super.isPickable() && phase() != BURIED && phase() != TUNNEL && !(this.level().isClientSide() && phase() == SINK);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void push(Entity entity) {
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.RAVAGER_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.RAVAGER_DEATH;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		if (!this.peek)
			this.bossInfo.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossInfo.removePlayer(player);
	}
}
