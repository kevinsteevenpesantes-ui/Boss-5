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

    public RouletteControlScreen() {
        super(Text.translatable("screen.bossmod.roulette_panel"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int topY = 38;

        // Boton giro aleatorio
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Lanzar ruleta (Aleatorio)"),
                btn -> ClientPlayNetworking.send(new RoulettePayloads.SpinRequestPayload(-1))
        ).dimensions(centerX - 110, topY, 220, 20).build());

        // 8 botones para lanzar directamente cada color
        int gridStartY = topY + 28;
        int btnW = 105;
        int btnH = 20;
        int gapX = 10;
        int gapY = 6;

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

        // Campo de texto y boton para enviar aviso global (arriba a la izquierda, ocultable con O)
        int msgY = gridStartY + 4 * (btnH + gapY) + 12;
        this.announcementField = new TextFieldWidget(
                this.textRenderer,
                centerX - 110,
                msgY,
                155,
                20,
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
                    }
                }
        ).dimensions(centerX + 50, msgY, 60, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 16, 0xFFFFD43B);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "Aviso global (arriba izq.) - Pulsa O para ocultar/mostrar",
                this.width / 2,
                this.announcementField.getY() - 12,
                0xFFD0D0D8
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
