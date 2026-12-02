package Oneric.MNC.entity.ai;

import Oneric.MNC.entity.EntityLostSoul;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;

/**
 * Three-dimensional chase/attack AI for the Lost Soul.
 *
 * <p>Vanilla's {@code EntityAIAttackOnCollide} relies on ground path-finding,
 * which cannot path to a player when the mob is hovering. The Lost Soul ended
 * up drifting upward without ever reaching or hitting its target. This AI
 * simply steers the flying body toward the target on all three axes and performs
 * a melee attack whenever it gets close.
 */
public class EntityAILostSoulAttack extends EntityAIBase
{
    private final EntityLostSoul entity;
    private EntityLivingBase target;
    private int attackCooldown;

    public EntityAILostSoulAttack(EntityLostSoul entity)
    {
        this.entity = entity;
        this.setMutexBits(3); // movement + look
    }

    @Override
    public boolean shouldExecute()
    {
        EntityLivingBase candidate = this.entity.getAttackTarget();

        if (candidate == null || !candidate.isEntityAlive())
        {
            return false;
        }

        this.target = candidate;
        return this.entity.getDistanceSqToEntity(candidate) <= 1024.0D;
    }

    @Override
    public boolean continueExecuting()
    {
        EntityLivingBase candidate = this.entity.getAttackTarget();
        return candidate != null && candidate.isEntityAlive() && candidate == this.target
                && this.entity.getDistanceSqToEntity(candidate) <= 1024.0D;
    }

    @Override
    public void startExecuting()
    {
        this.attackCooldown = 0;
    }

    @Override
    public void resetTask()
    {
        this.target = null;
        this.attackCooldown = 0;
    }

    @Override
    public void updateTask()
    {
        if (this.target == null)
        {
            return;
        }

        double dx = this.target.posX - this.entity.posX;
        double dy = this.target.posY + (double)this.target.getEyeHeight() * 0.5D
                - (this.entity.posY + (double)this.entity.getEyeHeight() * 0.5D);
        double dz = this.target.posZ - this.entity.posZ;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        this.entity.getLookHelper().setLookPositionWithEntity(this.target, 30.0F, 30.0F);

        if (horizontal > 0.1D)
        {
            double speed = this.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
            double acceleration = 0.06D + speed * 0.1D;

            this.entity.motionX += dx / horizontal * acceleration;
            this.entity.motionZ += dz / horizontal * acceleration;

            // Keep the chase readable instead of letting the mob rocket away.
            double horizontalSpeed = Math.sqrt(this.entity.motionX * this.entity.motionX
                    + this.entity.motionZ * this.entity.motionZ);
            double maxSpeed = 0.35D;

            if (horizontalSpeed > maxSpeed)
            {
                this.entity.motionX = this.entity.motionX / horizontalSpeed * maxSpeed;
                this.entity.motionZ = this.entity.motionZ / horizontalSpeed * maxSpeed;
            }
        }

        if (dy > 0.25D)
        {
            this.entity.motionY += 0.045D;
        }
        else if (dy < -0.5D)
        {
            this.entity.motionY -= 0.04D;
        }
        else
        {
            this.entity.motionY *= 0.8D;
        }

        if (this.attackCooldown > 0)
        {
            --this.attackCooldown;
        }

        if (distance <= 2.5D && this.attackCooldown <= 0)
        {
            this.entity.attackEntityAsMob(this.target);
            this.attackCooldown = 20;
        }
    }
}
