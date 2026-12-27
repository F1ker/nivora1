package dev.nivora.ui;

import net.minecraft.client.gui.DrawContext;

/** Знак Nivora: кристалл-снежинка 11x11. */
public final class Logo {
    private static final String[] MAP = {
        ".....#.....", "...#.#.#...", "....###....", ".#...#...#.", "..#.###.#..",
        "###########", "..#.###.#..", ".#...#...#.", "....###....", "...#.#.#...", ".....#....."
    };

    public static void draw(DrawContext ctx, int x, int y, int color) {
        for (int row = 0; row < MAP.length; row++)
            for (int col = 0; col < MAP[row].length(); col++)
                if (MAP[row].charAt(col) == '#')
                    ctx.fill(x + col, y + row, x + col + 1, y + row + 1, color);
    }
}
