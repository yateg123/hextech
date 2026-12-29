package com.hextech.client;

/** 同一套逻辑坐标用于绘制、悬停和点选，可在无图形环境中测试。 */
public record CardLayout(int left, int top, int width, int height, int gap, int count) {
    public static CardLayout fit(int screenWidth, int screenHeight, int count) {
        if (count < 1 || count > 3) throw new IllegalArgumentException("Invalid card count");
        boolean compact = screenWidth < 452;
        int gap = compact ? 6 : Math.max(12, screenWidth / 40);
        // 427 × 240 时保留原来的三个 133 × 170 卡位，候选减少只收拢位置。
        int available = Math.max(1, (screenWidth - (compact ? 16 : 4 * gap) - 2 * gap) / 3);
        int h = Math.max(1, Math.min(Math.round(available * 1.77f), Math.round(screenHeight * 170f / 240)));
        int w = Math.min(available, Math.round(h * .81f));
        return new CardLayout((screenWidth - count * w - (count - 1) * gap) / 2,
                Math.max(38, (screenHeight - h) / 2), w, h, gap, count);
    }

    public int x(int i) {
        return left + i * (width + gap);
    }

    public int indexAt(double mx, double my) {
        if (my < top || my >= top + height) return -1;
        for (int i = 0; i < count; i++) {
            if (mx >= x(i) && mx < x(i) + width) return i;
        }
        return -1;
    }
}
