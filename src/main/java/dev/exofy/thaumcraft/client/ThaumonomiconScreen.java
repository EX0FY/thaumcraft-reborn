package dev.exofy.thaumcraft.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Parchment-and-brass research journal inspired by Thaumcraft's Thaumonomicon.
 * The server supplies all progress; this screen only presents and navigates it.
 */
public final class ThaumonomiconScreen extends Screen {
    public record ResearchEntry(String id, String category, String titleKey,
                                String descriptionKey, String parentId,
                                int gridX, int gridY, boolean unlocked) {}
    public record AspectEntry(String id, String translationKey, int color,
                              boolean primal, boolean discovered,
                              String firstComponentKey, String secondComponentKey) {}

    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 250;
    private static final int VISIBLE_ROWS = 6;

    private final List<ResearchEntry> research;
    private final List<AspectEntry> aspects;
    private int selectedTab;
    private int categoryFilter;
    private int selectedIndex;
    private int scrollOffset;

    public ThaumonomiconScreen(List<ResearchEntry> research, List<AspectEntry> aspects) {
        super(Text.translatable("item.thaumcraft_reborn.thaumonomicon"));
        this.research = List.copyOf(research);
        this.aspects = List.copyOf(aspects);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    protected void init() {
        clampSelection();
    }

    private void clampSelection() {
        int size = selectedTab == 0 ? visibleResearch().size() : (int) aspects.stream().filter(AspectEntry::discovered).count();
        if (size == 0) selectedIndex = 0;
        else selectedIndex = Math.max(0, Math.min(selectedIndex, size - 1));
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, size - VISIBLE_ROWS)));
    }

    private List<ResearchEntry> visibleResearch() {
        return research.stream().filter(entry -> categoryFilter == 0
                || (categoryFilter == 1 && entry.category().equals("basics"))
                || (categoryFilter == 2 && entry.category().equals("alchemy"))
                || (categoryFilter == 3 && entry.category().equals("artifice"))).toList();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        // A layered, aged-paper frame with dark leather edging and brass rules.
        context.fill(left - 5, top - 5, left + PANEL_WIDTH + 5, top + PANEL_HEIGHT + 5, 0xFF211713);
        context.fill(left - 2, top - 2, left + PANEL_WIDTH + 2, top + PANEL_HEIGHT + 2, 0xFF9A713F);
        context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFFE0C995);
        context.fill(left + 3, top + 3, left + PANEL_WIDTH - 3, top + PANEL_HEIGHT - 3, 0xFFB99A68);
        context.fill(left + 6, top + 6, left + PANEL_WIDTH - 6, top + PANEL_HEIGHT - 6, 0xFFE8D8AD);
        context.fill(left + 9, top + 8, left + 10, top + PANEL_HEIGHT - 8, 0xFFC6AD7D);
        context.fill(left + PANEL_WIDTH - 10, top + 8, left + PANEL_WIDTH - 9, top + PANEL_HEIGHT - 8, 0xFFC6AD7D);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("THAUMONOMICON")
                .formatted(Formatting.DARK_PURPLE, Formatting.BOLD), left + PANEL_WIDTH / 2, top + 10, 0xFFF2DCA8);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("gui.thaumcraft_reborn.thaumonomicon.subtitle")
                .formatted(Formatting.GOLD), left + PANEL_WIDTH / 2, top + 24, 0xFF493323);

        drawTab(context, left + 12, top + 39, 104, "gui.thaumcraft_reborn.thaumonomicon.research", selectedTab == 0);
        drawTab(context, left + 121, top + 39, 104, "gui.thaumcraft_reborn.thaumonomicon.aspects", selectedTab == 1);

        int listLeft = left + 12;
        int listTop = top + 64;
        int listRight = left + 145;
        int detailLeft = left + 153;
        int detailRight = left + PANEL_WIDTH - 12;
        context.fill(listLeft, listTop, listRight, top + PANEL_HEIGHT - 13, 0xFF6D5135);
        context.fill(listLeft + 2, listTop + 2, listRight - 2, top + PANEL_HEIGHT - 15, 0xFFD4BD8E);
        context.fill(detailLeft, listTop, detailRight, top + PANEL_HEIGHT - 13, 0xFF6D5135);
        context.fill(detailLeft + 2, listTop + 2, detailRight - 2, top + PANEL_HEIGHT - 15, 0xFFE9D9B4);

        if (selectedTab == 0) drawResearchList(context, listLeft, listTop);
        else drawAspectList(context, listLeft, listTop);
        drawDetails(context, detailLeft + 8, listTop + 8, detailRight - 8);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawTab(DrawContext context, int x, int y, int w, String key, boolean active) {
        int color = active ? 0xFF4A2C50 : 0xFF795B3D;
        context.fill(x, y, x + w, y + 20, 0xFF3B281D);
        context.fill(x + 1, y + 1, x + w - 1, y + 19, color);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable(key)
                .formatted(active ? Formatting.YELLOW : Formatting.WHITE), x + w / 2, y + 6, 0xFFFFFFFF);
    }

    private void drawResearchList(DrawContext context, int x, int y) {
        drawCategoryFilters(context, x, y);
        List<ResearchEntry> visible = visibleResearch();
        if (visible.isEmpty()) {
            context.drawText(textRenderer, Text.translatable("gui.thaumcraft_reborn.thaumonomicon.empty"),
                    x + 7, y + 12, 0xFF443322, false);
            return;
        }

        // Draw dependency paths first so the brass lines sit beneath the research seals.
        int treeTop = y + 20;
        for (ResearchEntry entry : visible) {
            if (entry.parentId().isEmpty()) continue;
            ResearchEntry parent = visible.stream()
                    .filter(candidate -> candidate.id().equals(entry.parentId()))
                    .findFirst().orElse(null);
            if (parent == null) continue;
            int x1 = x + 20 + parent.gridX() * 49;
            int y1 = treeTop + 15 + parent.gridY() * 42;
            int x2 = x + 20 + entry.gridX() * 49;
            int y2 = treeTop + 15 + entry.gridY() * 42;
            drawTreeConnector(context, x1, y1, x2, y2);
        }

        for (int index = 0; index < visible.size(); index++) {
            ResearchEntry entry = visible.get(index);
            int nodeX = x + 12 + entry.gridX() * 49;
            int nodeY = treeTop + 7 + entry.gridY() * 42;
            boolean selected = index == selectedIndex;
            if (selected) {
                context.fill(nodeX - 4, nodeY - 4, nodeX + 22, nodeY + 22, 0xFF8A6238);
                context.fill(nodeX - 2, nodeY - 2, nodeX + 20, nodeY + 20, 0xFFE6C98F);
            }
            context.fill(nodeX, nodeY, nodeX + 18, nodeY + 18, 0xFF493222);
            int seal = entry.unlocked() ? 0xFF6D9B70 : 0xFF62584D;
            context.fill(nodeX + 2, nodeY + 2, nodeX + 16, nodeY + 16, seal);
            context.fill(nodeX + 5, nodeY + 5, nodeX + 13, nodeY + 13,
                    entry.unlocked() ? 0xFFB8D49B : 0xFF8B8173);
            if (entry.unlocked()) {
                context.drawText(textRenderer, Text.literal("✦"), nodeX + 5, nodeY + 3, 0xFF263B28, false);
            } else {
                context.drawText(textRenderer, Text.literal("?"), nodeX + 5, nodeY + 3, 0xFF302A24, false);
            }

            // Give every seal a compact caption; locked research remains concealed.
            Text nodeLabel = entry.unlocked()
                    ? Text.translatable(entry.titleKey())
                    : Text.literal("???");
            Text compactLabel = Text.literal(textRenderer.trimToWidth(nodeLabel.getString(), 46));
            context.drawCenteredTextWithShadow(textRenderer, compactLabel,
                    nodeX + 9, nodeY + 20,
                    entry.unlocked() ? 0xFF493323 : 0xFF766B5B);
        }
        context.drawText(textRenderer,
                Text.translatable("gui.thaumcraft_reborn.thaumonomicon.tree_hint"),
                x + 6, y + 176, 0xFF6A5036, false);
    }

    private void drawCategoryFilters(DrawContext context, int x, int y) {
        String[] keys = {"all", "basics", "alchemy", "artifice"};
        int[] widths = {27, 31, 31, 36};
        int cursor = x + 4;
        for (int i = 0; i < keys.length; i++) {
            boolean active = categoryFilter == i;
            context.fill(cursor, y + 3, cursor + widths[i], y + 17, 0xFF493222);
            context.fill(cursor + 1, y + 4, cursor + widths[i] - 1, y + 16, active ? 0xFF76513C : 0xFFB79A6C);
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("gui.thaumcraft_reborn.thaumonomicon.filter." + keys[i]),
                    cursor + widths[i] / 2, y + 6, active ? 0xFFFFE7A8 : 0xFF38291D);
            cursor += widths[i] + 1;
        }
    }

    private void drawTreeConnector(DrawContext context, int x1, int y1, int x2, int y2) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        for (int step = 0; step <= steps; step++) {
            int px = x1 + (steps == 0 ? 0 : dx * step / steps);
            int py = y1 + (steps == 0 ? 0 : dy * step / steps);
            context.fill(px - 1, py - 1, px + 2, py + 2, 0xFF9A784B);
        }
    }

    private void drawAspectList(DrawContext context, int x, int y) {
        List<AspectEntry> discovered = aspects.stream().filter(AspectEntry::discovered).toList();
        if (discovered.isEmpty()) {
            context.drawText(textRenderer, Text.translatable("gui.thaumcraft_reborn.thaumonomicon.no_aspects")
                    .formatted(Formatting.DARK_GRAY), x + 7, y + 12, 0xFF443322, false);
            return;
        }
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int index = scrollOffset + row;
            if (index >= discovered.size()) break;
            AspectEntry entry = discovered.get(index);
            int rowY = y + 6 + row * 24;
            if (index == selectedIndex) context.fill(x + 4, rowY - 3, x + 129, rowY + 17, 0x88724A35);
            context.fill(x + 8, rowY, x + 20, rowY + 12, 0xFF493222);
            context.fill(x + 10, rowY + 2, x + 18, rowY + 10, 0xFF000000 | entry.color());
            context.drawText(textRenderer, Text.translatable(entry.translationKey()), x + 25, rowY + 2,
                    0xFF30251C, false);
        }
        drawScrollHint(context, x, y, discovered.size());
    }

    private void drawScrollHint(DrawContext context, int x, int y, int size) {
        if (size > VISIBLE_ROWS) {
            context.drawText(textRenderer, Text.literal((scrollOffset + 1) + "-" +
                    Math.min(size, scrollOffset + VISIBLE_ROWS) + "/" + size),
                    x + 7, y + 154, 0xFF6A5036, false);
        }
    }

    private void drawDetails(DrawContext context, int x, int y, int right) {
        if (selectedTab == 0) {
            if (research.isEmpty()) return;
            List<ResearchEntry> visible = visibleResearch();
            if (visible.isEmpty()) return;
            ResearchEntry entry = visible.get(selectedIndex);
            boolean unlocked = entry.unlocked();
            context.drawText(textRenderer, Text.translatable(unlocked ? entry.titleKey()
                    : "gui.thaumcraft_reborn.thaumonomicon.locked")
                    .formatted(Formatting.DARK_PURPLE, Formatting.BOLD), x, y, 0xFF38243E, false);
            context.fill(x, y + 15, right, y + 16, 0xFF9A784B);
            Text status = Text.translatable(unlocked
                    ? "gui.thaumcraft_reborn.thaumonomicon.unlocked"
                    : "gui.thaumcraft_reborn.thaumonomicon.not_unlocked");
            context.drawText(textRenderer, status, x, y + 23,
                    unlocked ? 0xFF28613E : 0xFF725D43, false);
            if (unlocked) {
                drawWrapped(context, Text.translatable(entry.descriptionKey()), x, y + 42,
                        right - x, 0xFF3D3023);
                context.drawText(textRenderer, Text.translatable("gui.thaumcraft_reborn.thaumonomicon.category",
                        Text.translatable("gui.thaumcraft_reborn.category." + entry.category())),
                        x, y + 126, 0xFF705337, false);
            } else {
                drawWrapped(context, Text.translatable("gui.thaumcraft_reborn.thaumonomicon.requirement"),
                        x, y + 42, right - x, 0xFF6B5945);
            }
        } else {
            List<AspectEntry> discovered = aspects.stream().filter(AspectEntry::discovered).toList();
            if (discovered.isEmpty()) return;
            AspectEntry entry = discovered.get(Math.min(selectedIndex, discovered.size() - 1));
            context.fill(x, y, x + 24, y + 24, 0xFF493222);
            context.fill(x + 3, y + 3, x + 21, y + 21, 0xFF000000 | entry.color());
            context.drawText(textRenderer, Text.translatable(entry.translationKey())
                    .formatted(Formatting.DARK_PURPLE, Formatting.BOLD), x + 32, y + 7, 0xFF38243E, false);
            context.fill(x, y + 31, right, y + 32, 0xFF9A784B);
            context.drawText(textRenderer, Text.translatable(entry.primal()
                    ? "gui.thaumcraft_reborn.thaumonomicon.primal"
                    : "gui.thaumcraft_reborn.thaumonomicon.compound"),
                    x, y + 42, 0xFF705337, false);

            if (!entry.firstComponentKey().isEmpty() && !entry.secondComponentKey().isEmpty()) {
                context.drawText(textRenderer,
                        Text.translatable("gui.thaumcraft_reborn.thaumonomicon.composition"),
                        x, y + 62, 0xFF493323, false);
                drawComponent(context, entry.firstComponentKey(), x, y + 79);
                context.drawText(textRenderer, Text.literal("+").formatted(Formatting.BOLD),
                        x + 7, y + 101, 0xFF493323, false);
                drawComponent(context, entry.secondComponentKey(), x, y + 117);
                context.drawText(textRenderer,
                        Text.translatable("gui.thaumcraft_reborn.thaumonomicon.composition_result"),
                        x + 86, y + 92, 0xFF705337, false);
                context.fill(x + 88, y + 109, x + 106, y + 127, 0xFF493222);
                context.fill(x + 91, y + 112, x + 103, y + 124, 0xFF000000 | entry.color());
            } else {
                drawWrapped(context, Text.translatable("gui.thaumcraft_reborn.thaumonomicon.primal_hint"),
                        x, y + 66, right - x, 0xFF3D3023);
            }
            drawWrapped(context, Text.translatable("gui.thaumcraft_reborn.thaumonomicon.aspect_hint"),
                    x, y + 145, right - x, 0xFF3D3023);
        }
    }

    private void drawComponent(DrawContext context, String translationKey, int x, int y) {
        AspectEntry component = aspects.stream()
                .filter(aspect -> aspect.translationKey().equals(translationKey))
                .findFirst().orElse(null);
        int color = component == null ? 0xFF777777 : component.color();
        context.fill(x, y, x + 18, y + 18, 0xFF493222);
        context.fill(x + 3, y + 3, x + 15, y + 15, 0xFF000000 | color);
        Text label = Text.translatable(translationKey);
        context.drawText(textRenderer, label, x + 24, y + 5, 0xFF30251C, false);
    }

    private void drawWrapped(DrawContext context, Text text, int x, int y, int maxWidth, int color) {
        for (var line : textRenderer.wrapLines(text, maxWidth)) {
            context.drawText(textRenderer, line, x, y, color, false);
            y += 11;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (mouseY >= top + 39 && mouseY < top + 59) {
            if (mouseX >= left + 12 && mouseX < left + 116) {
                selectedTab = 0; selectedIndex = 0; scrollOffset = 0; return true;
            }
            if (mouseX >= left + 121 && mouseX < left + 225) {
                selectedTab = 1; selectedIndex = 0; scrollOffset = 0; return true;
            }
        }
        if (mouseX >= left + 12 && mouseX < left + 145 &&
                mouseY >= top + 64 && mouseY < top + PANEL_HEIGHT - 13) {
            if (selectedTab == 0) {
                int treeX = left + 12;
                int treeY = top + 64;
                if (mouseY < treeY + 20) {
                    int cursor = treeX + 4;
                    int[] widths = {27, 31, 31, 36};
                    for (int filter = 0; filter < widths.length; filter++) {
                        if (mouseX >= cursor && mouseX < cursor + widths[filter]) {
                            categoryFilter = filter;
                            selectedIndex = 0;
                            clampSelection();
                            return true;
                        }
                        cursor += widths[filter] + 1;
                    }
                    return true;
                }
                List<ResearchEntry> visible = visibleResearch();
                for (int index = 0; index < visible.size(); index++) {
                    ResearchEntry entry = visible.get(index);
                    int nodeX = treeX + 12 + entry.gridX() * 49;
                    int nodeY = treeY + 20 + 7 + entry.gridY() * 42;
                    if (mouseX >= nodeX - 4 && mouseX <= nodeX + 22
                            && mouseY >= nodeY - 4 && mouseY <= nodeY + 22) {
                        selectedIndex = index;
                        clampSelection();
                        return true;
                    }
                }
            } else {
                int row = (int) ((mouseY - (top + 70)) / 24);
                if (row >= 0 && row < VISIBLE_ROWS) {
                    selectedIndex = scrollOffset + row;
                    clampSelection();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        if (selectedTab == 1 && mouseX >= left + 12 && mouseX < left + 145 &&
                mouseY >= top + 64 && mouseY < top + PANEL_HEIGHT - 13) {
            scrollOffset -= (int) Math.signum(amount);
            clampSelection();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }
}
