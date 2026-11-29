package com.example.bossmod.client.roulette;

import com.example.bossmod.network.ModRouletteNetworking;
import com.example.bossmod.network.RoulettePayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class RouletteControlScreen extends Screen {

    private TextFieldWidget announcementField;
    private TextFieldWidget nightSecondsField;
    private ButtonWidget toggleRiftButton;
    private String statusFeedback = "";

    public RouletteControlScreen() {
        super(Text.translatable("screen.bossmod.roulette_panel"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int topY = 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Lanzar ruleta (Aleatorio)"),
                btn -> ClientPlayNetworking.send(new RoulettePayloads.SpinRequestPayload(-1))
        ).dimensions(centerX - 110, topY, 220, 20).build());

        int gridStartY = topY + 24;
        int btnW = 105;
        int btnH = 18;
        int gapX = 10;
        int gapY = 4;

        for (int i = 0; i < ModRouletteNetworking.SEGMENT_COUNT; i++) {
            final int colorIdx = i;
            int col = i % 2;
            int row = i / 2;
            int bx = centerX - 110 + col * (btnW + gapX);
            int by = gridStartY + row * (btnH + gapY);

            String colorLabel = "Color: " + ModRouletteNetworking.getColorName(i);
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal(colorLabel),
                    btn -> ClientPlayNetworking.send(new RoulettePayloads.SpinRequestPayload(colorIdx))
            ).dimensions(bx, by, btnW, btnH).build());
        }

        // Controles de noche, grieta y hora rapida
        int nightY = gridStartY + 4 * (btnH + gapY) + 18;
        this.nightSecondsField = new TextFieldWidget(
                this.textRenderer,
                centerX - 110,
                nightY,
                145,
                18,
                Text.literal("Segundos de noche")
        );
        this.nightSecondsField.setMaxLength(6);
        this.nightSecondsField.setText(String.valueOf(ModRouletteNetworking.getNightTransitionSeconds()));
        this.addDrawableChild(this.nightSecondsField);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Guardar seg."),
                btn -> {
                    String raw = this.nightSecondsField.getText().trim().replace(',', '.');
                    try {
                        float parsed = Float.parseFloat(raw);
                        float clamped = Math.max(0.5F, Math.min(120.0F, parsed));
                        ModRouletteNetworking.setNightTransitionSeconds(clamped);
                        ClientPlayNetworking.send(new RoulettePayloads.NightDurationPayload(clamped));
                        this.nightSecondsField.setText(String.valueOf(clamped));
                        this.statusFeedback = "Noche gradual: " + clamped + " s";
                    } catch (NumberFormatException ignored) {
                        this.statusFeedback = "Ingresa un numero valido (ej. 6)";
                    }
                }
        ).dimensions(centerX + 40, nightY, 70, 18).build());

        int extraRowY = nightY + 22;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Poner Dia"),
                btn -> {
                    ClientPlayNetworking.send(new RoulettePayloads.QuickTimePayload(1000L));
                    this.statusFeedback = "Hora cambiada a Dia";
                }
        ).dimensions(centerX - 110, extraRowY, 68, 18).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Probar Grieta"),
                btn -> {
                    RouletteClientState.startNightRift(ModRouletteNetworking.getNightTransitionSeconds());
                    this.statusFeedback = "Animacion de grieta activada";
                }
        ).dimensions(centerX - 37, extraRowY, 74, 18).build());

        this.toggleRiftButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal(getRiftButtonText()),
                btn -> {
                    RouletteClientState.toggleRiftEnabled();
                    btn.setMessage(Text.literal(getRiftButtonText()));
                    this.statusFeedback = RouletteClientState.isRiftEnabled()
                            ? "Grieta nocturna activada"
                            : "Grieta nocturna desactivada";
                }
        ).dimensions(centerX + 42, extraRowY, 68, 18).build());

        // Campo de texto y boton para enviar aviso global (arriba a la izquierda, ocultable con O)
        int msgY = extraRowY + 32;
        this.announcementField = new TextFieldWidget(
                this.textRenderer,
                centerX - 110,
                msgY,
                145,
                18,
                Text.literal("Mensaje de aviso")
        );
        this.announcementField.setMaxLength(140);
        this.addDrawableChild(this.announcementField);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Enviar aviso"),
                btn -> {
                    String text = this.announcementField.getText().trim();
                    if (!text.isEmpty()) {
                        ClientPlayNetworking.send(new RoulettePayloads.AnnouncementPayload(text));
                        this.announcementField.setText("");
                        this.statusFeedback = "Aviso enviado";
                    }
                }
        ).dimensions(centerX + 40, msgY, 70, 18).build());
    }

    private String getRiftButtonText() {
        return RouletteClientState.isRiftEnabled() ? "Grieta: ON" : "Grieta: OFF";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 11, 0xFFFFD43B);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "Segundos para hacer de noche y abrir grieta (Negro):",
                this.width / 2,
                this.nightSecondsField.getY() - 10,
                0xFFD0D0D8
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "Aviso global (arriba izq.) - Pulsa O para ocultar/mostrar",
                this.width / 2,
                this.announcementField.getY() - 10,
                0xFFD0D0D8
        );

        if (!this.statusFeedback.isEmpty()) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    this.statusFeedback,
                    this.width / 2,
                    this.announcementField.getY() + 23,
                    0xFF8CFF9E
            );
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
