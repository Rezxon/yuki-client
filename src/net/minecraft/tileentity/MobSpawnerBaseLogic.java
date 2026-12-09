/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.tileentity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.World;

public abstract class MobSpawnerBaseLogic {
    public int spawnDelay = 20;
    private String mobID = "Pig";
    private List minecartToSpawn;
    private WeightedRandomMinecart randomEntity;
    public double field_98287_c;
    public double field_98284_d;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    private Entity cachedEntity;
    private int maxNearbyEntities = 6;
    private int activatingRangeFromPlayer = 16;
    private int spawnRange = 4;

    public String getEntityNameToSpawn() {
        if (this.getRandomEntity() == null) {
            if (this.mobID.equals("Minecart")) {
                this.mobID = "MinecartRideable";
            }
            return this.mobID;
        }
        return this.getRandomEntity().entityType;
    }

    public void setEntityName(String string) {
        this.mobID = string;
    }

    public boolean isActivated() {
        return this.getSpawnerWorld().getClosestPlayer((double)this.getSpawnerX() + 0.6666666865348816 * 0.7499999776482589, (double)this.getSpawnerY() + 1.6249999394640349 * 0.3076923191547394, (double)this.getSpawnerZ() + 0.8627451062202454 * 0.5795454490498817, (double)this.activatingRangeFromPlayer) != null;
    }

    public void updateSpawner() {
        if (this.isActivated()) {
            if (this.getSpawnerWorld().isRemote) {
                double d = (float)this.getSpawnerX() + this.getSpawnerWorld().rand.nextFloat();
                double d2 = (float)this.getSpawnerY() + this.getSpawnerWorld().rand.nextFloat();
                double d3 = (float)this.getSpawnerZ() + this.getSpawnerWorld().rand.nextFloat();
                this.getSpawnerWorld().spawnParticle("smoke", d, d2, d3, 0.0, 0.0, 0.0);
                this.getSpawnerWorld().spawnParticle("flame", d, d2, d3, 0.0, 0.0, 0.0);
                if (this.spawnDelay > 0) {
                    --this.spawnDelay;
                }
                this.field_98284_d = this.field_98287_c;
                this.field_98287_c = (this.field_98287_c + (double)((float)1000 / ((float)this.spawnDelay + (float)200))) % (double)360;
            } else {
                if (this.spawnDelay == -1) {
                    this.resetTimer();
                }
                if (this.spawnDelay > 0) {
                    --this.spawnDelay;
                    return;
                }
                boolean bl = false;
                for (int i = 0; i < this.spawnCount; ++i) {
                    Entity entity = EntityList.createEntityByName((String)this.getEntityNameToSpawn(), (World)this.getSpawnerWorld());
                    if (entity == null) {
                        return;
                    }
                    int n = this.getSpawnerWorld().getEntitiesWithinAABB(entity.getClass(), AxisAlignedBB.getBoundingBox((double)this.getSpawnerX(), (double)this.getSpawnerY(), (double)this.getSpawnerZ(), (double)(this.getSpawnerX() + 1), (double)(this.getSpawnerY() + 1), (double)(this.getSpawnerZ() + 1)).expand((double)(this.spawnRange * 2), (double)4, (double)(this.spawnRange * 2))).size();
                    if (n >= this.maxNearbyEntities) {
                        this.resetTimer();
                        return;
                    }
                    double d = (double)this.getSpawnerX() + (this.getSpawnerWorld().rand.nextDouble() - this.getSpawnerWorld().rand.nextDouble()) * (double)this.spawnRange;
                    double d4 = this.getSpawnerY() + this.getSpawnerWorld().rand.nextInt(3) - 1;
                    double d5 = (double)this.getSpawnerZ() + (this.getSpawnerWorld().rand.nextDouble() - this.getSpawnerWorld().rand.nextDouble()) * (double)this.spawnRange;
                    EntityLiving entityLiving = entity instanceof EntityLiving ? (EntityLiving)entity : null;
                    entity.setLocationAndAngles(d, d4, d5, this.getSpawnerWorld().rand.nextFloat() * (float)360, 0.0f);
                    if (entityLiving != null && !entityLiving.getCanSpawnHere()) continue;
                    this.spawnEntity(entity);
                    this.getSpawnerWorld().playAuxSFX(2004, this.getSpawnerX(), this.getSpawnerY(), this.getSpawnerZ(), 0);
                    if (entityLiving != null) {
                        entityLiving.spawnExplosionParticle();
                    }
                    bl = true;
                }
                if (bl) {
                    this.resetTimer();
                }
            }
        }
    }

    public Entity spawnEntity(Entity entity) {
        if (this.getRandomEntity() != null && entity != null) {
            Entity entity2;
            NBTTagCompound object = new NBTTagCompound();
            entity.writeToNBTOptional(object);
            for (String string : (Iterable<String>)(Iterable)this.getRandomEntity().field_98222_b.getKeySet()) {
                NBTBase nbtCopy = this.getRandomEntity().field_98222_b.getTag(string);
                object.setTag(string, nbtCopy.copy());
            }
            entity.readFromNBT((NBTTagCompound)object);
            if (entity.worldObj != null) {
                entity.worldObj.spawnEntityInWorld(entity);
            }
            entity2 = entity;
            while (object.hasKey("Riding", 10)) {
                NBTTagCompound string;
                string = object.getCompoundTag("Riding");
                Entity entity3 = EntityList.createEntityByName((String)string.getString("id"), (World)entity.worldObj);
                if (entity3 != null) {
                    NBTTagCompound nBTTagCompound = new NBTTagCompound();
                    entity3.writeToNBTOptional(nBTTagCompound);
                    for (String string2 : (Iterable<String>)(Iterable)string.getKeySet()) {
                        NBTBase nBTBase = string.getTag(string2);
                        nBTTagCompound.setTag(string2, nBTBase.copy());
                    }
                    entity3.readFromNBT(nBTTagCompound);
                    entity3.setLocationAndAngles(entity2.posX, entity2.posY, entity2.posZ, entity2.rotationYaw, entity2.rotationPitch);
                    if (entity.worldObj != null) {
                        entity.worldObj.spawnEntityInWorld(entity3);
                    }
                    entity2.mountEntity(entity3);
                }
                entity2 = entity3;
                object = string;
            }
        } else if (entity instanceof EntityLivingBase && entity.worldObj != null) {
            ((EntityLiving)entity).onSpawnWithEgg((IEntityLivingData)null);
            this.getSpawnerWorld().spawnEntityInWorld(entity);
        }
        return entity;
    }

    private void resetTimer() {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        } else {
            int n = this.maxSpawnDelay - this.minSpawnDelay;
            this.spawnDelay = this.minSpawnDelay + this.getSpawnerWorld().rand.nextInt(n);
        }
        if (this.minecartToSpawn != null && this.minecartToSpawn.size() > 0) {
            this.setRandomEntity((WeightedRandomMinecart)WeightedRandom.getRandomItem((Random)this.getSpawnerWorld().rand, (Collection)this.minecartToSpawn));
        }
        this.func_98267_a(1);
    }

    public void readFromNBT(NBTTagCompound par1) {
        this.mobID = par1.getString("EntityId");
        this.spawnDelay = par1.getShort("Delay");
        if (par1.hasKey("SpawnPotentials", 9)) {
            this.minecartToSpawn = new ArrayList();
            NBTTagList nBTTagList = par1.getTagList("SpawnPotentials", 10);
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                this.minecartToSpawn.add(new WeightedRandomMinecart(nBTTagList.getCompoundTagAt(i)));
            }
        } else {
            this.minecartToSpawn = null;
        }
        if (par1.hasKey("SpawnData", 10)) {
            this.setRandomEntity(new WeightedRandomMinecart(par1.getCompoundTag("SpawnData"), this.mobID));
        } else {
            this.setRandomEntity(null);
        }
        if (par1.hasKey("MinSpawnDelay", 99)) {
            this.minSpawnDelay = par1.getShort("MinSpawnDelay");
            this.maxSpawnDelay = par1.getShort("MaxSpawnDelay");
            this.spawnCount = par1.getShort("SpawnCount");
        }
        if (par1.hasKey("MaxNearbyEntities", 99)) {
            this.maxNearbyEntities = par1.getShort("MaxNearbyEntities");
            this.activatingRangeFromPlayer = par1.getShort("RequiredPlayerRange");
        }
        if (par1.hasKey("SpawnRange", 99)) {
            this.spawnRange = par1.getShort("SpawnRange");
        }
        if (this.getSpawnerWorld() != null && this.getSpawnerWorld().isRemote) {
            this.cachedEntity = null;
        }
    }

    public void writeToNBT(NBTTagCompound par1) {
        par1.setString("EntityId", this.getEntityNameToSpawn());
        par1.setShort("Delay", (short)this.spawnDelay);
        par1.setShort("MinSpawnDelay", (short)this.minSpawnDelay);
        par1.setShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
        par1.setShort("SpawnCount", (short)this.spawnCount);
        par1.setShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        par1.setShort("RequiredPlayerRange", (short)this.activatingRangeFromPlayer);
        par1.setShort("SpawnRange", (short)this.spawnRange);
        if (this.getRandomEntity() != null) {
            par1.setTag("SpawnData", this.getRandomEntity().field_98222_b.copy());
        }
        if (this.getRandomEntity() != null || this.minecartToSpawn != null && this.minecartToSpawn.size() > 0) {
            NBTTagList nBTTagList = new NBTTagList();
            if (this.minecartToSpawn != null && this.minecartToSpawn.size() > 0) {
                for (WeightedRandomMinecart weightedRandomMinecart : (Iterable<WeightedRandomMinecart>)(Iterable)this.minecartToSpawn) {
                    nBTTagList.appendTag((NBTBase)weightedRandomMinecart.func_98220_a());
                }
            } else {
                nBTTagList.appendTag((NBTBase)this.getRandomEntity().func_98220_a());
            }
            par1.setTag("SpawnPotentials", (NBTBase)nBTTagList);
        }
    }

    public Entity getEntityToRender() {
        if (this.cachedEntity == null) {
            Entity entity = EntityList.createEntityByName((String)this.getEntityNameToSpawn(), (World)null);
            this.cachedEntity = entity = this.spawnEntity(entity);
        }
        return this.cachedEntity;
    }

    public boolean setDelayToMin(int par1) {
        if (par1 == 1 && this.getSpawnerWorld().isRemote) {
            this.spawnDelay = this.minSpawnDelay;
            return true;
        }
        return false;
    }

    public WeightedRandomMinecart getRandomEntity() {
        return this.randomEntity;
    }

    public void setRandomEntity(WeightedRandomMinecart weightedRandomMinecart) {
        this.randomEntity = weightedRandomMinecart;
    }

    public abstract void func_98267_a(int var1);

    public abstract World getSpawnerWorld();

    public abstract int getSpawnerX();

    public abstract int getSpawnerY();

    public abstract int getSpawnerZ();

    public class WeightedRandomMinecart
    extends WeightedRandom.Item {
        public final NBTTagCompound field_98222_b;
        public final String entityType;

        public WeightedRandomMinecart(NBTTagCompound par2) {
            super(par2.getInteger("Weight"));
            NBTTagCompound nBTTagCompound = par2.getCompoundTag("Properties");
            String string = par2.getString("Type");
            if (string.equals("Minecart")) {
                if (nBTTagCompound != null) {
                    switch (nBTTagCompound.getInteger("Type")) {
                        case 0: {
                            string = "MinecartRideable";
                            break;
                        }
                        case 1: {
                            string = "MinecartChest";
                            break;
                        }
                        case 2: {
                            string = "MinecartFurnace";
                        }
                    }
                } else {
                    string = "MinecartRideable";
                }
            }
            this.field_98222_b = nBTTagCompound;
            this.entityType = string;
        }

        public WeightedRandomMinecart(NBTTagCompound par2, String par3) {
            super(1);
            if (par3.equals("Minecart")) {
                if (par2 != null) {
                    switch (par2.getInteger("Type")) {
                        case 0: {
                            par3 = "MinecartRideable";
                            break;
                        }
                        case 1: {
                            par3 = "MinecartChest";
                            break;
                        }
                        case 2: {
                            par3 = "MinecartFurnace";
                        }
                    }
                } else {
                    par3 = "MinecartRideable";
                }
            }
            this.field_98222_b = par2;
            this.entityType = par3;
        }

        public NBTTagCompound func_98220_a() {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            nBTTagCompound.setTag("Properties", (NBTBase)this.field_98222_b);
            nBTTagCompound.setString("Type", this.entityType);
            nBTTagCompound.setInteger("Weight", this.itemWeight);
            return nBTTagCompound;
        }
    }
}
