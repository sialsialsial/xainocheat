package com.github.sialsialsial.xainocheat;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ClickGui extends GuiScreen {

    // Module
    public static class Module {
        public final String name;
        public final Category category;
        private boolean enabled;

        public Module(String name, Category category) {
            this.name = name;
            this.category = category;
            this.enabled = false;
        }

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean e) { this.enabled = e; }
        public void toggle() { this.enabled = !this.enabled; }
    }

    // Category
    public enum Category {
        COMBAT("Combat"),
        MOVEMENT("Movement"),
        RENDER("Render"),
        WORLD("World"); // Added: new category (panel), specialy for scaffold

        public final String title;
        Category(String title) { this.title = title; }
    }

    // ModuleManager
    public static class ModuleManager {
        private static final List<Module> modules = new ArrayList<Module>();

        public static void init() {
            if (!modules.isEmpty()) return;
            add(new Module("KillAura", Category.COMBAT));

            add(new Module("JumpHack", Category.MOVEMENT));
            add(new Module("Fly", Category.MOVEMENT));
            add(new Module("NoFall", Category.MOVEMENT));

            add(new Module("ESP", Category.RENDER));
            add(new Module("FullBright", Category.RENDER));

            add(new Module("Scaffold", Category.WORLD));
            add(new Module("FastUse", Category.WORLD)); // Added: FastUse
        }

        public static void add(Module m) { modules.add(m); }
        public static List<Module> getAll() { return modules; }

        public static List<Module> getByCategory(Category c) {
            List<Module> r = new ArrayList<Module>();
            for (Module m : modules) if (m.category == c) r.add(m);
            return r;
        }

        public static Module getByName(String name) {
            for (Module m : modules) if (m.name.equals(name)) return m;
            return null;
        }
    }

    // Panel
    private static class Panel {
        final Category category;
        int x, y;
        boolean dragging;
        int dragOffsetX, dragOffsetY;
        boolean expanded = true;

        Panel(Category category, int x, int y) {
            this.category = category;
            this.x = x;
            this.y = y;
        }
    }

    private final List<Panel> panels = new ArrayList<Panel>();

    private static final int PANEL_WIDTH = 110;
    private static final int TITLE_HEIGHT = 16;
    private static final int ROW_HEIGHT = 14;

    @Override
    public void initGui() {
        panels.clear();
        int x = 20;
        for (Category c : Category.values()) {
            panels.add(new Panel(c, x, 40));
            x += PANEL_WIDTH + 10;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, width, height, 0x66000000);
        for (Panel p : panels) drawPanel(p, mouseX, mouseY);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawPanel(Panel panel, int mouseX, int mouseY) {
        boolean hoverTitle = isHovered(mouseX, mouseY, panel.x, panel.y, PANEL_WIDTH, TITLE_HEIGHT);
        int titleColor = panel.dragging ? 0xFF3A3A3A : (hoverTitle ? 0xFF2E2E2E : 0xFF1F1F1F);
        drawRect(panel.x, panel.y, panel.x + PANEL_WIDTH, panel.y + TITLE_HEIGHT, titleColor);

        fontRendererObj.drawStringWithShadow(panel.category.title, panel.x + 5, panel.y + 4, 0xFFFFFFFF);
        fontRendererObj.drawString(panel.expanded ? "-" : "+",
                panel.x + PANEL_WIDTH - 12, panel.y + 4, 0xFFAAAAAA);

        int y = panel.y + TITLE_HEIGHT;

        if (panel.expanded) {
            for (Module m : ModuleManager.getByCategory(panel.category)) {
                boolean hover = isHovered(mouseX, mouseY, panel.x, y, PANEL_WIDTH, ROW_HEIGHT);
                drawRect(panel.x, y, panel.x + PANEL_WIDTH, y + ROW_HEIGHT,
                        hover ? 0xFF2A2A2A : 0xFF1A1A1A);
                drawRect(panel.x, y, panel.x + 2, y + ROW_HEIGHT,
                        m.isEnabled() ? 0xFF2ECC71 : 0xFF555555);
                fontRendererObj.drawString(m.name, panel.x + 7, y + 3,
                        m.isEnabled() ? 0xFFFFFFFF : 0xFFAAAAAA);
                y += ROW_HEIGHT;
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton != 0) return;

        for (Panel p : panels) {
            if (isHovered(mouseX, mouseY, p.x, p.y, PANEL_WIDTH, TITLE_HEIGHT)) {
                if (isHovered(mouseX, mouseY, p.x + PANEL_WIDTH - 14, p.y, 14, TITLE_HEIGHT)) {
                    p.expanded = !p.expanded;
                } else {
                    p.dragging = true;
                    p.dragOffsetX = mouseX - p.x;
                    p.dragOffsetY = mouseY - p.y;
                }
                return;
            }

            if (p.expanded) {
                int y = p.y + TITLE_HEIGHT;
                for (Module m : ModuleManager.getByCategory(p.category)) {
                    if (isHovered(mouseX, mouseY, p.x, y, PANEL_WIDTH, ROW_HEIGHT)) {
                        m.toggle();
                        return;
                    }
                    y += ROW_HEIGHT;
                }
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        for (Panel p : panels) p.dragging = false;
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        for (Panel p : panels) {
            if (p.dragging) {
                p.x = mouseX - p.dragOffsetX;
                p.y = mouseY - p.dragOffsetY;
            }
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    private boolean isHovered(int mouseX, int mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    public static class TickHandler {
        private final Minecraft mc = Minecraft.getMinecraft();
        private float normalGamma = -1.0F;
        private long lastAttackTime = 0;
        private int lastSlot = -1; // Added for Scaffold

        public static void register() {
            MinecraftForge.EVENT_BUS.register(new TickHandler());
        }

        // Вынесено из onClientTick — исправление ошибки компиляции
        private int findBlockSlot() {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.thePlayer.inventory.getStackInSlot(i);
                if (stack != null && stack.getItem() instanceof ItemBlock) {
                    return i;
                }
            }
            for (int i = 9; i < 36; i++) {
                ItemStack stack = mc.thePlayer.inventory.getStackInSlot(i);
                if (stack != null && stack.getItem() instanceof ItemBlock) {
                    return i;
                }
            }
            return -1;
        }

        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            if (mc.thePlayer == null || mc.theWorld == null) return;
            if (!XainoCheatMain.licenseAccepted) return;

            Module fullbright = ModuleManager.getByName("FullBright");
            Module jumphack = ModuleManager.getByName("JumpHack");
            Module fly = ModuleManager.getByName("Fly");
            Module killaura = ModuleManager.getByName("KillAura");
            Module scaffold = ModuleManager.getByName("Scaffold");
            Module fastuse = ModuleManager.getByName("FastUse"); // Added for FastUse

            // Added: FastUse
            // FastUse
            if (fastuse != null && fastuse.isEnabled() && mc.gameSettings.keyBindUseItem.isKeyDown()) {
                Vec3 eyePos = mc.thePlayer.getPositionEyes(1.0F);
                Vec3 lookVec = mc.thePlayer.getLook(1.0F);
                Vec3 reachVec = eyePos.addVector(
                        lookVec.xCoord * 5.0,
                        lookVec.yCoord * 5.0,
                        lookVec.zCoord * 5.0
                );
                MovingObjectPosition trace = mc.theWorld.rayTraceBlocks(
                        eyePos, reachVec, false, false, true
                );
                if (trace != null && trace.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                    mc.playerController.onPlayerRightClick(
                            mc.thePlayer,
                            mc.theWorld,
                            mc.thePlayer.getHeldItem(),
                            trace.getBlockPos(),
                            trace.sideHit,
                            trace.hitVec
                    );
                }
            }

            // FullBright
            if (fullbright != null && fullbright.isEnabled()) {
                if (normalGamma < 0.0F) {
                    normalGamma = mc.gameSettings.gammaSetting;
                }
                mc.gameSettings.gammaSetting = 150.0F;
            } else if (normalGamma >= 0.0F) {
                mc.gameSettings.gammaSetting = normalGamma;
                normalGamma = -1.0F;
            }

            // JumpHack
            if (jumphack != null && jumphack.isEnabled()) {
                if (mc.gameSettings.keyBindJump.isKeyDown())  mc.thePlayer.motionY = 0.5;
                if (mc.gameSettings.keyBindSneak.isKeyDown()) mc.thePlayer.motionY = -0.5;
            }

            // Fly
            if (fly != null && fly.isEnabled()) {
                float yaw = (float) Math.toRadians(mc.thePlayer.rotationYaw);
                double speed = 0.8;
                double mx = 0.0, mz = 0.0, my = 0.0;

                if (mc.gameSettings.keyBindJump.isKeyDown())  my =  0.5;
                if (mc.gameSettings.keyBindSneak.isKeyDown()) my = -0.5;

                if (mc.gameSettings.keyBindForward.isKeyDown()) {
                    mx -= Math.sin(yaw) * speed;
                    mz += Math.cos(yaw) * speed;
                }
                if (mc.gameSettings.keyBindBack.isKeyDown()) {
                    mx += Math.sin(yaw) * speed;
                    mz -= Math.cos(yaw) * speed;
                }
                // Fixed: strafe movement directions
                // Стрейфыы
                if (mc.gameSettings.keyBindLeft.isKeyDown()) {
                    mx += Math.cos(yaw) * speed;
                    mz += Math.sin(yaw) * speed;
                }
                if (mc.gameSettings.keyBindRight.isKeyDown()) {
                    mx -= Math.cos(yaw) * speed;
                    mz -= Math.sin(yaw) * speed;
                }

                mc.thePlayer.motionX = mx;
                mc.thePlayer.motionY = my;
                mc.thePlayer.motionZ = mz;
            }

            // Added: KillAura
            if (killaura != null && killaura.isEnabled()) {
                long now = System.currentTimeMillis();
                if (now - lastAttackTime >= 100) {
                    EntityPlayer target = null;
                    double closestDist = 4.0;

                    for (EntityPlayer p : mc.theWorld.playerEntities) {
                        if (p == mc.thePlayer || p.isDead || p.getHealth() <= 0) continue;

                        double dist = mc.thePlayer.getDistanceToEntity(p);
                        if (dist < closestDist) {
                            closestDist = dist;
                            target = p;
                        }
                    }
                    if (target != null) {
                        double dx = target.posX - mc.thePlayer.posX;
                        double dz = target.posZ - mc.thePlayer.posZ;
                        double dy = (target.posY + target.getEyeHeight()) - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
                        double dist = MathHelper.sqrt_double(dx * dx + dz * dz);

                        float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
                        float pitch = (float) (-(Math.atan2(dy, dist) * 180.0 / Math.PI));

                        mc.thePlayer.rotationYaw = yaw;
                        mc.thePlayer.rotationPitch = pitch;
                        mc.playerController.attackEntity(mc.thePlayer, target);
                        mc.thePlayer.swingItem();

                        lastAttackTime = now;
                    }
                }
            }

            // Added: Scaffold
            if (scaffold != null && scaffold.isEnabled()) {
                int bx = MathHelper.floor_double(mc.thePlayer.posX);
                int by = MathHelper.floor_double(mc.thePlayer.posY) - 1;
                int bz = MathHelper.floor_double(mc.thePlayer.posZ);
                BlockPos below = new BlockPos(bx, by, bz);

                if (mc.theWorld.isAirBlock(below) ||
                        mc.theWorld.getBlockState(below).getBlock().isReplaceable(mc.theWorld, below)) {
                    int blockSlot = findBlockSlot();
                    if (blockSlot != -1) {
                        int prevSlot = mc.thePlayer.inventory.currentItem;
                        float prevPitch = mc.thePlayer.rotationPitch;

                        if (blockSlot < 9) {
                            mc.thePlayer.inventory.currentItem = blockSlot;
                        } else {
                            mc.playerController.windowClick(0, blockSlot, prevSlot, 2, mc.thePlayer);
                        }

                        mc.thePlayer.rotationPitch = 90.0F;
                        Vec3 hitVec = new Vec3(bx + 0.5, by + 1.0, bz + 0.5);
                        mc.playerController.onPlayerRightClick(
                                mc.thePlayer,
                                mc.theWorld,
                                mc.thePlayer.getHeldItem(),
                                below,
                                EnumFacing.UP,
                                hitVec
                        );

                        if (blockSlot < 9) {
                            mc.thePlayer.inventory.currentItem = prevSlot;
                        } else {
                            mc.playerController.windowClick(0, blockSlot, prevSlot, 2, mc.thePlayer);
                        }
                        mc.thePlayer.rotationPitch = prevPitch;
                    }
                }
            }
        } // конец onClientTick

        // ESP
        @SubscribeEvent
        public void onRenderWorldLast(RenderWorldLastEvent event) {
            Module esp = ModuleManager.getByName("ESP");
            if (esp == null || !esp.isEnabled()) return;
            if (mc.thePlayer == null || mc.theWorld == null || !XainoCheatMain.licenseAccepted) return;

            float partialTicks = event.partialTicks;
            EntityPlayer player = mc.thePlayer;

            double px = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks;
            double py = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks;
            double pz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks;

            // saving OpenGL status
            GlStateManager.pushMatrix();
            GlStateManager.disableTexture2D();
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glLineWidth(2.0F);

            GL11.glPushMatrix();
            GL11.glTranslated(-px, -py, -pz);

            // Chests ESP (Shulker boxes do not exist in Minecraft 1.8.9)
            GL11.glColor4f(0.6F, 0.0F, 1.0F, 1.0F);
            for (TileEntity te : mc.theWorld.loadedTileEntityList) {
                if (te instanceof TileEntityChest) {
                    BlockPos pos = te.getPos();
                    drawEspBox(new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(),
                            pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1));
                }
            }

            // Living entities ESP
            GL11.glColor4f(1.0F, 0.0F, 0.0F, 1.0F);
            for (Entity entity : mc.theWorld.loadedEntityList) {
                if (entity instanceof EntityLivingBase && entity != player) {
                    EntityLivingBase living = (EntityLivingBase) entity;
                    if (living.isDead || living.getHealth() <= 0) continue;

                    double ex = living.lastTickPosX + (living.posX - living.lastTickPosX) * partialTicks;
                    double ey = living.lastTickPosY + (living.posY - living.lastTickPosY) * partialTicks;
                    double ez = living.lastTickPosZ + (living.posZ - living.lastTickPosZ) * partialTicks;

                    AxisAlignedBB box = living.getEntityBoundingBox()
                            .offset(ex - living.posX, ey - living.posY, ez - living.posZ)
                            .expand(0.1, 0.1, 0.1);
                    drawEspBox(box);
                }
            }

            // Dropped items and arrows ESP
            GL11.glColor4f(0.0F, 1.0F, 0.0F, 1.0F);
            for (Entity entity : mc.theWorld.loadedEntityList) {
                if (entity instanceof EntityItem || entity instanceof EntityArrow) {
                    double ex = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
                    double ey = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
                    double ez = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;

                    AxisAlignedBB box = entity.getEntityBoundingBox()
                            .offset(ex - entity.posX, ey - entity.posY, ez - entity.posZ)
                            .expand(0.1, 0.1, 0.1);
                    drawEspBox(box);
                }
            }

            GL11.glPopMatrix();

            // Recovery OpenGL
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
            GlStateManager.enableTexture2D();
            GlStateManager.popMatrix();
        }

        private void drawEspBox(AxisAlignedBB box) {
            GL11.glBegin(GL11.GL_LINES);

            GL11.glVertex3d(box.minX, box.minY, box.minZ); GL11.glVertex3d(box.maxX, box.minY, box.minZ);
            GL11.glVertex3d(box.maxX, box.minY, box.minZ); GL11.glVertex3d(box.maxX, box.minY, box.maxZ);
            GL11.glVertex3d(box.maxX, box.minY, box.maxZ); GL11.glVertex3d(box.minX, box.minY, box.maxZ);
            GL11.glVertex3d(box.minX, box.minY, box.maxZ); GL11.glVertex3d(box.minX, box.minY, box.minZ);

            GL11.glVertex3d(box.minX, box.maxY, box.minZ); GL11.glVertex3d(box.maxX, box.maxY, box.minZ);
            GL11.glVertex3d(box.maxX, box.maxY, box.minZ); GL11.glVertex3d(box.maxX, box.maxY, box.maxZ);
            GL11.glVertex3d(box.maxX, box.maxY, box.maxZ); GL11.glVertex3d(box.minX, box.maxY, box.maxZ);
            GL11.glVertex3d(box.minX, box.maxY, box.maxZ); GL11.glVertex3d(box.minX, box.maxY, box.minZ);

            GL11.glVertex3d(box.minX, box.minY, box.minZ); GL11.glVertex3d(box.minX, box.maxY, box.minZ);
            GL11.glVertex3d(box.maxX, box.minY, box.minZ); GL11.glVertex3d(box.maxX, box.maxY, box.minZ);
            GL11.glVertex3d(box.maxX, box.minY, box.maxZ); GL11.glVertex3d(box.maxX, box.maxY, box.maxZ);
            GL11.glVertex3d(box.minX, box.minY, box.maxZ); GL11.glVertex3d(box.minX, box.maxY, box.maxZ);
            GL11.glEnd();
        }

        // NoFall
        @SubscribeEvent
        public void onFall(LivingFallEvent event) {
            Module nofall = ModuleManager.getByName("NoFall");
            if (nofall != null && nofall.isEnabled() &&
                    event.entity == mc.thePlayer && XainoCheatMain.licenseAccepted) {
                event.setCanceled(true);
            }
        }
    }
}
