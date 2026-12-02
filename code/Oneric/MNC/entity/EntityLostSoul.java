package Oneric.MNC.entity;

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
import net.minecraft.world.World;

/**
 * Lost Soul.
 *
 * <p>Neutral floating spirit: it wanders peacefully until something hits it,
 * then only that individual Soul retaliates. It does not join a horde like a
 * zombie pigman.
 *
 * <p>Movement is ground based with a reduced falling speed. Every so often it
 * enters a short "weightless" state where gravity is zero for a while; it can
 * move horizontally but cannot gain or lose height during that time.
 */
public class EntityLostSoul extends EntityMob
{
    private int hoverTime;
    private int hoverCooldown;

    public EntityLostSoul(World world)
    {
        super(world);
        this.setSize(0.5F, 0.5F);
        this.isImmuneToFire = true;
        this.experienceValue = 5;
        this.hoverCooldown = 100 + this.rand.nextInt(400);

        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0D, false));
        this.tasks.addTask(5, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(6, new EntityAILookIdle(this));

        // Neutral: only retaliate against whoever attacked this specific Soul.
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
    }

    @Override
    protected boolean isAIEnabled()
    {
        return true;
    }

    /** No fall damage for a floating mob. */
    @Override
    protected void fall(float distance) {}

    @Override
    protected void updateFallState(double distanceFallenThisTick, boolean onGroundIn) {}

    @Override
    public boolean isOnLadder()
    {
        return false;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward)
    {
        if (this.hoverTime > 0)
        {
            // Zero-gravity hover: horizontal movement stays free, but the Soul
            // cannot climb or sink while the state lasts.
            this.motionY = 0.0D;
            super.moveEntityWithHeading(strafe, forward);
            this.motionY = 0.0D;
            this.fallDistance = 0.0F;
        }
        else
        {
            super.moveEntityWithHeading(strafe, forward);

            // Chicken-like slow fall: keep some downward momentum but bleed it
            // off instead of dropping at full speed.
            if (!this.onGround && this.motionY < 0.0D)
            {
                this.motionY *= 0.6D;
            }
        }
    }

    @Override
    public void onLivingUpdate()
    {
        if (!this.worldObj.isRemote)
        {
            if (this.hoverTime > 0)
            {
                --this.hoverTime;

                if (this.hoverTime <= 0)
                {
                    this.hoverCooldown = 200 + this.rand.nextInt(400);
                }
            }
            else if (this.hoverCooldown > 0)
            {
                --this.hoverCooldown;
            }
            else
            {
                this.hoverTime = 80 + this.rand.nextInt(120);
            }
        }

        if (this.worldObj.isRemote && this.rand.nextInt(6) == 0)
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
        return "mob.ghast.moan";
    }

    @Override
    protected String getHurtSound()
    {
        return "mob.ghast.scream";
    }

    @Override
    protected String getDeathSound()
    {
        return "mob.endermen.idle";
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
