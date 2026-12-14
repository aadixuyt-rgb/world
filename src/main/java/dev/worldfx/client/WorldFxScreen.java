package dev.worldfx.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Compact two-tab ClickGUI. Left Shift? The default open key is Right Shift. */
public final class WorldFxScreen extends Screen {
    private enum Tab { WORLD, PARTICLES }
    private enum Kind { TOGGLE, SLIDER, CHOICE }
    private record Row(String key, String label, Kind kind, double min, double max, double step, String[] choices) { }

    private Tab tab = Tab.WORLD;
    private int scroll;
    private String draggingSlider;
    private final int panelWidth = 470;
    private final int rowHeight = 32;

    public WorldFxScreen() {
        super(Text.literal("WorldFX"));
    }

    private int left() { return (this.width - panelWidth) / 2; }
    private int top() { return Math.max(12, (this.height - 500) / 2); }
    private int panelHeight() { return Math.min(540, this.height - 24); }
    private int contentTop() { return top() + 104; }
    private int trackLeft() { return left() + 254; }
    private int trackRight() { return left() + panelWidth - 22; }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int x = left(), y = top(), h = panelHeight();
        context.fill(x, y, x + panelWidth, y + h, 0xF0181D29);
        context.fill(x, y, x + panelWidth, y + 3, 0xFF63B8FF);
        context.drawText(this.textRenderer, Text.literal("WORLDFX"), x + 18, y + 15, 0xFFFFFFFF, true);
        context.drawText(this.textRenderer, Text.literal("CLIENT VISUALS  /  1.21.4"), x + 18, y + 31, 0xFF8F9DAF, false);
        context.drawText(this.textRenderer, Text.literal("×"), x + panelWidth - 25, y + 15, 0xFFFFFFFF, true);

        drawTab(context, x + 18, y + 55, 126, "ŚWIAT", tab == Tab.WORLD);
        drawTab(context, x + 152, y + 55, 126, "CZĄSTECZKI", tab == Tab.PARTICLES);
        context.drawText(this.textRenderer, Text.literal("Right Shift: otwórz / zamknij"), x + panelWidth - 192, y + 64, 0xFF8F9DAF, false);

        List<Row> rows = rows();
        int available = h - 128;
        int maxScroll = Math.max(0, rows.size() * rowHeight - available);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        for (int i = 0; i < rows.size(); i++) {
            int rowY = contentTop() + i * rowHeight - scroll;
            if (rowY < y + 98 || rowY + rowHeight > y + h - 12) continue;
            drawRow(context, rows.get(i), x + 14, rowY, mouseX, mouseY);
        }
        context.drawText(this.textRenderer, Text.literal("Ustawienia zapisują się lokalnie w config/worldfx.properties"),
            x + 18, y + h - 15, 0xFF748194, false);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawTab(DrawContext context, int x, int y, int width, String label, boolean selected) {
        context.fill(x, y, x + width, y + 28, selected ? 0xFF294766 : 0xFF202A38);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(label), x + width / 2, y + 9,
            selected ? 0xFFFFFFFF : 0xFF9BA9BA);
    }

    private void drawRow(DrawContext context, Row row, int x, int y, int mouseX, int mouseY) {
        int width = panelWidth - 28;
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + rowHeight - 3;
        context.fill(x, y, x + width, y + rowHeight - 3, hovered ? 0xFF283547 : 0xFF202A37);
        context.drawText(this.textRenderer, Text.literal(row.label()), x + 10, y + 10, 0xFFE6EDF5, false);
        switch (row.kind()) {
            case TOGGLE -> {
                boolean value = getBoolean(row.key());
                int bx = x + width - 58;
                context.fill(bx, y + 7, bx + 47, y + 23, value ? 0xFF246A58 : 0xFF4A5360);
                context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(value ? "ON" : "OFF"), bx + 23, y + 10, 0xFFFFFFFF);
            }
            case CHOICE -> {
                String value = getString(row.key());
                context.fill(x + width - 170, y + 6, x + width - 8, y + 24, 0xFF344458);
                context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(value + "  ›"), x + width - 89, y + 10, 0xFFFFFFFF);
            }
            case SLIDER -> {
                double value = getNumber(row.key());
                double fraction = (value - row.min()) / (row.max() - row.min());
                int tx = x + 240, tw = width - 253;
                context.drawText(this.textRenderer, Text.literal(format(value)), tx, y + 2, 0xFFB7C7D9, false);
                context.fill(tx, y + 19, tx + tw, y + 24, 0xFF455367);
                context.fill(tx, y + 19, tx + (int) (tw * Math.max(0, Math.min(1, fraction))), y + 24, 0xFF63B8FF);
                int knob = tx + (int) (tw * Math.max(0, Math.min(1, fraction)));
                context.fill(knob - 3, y + 16, knob + 4, y + 27, 0xFFEAF5FF);
            }
        }
    }

    private String format(double value) {
        if (Math.abs(value - Math.round(value)) < 0.0001) return Long.toString(Math.round(value));
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    private List<Row> rows() {
        List<Row> r = new ArrayList<>();
        if (tab == Tab.WORLD) {
            r.add(toggle("world.enabled", "Efekty świata włączone"));
            r.add(choice("world.mode", "Efekt", "Classic", "Shooting Stars", "Fireflies"));
            r.add(choice("world.colorSource", "Źródło koloru", "Theme", "Custom"));
            if ("Custom".equalsIgnoreCase(WorldFxSettings.colorSource)) {
                r.add(slider("world.red", "Kolor własny — czerwony", 0, 255, 1));
                r.add(slider("world.green", "Kolor własny — zielony", 0, 255, 1));
                r.add(slider("world.blue", "Kolor własny — niebieski", 0, 255, 1));
            }
            r.add(choice("world.starShape", "Kształt gwiazdy", "Cube", "Round"));
            r.add(slider("world.starCount", "Liczba gwiazd", 4, 32, 2));
            r.add(slider("world.starSpeed", "Prędkość gwiazd (%)", 0, 200, 5));
            r.add(slider("world.starLength", "Długość gwiazd (%)", 10, 100, 5));
            r.add(slider("world.starSize", "Rozmiar gwiazd (%)", 50, 200, 5));
            r.add(toggle("world.lighting", "Poświata cząsteczek"));
            r.add(slider("world.lightRadius", "Promień poświaty", 2, 7, 0.5));
            r.add(slider("world.lightStrength", "Siła poświaty (%)", 0, 150, 10));
        } else {
            r.add(toggle("particles.enabled", "Cząsteczki włączone"));
            r.add(toggle("particles.onAttack", "Przy ataku"));
            r.add(slider("particles.attackCount", "Liczba przy ataku", 5, 50, 1));
            r.add(toggle("particles.onTotem", "Przy aktywacji Totemu"));
            r.add(slider("particles.totemCount", "Liczba przy Totemie", 20, 150, 1));
            r.add(toggle("particles.projectileTrails", "Ślady pocisków"));
            r.add(slider("particles.trailCount", "Liczba śladów", 1, 8, 1));
            r.add(toggle("particles.worldParticles", "Cząsteczki świata"));
            r.add(slider("particles.worldCount", "Liczba cząsteczek świata", 2, 60, 1));
            r.add(toggle("particles.onMovement", "Podczas ruchu"));
            r.add(choice("particles.type", "Typ cząsteczki", "Client", "Circle", "Bloom", "Star", "Heart", "Snow", "Dollar", "Pumpkin"));
            r.add(slider("particles.size", "Rozmiar cząsteczki", 0, 1, 0.05));
            r.add(toggle("particles.glow", "Poświata"));
            r.add(slider("particles.glowStrength", "Siła poświaty", 0, 1, 0.05));
            r.add(toggle("particles.rotation", "Obrót"));
        }
        return r;
    }

    private static Row toggle(String key, String label) { return new Row(key, label, Kind.TOGGLE, 0, 1, 1, new String[0]); }
    private static Row slider(String key, String label, double min, double max, double step) { return new Row(key, label, Kind.SLIDER, min, max, step, new String[0]); }
    private static Row choice(String key, String label, String... options) { return new Row(key, label, Kind.CHOICE, 0, 0, 0, options); }

    private boolean getBoolean(String key) {
        return switch (key) {
            case "world.enabled" -> WorldFxSettings.worldEnabled;
            case "world.themeSync" -> WorldFxSettings.themeSync;
            case "world.lighting" -> WorldFxSettings.lighting;
            case "particles.enabled" -> WorldFxSettings.particlesEnabled;
            case "particles.onAttack" -> WorldFxSettings.onAttack;
            case "particles.onTotem" -> WorldFxSettings.onTotem;
            case "particles.projectileTrails" -> WorldFxSettings.projectileTrails;
            case "particles.worldParticles" -> WorldFxSettings.worldParticles;
            case "particles.onMovement" -> WorldFxSettings.onMovement;
            case "particles.glow" -> WorldFxSettings.glow;
            case "particles.rotation" -> WorldFxSettings.rotation;
            default -> false;
        };
    }

    private String getString(String key) {
        return switch (key) {
            case "world.mode" -> WorldFxSettings.worldMode;
            case "world.colorSource" -> WorldFxSettings.colorSource;
            case "world.starShape" -> WorldFxSettings.starShape;
            case "particles.type" -> WorldFxSettings.particleType;
            default -> "?";
        };
    }

    private double getNumber(String key) {
        return switch (key) {
            case "world.red" -> WorldFxSettings.colorRed;
            case "world.green" -> WorldFxSettings.colorGreen;
            case "world.blue" -> WorldFxSettings.colorBlue;
            case "world.starCount" -> WorldFxSettings.starCount;
            case "world.starSpeed" -> WorldFxSettings.starSpeed;
            case "world.starLength" -> WorldFxSettings.starLength;
            case "world.starSize" -> WorldFxSettings.starSize;
            case "world.lightRadius" -> WorldFxSettings.lightRadius;
            case "world.lightStrength" -> WorldFxSettings.lightStrength;
            case "particles.attackCount" -> WorldFxSettings.attackCount;
            case "particles.totemCount" -> WorldFxSettings.totemCount;
            case "particles.trailCount" -> WorldFxSettings.trailCount;
            case "particles.worldCount" -> WorldFxSettings.worldCount;
            case "particles.size" -> WorldFxSettings.particleSize;
            case "particles.glowStrength" -> WorldFxSettings.glowStrength;
            default -> 0;
        };
    }

    private void setBoolean(String key, boolean value) {
        switch (key) {
            case "world.enabled" -> WorldFxSettings.worldEnabled = value;
            case "world.themeSync" -> WorldFxSettings.themeSync = value;
            case "world.lighting" -> WorldFxSettings.lighting = value;
            case "particles.enabled" -> WorldFxSettings.particlesEnabled = value;
            case "particles.onAttack" -> WorldFxSettings.onAttack = value;
            case "particles.onTotem" -> WorldFxSettings.onTotem = value;
            case "particles.projectileTrails" -> WorldFxSettings.projectileTrails = value;
            case "particles.worldParticles" -> WorldFxSettings.worldParticles = value;
            case "particles.onMovement" -> WorldFxSettings.onMovement = value;
            case "particles.glow" -> WorldFxSettings.glow = value;
            case "particles.rotation" -> WorldFxSettings.rotation = value;
        }
        WorldFxSettings.save();
    }

    private void setChoice(Row row) {
        String current = getString(row.key());
        int index = 0;
        for (int i = 0; i < row.choices().length; i++) if (row.choices()[i].equalsIgnoreCase(current)) index = i;
        String next = row.choices()[(index + 1) % row.choices().length];
        switch (row.key()) {
            case "world.mode" -> WorldFxSettings.worldMode = next;
            case "world.colorSource" -> { WorldFxSettings.colorSource = next; WorldFxSettings.themeSync = "Theme".equals(next); }
            case "world.starShape" -> WorldFxSettings.starShape = next;
            case "particles.type" -> WorldFxSettings.particleType = next;
        }
        WorldFxSettings.save();
    }

    private void setSlider(Row row, double mouseX) {
        int tx = trackLeft(), tw = trackRight() - tx;
        double fraction = Math.max(0, Math.min(1, (mouseX - tx) / Math.max(1.0, tw)));
        double value = row.min() + fraction * (row.max() - row.min());
        value = row.min() + Math.round((value - row.min()) / row.step()) * row.step();
        value = Math.max(row.min(), Math.min(row.max(), value));
        switch (row.key()) {
            case "world.red" -> WorldFxSettings.colorRed = (int) value;
            case "world.green" -> WorldFxSettings.colorGreen = (int) value;
            case "world.blue" -> WorldFxSettings.colorBlue = (int) value;
            case "world.starCount" -> WorldFxSettings.starCount = (int) value;
            case "world.starSpeed" -> WorldFxSettings.starSpeed = (int) value;
            case "world.starLength" -> WorldFxSettings.starLength = (int) value;
            case "world.starSize" -> WorldFxSettings.starSize = (int) value;
            case "world.lightRadius" -> WorldFxSettings.lightRadius = value;
            case "world.lightStrength" -> WorldFxSettings.lightStrength = (int) value;
            case "particles.attackCount" -> WorldFxSettings.attackCount = (int) value;
            case "particles.totemCount" -> WorldFxSettings.totemCount = (int) value;
            case "particles.trailCount" -> WorldFxSettings.trailCount = (int) value;
            case "particles.worldCount" -> WorldFxSettings.worldCount = (int) value;
            case "particles.size" -> WorldFxSettings.particleSize = value;
            case "particles.glowStrength" -> WorldFxSettings.glowStrength = value;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int x = left(), y = top();
        if (mouseY >= y + 10 && mouseY <= y + 38 && mouseX >= x + panelWidth - 38) {
            close();
            return true;
        }
        if (mouseY >= y + 55 && mouseY <= y + 83) {
            if (mouseX >= x + 18 && mouseX <= x + 144) { tab = Tab.WORLD; scroll = 0; return true; }
            if (mouseX >= x + 152 && mouseX <= x + 278) { tab = Tab.PARTICLES; scroll = 0; return true; }
        }
        List<Row> rows = rows();
        for (int i = 0; i < rows.size(); i++) {
            int rowY = contentTop() + i * rowHeight - scroll;
            if (mouseY < rowY || mouseY > rowY + rowHeight - 3 || mouseX < x + 14 || mouseX > x + panelWidth - 14) continue;
            Row row = rows.get(i);
            if (row.kind() == Kind.TOGGLE) setBoolean(row.key(), !getBoolean(row.key()));
            else if (row.kind() == Kind.CHOICE) setChoice(row);
            else {
                if (mouseX < trackLeft()) return true;
                draggingSlider = row.key();
                setSlider(row, mouseX);
                WorldFxSettings.save();
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && draggingSlider != null) {
            for (Row row : rows()) {
                if (row.key().equals(draggingSlider)) {
                    setSlider(row, mouseX);
                    return true;
                }
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSlider != null) {
            WorldFxSettings.save();
            draggingSlider = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = Math.max(0, rows().size() * rowHeight - (panelHeight() - 128));
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (verticalAmount * rowHeight * 2)));
        return true;
    }

    @Override
    public void close() {
        WorldFxSettings.save();
        if (this.client != null) this.client.setScreen(null);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
