package codechicken.lib.gui;

final class TooltipLayout {
    private TooltipLayout() {}

    static int top(int mouseY, int contentHeight, int screenHeight) {
        // For an oversized tooltip, preserve the title and let the viewport clip the bottom.
        return Math.max(6, Math.min(mouseY, screenHeight - contentHeight - 6));
    }
}
