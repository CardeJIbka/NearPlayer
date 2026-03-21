package cardejibka.nearplayer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class NearPlayerSettingsScreen extends Screen {

    private final Screen parent;
    private final NearPlayerHud hud;

    private TextFieldWidget radiusField;
    private TextFieldWidget excludedField;

    private ModernButton toggleModButton;
    private ModernButton toggleEquipmentButton;
    private ModernButton toggleArrowsButton;

    private static final int WINDOW_WIDTH = 300;
    private static final int WINDOW_HEIGHT = 260;
    private static final int LABEL_WIDTH = 120;
    private static final int FIELD_X_OFFSET = 130;

    private static final int MIN_RADIUS = 10;
    private static final int MAX_RADIUS = 500;

    public NearPlayerSettingsScreen(Screen parent, NearPlayerHud hud) {
        super(Text.translatable("title.nearplayer.settings"));
        this.parent = parent;
        this.hud = hud;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = (width - WINDOW_WIDTH) / 2;
        int startY = (height - WINDOW_HEIGHT) / 2 + 30;

        radiusField = new TextFieldWidget(textRenderer,
                centerX + FIELD_X_OFFSET, startY + 10, 130, 20, Text.literal(""));
        radiusField.setMaxLength(5);
        radiusField.setTextPredicate(s -> s.matches("\\d*"));
        radiusField.setText(String.valueOf(hud.getDetectionRadius()));
        radiusField.setPlaceholder(Text.translatable("placeholder.nearplayer.radius").formatted(net.minecraft.util.Formatting.GRAY));
        addDrawableChild(radiusField);

        excludedField = new TextFieldWidget(textRenderer,
                centerX + FIELD_X_OFFSET, startY + 40, 130, 20, Text.literal(""));
        excludedField.setMaxLength(16);
        excludedField.setText(hud.getExcludedPlayer());
        excludedField.setPlaceholder(Text.translatable("placeholder.nearplayer.excluded").formatted(net.minecraft.util.Formatting.GRAY));
        addDrawableChild(excludedField);

        boolean modEnabled = hud.isEnabled();
        toggleModButton = new ModernButton(
                centerX + 60, startY + 90, 180, 22,
                Text.translatable(modEnabled ? "button.nearplayer.mod.on" : "button.nearplayer.mod.off"),
                btn -> {
                    boolean newState = !hud.isEnabled();
                    hud.setEnabled(newState);
                    ((ModernButton) btn).setToggled(newState);
                    btn.setMessage(Text.translatable(newState ? "button.nearplayer.mod.on" : "button.nearplayer.mod.off"));
                },
                true
        );
        toggleModButton.setToggled(modEnabled);
        addDrawableChild(toggleModButton);

        boolean showEq = hud.isShowEquipment();
        toggleEquipmentButton = new ModernButton(
                centerX + 60, startY + 120, 180, 22,
                Text.translatable(showEq ? "button.nearplayer.equipment.on" : "button.nearplayer.equipment.off"),
                btn -> {
                    boolean newVal = !hud.isShowEquipment();
                    hud.setShowEquipment(newVal);
                    ((ModernButton) btn).setToggled(newVal);
                    btn.setMessage(Text.translatable(newVal ? "button.nearplayer.equipment.on" : "button.nearplayer.equipment.off"));
                },
                true
        );
        toggleEquipmentButton.setToggled(showEq);
        addDrawableChild(toggleEquipmentButton);

        boolean showArr = hud.isShowArrows();
        toggleArrowsButton = new ModernButton(
                centerX + 60, startY + 150, 180, 22,
                Text.translatable(showArr ? "button.nearplayer.arrows.on" : "button.nearplayer.arrows.off"),
                btn -> {
                    boolean newVal = !hud.isShowArrows();
                    hud.setShowArrows(newVal);
                    ((ModernButton) btn).setToggled(newVal);
                    btn.setMessage(Text.translatable(newVal ? "button.nearplayer.arrows.on" : "button.nearplayer.arrows.off"));
                },
                true
        );
        toggleArrowsButton.setToggled(showArr);
        addDrawableChild(toggleArrowsButton);

        addDrawableChild(new ModernButton(
                centerX + 60, startY + 195, 90, 24,
                Text.translatable("button.nearplayer.save"),
                btn -> {
                    int rad;
                    try {
                        rad = Integer.parseInt(radiusField.getText().trim());
                    } catch (NumberFormatException e) {
                        rad = hud.getDetectionRadius();
                    }

                    // Применяем граничные значения
                    if (rad < MIN_RADIUS) {
                        rad = MIN_RADIUS;
                    } else if (rad > MAX_RADIUS) {
                        rad = MAX_RADIUS;
                    }

                    hud.setDetectionRadius(rad);
                    hud.setExcludedPlayer(excludedField.getText().trim());
                    client.setScreen(parent);
                }
        ));

        addDrawableChild(new ModernButton(
                centerX + 160, startY + 195, 90, 24,
                Text.translatable("button.nearplayer.cancel"),
                btn -> client.setScreen(parent)
        ));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {

        super.render(context, mouseX, mouseY, delta);

        int centerX = (width - WINDOW_WIDTH) / 2;
        int startY = (height - WINDOW_HEIGHT) / 2 + 30;

        Text radiusLabel = Text.translatable("label.nearplayer.radius");
        Text excludedLabel = Text.translatable("label.nearplayer.excluded");

        int labelX = centerX + FIELD_X_OFFSET - 10;

        context.drawTextWithShadow(textRenderer, radiusLabel,
                labelX - textRenderer.getWidth(radiusLabel), startY + 15, 0xFFFFFFFF);

        context.drawTextWithShadow(textRenderer, excludedLabel,
                labelX - textRenderer.getWidth(excludedLabel), startY + 45, 0xFFFFFFFF);

        context.drawCenteredTextWithShadow(
                textRenderer,
                title,
                width / 2,
                (height - WINDOW_HEIGHT) / 2 + 8,
                0xFFFFFFFF
        );
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}