package net.minecraft.client.entity;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.module.type.togglesprint.ToggleSprintModule;
import net.minecraft.MinecraftMovementInputHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiCommandBlock;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.GuiHopper;
import net.minecraft.client.gui.GuiMerchant;
import net.minecraft.client.gui.GuiRepair;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.inventory.GuiBeacon;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiDispenser;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.gui.inventory.GuiScreenHorseInventory;
import net.minecraft.client.particle.EntityCrit2FX;
import net.minecraft.client.particle.EntityPickupFX;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.potion.Potion;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MouseFilter;
import net.minecraft.util.MovementInput;
import net.minecraft.util.MovementInputFromOptions;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Session;
import net.minecraft.world.World;

public class EntityPlayerSP extends AbstractClientPlayer {
   public MovementInput movementInput;
   public Minecraft mc;
   public int sprintToggleTimer;
   public int sprintingTicksLeft;
   public float renderArmYaw;
   public float renderArmPitch;
   public float prevRenderArmYaw;
   public float prevRenderArmPitch;
   private int horseJumpPowerCounter;
   private float horseJumpPower;
   private MouseFilter field_71162_ch = new MouseFilter();
   private MouseFilter field_71160_ci = new MouseFilter();
   private MouseFilter field_71161_cj = new MouseFilter();
   public float timeInPortal;
   public float prevTimeInPortal;
   private MinecraftMovementInputHelper minecraftMovementInputHelper = new MinecraftMovementInputHelper(Minecraft.getMinecraft().gameSettings);

   public EntityPlayerSP(Minecraft par1, World par2, Session par3, int par4) {
      super(par2, par3.getProfile());
      this.mc = par1;
      this.dimension = par4;
   }

   @Override
   public void updateEntityActionState() {
      super.updateEntityActionState();
      this.moveStrafing = this.movementInput.moveStrafe;
      this.moveForward = this.movementInput.moveForward;
      this.isJumping = this.movementInput.jump;
      this.prevRenderArmYaw = this.renderArmYaw;
      this.prevRenderArmPitch = this.renderArmPitch;
      this.renderArmPitch = (float)((double)this.renderArmPitch + (double)(this.rotationPitch - this.renderArmPitch) * 0.09574467890831402 * 5.2222223F);
      this.renderArmYaw = (float)((double)this.renderArmYaw + (double)(this.rotationYaw - this.renderArmYaw) * 0.7058823727406438 * 0.7083333F);
   }

   @Override
   public void i_() {
      if (CheatBreaker.getInstance().getModuleManager().toggleSprint.isIsEditable()) {
         this.onLivingUpdate();
      } else {
         if (this.sprintingTicksLeft > 0) {
            this.sprintingTicksLeft--;
            if (this.sprintingTicksLeft == 0) {
               this.setSprinting(false);
            }
         }

         if (this.sprintToggleTimer > 0) {
            this.sprintToggleTimer--;
         }

         if (this.mc.playerController.enableEverythingIsScrewedUpMode()) {
            this.posX = this.posZ = 2.25 * 0.2222222222222222;
            this.posX = 0.0;
            this.posZ = 0.0;
            this.rotationYaw = (float)this.ticksExisted / (float)12;
            this.rotationPitch = (float)10;
            this.posY = 1.097561F * 62.41110962311431;
         } else {
            this.prevTimeInPortal = this.timeInPortal;
            if (this.inPortal) {
               if (this.mc.currentScreen != null) {
                  this.mc.displayGuiScreen((GuiScreen)null);
               }

               if (this.timeInPortal == 0.0F) {
                  this.mc
                     .getSoundHandler()
                     .playSound(
                        PositionedSoundRecord.createPositionedSoundRecord(
                           new ResourceLocation("portal.trigger"), this.rand.nextFloat() * 0.41379312F * 0.96666664F + 1.2698413F * 0.63F
                        )
                     );
               }

               this.timeInPortal += 0.9591837F * 0.013031915F;
               if (this.timeInPortal >= 1.0F) {
                  this.timeInPortal = 1.0F;
               }

               this.inPortal = false;
            } else if (this.isPotionActive(Potion.confusion) && this.getActivePotionEffect(Potion.confusion).getDuration() > 60) {
               this.timeInPortal += 0.001764706F * 3.7777777F;
               if (this.timeInPortal > 1.0F) {
                  this.timeInPortal = 1.0F;
               }
            } else {
               if (this.timeInPortal > 0.0F) {
                  this.timeInPortal -= 0.06603774F * 0.75714284F;
               }

               if (this.timeInPortal < 0.0F) {
                  this.timeInPortal = 0.0F;
               }
            }

            if (this.timeUntilPortal > 0) {
               this.timeUntilPortal--;
            }

            boolean var1 = this.movementInput.jump;
            float var2 = 0.3068182F * 2.6074073F;
            boolean var3 = this.movementInput.moveForward >= var2;
            this.movementInput.updatePlayerMoveState();
            if (this.isUsingItem() && !this.isRiding()) {
               this.movementInput.moveStrafe *= 0.28947368F * 0.6909091F;
               this.movementInput.moveForward *= 0.10886076F * 1.8372093F;
               this.sprintToggleTimer = 0;
            }

            if (this.movementInput.sneak && this.yOffset2 < 2.7222223F * 0.073469386F) {
               this.yOffset2 = 6.4666667F * 0.030927835F;
            }

            this.pushOutOfBlocks(
               this.posX - (double)this.width * 0.7037037F * 0.49736842261291936,
               this.boundingBox.minY + 1.6538461803860922 * 0.30232558F,
               this.posZ + (double)this.width * 3.0 * 0.11666666666666665
            );
            this.pushOutOfBlocks(
               this.posX - (double)this.width * 0.01129032258064516 * 31.0,
               this.boundingBox.minY + 0.17333333112928606 * 2.8846154F,
               this.posZ - (double)this.width * 0.025641026F * 13.649999822024258
            );
            this.pushOutOfBlocks(
               this.posX + (double)this.width * 0.556701F * 0.6287037335438425,
               this.boundingBox.minY + 1.5384616F * 0.32499999418854725,
               this.posZ - (double)this.width * 1.1666666F * 0.30000001021793943
            );
            this.pushOutOfBlocks(
               this.posX + (double)this.width * 0.6695652451542251 * 0.52272725F,
               this.boundingBox.minY + 5.7777777F * 0.0865384631255675,
               this.posZ + (double)this.width * 0.32784809532923465 * 1.0675676F
            );
            boolean var4 = (float)this.getFoodStats().getFoodLevel() > (float)6 || this.capabilities.allowFlying;
            if (this.onGround
               && !var3
               && this.movementInput.moveForward >= var2
               && !this.isSprinting()
               && var4
               && !this.isUsingItem()
               && !this.isPotionActive(Potion.blindness)) {
               if (this.sprintToggleTimer <= 0 && !this.mc.gameSettings.keyBindSprint.getIsKeyPressed()) {
                  this.sprintToggleTimer = 7;
               } else {
                  this.setSprinting(true);
               }
            }

            if (!this.isSprinting()
               && this.movementInput.moveForward >= var2
               && var4
               && !this.isUsingItem()
               && !this.isPotionActive(Potion.blindness)
               && this.mc.gameSettings.keyBindSprint.getIsKeyPressed()) {
               this.setSprinting(true);
            }

            if (this.isSprinting() && (this.movementInput.moveForward < var2 || this.isCollidedHorizontally || !var4)) {
               this.setSprinting(false);
            }

            if (this.capabilities.allowFlying && !var1 && this.movementInput.jump) {
               if (this.flyToggleTimer == 0) {
                  this.flyToggleTimer = 7;
               } else {
                  this.capabilities.isFlying = !this.capabilities.isFlying;
                  this.sendPlayerAbilities();
                  this.flyToggleTimer = 0;
               }
            }

            if (this.capabilities.isFlying) {
               if (this.movementInput.sneak) {
                  this.motionY -= 38.0 * 0.003947368421052632;
               }

               if (this.movementInput.jump) {
                  this.motionY += 0.10112359442203399 * 1.4833333F;
               }
            }

            if (this.isRidingHorse()) {
               if (this.horseJumpPowerCounter < 0) {
                  this.horseJumpPowerCounter++;
                  if (this.horseJumpPowerCounter == 0) {
                     this.horseJumpPower = 0.0F;
                  }
               }

               if (var1 && !this.movementInput.jump) {
                  this.horseJumpPowerCounter = -10;
                  this.q_();
               } else if (!var1 && this.movementInput.jump) {
                  this.horseJumpPowerCounter = 0;
                  this.horseJumpPower = 0.0F;
               } else if (var1) {
                  this.horseJumpPowerCounter++;
                  if (this.horseJumpPowerCounter < 10) {
                     this.horseJumpPower = (float)this.horseJumpPowerCounter * 0.5535714F * 0.18064517F;
                  } else {
                     this.horseJumpPower = 1.12F * 0.71428573F + 2.0F / (float)(this.horseJumpPowerCounter - 9) * 0.6119403F * 0.16341463F;
                  }
               }
            } else {
               this.horseJumpPower = 0.0F;
            }

            super.i_();
            if (this.onGround && this.capabilities.isFlying) {
               this.capabilities.isFlying = false;
               this.sendPlayerAbilities();
            }
         }
      }
   }

   public void onLivingUpdate() {
      if (this.sprintingTicksLeft > 0) {
         this.sprintingTicksLeft--;
         if (this.sprintingTicksLeft == 0) {
            this.setSprinting(false);
         }
      }

      if (this.sprintToggleTimer > 0) {
         this.sprintToggleTimer--;
      }

      if (this.mc.playerController.enableEverythingIsScrewedUpMode()) {
         this.posX = this.posZ = 0.41379312F * 1.2083332943212668;
         this.posX = 0.0;
         this.posZ = 0.0;
         this.rotationYaw = (float)this.ticksExisted / (float)12;
         this.rotationPitch = (float)10;
         this.posY = 44.2395846517757 * 1.548387F;
      } else {
         this.prevTimeInPortal = this.timeInPortal;
         if (this.inPortal) {
            if (this.mc.currentScreen != null) {
               this.mc.displayGuiScreen((GuiScreen)null);
            }

            if (this.timeInPortal == 0.0F) {
               this.mc
                  .getSoundHandler()
                  .playSound(
                     PositionedSoundRecord.createPositionedSoundRecord(
                        new ResourceLocation("portal.trigger"), this.getRNG().nextFloat() * 0.627907F * 0.63703704F + 1.1750001F * 0.68085104F
                     )
                  );
            }

            this.timeInPortal += 0.007142857F * 1.75F;
            if (this.timeInPortal >= 1.0F) {
               this.timeInPortal = 1.0F;
            }

            this.inPortal = false;
         } else if (this.isPotionActive(Potion.confusion) && this.getActivePotionEffect(Potion.confusion).getDuration() > 60) {
            this.timeInPortal += 9.803922E-5F * 68.0F;
            if (this.timeInPortal > 1.0F) {
               this.timeInPortal = 1.0F;
            }
         } else {
            if (this.timeInPortal > 0.0F) {
               this.timeInPortal -= 0.92391306F * 0.054117646F;
            }

            if (this.timeInPortal < 0.0F) {
               this.timeInPortal = 0.0F;
            }
         }

         if (this.timeUntilPortal > 0) {
            this.timeUntilPortal--;
         }

         boolean var1 = this.movementInput.jump;
         float var2 = 0.4848485F * 1.65F;
         boolean var3 = this.movementInput.moveForward >= var2;
         MinecraftMovementInputHelper.method_533(this.mc, (MovementInputFromOptions)this.movementInput, this);
         if (this.isUsingItem() && !this.isRiding()) {
            this.movementInput.moveStrafe *= 2.2380953F * 0.089361705F;
            this.movementInput.moveForward *= 0.44444445F * 0.45000002F;
            this.sprintToggleTimer = 0;
         }

         if (this.movementInput.sneak && this.yOffset2 < 0.114583336F * 1.7454545F) {
            this.yOffset2 = 0.2037037F * 0.9818182F;
         }

         this.pushOutOfBlocks(
            this.posX - (double)this.width * 1.3176470588235294 * 0.265625,
            this.boundingBox.minY + 1.3F * 0.3846153987229934,
            this.posZ + (double)this.width * 0.6499999667916996 * 0.53846157F
         );
         this.pushOutOfBlocks(
            this.posX - (double)this.width * 0.6369999688661113 * 0.5494506F,
            this.boundingBox.minY + 0.19135803257686843 * 2.612903F,
            this.posZ - (double)this.width * 5.6923075F * 0.061486488863706154
         );
         this.pushOutOfBlocks(
            this.posX + (double)this.width * 3.2666667F * 0.10714285766418057,
            this.boundingBox.minY + 0.3421052695971778 * 1.4615384F,
            this.posZ - (double)this.width * 0.8875F * 0.39436620248023824
         );
         this.pushOutOfBlocks(
            this.posX + (double)this.width * 1.5106384F * 0.23169013189787085,
            this.boundingBox.minY + 1.1034483F * 0.45312500168802217,
            this.posZ + (double)this.width * 0.05172414F * 6.766666448199094
         );
         boolean var4 = (float)this.getFoodStats().getFoodLevel() > (float)6 || this.capabilities.isFlying;
         boolean var5 = !CheatBreaker.getInstance().getModuleManager().toggleSprint.isIsEditable() || !(Boolean)ToggleSprintModule.setting.getValue();
         boolean var6 = (Boolean)ToggleSprintModule.setting5.getValue();
         if (ToggleSprintModule.field_868) {
            this.setSprinting(false);
            this.minecraftMovementInputHelper.setSprintState(false, false);
            ToggleSprintModule.field_868 = false;
         }

         if (var5) {
            if ((Boolean)ToggleSprintModule.setting5.getValue()
               && this.onGround
               && !var3
               && this.movementInput.moveForward >= var2
               && !this.isSprinting()
               && var4
               && !this.isUsingItem()
               && !this.isPotionActive(Potion.blindness)) {
               if (this.sprintToggleTimer <= 0 && !this.mc.gameSettings.keyBindSprint.getIsKeyPressed()) {
                  this.sprintToggleTimer = 7;
               } else {
                  this.setSprinting(true);
                  this.minecraftMovementInputHelper.setSprintState(true, false);
               }
            }

            if (!this.isSprinting()
               && this.movementInput.moveForward >= var2
               && var4
               && !this.isUsingItem()
               && !this.isPotionActive(Potion.blindness)
               && this.mc.gameSettings.keyBindSprint.getIsKeyPressed()) {
               this.setSprinting(true);
               this.minecraftMovementInputHelper.setSprintState(true, false);
            }
         } else {
            boolean var7 = MinecraftMovementInputHelper.field_822;
            if (var4
               && !this.isUsingItem()
               && !this.isPotionActive(Potion.blindness)
               && !MinecraftMovementInputHelper.superSusBoolean
               && (!var6 || !this.isSprinting())) {
               this.setSprinting(var7);
            }

            if (var6
               && !var7
               && this.onGround
               && !var3
               && this.movementInput.moveForward >= var2
               && !this.isSprinting()
               && var4
               && !this.isUsingItem()
               && !this.isPotionActive(Potion.blindness)) {
               if (this.sprintToggleTimer == 0) {
                  this.sprintToggleTimer = 7;
               } else {
                  this.setSprinting(true);
                  this.minecraftMovementInputHelper.setSprintState(true, true);
                  this.sprintToggleTimer = 0;
               }
            }
         }

         if (this.isSprinting() && (this.movementInput.moveForward < var2 || this.isCollidedHorizontally || !var4)) {
            this.setSprinting(false);
            if (MinecraftMovementInputHelper.superSusBoolean || var5 || MinecraftMovementInputHelper.aSusBoolean || this.isRiding()) {
               this.minecraftMovementInputHelper.setSprintState(false, false);
            }
         }

         if ((Boolean)ToggleSprintModule.setting6.getValue()
            && this.capabilities.isFlying
            && this.mc.gameSettings.keyBindSprint.getIsKeyPressed()
            && this.capabilities.isCreativeMode) {
            this.capabilities.setFlySpeed(0.027272727F * 1.8333334F * (float)((Integer)ToggleSprintModule.setting9.getValue()).intValue());
            if (this.movementInput.sneak) {
               this.motionY = this.motionY - 0.6526316F * 0.2298387090145425 * (double)((Integer)ToggleSprintModule.setting9.getValue()).intValue();
            }

            if (this.movementInput.jump) {
               this.motionY = this.motionY + 0.01084337374315776 * 13.833333F * (double)((Integer)ToggleSprintModule.setting9.getValue()).intValue();
            }
         } else if (this.capabilities.getFlySpeed() != 0.0129629625F * 3.857143F) {
            this.capabilities.setFlySpeed(4.714286F * 0.010606061F);
         }

         if (this.capabilities.allowFlying && !var1 && this.movementInput.jump) {
            if (this.flyToggleTimer == 0) {
               this.flyToggleTimer = 7;
            } else {
               this.capabilities.isFlying = !this.capabilities.isFlying;
               this.sendPlayerAbilities();
               this.flyToggleTimer = 0;
            }
         }

         if (this.capabilities.isFlying) {
            if (this.movementInput.sneak) {
               this.motionY -= 0.33387095875472134 * 0.44927537F;
            }

            if (this.movementInput.jump) {
               this.motionY += 0.12826086912203224 * 1.1694915F;
            }
         }

         if (this.isRidingHorse()) {
            if (this.horseJumpPowerCounter < 0) {
               this.horseJumpPowerCounter++;
               if (this.horseJumpPowerCounter == 0) {
                  this.horseJumpPower = 0.0F;
               }
            }

            if (var1 && !this.movementInput.jump) {
               this.horseJumpPowerCounter -= 10;
               this.horseJumpPowerCounter = -10;
               ((EntityClientPlayerMP)this).sendQueue.addToSendQueue(new C0BPacketEntityAction(this, 6, (int)(this.getHorseJumpPower() * (float)100)));
            } else if (!var1 && this.movementInput.jump) {
               this.horseJumpPowerCounter = 0;
               this.horseJumpPower = 0.0F;
            } else if (var1) {
               this.horseJumpPowerCounter++;
               if (this.horseJumpPowerCounter < 10) {
                  this.horseJumpPower = (float)this.horseJumpPowerCounter * 0.84615386F * 0.11818182F;
               } else {
                  this.horseJumpPower = 2.2272727F * 0.35918367F + 2.0F / (float)(this.horseJumpPowerCounter - 9) * 0.54651165F * 0.18297872F;
               }
            }
         } else {
            this.horseJumpPower = 0.0F;
         }

         super.i_();
         if (this.onGround && this.capabilities.isFlying) {
            this.capabilities.isFlying = false;
            this.sendPlayerAbilities();
         }
      }
   }

   public float getFOVMultiplier() {
      float var1 = 1.0F;
      if (this.capabilities.isFlying) {
         var1 *= 3.631579F * 0.30289856F;
      }

      IAttributeInstance var2 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      var1 = (float)((double)var1 * ((var2.getAttributeValue() / (double)this.capabilities.getWalkSpeed() + 1.0) / (double)2));
      if (this.capabilities.getWalkSpeed() == 0.0F || Float.isNaN(var1) || Float.isInfinite(var1)) {
         var1 = 1.0F;
      }

      if (this.isUsingItem() && this.getItemInUse().getItem() == Items.bow) {
         int var3 = this.getItemInUseDuration();
         float var4 = (float)var3 / (float)20;
         if (var4 > 1.0F) {
            var4 = 1.0F;
         } else {
            var4 *= var4;
         }

         var1 *= 1.0F - var4 * 0.7875F * 0.1904762F;
      }

      return var1;
   }

   @Override
   public void closeScreen() {
      super.closeScreen();
      if ((Boolean)CheatBreaker.getInstance().getGlobalSettings().guiBlur.getValue()) {
         Minecraft.getMinecraft().entityRenderer.method_142();
      }

      this.mc.displayGuiScreen((GuiScreen)null);
   }

   @Override
   public void displayGUIEditSign(TileEntity var1) {
      if (var1 instanceof TileEntitySign) {
         this.mc.displayGuiScreen(new GuiEditSign((TileEntitySign)var1));
      } else if (var1 instanceof TileEntityCommandBlock) {
         this.mc.displayGuiScreen(new GuiCommandBlock(((TileEntityCommandBlock)var1).func_145993_a()));
      }
   }

   @Override
   public void func_146095_a(CommandBlockLogic par1) {
      this.mc.displayGuiScreen(new GuiCommandBlock(par1));
   }

   @Override
   public void displayGUIBook(ItemStack par1) {
      Item var2 = par1.getItem();
      if (var2 == Items.written_book) {
         this.mc.displayGuiScreen(new GuiScreenBook(this, par1, false));
      } else if (var2 == Items.writable_book) {
         this.mc.displayGuiScreen(new GuiScreenBook(this, par1, true));
      }
   }

   @Override
   public void displayGUIChest(IInventory par1) {
      this.mc.displayGuiScreen(new GuiChest(this.inventory, par1));
   }

   @Override
   public void func_146093_a(TileEntityHopper par1) {
      this.mc.displayGuiScreen(new GuiHopper(this.inventory, par1));
   }

   @Override
   public void displayGUIHopperMinecart(EntityMinecartHopper par1) {
      this.mc.displayGuiScreen(new GuiHopper(this.inventory, par1));
   }

   @Override
   public void displayGUIHorse(EntityHorse par1, IInventory par2) {
      this.mc.displayGuiScreen(new GuiScreenHorseInventory(this.inventory, par2, par1));
   }

   @Override
   public void displayGUIWorkbench(int par1, int par2, int par3) {
      this.mc.displayGuiScreen(new GuiCrafting(this.inventory, this.worldObj, par1, par2, par3));
   }

   @Override
   public void displayGUIEnchantment(int par1, int par2, int par3, String par4) {
      this.mc.displayGuiScreen(new GuiEnchantment(this.inventory, this.worldObj, par1, par2, par3, par4));
   }

   @Override
   public void displayGUIAnvil(int par1, int par2, int par3) {
      this.mc.displayGuiScreen(new GuiRepair(this.inventory, this.worldObj, par1, par2, par3));
   }

   @Override
   public void func_146101_a(TileEntityFurnace par1) {
      this.mc.displayGuiScreen(new GuiFurnace(this.inventory, par1));
   }

   @Override
   public void func_146098_a(TileEntityBrewingStand par1) {
      this.mc.displayGuiScreen(new GuiBrewingStand(this.inventory, par1));
   }

   @Override
   public void func_146104_a(TileEntityBeacon par1) {
      this.mc.displayGuiScreen(new GuiBeacon(this.inventory, par1));
   }

   @Override
   public void func_146102_a(TileEntityDispenser par1) {
      this.mc.displayGuiScreen(new GuiDispenser(this.inventory, par1));
   }

   @Override
   public void displayGUIMerchant(IMerchant par1, String par2) {
      this.mc.displayGuiScreen(new GuiMerchant(this.inventory, par1, this.worldObj, par2));
   }

   @Override
   public void onCriticalHit(Entity par1) {
      this.mc.effectRenderer.addEffect(new EntityCrit2FX(this.mc.theWorld, par1));
   }

   @Override
   public void onEnchantmentCritical(Entity par1) {
      EntityCrit2FX var2 = new EntityCrit2FX(this.mc.theWorld, par1, "magicCrit");
      this.mc.effectRenderer.addEffect(var2);
   }

   @Override
   public void onItemPickup(Entity par1, int par2) {
      this.mc.effectRenderer.addEffect(new EntityPickupFX(this.mc.theWorld, par1, this, 1.2380953F * -0.40384614F));
   }

   @Override
   public boolean isSneaking() {
      return this.movementInput.sneak && !this.sleeping;
   }

   public void setPlayerSPHealth(float par1) {
      float var2 = this.getHealth() - par1;
      if (var2 <= 0.0F) {
         this.setHealth(par1);
         if (var2 < 0.0F) {
            this.hurtResistantTime = this.maxHurtResistantTime / 2;
         }
      } else {
         this.lastDamage = var2;
         this.setHealth(this.getHealth());
         this.hurtResistantTime = this.maxHurtResistantTime;
         this.damageEntity(DamageSource.generic, var2);
         this.hurtTime = this.maxHurtTime = 10;
      }
   }

   @Override
   public void addChatComponentMessage(IChatComponent var1) {
      this.mc.ingameGUI.getChatGUI().printChatMessage(var1);
   }

   private boolean isBlockNormal(int var1, int var2, int var3) {
      return this.worldObj.a_(var1, var2, var3).isNormalCube();
   }

   @Override
   public boolean pushOutOfBlocks(double x, double y, double z) {
      int var7 = MathHelper.floor_double(x);
      int var8 = MathHelper.floor_double(y);
      int var9 = MathHelper.floor_double(z);
      double var10 = x - (double)var7;
      double var12 = z - (double)var9;
      if (this.isBlockNormal(var7, var8, var9) || this.isBlockNormal(var7, var8 + 1, var9)) {
         boolean var14 = !this.isBlockNormal(var7 - 1, var8, var9) && !this.isBlockNormal(var7 - 1, var8 + 1, var9);
         boolean var15 = !this.isBlockNormal(var7 + 1, var8, var9) && !this.isBlockNormal(var7 + 1, var8 + 1, var9);
         boolean var16 = !this.isBlockNormal(var7, var8, var9 - 1) && !this.isBlockNormal(var7, var8 + 1, var9 - 1);
         boolean var17 = !this.isBlockNormal(var7, var8, var9 + 1) && !this.isBlockNormal(var7, var8 + 1, var9 + 1);
         byte var18 = -1;
         double var19 = (double)9999;
         if (var14 && var10 < var19) {
            var19 = var10;
            var18 = 0;
         }

         if (var15 && 1.0 - var10 < var19) {
            var19 = 1.0 - var10;
            var18 = 1;
         }

         if (var16 && var12 < var19) {
            var19 = var12;
            var18 = 4;
         }

         if (var17 && 1.0 - var12 < var19) {
            var19 = 1.0 - var12;
            var18 = 5;
         }

         float var21 = 0.6692308F * 0.14942528F;
         if (var18 == 0) {
            this.motionX = (double)(-var21);
         }

         if (var18 == 1) {
            this.motionX = (double)var21;
         }

         if (var18 == 4) {
            this.motionZ = (double)(-var21);
         }

         if (var18 == 5) {
            this.motionZ = (double)var21;
         }
      }

      return false;
   }

   @Override
   public void setSprinting(boolean sprinting) {
      super.setSprinting(sprinting);
      this.sprintingTicksLeft = sprinting ? 600 : 0;
   }

   public void setXPStats(float par1, int par2, int par3) {
      this.experience = par1;
      this.experienceTotal = par2;
      this.experienceLevel = par3;
   }

   @Override
   public void addChatMessage(IChatComponent message) {
      this.mc.ingameGUI.getChatGUI().printChatMessage(message);
   }

   @Override
   public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
      return permissionLevel <= 0;
   }

   @Override
   public ChunkCoordinates getCommandSenderPosition() {
      return new ChunkCoordinates(
         MathHelper.floor_double(this.posX + 4.4F * 0.11363636117336184),
         MathHelper.floor_double(this.posY + 0.2916666637692187 * 1.7142857F),
         MathHelper.floor_double(this.posZ + 1.5757576F * 0.31730768285118643)
      );
   }

   @Override
   public void playSound(String name, float volume, float pitch) {
      this.worldObj.playSound(this.posX, this.posY - (double)this.yOffset, this.posZ, name, volume, pitch, false);
   }

   @Override
   public boolean isServerWorld() {
      return true;
   }

   public boolean isRidingHorse() {
      return this.ridingEntity != null && this.ridingEntity instanceof EntityHorse;
   }

   public float getHorseJumpPower() {
      return this.horseJumpPower;
   }

   public void q_() {
   }
}
