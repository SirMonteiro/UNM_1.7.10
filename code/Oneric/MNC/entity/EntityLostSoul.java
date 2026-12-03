package Oneric.MNC.entity;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Lost Soul.
 *
 * <p>Neutral spirit: it ignores players until one hits it. Hitting any Lost
 * Soul also angers every other Lost Soul within 32 blocks, exactly like the
 * original 1.6.4 bytecode.
 *
 * <p>The movement is taken from the original class: ground movement, chicken-
 * style slow falling, and a periodic diagonal climb toward its target before
 * sinking back down.
 */
public class EntityLostSoul extends EntityMob
{
    /** Same oscillation the 1.6.4 mod used for the diagonal approach. */
    private float heightOffset = 0.5F;
    private int heightOffsetUpdateTime;

    public EntityLostSoul(World world)
    {
        super(world);
        this.setSize(0.5F, 1.0F);
        this.isImmuneToFire = true;
        this.experienceValue = 5;

        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0D, false));
        this.tasks.addTask(5, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(6, new EntityAILookIdle(this));

        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        // Original 1.6.4 values.
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(13.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
    }

    @Override
    protected boolean isAIEnabled()
    {
        return true;
    }

    /**
     * The original 1.6.4 bytecode angered every Lost Soul within 32 blocks of
     * the one that was hit. It is hard to notice in normal play because the
     * mobs are usually solitary, but it is part of the original behaviour.
     */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount)
    {
        Entity attacker = source.getEntity();

        if (attacker instanceof EntityPlayer)
        {
            List<EntityLostSoul> souls = this.worldObj.getEntitiesWithinAABB(EntityLostSoul.class,
                    this.boundingBox.expand(32.0D, 32.0D, 32.0D));

            for (EntityLostSoul soul : souls)
            {
                soul.setAttackTarget((EntityPlayer)attacker);
            }

            this.setAttackTarget((EntityPlayer)attacker);
        }

        return super.attackEntityFrom(source, amount);
    }

    @Override
    public boolean getCanSpawnHere()
    {
        return this.worldObj.difficultySetting.getDifficultyId() > 0
                && this.worldObj.checkNoEntityCollision(this.boundingBox)
                && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()
                && !this.worldObj.isAnyLiquid(this.boundingBox);
    }

    /** No fall damage for a floating mob (the original overrides fall to a no-op). */
    @Override
    protected void fall(float distance) {}

    @Override
    protected void updateFallState(double distanceFallenThisTick, boolean onGroundIn) {}

    @Override
    public boolean isOnLadder()
    {
        return false;
    }

    /**
     * Original movement: normal ground movement plus chicken-style slow falling.
     * The upward diagonal motion is added in {@link #onLivingUpdate()}.
     */
    @Override
    public void moveEntityWithHeading(float strafe, float forward)
    {
        super.moveEntityWithHeading(strafe, forward);

        if (!this.onGround && this.motionY < 0.0D)
        {
            this.motionY *= 0.6D;
        }
    }

    @Override
    public void onLivingUpdate()
    {
        if (!this.worldObj.isRemote)
        {
            // The 1.6.4 class changed movement speed depending on whether it
            // had a target: fast while charging, slower while wandering.
            double speed = this.getAttackTarget() != null ? 0.95D : 0.5D;
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(speed);

            --this.heightOffsetUpdateTime;

            if (this.heightOffsetUpdateTime <= 0)
            {
                this.heightOffsetUpdateTime = 100;
                this.heightOffset = 0.5F + (float)this.rand.nextGaussian() * 3.0F;
            }

            EntityLivingBase target = this.getAttackTarget();

            if (target != null
                    && target.posY + (double)target.getEyeHeight()
                       > this.posY + (double)this.getEyeHeight() + (double)this.heightOffset)
            {
                this.motionY += (0.30000001192092896D - this.motionY) * 0.30000001192092896D;
            }
        }

        if (this.rand.nextInt(240) == 0)
        {
            this.worldObj.playSoundEffect(this.posX + 0.5D, this.posY + 0.5D, this.posZ + 0.5D,
                    "fire.fire", 1.0F,
                    this.rand.nextFloat() + this.rand.nextFloat() * 0.7F + 0.3F);
        }

        // The original emits two smoke particles every tick.
        for (int i = 0; i < 2; ++i)
        {
            this.worldObj.spawnParticle("smoke",
                    this.posX + (this.rand.nextDouble() - 0.5D) * (double)this.width,
                    this.posY + this.rand.nextDouble() * (double)this.height,
                    this.posZ + (this.rand.nextDouble() - 0.5D) * (double)this.width,
                    0.0D, 0.0D, 0.0D);
        }

        super.onLivingUpdate();
    }

    @Override
    protected String getLivingSound()
    {
        return "mob.ghast.scream";
    }

    @Override
    protected String getHurtSound()
    {
        return "mob.ghast.moan";
    }

    @Override
    protected String getDeathSound()
    {
        // The original 1.6.4 bytecode used mob.endermen.idle here, but the
        // in-game behaviour is a ghast-like mob, not an enderman.
        return "mob.ghast.scream";
    }

    @Override
    protected float getSoundVolume()
    {
        return 0.7F;
    }

    // 1.6.4 drops: ghast tear (rare) + glowstone/soil drops.
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting)
    {
        int roll = this.rand.nextInt(2 + looting);

        if (roll == 2)
        {
            this.dropItem(Items.ghast_tear, 1);
        }

        int count = this.rand.nextInt(3) + 1 + this.rand.nextInt(1 + looting);

        for (int i = 0; i < count; ++i)
        {
            this.dropItem(this.isBurning() ? Items.glowstone_dust : Items.blaze_powder, 1);
        }
    }

    @Override
    protected Item getDropItem()
    {
        return Items.ghast_tear;
    }
}
