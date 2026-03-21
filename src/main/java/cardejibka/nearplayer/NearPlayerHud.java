package cardejibka.nearplayer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.RenderTickCounter;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.List;

public class NearPlayerHud implements HudRenderCallback {
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private boolean enabled = true;
    private int detectionRadius = 100;
    private boolean showEquipment = true;
    private String excludedPlayer = "";
    private boolean showArrows = true;
    private float arrowRadius = 50.0f;

    private final Identifier WHITE_ARROW = Identifier.of("nearplayer", "textures/white_arrow.png");
    private final Identifier RED_ARROW = Identifier.of("nearplayer", "textures/red_arrow.png");

    private final int ARROW_SIZE = 64;
    private final float DISPLAY_ARROW_SIZE = 8.0f;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getDetectionRadius() {
        return detectionRadius;
    }

    public void setDetectionRadius(int radius) {
        this.detectionRadius = Math.max(10, Math.min(500, radius));
    }

    public boolean isShowEquipment() {
        return showEquipment;
    }

    public void setShowEquipment(boolean showEquipment) {
        this.showEquipment = showEquipment;
    }

    public String getExcludedPlayer() {
        return excludedPlayer;
    }

    public void setExcludedPlayer(String excludedPlayer) {
        this.excludedPlayer = excludedPlayer != null ? excludedPlayer.trim() : "";
    }

    public boolean isShowArrows() {
        return showArrows;
    }

    public void setShowArrows(boolean showArrows) {
        this.showArrows = showArrows;
    }

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        if (!enabled || mc.player == null || mc.world == null) {
            return;
        }

        PlayerEntity nearestPlayer = null;
        double nearestDistance = detectionRadius;
        List<PlayerEntity> nearbyPlayers = new ArrayList<>();

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player && !player.getName().getString().equalsIgnoreCase(excludedPlayer)) {
                double distance = mc.player.getLerpedPos(tickCounter.getTickProgress(false))
                        .distanceTo(player.getLerpedPos(tickCounter.getTickProgress(false)));
                if (distance <= detectionRadius) {
                    nearbyPlayers.add(player);
                    if (distance < nearestDistance) {
                        nearestPlayer = player;
                        nearestDistance = distance;
                    }
                }
            }
        }

        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();
        float centerX = screenWidth / 2.0f;
        float centerY = screenHeight / 2.0f;

        Matrix3x2fStack matrices = context.getMatrices();

        if (showArrows) {
            for (PlayerEntity player : nearbyPlayers) {
                if (player == nearestPlayer) continue;

                float partialTick = tickCounter.getTickProgress(false);

                Vec3d playerPos = player.getLerpedPos(partialTick);
                Vec3d clientPos = mc.player.getLerpedPos(partialTick);

                float yaw = mc.player.getYaw(partialTick);

                double deltaX = playerPos.x - clientPos.x;
                double deltaZ = playerPos.z - clientPos.z;

                float angle = (float) Math.toDegrees(Math.atan2(deltaZ, deltaX)) - yaw + 180.0f;
                angle = MathHelper.wrapDegrees(angle);

                float arrowX = centerX + arrowRadius * (float) Math.cos(Math.toRadians(angle));
                float arrowY = centerY + arrowRadius * (float) Math.sin(Math.toRadians(angle));

                matrices.pushMatrix();
                matrices.translate(arrowX, arrowY);
                matrices.rotate((float) Math.toRadians(angle));
                float scale = DISPLAY_ARROW_SIZE / ARROW_SIZE;
                matrices.scale(scale, scale);

                context.drawTexture(
                        RenderPipelines.GUI_TEXTURED,
                        WHITE_ARROW,
                        -ARROW_SIZE / 2, -ARROW_SIZE / 2,
                        0, 0,
                        ARROW_SIZE, ARROW_SIZE,
                        ARROW_SIZE, ARROW_SIZE
                );

                matrices.popMatrix();
            }
        }

        if (showArrows && nearestPlayer != null) {
            float partialTick = tickCounter.getTickProgress(false);

            Vec3d playerPos = nearestPlayer.getLerpedPos(partialTick);
            Vec3d clientPos = mc.player.getLerpedPos(partialTick);

            float yaw = mc.player.getYaw(partialTick);

            double deltaX = playerPos.x - clientPos.x;
            double deltaZ = playerPos.z - clientPos.z;

            float angle = (float) Math.toDegrees(Math.atan2(deltaZ, deltaX)) - yaw + 180.0f;
            angle = MathHelper.wrapDegrees(angle);

            float arrowX = centerX + arrowRadius * (float) Math.cos(Math.toRadians(angle));
            float arrowY = centerY + arrowRadius * (float) Math.sin(Math.toRadians(angle));

            matrices.pushMatrix();
            matrices.translate(arrowX, arrowY);
            matrices.rotate((float) Math.toRadians(angle));
            float scale = DISPLAY_ARROW_SIZE / ARROW_SIZE;
            matrices.scale(scale, scale);

            context.drawTexture(
                    RenderPipelines.GUI_TEXTURED,
                    RED_ARROW,
                    -ARROW_SIZE / 2, -ARROW_SIZE / 2,
                    0, 0,
                    ARROW_SIZE, ARROW_SIZE,
                    ARROW_SIZE, ARROW_SIZE
            );

            matrices.popMatrix();
        }

        if (nearestPlayer != null) {
            Text playerNameText = nearestPlayer.getDisplayName();
            int blocks = (int) nearestDistance;
            Text unitText = Text.translatable("text.nearplayer.distance");
            Text distancePart = Text.literal(blocks + " ").append(unitText);

            Text displayText = Text.literal("")
                    .append(playerNameText)
                    .append(Text.literal(": "))
                    .append(distancePart);

            int textWidth = mc.textRenderer.getWidth(displayText);
            int x = screenWidth / 2 - textWidth / 2;
            int y = 5;

            context.fill(x - 2, y - 2, x + textWidth + 2, y + mc.textRenderer.fontHeight + 2, 0x80000000);

            context.drawTextWithShadow(mc.textRenderer, displayText, x, y, 0xFFFFFFFF);

            if (showEquipment) {
                int slotWidth = 16;
                int slotSpacing = 2;
                int slotHeight = 16;

                List<ItemStack> equipment = new ArrayList<>();
                List<ItemStack> armorItems = new ArrayList<>();

                armorItems.add(nearestPlayer.getEquippedStack(EquipmentSlot.FEET));
                armorItems.add(nearestPlayer.getEquippedStack(EquipmentSlot.LEGS));
                armorItems.add(nearestPlayer.getEquippedStack(EquipmentSlot.CHEST));
                armorItems.add(nearestPlayer.getEquippedStack(EquipmentSlot.HEAD));

                for (int i = armorItems.size() - 1; i >= 0; i--) {
                    equipment.add(armorItems.get(i));
                }

                equipment.add(nearestPlayer.getMainHandStack());
                equipment.add(nearestPlayer.getOffHandStack());

                int equipmentWidth = 6 * slotWidth + 5 * slotSpacing;
                int equipmentX = screenWidth / 2 - equipmentWidth / 2;
                int equipmentY = y + mc.textRenderer.fontHeight + 4;

                for (int i = 0; i < 6; i++) {
                    int slotX = equipmentX + i * (slotWidth + slotSpacing);

                    context.fill(slotX - 1, equipmentY - 1, slotX + slotWidth + 1, equipmentY + slotHeight + 1, 0x80000000);

                    ItemStack stack = equipment.get(i);
                    if (!stack.isEmpty()) {
                        context.drawItem(stack, slotX, equipmentY);
                    }
                }
            }
        }
    }
}