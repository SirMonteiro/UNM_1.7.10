package Oneric.MNC.entity;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityLostSoul extends EntityZombie
{
    private int angerLevel;
    private int randomSoundDelay;
    private float heightOffset = 0.5F;
    private int heightOffsetUpdateTime;

    public EntityLostSoul(World world)
    {
        super(world);
        this.setSize(0.5F, 1.0F);
        this.isImmuneToFire = true;
    }

    @Override
    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(13.0D);
    }

    @Override
    protected boolean isAIEnabled()
    {
        return false;
    }

    @Override
    protected Entity findPlayerToAttack()
    {
        return this.angerLevel > 0 ? super.findPlayerToAttack() : null;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount)
    {
        if (!super.attackEntityFrom(source, amount))
        {
            return false;
        }

        Entity attacker = source.getEntity();

        if (!this.worldObj.isRemote && attacker instanceof EntityPlayer
                && !((EntityPlayer)attacker).capabilities.disableDamage)
        {
            EntityPlayer player = (EntityPlayer)attacker;
            this.becomeAngryAt(player);

            List<EntityLostSoul> souls = this.worldObj.getEntitiesWithinAABB(EntityLostSoul.class,
                    this.boundingBox.expand(32.0D, 32.0D, 32.0D));

            for (EntityLostSoul soul : souls)
            {
                if (soul != this && soul.isEntityAlive())
                {
                    soul.becomeAngryAt(player);
                }
            }
        }

        return true;
    }

    private void becomeAngryAt(EntityPlayer player)
    {
        this.setTarget(player);
        this.setPathToEntity(null);
        this.angerLevel = 400 + this.rand.nextInt(400);
        this.randomSoundDelay = this.rand.nextInt(40);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag)
    {
        super.writeEntityToNBT(tag);
        tag.setShort("Anger", (short)this.angerLevel);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag)
    {
        super.readEntityFromNBT(tag);
        this.angerLevel = Math.max(0, tag.getShort("Anger"));
    }

    @Override
    public void onUpdate()
    {
        if (!this.worldObj.isRemote)
        {
            Entity target = this.getEntityToAttack();
            boolean angerExpired = this.angerLevel > 0 && --this.angerLevel == 0;

            if (target != null && (!target.isEntityAlive() || target.worldObj != this.worldObj
                    || (target instanceof EntityPlayer
                        && (angerExpired || ((EntityPlayer)target).capabilities.disableDamage))))
            {
                this.setTarget(null);
                this.setPathToEntity(null);
                target = null;
            }

            double speed = !this.onGround && target != null ? (double)0.95F : 0.5D;
            IAttributeInstance movementSpeed = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
            if (movementSpeed.getBaseValue() != speed)
            {
                movementSpeed.setBaseValue(speed);
            }

            if (this.randomSoundDelay > 0 && --this.randomSoundDelay == 0)
            {
                this.playSound("mob.ghast.scream", this.getSoundVolume() * 2.0F,
                        (1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F) * 1.8F);
            }
        }

        super.onUpdate();
    }

    @Override
    public void onLivingUpdate()
    {
        if (!this.worldObj.isRemote)
        {
            if (--this.heightOffsetUpdateTime <= 0)
            {
                this.heightOffsetUpdateTime = 100;
                this.heightOffset = 0.5F + (float)this.rand.nextGaussian() * 3.0F;
            }

            Entity target = this.getEntityToAttack();
            if (target != null && target.posY + target.getEyeHeight() > this.posY + this.getEyeHeight() + this.heightOffset)
            {
                this.motionY += (0.3F - this.motionY) * 0.3F;
            }

            if (this.rand.nextInt(240) == 0)
            {
                this.worldObj.playSoundEffect(this.posX + 0.5D, this.posY + 0.5D, this.posZ + 0.5D,
                        "fire.fire", 1.0F + this.rand.nextFloat(), this.rand.nextFloat() * 0.7F + 0.3F);
            }
        }
        else
        {
            for (int i = 0; i < 2; ++i)
            {
                this.worldObj.spawnParticle("smoke",
                        this.posX + (this.rand.nextDouble() - 0.5D) * this.width,
                        this.posY + this.rand.nextDouble() * this.height,
                        this.posZ + (this.rand.nextDouble() - 0.5D) * this.width,
                        0.0D, 0.0D, 0.0D);
            }
        }

        if (!this.onGround && this.motionY < 0.0D)
        {
            this.motionY *= 0.6D;
        }

        super.onLivingUpdate();
    }

    @Override
    public boolean getCanSpawnHere()
    {
        return this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL
                && this.worldObj.checkNoEntityCollision(this.boundingBox)
                && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()
                && !this.worldObj.isAnyLiquid(this.boundingBox);
    }

    @Override
    protected void updateFallState(double distanceFallenThisTick, boolean onGroundIn) {}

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
        return "mob.ghast.death";
    }

    @Override
    protected float getSoundVolume()
    {
        return 0.7F;
    }

    @Override
    protected Item getDropItem()
    {
        return Items.ghast_tear;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting)
    {
        if (this.rand.nextInt(2 + looting) == 2)
        {
            this.dropItem(this.getDropItem(), 1);
        }

        int count = 1 + this.rand.nextInt(3) + this.rand.nextInt(1 + looting);
        for (int i = 0; i < count; ++i)
        {
            this.dropItem(Items.gunpowder, 1);
        }
    }

    @Override
    protected void dropRareDrop(int bonus)
    {
        // The original bonus roll created a gold sword stack without dropping it.
        if (bonus == 0)
        {
            Item[] drops = { Items.gold_ingot, Items.golden_sword, Items.golden_helmet };
            this.dropItem(drops[this.rand.nextInt(drops.length)], 1);
        }
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player)
    {
        return 1 + this.worldObj.rand.nextInt(5);
    }

    @Override
    public boolean interact(EntityPlayer player)
    {
        if (!this.isEntityAlive())
        {
            return false;
        }

        ItemStack held = player.getCurrentEquippedItem();
        Item result = held == null ? null : getTransmutedItem(held.getItem());

        if (this.worldObj.isRemote)
        {
            return result != null;
        }

        if (this.rand.nextInt(10) < 2)
        {
            this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 1.0F, true);
        }
        else if (result != null)
        {
            ItemStack converted = new ItemStack(result);
            int slot = player.inventory.currentItem;

            if (held.stackSize == 1)
            {
                player.inventory.setInventorySlotContents(slot, converted);
            }
            else
            {
                player.inventory.decrStackSize(slot, 1);
                if (!player.inventory.addItemStackToInventory(converted))
                {
                    player.dropPlayerItemWithRandomChoice(converted, false);
                }
            }

            return true;
        }
        else if (held != null)
        {
            this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 2.0F, true);
        }

        return result != null || super.interact(player);
    }

    private static Item getTransmutedItem(Item item)
    {
        if (item == Items.iron_ingot) return Items.gold_ingot;
        if (item == Items.iron_sword) return Items.golden_sword;
        if (item == Items.iron_shovel) return Items.golden_shovel;
        if (item == Items.iron_pickaxe) return Items.golden_pickaxe;
        if (item == Items.iron_axe) return Items.golden_axe;
        if (item == Items.iron_hoe) return Items.golden_hoe;
        if (item == Items.apple) return Items.golden_apple;
        return null;
    }
}
