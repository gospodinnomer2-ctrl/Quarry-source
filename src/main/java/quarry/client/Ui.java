package quarry.client;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

@Environment(EnvType.CLIENT)
public class Ui {
   public static final int PANEL = -266726896;
   public static final int PANEL_BORDER = -12899549;
   public static final int SIDE = -15594486;
   public static final int CARD = -14411500;
   public static final int CARD_HOV = -13754342;
   public static final int CARD_BORDER = -13162207;
   public static final int TEXT = -594716;
   public static final int DIM = -5202544;
   public static final int OFF = -7505040;
   public static final int TRACK = -12965085;
   public static final int PILL = -14937071;
   public static final int HUD_BG = -1071967728;
   public static float GA = 1.0F;
   private static final Identifier FONT = Identifier.of("quarry_client", "ui");
   private static final Identifier FONT_BOLD = Identifier.of("quarry_client", "ui_bold");
   public static final Map<String, String[]> ICONS = Map.of(
      "layers",
      new String[]{"...##...", "..####..", ".######.", "........", ".######.", "........", ".######.", "........"},
      "spark",
      new String[]{"...#....", "...#....", "..###...", "#######.", "..###...", "...#....", "...#....", "........"},
      "search",
      new String[]{"..###...", ".#...#..", ".#...#..", ".#...#..", "..###...", "....##..", ".....##.", "......#."},
      "gear",
      new String[]{"..#..#..", ".######.", ".##..##.", "##....##", "##....##", ".##..##.", ".######.", "..#..#.."},
      "drop",
      new String[]{"...#....", "..###...", ".#####..", ".#####..", "#######.", "#######.", ".#####..", "..###..."},
      "flake",
      new String[]{"#..#..#.", ".#.#.#..", "..###...", "#######.", "..###...", ".#.#.#..", "#..#..#.", "........"}
   );

   public static int fade(int col) {
      if (GA >= 0.999F) {
         return col;
      } else {
         int a = (int)((float)(col >>> 24 & 0xFF) * Math.max(0.0F, GA));
         return a << 24 | col & 16777215;
      }
   }

   public static void fill(DrawContext c, int x1, int y1, int x2, int y2, int col) {
      col = fade(col);
      if (col >>> 24 != 0) {
         c.fill(x1, y1, x2, y2, col);
      }
   }

   public static Text comp(String s, boolean bold) {
      return Text.literal(s).fillStyle(Style.EMPTY.withFont(bold ? FONT_BOLD : FONT));
   }

   public static void draw(DrawContext c, TextRenderer f, String s, int x, int y, int col, boolean shadow) {
      col = fade(col);
      if (col >>> 24 >= 5) {
         c.drawText(f, comp(s, false), x, y, col, shadow);
      }
   }

   public static int w(TextRenderer f, String s) {
      return f.getWidth(comp(s, false));
   }

   public static int width(TextRenderer f, String s, boolean bold) {
      return f.getWidth(comp(s, bold));
   }

   public static String trim(TextRenderer f, String s, int maxW) {
      if (w(f, s) <= maxW) {
         return s;
      } else {
         int n = s.length();

         while (n > 0 && w(f, s.substring(0, n) + "\u2026") > maxW) {
            n--;
         }

         return s.substring(0, n) + "\u2026";
      }
   }

   public static void text(DrawContext c, TextRenderer f, String s, int x, int y, int col, float scale, boolean bold, boolean shadow) {
      col = fade(col);
      if (col >>> 24 >= 5) {
         c.getMatrices().push();
         c.getMatrices().translate((float)x, (float)y, 0.0F);
         c.getMatrices().scale(scale, scale, 1.0F);
         c.drawText(f, comp(s, bold), 0, 0, col, shadow);
         c.getMatrices().pop();
      }
   }

   public static void rrect(DrawContext c, int x, int y, int w, int h, int r, int col) {
      col = fade(col);
      if (col >>> 24 != 0 && w > 0 && h > 0) {
         int k = (int)Math.max(1L, Math.round(MinecraftClient.getInstance().getWindow().getScaleFactor()));
         if (k > 1) {
            c.getMatrices().push();
            c.getMatrices().scale(1.0F / (float)k, 1.0F / (float)k, 1.0F);
            rr(c, x * k, y * k, w * k, h * k, r * k, col);
            c.getMatrices().pop();
         } else {
            rr(c, x, y, w, h, r, col);
         }
      }
   }

   public static void rrectLow(DrawContext c, int x, int y, int w, int h, int r, int col) {
      col = fade(col);
      if (col >>> 24 != 0 && w > 0 && h > 0) {
         rr(c, x, y, w, h, r, col);
      }
   }

   private static void rr(DrawContext c, int x, int y, int w, int h, int r, int col) {
      r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
      c.fill(x, y + r, x + w, y + h - r, col);
      int a0 = col >>> 24 & 0xFF;

      for (int i = 0; i < r; i++) {
         double dy = (double)r - ((double)i + 0.5);
         double inset = (double)r - Math.sqrt(Math.max(0.0, (double)(r * r) - dy * dy));
         int whole = (int)Math.ceil(inset);
         c.fill(x + whole, y + i, x + w - whole, y + i + 1, col);
         c.fill(x + whole, y + h - 1 - i, x + w - whole, y + h - i, col);
         if (whole > 0) {
            int ac = col & 16777215 | (int)((double)a0 * ((double)whole - inset)) << 24;
            c.fill(x + whole - 1, y + i, x + whole, y + i + 1, ac);
            c.fill(x + w - whole, y + i, x + w - whole + 1, y + i + 1, ac);
            c.fill(x + whole - 1, y + h - 1 - i, x + whole, y + h - i, ac);
            c.fill(x + w - whole, y + h - 1 - i, x + w - whole + 1, y + h - i, ac);
         }
      }
   }

   public static void panel(DrawContext c, int x, int y, int w, int h, int r, int fill, int border) {
      rrect(c, x, y, w, h, r, border);
      rrect(c, x + 1, y + 1, w - 2, h - 2, r - 1, fill);
   }

   public static void shadow(DrawContext c, int x, int y, int w, int h, int r) {
      for (int k = 9; k >= 1; k--) {
         int a = (int)(26.0 * (1.0 - (double)k / 10.0));
         rrectLow(c, x - k, y - k + 3, w + 2 * k, h + 2 * k, r + k, a << 24);
      }
   }

   public static void icon(DrawContext c, String name, int x, int y, int s, int col) {
      String[] m = ICONS.get(name);
      if (m != null) {
         for (int r = 0; r < m.length; r++) {
            for (int k = 0; k < m[r].length(); k++) {
               if (m[r].charAt(k) == '#') {
                  fill(c, x + k * s, y + r * s, x + k * s + s, y + r * s + s, col);
               }
            }
         }
      }
   }

   public static void glyph(DrawContext c, String name, int x, int y, int size, int col) {
      int k = (int)Math.max(1L, Math.round(MinecraftClient.getInstance().getWindow().getScaleFactor()));
      int p = size * k;
      int[] a = Glyphs.sample(name, p);
      if (a != null) {
         int ca = col >>> 24 & 0xFF;
         c.getMatrices().push();
         c.getMatrices().scale(1.0F / (float)k, 1.0F / (float)k, 1.0F);

         for (int py = 0; py < p; py++) {
            int px = 0;

            while (px < p) {
               int v = a[py * p + px];
               if (v == 0) {
                  px++;
               } else {
                  int e = px;

                  while (e < p && a[py * p + e] == v) {
                     e++;
                  }

                  int al = Math.round((float)(ca * v) / 15.0F);
                  fill(c, x * k + px, y * k + py, x * k + e, y * k + py + 1, al << 24 | col & 16777215);
                  px = e;
               }
            }
         }

         c.getMatrices().pop();
      }
   }


   public static void glassPanel(DrawContext c, int x, int y, int w, int h, int r) {
      rrect(c, x, y, w, h, r, 0x6699D9F2);
      rrect(c, x + 1, y + 1, w - 2, h - 2, Math.max(1, r - 1), 0x2AE8F7FF);
      rrect(c, x + 2, y + 2, w - 4, h - 4, Math.max(1, r - 2), 0x24132338);
      if (w > 10 && h > 8) {
         c.fillGradient(x + 3, y + 2, x + w - 3, y + Math.max(4, h / 2), fade(0x28FFFFFF), fade(0x08DDF5FF));
         c.fillGradient(x + 3, y + h / 2, x + w - 3, y + h - 2, fade(0x04102030), fade(0x1878C6E8));
         rrect(c, x + 4, y + 1, Math.max(1, w - 8), 1, 1, 0x88FFFFFF);
         rrect(c, x + 2, y + 3, 1, Math.max(1, h - 6), 1, 0x55FFFFFF);
         rrect(c, x + w - 3, y + 3, 1, Math.max(1, h - 6), 1, 0x3594DDF5);
         rrect(c, x + 4, y + h - 2, Math.max(1, w - 8), 1, 1, 0x559EDBFF);
      }
   }

   public static void glassText(DrawContext c, TextRenderer f, String s, int x, int y, boolean bold, float scale) {
      if (s == null || s.isEmpty()) return;
      c.getMatrices().push();
      c.getMatrices().translate((float)x, (float)y, 0.0F);
      c.getMatrices().scale(scale, scale, 1.0F);
      int total = s.length();
      int at = 0;
      for (int i = 0; i < total; i++) {
         String ch = s.substring(i, i + 1);
         float t = total <= 1 ? 0.5F : (float)i / (float)(total - 1);
         // Smooth, translucent ice-blue gradient: bright enough for readability without a hard shadow.
         t = t * t * (3.0F - 2.0F * t);
         int color = fade(lerp(0xEAFBFFFF, 0xD0C9E9FF, t));
         if ((color >>> 24) >= 5) c.drawText(f, comp(ch, bold), at, 0, color, false);
         at += f.getWidth(comp(ch, bold));
      }
      c.getMatrices().pop();
   }

   public static int lerp(int a, int b, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      int out = 0;

      for (int s = 24; s >= 0; s -= 8) {
         int ca = a >> s & 0xFF;
         int cb = b >> s & 0xFF;
         out |= ((int)((float)ca + (float)(cb - ca) * t) & 0xFF) << s;
      }

      return out;
   }
}
