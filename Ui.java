import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.function.IntFunction;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/** Colours, fonts and the small reusable pieces every screen is built from. */
public final class Ui {
    private Ui() {}

    // ------------------------------------------------------------------ colours (same as the canvas design)
    // Brand colours. Navy and yellow get softer, less saturated versions in dark mode (set by setDark()).
    public static final Color BLUE = new Color(0x1F57C3), BLUE2 = new Color(0x2F6FE0);
    public static Color NAVY, NAVY_DARK, YELLOW, LIGHT_TEXT;

    // Theme colours: set by setDark(). Names describe the role in light mode.
    public static Color WHITE, STRIPE, LINE, GRID, INK, SUB, PLACEHOLDER, CREAM, SKY, BUTTER, SUN, DISABLED, DISABLED_TEXT,
            OK, OK_BG, RED, RED_BG, HEAD, ACCENT, LINK, SKY_TEXT, BUTTER_TEXT, SUN_TEXT, HOVER_ROW, HOVER_SURFACE, SELECT_ROW, SHADOW, TOGGLE_ON, TOGGLE_TEXT, NAVY_CARD, NAVY_CHIP;
    private static boolean dark;

    static { setDark(false); }

    public static boolean isDark() { return dark; }

    /**
     * Light = cream page, white cards, navy text.
     * Dark  = charcoal page and cards (not blue), white text, yellow highlights; navy stays for
     *         the sidebar, table headers and the navy summary cards so the scheme still reads FinTrack.
     */
    public static void setDark(boolean on) {
        dark = on;
        if (!on) {
            NAVY = new Color(0x0B2A6F); NAVY_DARK = new Color(0x081F55); YELLOW = new Color(0xFFC928); LIGHT_TEXT = new Color(0xBFD2FF);
            WHITE = Color.WHITE; STRIPE = new Color(0xF5F8FF); LINE = new Color(0xD9E2F5); GRID = new Color(0xEEF2FB);
            INK = new Color(0x14213D); SUB = new Color(0x4A5A82); PLACEHOLDER = new Color(0x8A96B5); CREAM = new Color(0xFFFBEA);
            SKY = new Color(0xE3EDFF); BUTTER = new Color(0xFFF3BF); SUN = new Color(0xFFE585);
            DISABLED = new Color(0xE4E8F1); DISABLED_TEXT = new Color(0x5E6780);
            OK = new Color(0x167A3A); OK_BG = new Color(0xE3F4E8); RED = new Color(0xC62828); RED_BG = new Color(0xFDECEC);
            HEAD = NAVY; ACCENT = NAVY; LINK = BLUE; SKY_TEXT = NAVY; BUTTER_TEXT = NAVY; SUN_TEXT = INK;
            HOVER_ROW = new Color(0xE6EEFF); HOVER_SURFACE = new Color(0xEAF1FF); SELECT_ROW = new Color(0xFFE9A8);
            SHADOW = new Color(11, 42, 111); TOGGLE_ON = NAVY; TOGGLE_TEXT = Color.WHITE;
            NAVY_CARD = NAVY; NAVY_CHIP = new Color(0x1C3E8A);
        } else {
            // Easy on the eyes: low-contrast grey-slate surfaces, off-white (not pure white) text,
            // a muted gold instead of bright yellow, and a desaturated navy.
            NAVY = new Color(0x1C2840); NAVY_DARK = new Color(0x161F33); YELLOW = new Color(0xD9B95E); LIGHT_TEXT = new Color(0xA9B6CF);
            WHITE = new Color(0x1F242D); STRIPE = new Color(0x232933); LINE = new Color(0x313844); GRID = new Color(0x2A303B);
            INK = new Color(0xD3D8E0); SUB = new Color(0x939BA9); PLACEHOLDER = new Color(0x687080); CREAM = new Color(0x171A20);
            SKY = new Color(0x283349); BUTTER = new Color(0x363122); SUN = new Color(0x3E3622);
            DISABLED = new Color(0x2C323D); DISABLED_TEXT = new Color(0x7F8796);
            OK = new Color(0x7CC496); OK_BG = new Color(0x1E3127); RED = new Color(0xE58C8C); RED_BG = new Color(0x3A2224);
            HEAD = new Color(0xDDE1E8); ACCENT = YELLOW; LINK = new Color(0xA9BEE6); SKY_TEXT = new Color(0xB3C2DE); BUTTER_TEXT = YELLOW;
            SUN_TEXT = new Color(0xE2CB8A);
            HOVER_ROW = new Color(0x2B3445); HOVER_SURFACE = new Color(0x272D38); SELECT_ROW = new Color(0x433A22);
            SHADOW = new Color(0, 0, 0);
            TOGGLE_ON = YELLOW; TOGGLE_TEXT = new Color(0x1A1D23);
            NAVY_CARD = new Color(0x263552); NAVY_CHIP = new Color(0x32426A);
        }
        UIManager.put("ToolTip.background", dark ? new Color(0x2A303B) : new Color(0xFFFBEA));
        UIManager.put("ToolTip.foreground", INK);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(LINE));
        UIManager.put("OptionPane.background", WHITE);
        UIManager.put("Panel.background", WHITE);
        UIManager.put("OptionPane.messageForeground", INK);
        UIManager.put("ComboBox.selectionBackground", SKY);
        UIManager.put("ComboBox.selectionForeground", SKY_TEXT);
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.foreground", INK);
        UIManager.put("List.background", WHITE);
        UIManager.put("List.foreground", INK);
        UIManager.put("ScrollBar.thumb", dark ? new Color(0x404856) : new Color(0xC9D4EC));
        UIManager.put("ScrollBar.track", WHITE);
        UIManager.put("Viewport.background", WHITE);
        UIManager.put("Button.background", WHITE);
        UIManager.put("Button.foreground", INK);
        UIManager.put("CheckBox.foreground", SUB);
        UIManager.put("FileChooser.background", WHITE);
    }

    // ------------------------------------------------------------------ fonts
    // Inter (body) and Plus Jakarta Sans (headings) ship in resources/fonts (SIL Open Font License),
    // so the app looks the same on every computer. Falls back to system fonts if they are missing.
    private static final boolean BUNDLED = loadBundledFonts();
    public static final String FAMILY = pickFamily("Inter", "Segoe UI", "Helvetica Neue", "Arial");
    public static final String DISPLAY = pickFamily("Plus Jakarta Sans", FAMILY);

    private static boolean loadBundledFonts() {
        boolean any = false;
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        for (String n : new String[]{"Inter-Regular.ttf", "Inter-Bold.ttf", "PlusJakartaSans-Regular.ttf",
                "PlusJakartaSans-Bold.ttf", "PlusJakartaSans-ExtraBold.ttf"}) {
            try {
                java.io.InputStream in = Ui.class.getResourceAsStream("/fonts/" + n);
                if (in == null) {
                    File f = new File(new File(new File(Db.HOME, "resources"), "fonts"), n);
                    if (!f.exists()) continue;
                    in = new java.io.FileInputStream(f);
                }
                try (java.io.InputStream s = in) { any |= ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, s)); }
            } catch (Exception ignored) { }
        }
        return any;
    }

    private static String pickFamily(String... want) {
        java.util.Set<String> have = new java.util.HashSet<>(java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String w : want) if (have.contains(w)) return w;
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) { return new Font(FAMILY, style, Math.round(size)); }
    /** Heading font (Plus Jakarta Sans). */
    public static Font display(int style, float size) { return new Font(DISPLAY, style, Math.round(size)); }
    public static final Font F_BODY = font(Font.PLAIN, 14), F_SMALL = font(Font.PLAIN, 12), F_BOLD = font(Font.BOLD, 14),
            F_LABEL = font(Font.BOLD, 12), F_H2 = display(Font.BOLD, 19), F_H1 = display(Font.BOLD, 28), F_BIG = display(Font.BOLD, 30);

    // ------------------------------------------------------------------ images
    private static final java.util.Map<String, BufferedImage> IMAGES = new java.util.HashMap<>();

    public static BufferedImage image(String name) {
        return IMAGES.computeIfAbsent(name, n -> {
            try {
                java.net.URL u = Ui.class.getResource("/" + n);
                if (u != null) return ImageIO.read(u);
                File f = new File(new File(Db.HOME, "resources"), n);
                return f.exists() ? ImageIO.read(f) : null;
            } catch (Exception e) {
                return null;
            }
        });
    }

    public static ImageIcon icon(String name, int width) {
        BufferedImage img = image(name);
        if (img == null) return null;
        int h = Math.round(img.getHeight() * (width / (float) img.getWidth()));
        return new ImageIcon(img.getScaledInstance(width, h, Image.SCALE_SMOOTH));
    }

    /** Draws an image so it covers the whole area (like CSS background-size: cover). */
    private static final java.util.Map<String, BufferedImage> COVERS = new java.util.HashMap<>();

    /**
     * Draws img so it covers w x h (cropping the overflow). The picture is scaled ONCE per window size,
     * in high quality and at the screen's real pixel density (125% / 150% Windows scaling), then cached:
     * every later repaint is a plain 1:1 copy, so it stays sharp and costs almost nothing during animations.
     */
    public static void drawCover(Graphics2D g, BufferedImage img, int w, int h) {
        if (img == null || w <= 0 || h <= 0) return;
        double sc = Math.max(1, g.getTransform().getScaleX());
        int pw = (int) Math.ceil(w * sc), ph = (int) Math.ceil(h * sc);
        String key = System.identityHashCode(img) + ":" + pw + "x" + ph;
        BufferedImage c = COVERS.get(key);
        if (c == null) {
            if (COVERS.size() > 8) COVERS.clear();
            c = cover(img, pw, ph);
            COVERS.put(key, c);
        }
        g.drawImage(c, 0, 0, w, h, null);
    }

    /** Crops and scales img to exactly pw x ph pixels, halving step by step so downscaling stays smooth. */
    static BufferedImage cover(BufferedImage img, int pw, int ph) {
        double s = Math.max(pw / (double) img.getWidth(), ph / (double) img.getHeight());
        int cw = (int) Math.round(pw / s), ch = (int) Math.round(ph / s);
        int cx = Math.max(0, (img.getWidth() - cw) / 2), cy = Math.max(0, (img.getHeight() - ch) / 2);
        BufferedImage cur = img.getSubimage(cx, cy, Math.min(cw, img.getWidth() - cx), Math.min(ch, img.getHeight() - cy));
        int type = img.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        while (cur.getWidth() / 2 >= pw && cur.getHeight() / 2 >= ph) {
            cur = scaleTo(cur, cur.getWidth() / 2, cur.getHeight() / 2, type);
        }
        return scaleTo(cur, pw, ph, type);
    }

    private static BufferedImage scaleTo(BufferedImage src, int w, int h, int type) {
        BufferedImage out = new BufferedImage(Math.max(1, w), Math.max(1, h), type);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, out.getWidth(), out.getHeight(), null);
        g.dispose();
        return out;
    }

    /** The system's own text smoothing (ClearType on Windows), so custom-drawn text is as sharp as normal labels. */
    private static final java.util.Map<?, ?> TEXT_HINTS =
            (java.util.Map<?, ?>) Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (TEXT_HINTS != null) g2.addRenderingHints(TEXT_HINTS);
        else g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    // ------------------------------------------------------------------ profile pictures
    private static final java.util.Map<String, BufferedImage> AVATARS = new java.util.HashMap<>();

    /**
     * Draws a rounded-square avatar: the user's photo if they have one, otherwise their initials on a gradient.
     * The photo is shrunk once to the exact pixel size (sharp on scaled screens) with smooth rounded edges.
     */
    public static void paintAvatar(Graphics2D g2, BufferedImage photo, String initials, int x, int y, int size, int arc,
                                   Color from, Color to, Color text) {
        if (photo != null) {
            double sc = Math.max(1, g2.getTransform().getScaleX());
            int px = (int) Math.ceil(size * sc);
            String key = System.identityHashCode(photo) + ":" + px + ":" + arc;
            BufferedImage a = AVATARS.get(key);
            if (a == null) {
                if (AVATARS.size() > 24) AVATARS.clear();
                BufferedImage sq = cover(photo, px, px);
                a = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
                Graphics2D ig = a.createGraphics();
                ig.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ig.setColor(Color.WHITE);
                float r = (float) (arc * sc);
                ig.fill(new RoundRectangle2D.Float(0, 0, px, px, r, r));
                ig.setComposite(AlphaComposite.SrcIn);
                ig.drawImage(sq, 0, 0, null);
                ig.dispose();
                AVATARS.put(key, a);
            }
            g2.drawImage(a, x, y, size, size, null);
            return;
        }
        g2.setPaint(new GradientPaint(x, y, from, x + size, y + size, to));
        g2.fill(new RoundRectangle2D.Float(x, y, size, size, arc, arc));
        g2.setFont(font(Font.BOLD, Math.max(11, size * 0.36f)));
        g2.setColor(text);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initials, x + (size - fm.stringWidth(initials)) / 2f, y + (size - fm.getHeight()) / 2f + fm.getAscent());
    }

    /** Reads a picture file, crops it to the centre square and shrinks it to 256 x 256 PNG bytes for the database. */
    public static byte[] avatarBytes(File f) throws java.io.IOException {
        if (f.length() > 10L * 1024 * 1024) throw new java.io.IOException("That picture is larger than 10 MB.");
        BufferedImage img = ImageIO.read(f);
        if (img == null) throw new java.io.IOException("That file isn't a picture FinTrack can read (use PNG or JPG).");
        BufferedImage rgb = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = rgb.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        BufferedImage sq = cover(rgb, 256, 256);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        ImageIO.write(sq, "png", out);
        return out.toByteArray();
    }

    // ------------------------------------------------------------------ rounded card with a soft navy shadow
    public static class Card extends JPanel {
        private final Color bg;
        private final int radius;
        private final boolean shadow;
        private Color border;

        public Card(Color bg, int radius, boolean shadow) {
            this.bg = NAVY.equals(bg) ? NAVY_CARD : bg;   // navy cards get the theme's navy
            this.radius = radius; this.shadow = shadow;
            setOpaque(false);
            int s = shadow ? 10 : 0;
            setBorder(new EmptyBorder(22, 22 + s / 2, 22 + s, 22 + s / 2));
        }

        public Card(Color bg) { this(bg, 26, true); }
        public Card() { this(WHITE); }
        public Card border(Color c) { border = c; return this; }
        private boolean lift;
        /** The card glows and its shadow deepens while the mouse is over it. */
        public Card lift() { lift = true; Hover.enable(this); return this; }
        public Card pad(int t, int l, int b, int r) {
            int s = shadow ? 10 : 0;
            setBorder(new EmptyBorder(t, l + s / 2, b + s, r + s / 2));
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int s = shadow ? 10 : 0, w = getWidth() - s, h = getHeight() - s;
            int x = s / 2;
            float t = lift ? Hover.amount(this) : 0f;
            if (shadow) {   // 3 soft layers (was 8): same look, far less drawing per repaint
                for (int i = 0; i < 3; i++) {
                    g2.setColor(new Color(SHADOW.getRed(), SHADOW.getGreen(), SHADOW.getBlue(), Math.min(255, (dark ? 26 : 12) + i * 3 + Math.round(t * (dark ? 12 : 8)))));
                    g2.fill(new RoundRectangle2D.Float(x - 4 + i * 1.4f, 4 + i * 2.4f + t * 2, w + 8 - i * 2.8f, h - i * 1.6f, radius + 6, radius + 6));
                }
            }
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(x, 0, w, h, radius, radius));
            // soft light from the top edge gives the card depth
            g2.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, dark ? 10 : 0), 0, Math.min(h, 120), new Color(255, 255, 255, 0)));
            g2.fill(new RoundRectangle2D.Float(x, 0, w, h, radius, radius));
            if (border != null || (dark && bg.equals(WHITE))) {
                g2.setColor(border != null ? border : LINE);
                g2.draw(new RoundRectangle2D.Float(x, 0, w - 1, h - 1, radius, radius));
            }
            if (t > 0) {
                Color ring = bg.equals(NAVY_CARD) ? YELLOW : dark ? YELLOW : BLUE2;
                g2.setStroke(new BasicStroke(1.6f));
                g2.setColor(new Color(ring.getRed(), ring.getGreen(), ring.getBlue(), Math.round(150 * t)));
                g2.draw(new RoundRectangle2D.Float(x + .8f, .8f, w - 2.6f, h - 2.6f, radius, radius));
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ pill button
    // ------------------------------------------------------------------ hover
    /**
     * One hover system for the whole app. Any component marked with {@link #enable} gets a
     * "hover amount" that fades from 0 to 1 in about 0.1 s while the mouse is over it (or over
     * anything inside it), so rows with labels inside still count as hovered.
     */
    public static final class Hover {
        private static final String ON = "ui.hover", AMT = "ui.hoverAmt", ABLE = "ui.hoverable";
        private static java.util.List<JComponent> current = new java.util.ArrayList<>();
        private static final java.util.Set<JComponent> fading = new java.util.LinkedHashSet<>();
        private static final Timer timer = new Timer(15, e -> step());
        private static boolean installed;

        private Hover() { }

        /** Marks c as hoverable and returns it. */
        public static <T extends JComponent> T enable(T c) {
            install();
            c.putClientProperty(ABLE, Boolean.TRUE);
            return c;
        }

        public static boolean is(Component c) {
            return c instanceof JComponent && Boolean.TRUE.equals(((JComponent) c).getClientProperty(ON));
        }

        /** 0 = not hovered, 1 = fully hovered (animated in between). */
        public static float amount(Component c) {
            if (!(c instanceof JComponent)) return 0f;
            Object o = ((JComponent) c).getClientProperty(AMT);
            return o instanceof Float ? (Float) o : 0f;
        }

        /** Fires r whenever c's hover state changes (e.g. to recolour a label). */
        public static void onChange(JComponent c, Runnable r) {
            enable(c);
            c.addPropertyChangeListener(ON, e -> r.run());
        }

        private static void install() {
            if (installed) return;
            installed = true;
            Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
                if (e instanceof java.awt.event.MouseEvent) SwingUtilities.invokeLater(() -> track((java.awt.event.MouseEvent) e));
            }, AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
        }

        private static void track(java.awt.event.MouseEvent e) {
            Component src = e.getComponent();
            if (src == null) return;
            Window w = src instanceof Window ? (Window) src : SwingUtilities.getWindowAncestor(src);
            java.util.List<JComponent> chain = new java.util.ArrayList<>();
            if (w != null && w.isShowing()) {
                Point p = SwingUtilities.convertPoint(src, e.getPoint(), w);
                boolean inside = e.getID() != java.awt.event.MouseEvent.MOUSE_EXITED || w.contains(p);
                Component deep = inside && w.contains(p) ? SwingUtilities.getDeepestComponentAt(w, p.x, p.y) : null;
                for (Component c = deep; c != null; c = c.getParent())
                    if (c instanceof JComponent && Boolean.TRUE.equals(((JComponent) c).getClientProperty(ABLE)) && c.isEnabled())
                        chain.add((JComponent) c);
            }
            for (JComponent c : current) if (!chain.contains(c)) set(c, false);
            for (JComponent c : chain) if (!current.contains(c)) set(c, true);
            current = chain;
        }

        private static void set(JComponent c, boolean on) {
            c.putClientProperty(ON, on);
            fading.add(c);
            if (!timer.isRunning()) timer.start();
        }

        private static void step() {
            for (java.util.Iterator<JComponent> it = fading.iterator(); it.hasNext(); ) {
                JComponent c = it.next();
                float target = is(c) ? 1f : 0f, a = amount(c);
                a = a < target ? Math.min(target, a + 0.16f) : Math.max(target, a - 0.16f);
                c.putClientProperty(AMT, a);
                c.repaint();
                if (a == target) it.remove();
            }
            if (fading.isEmpty()) timer.stop();
        }
    }

    /** Colour between a (t = 0) and b (t = 1). */
    public static Color mix(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }

    /** The hover colour for a button background. */
    static Color hoverOf(Color bg) {
        if (bg.equals(YELLOW)) return dark ? new Color(0xE6C877) : new Color(0xF5B700);
        if (bg.equals(NAVY)) return BLUE;
        if (bg.equals(BLUE)) return NAVY;
        if (bg.equals(WHITE)) return HOVER_SURFACE;
        if (bg.equals(SKY)) return dark ? new Color(0x2E3A52) : new Color(0xCFE0FF);
        if (bg.equals(RED)) return new Color(0xB3261E);
        return bg.darker();
    }

    /** Text button that turns navy and underlines itself on hover ("Open General Journal →"). */
    public static class Link extends JButton {
        private Color base;
        public Link(String text, Color color) {
            super(text);
            base = color;
            setFont(font(Font.BOLD, 13));
            setForeground(color);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(0, 0, 2, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Hover.enable(this);
        }
        @Override public void setForeground(Color c) { base = c; super.setForeground(c); }
        @Override protected void paintComponent(Graphics g) {
            float t = Hover.amount(this);
            Color c = mix(base, dark ? Color.WHITE : (base.equals(NAVY) ? BLUE : NAVY), t);
            super.setForeground(c);
            super.paintComponent(g);
            if (t > 0) {
                FontMetrics fm = g.getFontMetrics(getFont());
                String s = getText();
                int w = fm.stringWidth(s), x = getHorizontalAlignment() == LEFT || getHorizontalAlignment() == LEADING ? getInsets().left : (getWidth() - w) / 2;
                int y = Math.min(getHeight() - 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2 + 2);
                Graphics2D g2 = smooth(g);
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.round(255 * t)));
                g2.fillRect(x, y, Math.round(w * t), 2);
                g2.dispose();
            }
        }
    }

    /** A transparent row that gets a soft rounded highlight on hover; clickable if onClick != null. */
    public static class HoverRow extends JPanel {
        private final Color glow;
        public HoverRow(LayoutManager lm, Color glow, Runnable onClick) {
            super(lm);
            this.glow = glow;
            setOpaque(false);
            Hover.enable(this);
            if (onClick != null) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
                });
            }
        }
        @Override protected void paintComponent(Graphics g) {
            float t = Hover.amount(this);
            if (t > 0) {
                Graphics2D g2 = smooth(g);
                g2.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), Math.round(glow.getAlpha() * t)));
                g2.fillRoundRect(-8, 1, getWidth() + 16, getHeight() - 2, 16, 16);
                g2.dispose();
            }
            super.paintComponent(g);
        }
        @Override public boolean contains(int x, int y) { return x >= -8 && x < getWidth() + 8 && y >= 0 && y < getHeight(); }
    }

    /** Recolours any button's text on hover (for small text buttons like "Sign out"). */
    public static <T extends AbstractButton> T hoverText(T b, Color normal, Color hover) {
        b.setForeground(normal);
        Hover.onChange(b, () -> b.setForeground(Hover.is(b) ? hover : normal));
        return b;
    }

    /** Round light / dark switch: a moon in light mode, a yellow sun in dark mode. */
    public static class ThemeButton extends JButton {
        public ThemeButton(Runnable toggle) {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(44, 44));
            String tip = dark ? "Switch to light mode" : "Switch to dark mode";
            setToolTipText(tip);
            getAccessibleContext().setAccessibleName(tip);
            addActionListener(e -> toggle.run());
            Hover.enable(this);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            float t = Hover.amount(this);
            int d = Math.min(getWidth(), getHeight()) - 2, x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;
            g2.setColor(dark ? mix(new Color(0x1F242D), new Color(0x272D38), t) : mix(Color.WHITE, new Color(0xEAF1FF), t));
            g2.fillOval(x, y, d, d);
            g2.setColor(dark ? mix(new Color(0x313844), YELLOW, t) : mix(LINE, BLUE, t));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawOval(x, y, d, d);
            int cx = getWidth() / 2, cy = getHeight() / 2;
            if (dark) {                                   // sun
                g2.setColor(YELLOW);
                g2.fillOval(cx - 6, cy - 6, 12, 12);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i + t * Math.PI / 8;
                    g2.drawLine((int) Math.round(cx + Math.cos(a) * 9), (int) Math.round(cy + Math.sin(a) * 9),
                            (int) Math.round(cx + Math.cos(a) * 12), (int) Math.round(cy + Math.sin(a) * 12));
                }
            } else {                                      // moon
                java.awt.geom.Area moon = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(cx - 9, cy - 9, 18, 18));
                moon.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(cx - 3, cy - 13, 18, 18)));
                g2.setColor(NAVY);
                g2.fill(moon);
                g2.setColor(YELLOW);
                g2.fillOval(cx + 5, cy - 9, 4, 4);
            }
            g2.dispose();
        }
    }

    public static class Pill extends JButton {
        private Color bg, fg, line;

        public Pill(String text, Color bg, Color fg) { this(text, bg, fg, null); }

        public Pill(String text, Color bg, Color fg, Color line) {
            super(text);
            this.bg = bg; this.fg = fg; this.line = line;
            setFont(F_BOLD);
            setForeground(fg);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(0, 18, 0, 18));
            setMargin(new Insets(0, 18, 0, 18));
            Hover.enable(this);
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    if (!isEnabled()) return;
                    ripple = e.getPoint();
                    Anim.run(Pill.this, 520, Anim::outCubic, v -> { rippleT = v; repaint(); }, () -> { ripple = null; repaint(); });
                }
            });
        }
        private Point ripple;
        private float rippleT;

        public void setColors(Color bg, Color fg, Color line) {
            this.bg = bg; this.fg = fg; this.line = line;
            setForeground(fg);
            repaint();
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 8, Math.max(42, d.height));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            float t = isEnabled() ? Hover.amount(this) : 0f;
            Color fill = isEnabled() ? mix(bg, hoverOf(bg), t) : DISABLED;
            if (isEnabled() && getModel().isArmed() && getModel().isPressed()) fill = mix(fill, NAVY, 0.15f);
            g2.setColor(fill);
            Shape shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.fill(shape);
            if (isEnabled() && line == null) {
                // glossy top highlight + a light sheen that sweeps across on hover
                g2.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 46), 0, getHeight() * 0.6f, new Color(255, 255, 255, 0)));
                g2.fill(shape);
                if (t > 0.02f) {
                    Shape old = g2.getClip();
                    g2.clip(shape);
                    float cx = -getHeight() + (getWidth() + getHeight() * 2) * t;
                    g2.setPaint(new GradientPaint(cx - 40, 0, new Color(255, 255, 255, 0), cx, 0, new Color(255, 255, 255, Math.round(60 * (1 - Math.abs(t - .5f)))), true));
                    g2.fillRect(Math.round(cx - 40), 0, 80, getHeight());
                    g2.setClip(old);
                }
            }
            if (ripple != null) {
                Shape old = g2.getClip();
                g2.clip(shape);
                float r = Math.max(getWidth(), getHeight()) * 1.1f * rippleT;
                boolean lightBg = fill.getRed() + fill.getGreen() + fill.getBlue() > 560;
                g2.setColor(lightBg ? new Color(11, 42, 111, Math.round(40 * (1 - rippleT))) : new Color(255, 255, 255, Math.round(90 * (1 - rippleT))));
                g2.fill(new java.awt.geom.Ellipse2D.Float(ripple.x - r, ripple.y - r, r * 2, r * 2));
                g2.setClip(old);
            }
            if (line != null && isEnabled()) {
                g2.setColor(mix(line, BLUE, t));
                g2.setStroke(new BasicStroke(1f + t * 0.6f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            }
            if (busy) {
                int d = 20, cx = getWidth() / 2, cy = getHeight() / 2;
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 60));
                g2.drawOval(cx - d / 2, cy - d / 2, d, d);
                g2.setColor(fg);
                g2.drawArc(cx - d / 2, cy - d / 2, d, d, -spin, 100);
                g2.dispose();
                return;
            }
            g2.dispose();
            setForeground(isEnabled() ? fg : DISABLED_TEXT);
            super.paintComponent(g);
        }

        private boolean busy;
        private int spin;
        private Timer spinner;
        /** Shows a spinning circle instead of the text (while signing in, saving ...). */
        public void setBusy(boolean b) {
            busy = b;
            if (b && spinner == null) { spinner = new Timer(16, e -> { spin = (spin + 9) % 360; repaint(); }); spinner.start(); }
            if (!b && spinner != null) { spinner.stop(); spinner = null; }
            repaint();
        }
        public boolean isBusy() { return busy; }
    }

    public static Pill primary(String t) { return new Pill(t, YELLOW, NAVY); }
    public static Pill navy(String t) { return new Pill(t, NAVY, Color.WHITE); }
    public static Pill blue(String t) { return new Pill(t, BLUE, Color.WHITE); }
    public static Pill outline(String t) { return new Pill(t, WHITE, HEAD, LINE); }
    public static Pill danger(String t) { return new Pill(t, dark ? new Color(0xB85454) : RED, Color.WHITE); }
    public static Pill soft(String t) { return new Pill(t, SKY, SKY_TEXT); }

    /** A row of toggle pills where one is selected (like Regular / Adjusting). */
    public static class Toggle extends JPanel {
        private final Pill[] pills;
        private int selected;
        private final Color onBg, onFg;
        private Runnable onChange;

        public Toggle(String[] labels, int selected, Color onBg, Color onFg) {
            super(new FlowLayout(FlowLayout.LEFT, 6, 0));
            setOpaque(false);
            this.onBg = onBg; this.onFg = onFg;
            pills = new Pill[labels.length];
            for (int i = 0; i < labels.length; i++) {
                final int k = i;
                pills[i] = new Pill(labels[i], WHITE, HEAD, LINE);
                pills[i].setFont(font(Font.BOLD, 13));
                pills[i].addActionListener(e -> select(k));
                add(pills[i]);
            }
            select(selected);
        }

        public Toggle onChange(Runnable r) { onChange = r; return this; }
        public int selected() { return selected; }

        public void select(int k) {
            selected = k;
            for (int i = 0; i < pills.length; i++) {
                if (i == k) pills[i].setColors(onBg, onFg, null);
                else pills[i].setColors(WHITE, HEAD, LINE);
                pills[i].getAccessibleContext().setAccessibleDescription(i == k ? "selected" : "");
            }
            if (onChange != null) onChange.run();
        }
    }

    // ------------------------------------------------------------------ inputs
    public static class RoundBorder extends AbstractBorder {
        private final Color c; private final int r;
        public RoundBorder(Color c, int r) { this.c = c; this.r = r; }
        @Override public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            boolean focus = comp.isFocusOwner() || (comp instanceof JComboBox && ((JComboBox<?>) comp).isPopupVisible());
            g2.setColor(focus ? (dark ? YELLOW : BLUE) : mix(c, dark ? YELLOW : BLUE2, Hover.amount(comp)));
            g2.setStroke(new BasicStroke(focus ? 2f : 1f + 0.4f * Hover.amount(comp)));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, r, r);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component comp) { return new Insets(8, 14, 8, 14); }
    }

    public static JTextField field(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
                    Graphics2D g2 = smooth(g);
                    g2.setColor(PLACEHOLDER);
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    g2.drawString(placeholder, in.left, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                    g2.dispose();
                }
            }
        };
        styleField(f);
        return f;
    }

    public static JPasswordField password() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    public static void styleField(JComponent f) {
        f.setFont(F_BODY);
        f.setForeground(INK);
        f.setBackground(WHITE);
        if (f instanceof javax.swing.text.JTextComponent) {
            ((javax.swing.text.JTextComponent) f).setCaretColor(dark ? YELLOW : NAVY);
            ((javax.swing.text.JTextComponent) f).setSelectionColor(dark ? new Color(0x4A4128) : SKY);
            ((javax.swing.text.JTextComponent) f).setSelectedTextColor(INK);
            ((javax.swing.text.JTextComponent) f).setDisabledTextColor(SUB);
        }
        f.setBorder(new RoundBorder(LINE, 14));
        Hover.enable(f);
        f.setPreferredSize(new Dimension(f.getPreferredSize().width, 44));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { f.repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { f.repaint(); }
        });
    }

    public static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setFont(F_BODY);
        c.setForeground(INK);
        c.setBackground(WHITE);
        c.setPreferredSize(new Dimension(200, 44));
        c.setMaximumRowCount(16);
        Hover.enable(c);
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.setBorder(new RoundBorder(LINE, 12) {
            @Override public Insets getBorderInsets(Component x) { return new Insets(2, 10, 2, 4); }
        });
        c.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton b = new JButton(new Chevron());
                b.setBorder(new EmptyBorder(0, 8, 0, 10));
                b.setContentAreaFilled(false);
                b.setFocusPainted(false);
                b.setOpaque(false);
                return b;
            }
            @Override public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean focus) {
                g.setColor(WHITE);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
        c.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                super.getListCellRendererComponent(l, v, i, sel, false);
                setBorder(new EmptyBorder(6, 8, 6, 8));
                setFont(F_BODY);
                if (i < 0) { setBackground(WHITE); setForeground(INK); }
                else { setBackground(sel ? SKY : WHITE); setForeground(sel ? SKY_TEXT : INK); }
                return this;
            }
        });
        return c;
    }

    /** Small navy "v" used as the drop-down arrow. */
    public static final class Chevron implements Icon {
        public int getIconWidth() { return 12; }
        public int getIconHeight() { return 8; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = smooth(g);
            g2.setColor(HEAD);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawPolyline(new int[]{x + 1, x + 6, x + 11}, new int[]{y + 1, y + 6, y + 1}, 3);
            g2.dispose();
        }
    }

    /** Two opposite arrows, for the debit / credit swap button (drawn, so it works with any font). */
    public static final class SwapIcon implements Icon {
        public int getIconWidth() { return 20; }
        public int getIconHeight() { return 16; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = smooth(g);
            g2.setColor(HEAD);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 2, y + 4, x + 18, y + 4);
            g2.drawPolyline(new int[]{x + 14, x + 18, x + 14}, new int[]{y, y + 4, y + 8}, 3);
            g2.drawLine(x + 2, y + 12, x + 18, y + 12);
            g2.drawPolyline(new int[]{x + 6, x + 2, x + 6}, new int[]{y + 8, y + 12, y + 16}, 3);
            g2.dispose();
        }
    }

    public static JLabel label(String text, Font f, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    public static JLabel h2(String t) { return label(t, F_H2, HEAD); }
    public static JLabel small(String t) { return label(t, F_SMALL, SUB); }
    public static JLabel fieldLabel(String t, JComponent target) {
        JLabel l = label(t, F_LABEL, SUB);
        l.setLabelFor(target);
        return l;
    }

    /** A vertical stack: label above field. */
    public static JPanel labelled(String text, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(fieldLabel(text, field), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    public static JPanel row(int gap, Component... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        for (Component c : cs) p.add(c);
        return p;
    }

    /** Two components side by side, sharing the width by weight (e.g. 7 and 5), with a 20px gap. */
    public static JPanel split(JComponent a, double wa, JComponent b, double wb) {
        JPanel p = transparent(new WeightRow(new double[]{wa, wb}, 20));
        p.add(a);
        p.add(b);
        return p;
    }

    /** Lays children side by side with widths in proportion to weights; all get the tallest child's height. */
    public static final class WeightRow implements LayoutManager {
        private final double[] w; private final int gap;
        public WeightRow(double[] weights, int gap) { this.w = weights; this.gap = gap; }
        public void addLayoutComponent(String n, Component c) { }
        public void removeLayoutComponent(Component c) { }
        private double sum() { double s = 0; for (double x : w) s += x; return s; }
        public Dimension preferredLayoutSize(Container p) {
            int width = p.getWidth() > 0 ? p.getWidth() : 900;
            int avail = width - gap * (p.getComponentCount() - 1), h = 0;
            for (int i = 0; i < p.getComponentCount(); i++) {
                Component c = p.getComponent(i);
                int cw = (int) (avail * w[i] / sum());
                c.setSize(cw, Short.MAX_VALUE);   // let wrapping content report its height for this width
                h = Math.max(h, c.getPreferredSize().height);
            }
            return new Dimension(width, h);
        }
        public Dimension minimumLayoutSize(Container p) { return new Dimension(100, preferredLayoutSize(p).height); }
        public void layoutContainer(Container p) {
            int avail = p.getWidth() - gap * (p.getComponentCount() - 1), x = 0;
            for (int i = 0; i < p.getComponentCount(); i++) {
                int cw = i == p.getComponentCount() - 1 ? p.getWidth() - x : (int) (avail * w[i] / sum());
                p.getComponent(i).setBounds(x, 0, cw, p.getHeight());
                x += cw + gap;
            }
        }
    }

    /** A panel that always matches the scroll pane's width and only scrolls vertically. */
    public static class WidthTracking extends JPanel implements Scrollable {
        public WidthTracking(LayoutManager lm) { super(lm); setOpaque(false); }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Wraps a component for a vertical BoxLayout: full width, height always follows its content. */
    public static JComponent line(JComponent c) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, getPreferredSize().height); }
        };
        p.setOpaque(false);
        p.add(c, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentShown(java.awt.event.ComponentEvent e) { p.revalidate(); }
            @Override public void componentHidden(java.awt.event.ComponentEvent e) { p.revalidate(); }
        });
        return p;
    }

    /** A vertical list of components with a gap between them. */
    public static JPanel stack(int gap, JComponent... cs) {
        JPanel p = transparent(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (int i = 0; i < cs.length; i++) {
            cs[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(cs[i]);
            if (i < cs.length - 1) p.add(Box.createVerticalStrut(gap));
        }
        return p;
    }

    public static JPanel transparent(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    /** A small rounded badge such as "Regular" or "Balanced". */
    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setBackground(bg);
        l.setFont(font(Font.BOLD, 12));
        l.setForeground(fg);
        l.setBorder(new EmptyBorder(4, 12, 4, 12));
        return l;
    }

    /** A coloured message bar (green success, red error, butter info). */
    public static JLabel notice(String text, Color bg, Color fg) {
        JLabel l = new JLabel("<html>" + esc(text) + "</html>") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setBackground(bg);
        l.setFont(font(Font.BOLD, 13));
        l.setForeground(fg);
        l.setBorder(new EmptyBorder(10, 14, 10, 14));
        return l;
    }

    public static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    // ------------------------------------------------------------------ tables
    /** Table that fills its scroll pane, or scrolls sideways when the columns don't fit. */
    public static class FitTable extends JTable {
        public FitTable(javax.swing.table.TableModel m) {
            super(m);
            setAutoResizeMode(AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        }
        @Override public boolean getScrollableTracksViewportWidth() {
            Container p = getParent();
            return p == null || getPreferredSize().width < p.getWidth();
        }
    }

    public static void styleTable(JTable t) {
        t.setFont(font(Font.PLAIN, 13));
        t.setRowHeight(36);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(GRID);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setBackground(WHITE);
        t.setSelectionBackground(SELECT_ROW);
        t.setSelectionForeground(INK);
        t.getTableHeader().setReorderingAllowed(false);
        MouseAdapter rows = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { t.putClientProperty("ui.hoverRow", t.rowAtPoint(e.getPoint())); }
            @Override public void mouseExited(MouseEvent e) { t.putClientProperty("ui.hoverRow", -1); }
        };
        t.addMouseMotionListener(rows);
        t.addMouseListener(rows);
        t.addPropertyChangeListener("ui.hoverRow", e -> {
            for (Object o : new Object[]{e.getOldValue(), e.getNewValue()})
                if (o instanceof Integer && (Integer) o >= 0 && (Integer) o < t.getRowCount())
                    t.repaint(t.getCellRect((Integer) o, 0, true).union(t.getCellRect((Integer) o, t.getColumnCount() - 1, true)));
        });
        t.getTableHeader().setDefaultRenderer(headerRenderer(NAVY, Color.WHITE));
        t.getTableHeader().setPreferredSize(new Dimension(10, 42));
    }

    public static TableCellRenderer headerRenderer(Color bg, Color fg) {
        return (table, value, sel, foc, row, col) -> {
            JLabel l = new JLabel(value == null ? "" : value.toString());
            l.setOpaque(true);
            l.setBackground(bg);
            l.setForeground(fg);
            l.setFont(font(Font.BOLD, 12));
            l.setBorder(new EmptyBorder(0, 12, 0, 12));
            int align = table.getColumnModel().getColumn(col).getIdentifier() instanceof Integer
                    ? (Integer) table.getColumnModel().getColumn(col).getIdentifier() : SwingConstants.LEFT;
            l.setHorizontalAlignment(align);
            return l;
        };
    }

    /** Cell renderer that colours each row by its "kind" (account header, total, adjusting ...). */
    public static class KindRenderer extends DefaultTableCellRenderer {
        private final IntFunction<Integer> kindOf;
        private final java.util.Set<Integer> rightCols;

        public KindRenderer(IntFunction<Integer> kindOf, Integer... rightCols) {
            this.kindOf = kindOf;
            this.rightCols = new java.util.HashSet<>(java.util.Arrays.asList(rightCols));
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            int mcol = t.convertColumnIndexToModel(col);
            int k = kindOf.apply(t.convertRowIndexToModel(row));
            Color bg = row % 2 == 0 ? WHITE : STRIPE, fg = INK;
            int style = Font.PLAIN;
            switch (k) {
                case 1: bg = SUN; fg = SUN_TEXT; style = Font.BOLD; break;                  // totals / ending balance
                case 2: bg = SKY; fg = SKY_TEXT; style = Font.BOLD; break;       // account or regular entry header
                case 3: bg = YELLOW; fg = NAVY; style = Font.BOLD; break;    // grand total
                case 6: bg = BUTTER; fg = BUTTER_TEXT; style = Font.BOLD; break;    // adjusting entry header
                case 8: bg = WHITE; fg = ACCENT; style = Font.BOLD; break;     // net income / owner's equity end
                default: break;
            }
            Object h = t.getClientProperty("ui.hoverRow");
            if (!sel && h instanceof Integer && (Integer) h == row)
                bg = k == 0 ? HOVER_ROW : mix(bg, dark ? Color.WHITE : NAVY, 0.07f);
            if (sel) { bg = SELECT_ROW; fg = INK; }
            setBackground(bg);
            setForeground(fg);
            setFont(font(style, 13));
            setHorizontalAlignment(rightCols.contains(mcol) ? RIGHT : LEFT);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            return this;
        }
    }

    public static JScrollPane tableScroll(JTable t) {
        JScrollPane sp = new RoundScroll(t, 16);
        sp.getViewport().setBackground(WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.setCorner(ScrollPaneConstants.UPPER_RIGHT_CORNER, coloured(NAVY));
        sp.setCorner(ScrollPaneConstants.LOWER_RIGHT_CORNER, coloured(WHITE));
        sp.setCorner(ScrollPaneConstants.LOWER_LEFT_CORNER, coloured(WHITE));
        return sp;
    }

    /**
     * A scroll pane with rounded corners and a soft 1-px border in the theme's line colour.
     * Everything inside (header, rows, scroll bars) is clipped to the rounded shape, so no square
     * white frame shows in dark mode.
     */
    public static class RoundScroll extends JScrollPane {
        private final int radius;
        public RoundScroll(Component view, int radius) {
            super(view);
            this.radius = radius;
            setOpaque(false);
            setBorder(new EmptyBorder(1, 1, 1, 1));
            getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);   // repaint (not copy) so corners stay clean
            slim(this);
        }
        // Repaints of the table / header start here, so they are clipped too.
        @Override protected boolean isPaintingOrigin() { return true; }
        @Override public void paint(Graphics g) {
            Shape round = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.clip(round);
            super.paint(g2);
            g2.dispose();
            Graphics2D b = smooth(g);
            b.setColor(LINE);
            b.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radius, radius));
            b.dispose();
        }
    }

    /** Thin rounded scroll bars with no arrow buttons, coloured for the current theme. */
    public static void slim(JScrollPane sp) {
        for (JScrollBar bar : new JScrollBar[]{sp.getVerticalScrollBar(), sp.getHorizontalScrollBar()}) {
            bar.setUI(new SlimBarUI());
            bar.setOpaque(false);
            if (bar.getOrientation() == JScrollBar.VERTICAL) bar.setPreferredSize(new Dimension(10, 10));
            else bar.setPreferredSize(new Dimension(10, 10));
        }
    }

    private static final class SlimBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private static JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }
        @Override protected void installListeners() {
            super.installListeners();
            Hover.enable(scrollbar);
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = smooth(g);
            float t = Hover.amount(scrollbar);
            Color base = dark ? new Color(0x404856) : new Color(0xC3CEE6);
            g2.setColor(mix(base, dark ? YELLOW : BLUE2, t * 0.8f));
            boolean v = scrollbar.getOrientation() == JScrollBar.VERTICAL;
            int pad = 2;
            if (v) g2.fillRoundRect(r.x + pad, r.y + pad, r.width - pad * 2, r.height - pad * 2, r.width, r.width);
            else g2.fillRoundRect(r.x + pad, r.y + pad, r.width - pad * 2, r.height - pad * 2, r.height, r.height);
            g2.dispose();
        }
    }

    public static JComponent coloured(Color c) {
        JPanel p = new JPanel();
        p.setBackground(c);
        return p;
    }

    public static void header(JTableHeader h) {
        h.setPreferredSize(new Dimension(10, 42));
    }

    /**
     * Asks where to save and writes rows as a CSV file that opens in Excel (UTF-8 with BOM).
     * Returns the saved file, or null if the person cancelled.
     */
    public static File saveCsv(Component parent, String fileName, java.util.List<String[]> rows) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(fileName));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) f = new File(f.getParentFile(), f.getName() + ".csv");
        StringBuilder sb = new StringBuilder("\uFEFF");
        for (String[] r : rows) {
            for (int i = 0; i < r.length; i++) {
                String v = r[i] == null ? "" : r[i];
                sb.append(i > 0 ? "," : "").append('"').append(v.replace("\"", "\"\"")).append('"');
            }
            sb.append("\r\n");
        }
        try {
            java.nio.file.Files.write(f.toPath(), sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (java.io.IOException e) {
            error(parent, "Couldn't save the file: " + e.getMessage());
            return null;
        }
        JOptionPane.showMessageDialog(parent, "Saved " + f.getName() + ". It opens in Excel.", "FinTrack", JOptionPane.INFORMATION_MESSAGE);
        return f;
    }

    /**
     * Small form window in the same style as Add user: heading, fields, an error line, Cancel + a yellow
     * button. onSubmit returns an error message to show, or null to close the window.
     */
    public static final class FormDialog extends JDialog {
        private java.util.function.Supplier<String> submit = () -> null;
        public FormDialog(Component parent, String title, String heading, String submitLabel, JComponent... fields) {
            super(parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent), title, ModalityType.APPLICATION_MODAL);
            JLabel err = notice("", RED_BG, RED);
            err.setVisible(false);
            JComponent[] all = java.util.Arrays.copyOf(fields, fields.length + 1);
            all[fields.length] = err;
            JPanel form = stack(12, all);
            form.setBorder(new EmptyBorder(8, 4, 8, 4));
            form.setPreferredSize(new Dimension(420, form.getPreferredSize().height + 40));
            JPanel root = new JPanel(new BorderLayout(0, 16));
            root.setBackground(WHITE);
            root.setBorder(new EmptyBorder(20, 24, 20, 24));
            root.add(h2(heading), BorderLayout.NORTH);
            root.add(form, BorderLayout.CENTER);
            Pill cancel = outline("Cancel"), ok = primary(submitLabel);
            JPanel btns = transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            btns.add(cancel);
            btns.add(ok);
            root.add(btns, BorderLayout.SOUTH);
            cancel.addActionListener(e -> dispose());
            ok.addActionListener(e -> {
                String msg = submit.get();
                if (msg == null) { dispose(); return; }
                err.setText("<html>" + esc(msg).replace("\n", "<br>") + "</html>");
                err.setVisible(true);
                pack();
            });
            setContentPane(root);
            getRootPane().setDefaultButton(ok);
            getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
            pack();
            setLocationRelativeTo(parent);
        }
        public FormDialog onSubmit(java.util.function.Supplier<String> s) { submit = s; return this; }
    }

    /** Shows a database or validation problem in a dialog. */
    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "FinTrack", JOptionPane.ERROR_MESSAGE);
    }

    /** Asks a yes/no question; the yes button says exactly what will happen. */
    public static boolean confirm(Component parent, String title, String message, String yesLabel) {
        Object[] opts = {yesLabel, "Keep"};
        int r = JOptionPane.showOptionDialog(parent, message, title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE, null, opts, opts[1]);
        return r == 0;
    }

    // ================================================================== motion
    /**
     * Small animation engine: runs a value from 0 to 1 over a duration with an easing curve.
     * Starting a new animation on the same component + key stops the old one, so fast clicks never stack.
     * "Reduce motion" (saved in preferences) makes every animation jump straight to the end.
     */
    public static final class Anim {
        public interface Ease { float at(float t); }
        public interface Step { void at(float v); }
        private static final java.util.prefs.Preferences PREFS = java.util.prefs.Preferences.userNodeForPackage(Ui.class);
        /** LITE (default): short, cheap transitions and no looping background motion.
         *  FULL: the original long animations plus moving backgrounds.  OFF: no animation at all. */
        public enum Mode { LITE("Lite"), FULL("Full"), OFF("Off");
            public final String label; Mode(String l) { label = l; } }
        private static Mode mode = loadMode();

        private Anim() { }

        private static Mode loadMode() {
            try { return Mode.valueOf(PREFS.get("motionMode", "LITE")); } catch (IllegalArgumentException e) { return Mode.LITE; }
        }
        public static Mode mode() { return mode; }
        public static void setMode(Mode m) { mode = m; PREFS.put("motionMode", m.name()); }
        /** Lite -> Off -> Full -> Lite. Returns the new mode. */
        public static Mode cycle() { setMode(mode == Mode.LITE ? Mode.OFF : mode == Mode.OFF ? Mode.FULL : Mode.LITE); return mode; }
        public static boolean reduced() { return mode == Mode.OFF; }
        /** Looping decorative motion (moving login background, pulsing dots): only in FULL mode. */
        public static boolean ambient() { return mode == Mode.FULL; }
        public static void setReduced(boolean r) { setMode(r ? Mode.OFF : Mode.LITE); }

        public static float linear(float t) { return t; }
        public static float outCubic(float t) { return 1 - (float) Math.pow(1 - t, 3); }
        public static float inOutCubic(float t) { return t < .5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2; }
        public static float outBack(float t) { float c1 = 1.70158f, c3 = c1 + 1; return 1 + c3 * (float) Math.pow(t - 1, 3) + c1 * (float) Math.pow(t - 1, 2); }
        public static float outQuint(float t) { return 1 - (float) Math.pow(1 - t, 5); }

        public static Timer run(JComponent owner, int ms, Ease ease, Step step, Runnable done) {
            return run(owner, "ui.anim", ms, ease, step, done);
        }

        public static Timer run(JComponent owner, String key, int ms, Ease ease, Step step, Runnable done) {
            Object old = owner == null ? null : owner.getClientProperty(key);
            if (old instanceof Timer) ((Timer) old).stop();
            if (reduced() || ms <= 0) {
                step.at(ease.at(1f));
                if (done != null) done.run();
                return null;
            }
            if (mode == Mode.LITE) ms = Math.max(90, Math.min(220, ms / 2));   // short and snappy
            final int dur = ms;
            long start = System.nanoTime();
            Timer tm = new Timer(1000 / 60, null);
            tm.addActionListener(e -> {
                float t = Math.min(1f, (System.nanoTime() - start) / (dur * 1_000_000f));
                step.at(ease.at(t));
                if (t >= 1f) {
                    tm.stop();
                    if (owner != null && owner.getClientProperty(key) == tm) owner.putClientProperty(key, null);
                    if (done != null) done.run();
                }
            });
            if (owner != null) owner.putClientProperty(key, tm);
            step.at(ease.at(0f));
            tm.start();
            return tm;
        }
    }

    /** Animates a number label from 0 up to its value (money with 2 decimals, or a whole count). */
    public static void countUp(JLabel l, java.math.BigDecimal target, boolean money) {
        final double v = target == null ? 0 : target.doubleValue();
        Anim.run(l, "ui.count", 900, Anim::outQuint, t -> {
            double now = v * t;
            l.setText(money ? Books.money(java.math.BigDecimal.valueOf(now)) : String.valueOf(Math.round(now)));
        }, () -> l.setText(money ? Books.money(target) : String.valueOf(Math.round(v))));
    }

    public static void countUp(JLabel l, int n) { countUp(l, java.math.BigDecimal.valueOf(n), false); }

    /** Shakes a component sideways (wrong password and similar). */
    public static void shake(Component c) {
        if (!(c instanceof JComponent)) return;
        Point home = c.getLocation();
        Anim.run((JComponent) c, "ui.shake", 460, Anim::linear, t -> {
            int dx = (int) Math.round(Math.sin(t * Math.PI * 7) * 11 * (1 - t));
            c.setLocation(home.x + dx, home.y);
        }, () -> c.setLocation(home));
    }

    /**
     * A page or panel that eases into place when play() is called.
     * LITE: the live page glides up 10 px in ~0.18 s. It is drawn normally (no see-through layer and no
     *       picture copy), so text and charts stay at full sharpness and the page always fits the window.
     *       Whole-window panels (window()) switch instantly instead, which costs nothing.
     * FULL: the original fade + 22 px slide.   OFF: no movement.
     */
    public static class FadePanel extends JPanel {
        private float alpha = 1f, dy = 0f;
        private boolean animating, window;
        public FadePanel(LayoutManager lm) { super(lm); setOpaque(false); }
        /** Marks this as a whole-window panel: in Lite mode it switches without moving. */
        public FadePanel window() { window = true; return this; }
        public void play() {
            if (Anim.reduced() || (window && !Anim.ambient())) return;
            animating = true;
            boolean full = Anim.ambient();
            Anim.run(this, "ui.fade", 360, Anim::outCubic, v -> {
                alpha = full ? .05f + .95f * v : 1f;
                dy = (1 - v) * (full ? 22 : 10);
                repaint();
            }, () -> { animating = false; alpha = 1f; dy = 0; repaint(); });
        }
        @Override protected boolean isPaintingOrigin() { return animating; }
        @Override public void paint(Graphics g) {
            if (alpha >= 1f && dy == 0) { super.paint(g); return; }
            Graphics2D g2 = (Graphics2D) g.create();
            if (alpha < 1f) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
            g2.translate(0, Math.round(dy));
            super.paint(g2);
            g2.dispose();
        }
    }

    // ================================================================== vector icons
    /**
     * Crisp line icons drawn from tiny path strings on a 24 x 24 grid (no image files, any size, any colour).
     * Commands: M x y / L x y / H x / V y / C x1 y1 x2 y2 x y / Z, plus O cx cy r (circle),
     * R x y w h r (rounded rectangle) and D cx cy r (filled dot). A leading "!" fills the shape.
     */
    public static final class Ico implements Icon {
        private static final java.util.Map<String, String> P = new java.util.HashMap<>();
        static {
            P.put("home", "M3 10.5 L12 3 L21 10.5 M5.5 9 V20 H18.5 V9 M10 20 V14.5 H14 V20");
            P.put("grid", "R3.5 3.5 7 7 2 R13.5 3.5 7 7 2 R3.5 13.5 7 7 2 R13.5 13.5 7 7 2");
            P.put("pen", "M4 20 L8.5 19 L19.5 8 C20.3 7.2 20.3 5.8 19.5 5 L19 4.5 C18.2 3.7 16.8 3.7 16 4.5 L5 15.5 Z M14.5 6 L18 9.5");
            P.put("book", "R4.5 3 15 18 2 M8.5 3 V21 M11.5 8 H16 M11.5 12 H16");
            P.put("list", "M9 6 H20 M9 12 H20 M9 18 H20 D4.5 6 1.3 D4.5 12 1.3 D4.5 18 1.3");
            P.put("ledger", "R3 4 18 16 2.5 M3 9 H21 M9 9 V20 M15 9 V20");
            P.put("sheet", "R3 4 18 16 2.5 M3 9.5 H21 M3 14.8 H21 M8.5 4 V20 M14.5 9.5 V20");
            P.put("shield", "M12 3 L19.5 6 V11.5 C19.5 16 16.4 19.3 12 21 C7.6 19.3 4.5 16 4.5 11.5 V6 Z M9 12 L11.2 14.2 L15.2 10");
            P.put("search", "O11 11 6.8 M16 16 L20.5 20.5");
            P.put("bell", "M6 16.5 V11 C6 7.7 8.7 5 12 5 C15.3 5 18 7.7 18 11 V16.5 L19.5 18 H4.5 Z M10 20.8 H14 M12 3 V5");
            P.put("logout", "M10 4 H6 C5 4 4.5 4.5 4.5 5.5 V18.5 C4.5 19.5 5 20 6 20 H10 M11 12 H20.5 M16.5 8 L20.5 12 L16.5 16");
            P.put("key", "O8 15.5 4.2 M11 12.5 L20 3.5 M17 6.5 L19.5 9 M14.5 9 L16.5 11");
            P.put("plus", "M12 5 V19 M5 12 H19");
            P.put("check", "M5 12.5 L10 17.5 L19 7");
            P.put("alert", "M12 3.5 L21.5 20 H2.5 Z M12 9.5 V14 D12 17 1.1");
            P.put("user", "O12 8 4 M4.5 20.5 C4.5 16.4 7.9 14 12 14 C16.1 14 19.5 16.4 19.5 20.5");
            P.put("users", "O9 8.5 3.6 M2.5 20 C2.5 16.3 5.4 14 9 14 C12.6 14 15.5 16.3 15.5 20 M15.5 4.8 C17.4 5.2 18.6 6.8 18.6 8.6 C18.6 10.4 17.4 11.9 15.5 12.3 M17.5 14.4 C20 15.1 21.5 17.2 21.5 20");
            P.put("lock", "R5 11 14 10 2.5 M8 11 V7.5 C8 5 9.8 3 12 3 C14.2 3 16 5 16 7.5 V11 D12 16 1.3");
            P.put("eye", "M2 12 C5 6.2 19 6.2 22 12 C19 17.8 5 17.8 2 12 Z O12 12 3");
            P.put("eyeoff", "M2 12 C5 6.2 19 6.2 22 12 C19 17.8 5 17.8 2 12 Z O12 12 3 M3.5 3.5 L20.5 20.5");
            P.put("sidebar", "R3 4 18 16 2.5 M9 4 V20");
            P.put("chevR", "M9 6 L15 12 L9 18");
            P.put("chevL", "M15 6 L9 12 L15 18");
            P.put("chevD", "M6 9 L12 15 L18 9");
            P.put("arrowR", "M5 12 H19 M13 6 L19 12 L13 18");
            P.put("keyboard", "R2.5 6 19 12 2.5 M7 14.5 H17 D6.5 10 .9 D9.5 10 .9 D12.5 10 .9 D15.5 10 .9 D18 10 .9");
            P.put("clock", "O12 12 9 M12 7 V12 L15.5 14");
            P.put("trend", "M3 17 L9 11 L13 15 L21 7 M15.5 7 H21 V12.5");
            P.put("download", "M12 4 V15 M7 10 L12 15 L17 10 M5 20 H19");
            P.put("info", "O12 12 9 M12 11 V16.5 D12 7.8 1.1");
            P.put("close", "M6.5 6.5 L17.5 17.5 M17.5 6.5 L6.5 17.5");
            P.put("spark", "!M12 2.5 L13.9 10.1 L21.5 12 L13.9 13.9 L12 21.5 L10.1 13.9 L2.5 12 L10.1 10.1 Z");
            P.put("calendar", "R3.5 5 17 15.5 2.5 M3.5 10 H20.5 M8 3 V7 M16 3 V7");
            P.put("wallet", "R3 6 18 14 3 M3 10 H17 C19 10 21 10 21 12 D16.5 14.5 1.2 M6 6 L15 3 L16.5 6");
            P.put("layers", "M12 3 L21 8 L12 13 L3 8 Z M3 12.5 L12 17.5 L21 12.5 M3 16.5 L12 21.5 L21 16.5");
            P.put("command", "M9 6 V18 M15 6 V18 M6 9 H18 M6 15 H18 O6 6 3 O18 6 3 O6 18 3 O18 18 3");
            P.put("moon", "M20 14.5 C18.9 15 17.7 15.3 16.4 15.3 C11.9 15.3 8.3 11.7 8.3 7.2 C8.3 5.9 8.6 4.7 9.1 3.6 C5.5 4.8 3 8.1 3 12 C3 17 7 21 12 21 C15.9 21 19.2 18.5 20.4 14.9");
            P.put("activity", "M3 12 H7 L10 4 L14 20 L17 12 H21");
            P.put("coins", "O9 9 6 M15.5 9.5 C18.4 10.2 20.5 12.8 20.5 15.5 C20.5 18.8 17.8 21.5 14.5 21.5 C11.8 21.5 9.4 19.7 8.7 17.2 M9 6.5 V11.5 M7 7.8 H10.5 M7.5 10.2 H11");
            P.put("refresh", "M20 11 C19.5 6.9 16.1 4 12 4 C8.6 4 5.7 6 4.5 9 M4 13 C4.5 17.1 7.9 20 12 20 C15.4 20 18.3 18 19.5 15 M4 4.5 V9.5 H9 M20 19.5 V14.5 H15");
            P.put("print", "M7 8 V3.5 H17 V8 M7 17 H4.5 C3.7 17 3 16.3 3 15.5 V10 C3 9.2 3.7 8.5 4.5 8.5 H19.5 C20.3 8.5 21 9.2 21 10 V15.5 C21 16.3 20.3 17 19.5 17 H17 R7 13.5 10 7 1 D17.5 11.5 .9");
            P.put("gear", "O12 12 3.2 M12 2.8 V5.6 M12 18.4 V21.2 M2.8 12 H5.6 M18.4 12 H21.2 M5.5 5.5 L7.5 7.5 M16.5 16.5 L18.5 18.5 M5.5 18.5 L7.5 16.5 M16.5 7.5 L18.5 5.5 O12 12 6.4");
            P.put("image", "R3 4.5 18 15 2.5 O8.5 9.5 1.8 M3.5 17.5 L9 12.5 L13 16 L16 13 L20.5 17");
            P.put("trash", "M4 7 H20 M9 7 V4.5 H15 V7 M6.5 7 L7.5 20 H16.5 L17.5 7 M10 11 V16.5 M14 11 V16.5");
            P.put("motion","M3 12 C6 6 9 6 12 12 C15 18 18 18 21 12");
        }

        private final String name;
        private final int size;
        private final Color color;

        public Ico(String name, int size, Color color) { this.name = name; this.size = size; this.color = color; }
        public Ico(String name, int size) { this(name, size, null); }

        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            String def = P.get(name);
            if (def == null) return;
            Graphics2D g2 = smooth(g);
            g2.translate(x, y);
            float s = size / 24f;
            g2.scale(s, s);
            g2.setColor(color != null ? color : c != null ? c.getForeground() : INK);
            g2.setStroke(new BasicStroke(size <= 16 ? 2.2f : 1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            boolean fill = def.startsWith("!");
            draw(g2, fill ? def.substring(1) : def, fill);
            g2.dispose();
        }

        private static void draw(Graphics2D g2, String def, boolean fill) {
            String[] tk = def.trim().split("[\\s,]+");
            java.awt.geom.Path2D.Float p = new java.awt.geom.Path2D.Float();
            float cx = 0, cy = 0;
            int i = 0;
            while (i < tk.length) {
                String t = tk[i];
                char cmd = t.charAt(0);
                String first = t.substring(1);
                java.util.List<Float> a = new java.util.ArrayList<>();
                if (!first.isEmpty()) a.add(Float.parseFloat(first));
                int need = cmd == 'M' || cmd == 'L' ? 2 : cmd == 'H' || cmd == 'V' ? 1 : cmd == 'C' ? 6 : cmd == 'O' || cmd == 'D' ? 3 : cmd == 'R' ? 5 : 0;
                i++;
                while (a.size() < need && i < tk.length) a.add(Float.parseFloat(tk[i++]));
                switch (cmd) {
                    case 'M': cx = a.get(0); cy = a.get(1); p.moveTo(cx, cy); break;
                    case 'L': cx = a.get(0); cy = a.get(1); p.lineTo(cx, cy); break;
                    case 'H': cx = a.get(0); p.lineTo(cx, cy); break;
                    case 'V': cy = a.get(0); p.lineTo(cx, cy); break;
                    case 'C': p.curveTo(a.get(0), a.get(1), a.get(2), a.get(3), a.get(4), a.get(5)); cx = a.get(4); cy = a.get(5); break;
                    case 'Z': p.closePath(); break;
                    case 'O': g2.draw(new java.awt.geom.Ellipse2D.Float(a.get(0) - a.get(2), a.get(1) - a.get(2), a.get(2) * 2, a.get(2) * 2)); break;
                    case 'D': g2.fill(new java.awt.geom.Ellipse2D.Float(a.get(0) - a.get(2), a.get(1) - a.get(2), a.get(2) * 2, a.get(2) * 2)); break;
                    case 'R': g2.draw(new RoundRectangle2D.Float(a.get(0), a.get(1), a.get(2), a.get(3), a.get(4) * 2, a.get(4) * 2)); break;
                    default: break;
                }
            }
            if (fill) g2.fill(p); else g2.draw(p);
        }
    }

    /** A round tinted square with an icon in the middle (used on stat cards and menus). */
    public static JComponent iconChip(String icon, Color bg, Color fg, int size) {
        JComponent c = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), size / 2 + 4, size / 2 + 4);
                g2.dispose();
                int is = Math.round(size * 0.5f);
                new Ico(icon, is, fg).paintIcon(this, g, (getWidth() - is) / 2, (getHeight() - is) / 2);
            }
        };
        c.setPreferredSize(new Dimension(size, size));
        c.setMinimumSize(new Dimension(size, size));
        c.setMaximumSize(new Dimension(size, size));
        return c;
    }

    /** Round icon-only button with a soft hover circle and an optional red count badge. */
    public static class IconButton extends JButton {
        private final String icon;
        private int badge;
        public IconButton(String icon, String tip, Runnable action) {
            this.icon = icon;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(44, 44));
            setToolTipText(tip);
            getAccessibleContext().setAccessibleName(tip);
            if (action != null) addActionListener(e -> action.run());
            Hover.enable(this);
        }
        public void setBadge(int n) { badge = n; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            float t = Hover.amount(this);
            int d = Math.min(getWidth(), getHeight()) - 2, x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;
            g2.setColor(dark ? mix(new Color(0x1F242D), new Color(0x272D38), t) : mix(Color.WHITE, new Color(0xEAF1FF), t));
            g2.fillOval(x, y, d, d);
            g2.setColor(dark ? mix(new Color(0x313844), YELLOW, t) : mix(LINE, BLUE, t));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawOval(x, y, d, d);
            Color ic = dark ? mix(new Color(0xC9CFD9), YELLOW, t) : mix(NAVY, BLUE, t);
            int s = 20;
            g2.rotate(icon.equals("bell") ? Math.sin(t * Math.PI) * 0.25 : 0, getWidth() / 2.0, getHeight() / 2.0 - 6);
            new Ico(icon, s, ic).paintIcon(this, g2, (getWidth() - s) / 2, (getHeight() - s) / 2);
            g2.setTransform(new java.awt.geom.AffineTransform(((Graphics2D) g).getTransform()));
            if (badge > 0) {
                String b = badge > 9 ? "9+" : String.valueOf(badge);
                g2.setFont(font(Font.BOLD, 10));
                int bw = Math.max(18, g2.getFontMetrics().stringWidth(b) + 8);
                g2.setColor(dark ? new Color(0x1F242D) : Color.WHITE);
                g2.fillRoundRect(getWidth() - bw - 1, 0, bw + 2, 20, 20, 20);
                g2.setColor(new Color(0xE5484D));
                g2.fillRoundRect(getWidth() - bw, 1, bw, 18, 18, 18);
                g2.setColor(Color.WHITE);
                g2.drawString(b, getWidth() - bw + (bw - g2.getFontMetrics().stringWidth(b)) / 2, 14);
            }
            g2.dispose();
        }
    }

    // ================================================================== toasts
    public static final String OK_TOAST = "ok", INFO_TOAST = "info", WARN_TOAST = "warn", ERROR_TOAST = "error";

    public static void toast(Component any, String text) { toast(any, text, OK_TOAST); }

    /** A small notification that slides in at the bottom-right of the window and fades away by itself. */
    public static void toast(Component any, String text, String kind) {
        JRootPane root = any instanceof JFrame ? ((JFrame) any).getRootPane() : SwingUtilities.getRootPane(any);
        if (root == null) return;
        JLayeredPane lp = root.getLayeredPane();
        Toast t = new Toast(text, kind);
        lp.add(t, JLayeredPane.POPUP_LAYER);
        Toast.restack(lp);
        t.start(lp);
    }

    private static final class Toast extends JComponent {
        private static final int W = 380, H = 64, LIFE = 3600;
        private final String text, kind;
        private float in = 0f, life = 0f, out = 0f;
        private Timer timer;
        private int targetY;

        Toast(String text, String kind) {
            this.text = text; this.kind = kind;
            setSize(W, H);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(text);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { out = Math.max(out, 0.001f); }
            });
        }

        static void restack(JLayeredPane lp) {
            int y = lp.getHeight() - 24;
            Component[] cs = lp.getComponentsInLayer(JLayeredPane.POPUP_LAYER);
            for (Component c : cs) {
                if (!(c instanceof Toast)) continue;
                y -= H + 10;
                ((Toast) c).targetY = y;
                if (c.getY() == 0) c.setLocation(lp.getWidth() - W - 24, y);
            }
        }

        void start(JLayeredPane lp) {
            long born = System.currentTimeMillis();
            timer = new Timer(16, e -> {
                long age = System.currentTimeMillis() - born;
                in = Anim.reduced() ? 1f : Math.min(1f, age / 420f);
                life = Math.min(1f, age / (float) LIFE);
                if (life >= 1f && out == 0f) out = 0.001f;
                if (out > 0f) out = Math.min(1f, out + 0.07f);
                int x = lp.getWidth() - W - 24 + Math.round((1 - Anim.outBack(in)) * 60);
                int y = getY() + Math.round((targetY - getY()) * 0.25f);
                setLocation(x, y);
                repaint();
                if (out >= 1f) {
                    timer.stop();
                    lp.remove(this);
                    restack(lp);
                    lp.repaint();
                }
            });
            timer.start();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            float a = Math.max(0f, Math.min(1f, in * (1 - out)));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
            Color accent = kind.equals(ERROR_TOAST) ? new Color(0xFF6B6B) : kind.equals(WARN_TOAST) ? YELLOW : kind.equals(INFO_TOAST) ? new Color(0x7FB2FF) : new Color(0x4ADE80);
            for (int i = 0; i < 6; i++) {
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(i, i + 2, W - i * 2, H - i * 2, 22, 22);
            }
            g2.setPaint(new GradientPaint(0, 0, new Color(0x10265E), W, H, new Color(0x1B3F8F)));
            g2.fillRoundRect(3, 0, W - 6, H - 6, 18, 18);
            g2.setColor(new Color(255, 255, 255, 30));
            g2.drawRoundRect(3, 0, W - 7, H - 7, 18, 18);
            // icon bubble
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 46));
            g2.fillOval(16, (H - 6) / 2 - 16, 32, 32);
            String ic = kind.equals(ERROR_TOAST) ? "close" : kind.equals(WARN_TOAST) ? "alert" : kind.equals(INFO_TOAST) ? "info" : "check";
            new Ico(ic, 18, accent).paintIcon(this, g2, 23, (H - 6) / 2 - 9);
            // text (two lines max)
            g2.setColor(Color.WHITE);
            g2.setFont(font(Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            String s = text;
            int maxW = W - 80;
            java.util.List<String> lines = new java.util.ArrayList<>();
            StringBuilder cur = new StringBuilder();
            for (String w : s.split(" ")) {
                String tryS = cur.length() == 0 ? w : cur + " " + w;
                if (fm.stringWidth(tryS) > maxW && cur.length() > 0) { lines.add(cur.toString()); cur = new StringBuilder(w); }
                else { cur = new StringBuilder(tryS); }
            }
            lines.add(cur.toString());
            if (lines.size() > 2) { lines = lines.subList(0, 2); lines.set(1, lines.get(1) + "…"); }
            int ty = (H - 6) / 2 - (lines.size() * 17) / 2 + 13;
            for (String ln : lines) { g2.drawString(ln, 60, ty); ty += 17; }
            // life bar
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 200));
            int bw = Math.round((W - 40) * (1 - life));
            g2.fillRoundRect(20, H - 10, bw, 3, 3, 3);
            g2.dispose();
        }
    }

    // ================================================================== popovers and overlays
    /**
     * A floating rounded panel attached under a button (menus, notifications). Closes on Esc,
     * on a click outside it, or when close() is called. Fades and drops in.
     */
    public static final class Popover extends JPanel {
        private static Popover open;
        private final JLayeredPane lp;
        private float t;
        private final java.awt.event.AWTEventListener outside;

        private Popover(JLayeredPane lp, JComponent content) {
            super(new BorderLayout());
            this.lp = lp;
            setOpaque(false);
            setBorder(new EmptyBorder(10, 10, 16, 10));
            add(content);
            outside = e -> {
                if (!(e instanceof MouseEvent) || e.getID() != MouseEvent.MOUSE_PRESSED) return;
                Component src = ((MouseEvent) e).getComponent();
                if (src != null && !SwingUtilities.isDescendingFrom(src, this)) SwingUtilities.invokeLater(this::close);
            };
        }

        public static Popover show(JComponent anchor, JComponent content, int width, boolean alignRight) {
            if (open != null) open.close();
            JRootPane root = SwingUtilities.getRootPane(anchor);
            if (root == null) return null;
            JLayeredPane lp = root.getLayeredPane();
            Popover p = new Popover(lp, content);
            Dimension d = p.getPreferredSize();
            int w = Math.max(width, d.width);
            Point a = SwingUtilities.convertPoint(anchor, 0, anchor.getHeight() + 4, lp);
            Point top = SwingUtilities.convertPoint(anchor, 0, 0, lp);
            boolean sideways = !alignRight && top.x + anchor.getWidth() + w < lp.getWidth() && anchor.getWidth() < 300;
            int x = alignRight ? a.x + anchor.getWidth() - w + 10 : a.x - 10;
            int below = lp.getHeight() - a.y - 12, above = top.y - 12;
            int y = a.y, h = Math.min(d.height, below);
            if (d.height > below && above > below) {                  // not enough room below: open upwards
                h = Math.min(d.height, above + anchor.getHeight());
                y = top.y + anchor.getHeight() - h;
                if (sideways) x = top.x + anchor.getWidth() + 6;        // e.g. the profile at the bottom of the sidebar
                else y = top.y - h - 4;
            }
            x = Math.max(8, Math.min(lp.getWidth() - w - 8, x));
            y = Math.max(8, y);
            p.setBounds(x, y, w, h);
            lp.add(p, JLayeredPane.POPUP_LAYER);
            open = p;
            Toolkit.getDefaultToolkit().addAWTEventListener(p.outside, AWTEvent.MOUSE_EVENT_MASK);
            root.registerKeyboardAction(e -> p.close(), "ui.popover.esc", KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
            Anim.run(p, 240, Anim::outCubic, v -> { p.t = v; p.repaint(); }, null);
            p.revalidate();
            return p;
        }

        public static void closeOpen() { if (open != null) open.close(); }

        public void close() {
            Toolkit.getDefaultToolkit().removeAWTEventListener(outside);
            if (open == this) open = null;
            Anim.run(this, 140, Anim::linear, v -> { t = 1 - v; repaint(); }, () -> {
                Rectangle r = getBounds();
                lp.remove(this);
                lp.repaint(r);
            });
        }

        @Override protected boolean isPaintingOrigin() { return true; }

        @Override public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, t))));
            g2.translate(0, Math.round((1 - t) * -8));
            super.paint(g2);
            g2.dispose();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int w = getWidth(), h = getHeight();
            for (int i = 0; i < 10; i++) {
                g2.setColor(new Color(SHADOW.getRed(), SHADOW.getGreen(), SHADOW.getBlue(), dark ? 14 : 6));
                g2.fill(new RoundRectangle2D.Float(10 - i * .6f, 4 + i * .5f, w - 20 + i * 1.2f, h - 14 + i * .6f, 22, 22));
            }
            g2.setColor(WHITE);
            g2.fill(new RoundRectangle2D.Float(4, 0, w - 8, h - 10, 18, 18));
            g2.setColor(LINE);
            g2.draw(new RoundRectangle2D.Float(4.5f, .5f, w - 9, h - 11, 18, 18));
            g2.dispose();
        }
    }

    /** One clickable row for menus and popovers: icon, title, optional detail and keyboard hint. */
    public static JComponent menuItem(String icon, String title, String detail, String hint, Runnable run) {
        HoverRow r = new HoverRow(new BorderLayout(12, 0), HOVER_ROW, () -> { Popover.closeOpen(); run.run(); }) {
            @Override protected void paintComponent(Graphics g) {
                float t = Hover.amount(this);
                if (t > 0) {
                    Graphics2D g2 = smooth(g);
                    g2.setColor(new Color(HOVER_ROW.getRed(), HOVER_ROW.getGreen(), HOVER_ROW.getBlue(), Math.round(255 * t)));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                }
            }
            @Override public boolean contains(int x, int y) { return x >= 0 && x < getWidth() && y >= 0 && y < getHeight(); }
        };
        r.setBorder(new EmptyBorder(8, 10, 8, 12));
        r.add(iconChip(icon, dark ? new Color(0x283349) : SKY, dark ? YELLOW : NAVY, 32), BorderLayout.WEST);
        JPanel text = transparent(new GridLayout(detail == null ? 1 : 2, 1));
        text.add(label(title, F_BOLD, INK));
        if (detail != null) text.add(label(detail, F_SMALL, SUB));
        r.add(text, BorderLayout.CENTER);
        if (hint != null) r.add(kbd(hint), BorderLayout.EAST);
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, detail == null ? 48 : 56));
        return r;
    }

    /** A keyboard key cap, e.g. "Ctrl K". */
    public static JComponent kbd(String keys) {
        JPanel p = transparent(new FlowLayout(FlowLayout.RIGHT, 3, 0));
        for (String k : keys.split(" ")) {
            JLabel l = new JLabel(k) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = smooth(g);
                    g2.setColor(dark ? new Color(0x283349) : new Color(0xF0F4FC));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                    g2.setColor(LINE);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            l.setFont(font(Font.BOLD, 11));
            l.setForeground(SUB);
            l.setBorder(new EmptyBorder(3, 7, 4, 7));
            p.add(l);
        }
        JPanel wrap = transparent(new GridBagLayout());
        wrap.add(p);
        return wrap;
    }

    /**
     * Dims the whole window and shows a centred panel above it (command palette, shortcuts).
     * Esc or a click on the dim area closes it.
     */
    public static final class Overlay extends JComponent {
        private final JLayeredPane lp;
        private final JComponent panel;
        private float t;
        private Runnable onClose;

        private Overlay(JLayeredPane lp, JComponent panel, int width, int top) {
            this.lp = lp;
            this.panel = panel;
            setLayout(null);
            add(panel);
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) { if (!panel.getBounds().contains(e.getPoint())) close(); }
            });
            addMouseMotionListener(new MouseAdapter() { });     // swallow events under the dim layer
            setBounds(0, 0, lp.getWidth(), lp.getHeight());
            Dimension d = panel.getPreferredSize();
            int h = Math.min(d.height, lp.getHeight() - top - 40);
            panel.setBounds((lp.getWidth() - width) / 2, top, width, h);
        }

        public static Overlay show(Component any, JComponent panel, int width, int top) {
            JRootPane root = SwingUtilities.getRootPane(any);
            if (root == null) return null;
            Popover.closeOpen();
            JLayeredPane lp = root.getLayeredPane();
            Overlay o = new Overlay(lp, panel, width, top);
            lp.add(o, JLayeredPane.MODAL_LAYER);
            o.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
            o.getActionMap().put("close", new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) { o.close(); }
            });
            Anim.run(o, 260, Anim::outCubic, v -> { o.t = v; o.repaint(); }, null);
            lp.revalidate();
            return o;
        }

        public Overlay onClose(Runnable r) { onClose = r; return this; }

        public void close() {
            Anim.run(this, 160, Anim::linear, v -> { t = 1 - v; repaint(); }, () -> {
                lp.remove(this);
                lp.repaint();
                if (onClose != null) onClose.run();
            });
        }

        @Override protected boolean isPaintingOrigin() { return true; }

        @Override public void paint(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(new Color(6, 16, 42, Math.round(130 * t)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, t))));
            float s = .96f + .04f * t;
            Rectangle b = panel.getBounds();
            g2.translate(b.getCenterX(), b.y);
            g2.scale(s, s);
            g2.translate(-b.getCenterX(), -b.y + (1 - t) * 14);
            // panel shadow
            for (int i = 0; i < 14; i++) {
                g2.setColor(new Color(0, 0, 0, 7));
                g2.fill(new RoundRectangle2D.Float(b.x - i, b.y - i + 8, b.width + i * 2, b.height + i * 2, 28 + i, 28 + i));
            }
            Graphics2D gc = (Graphics2D) g2.create(b.x, b.y, b.width, b.height);
            panel.paint(gc);
            gc.dispose();
            g2.dispose();
        }
    }

    /** White rounded panel used inside overlays. */
    public static JPanel sheet(LayoutManager lm) {
        JPanel p = new JPanel(lm) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 24, 24));
                g2.setColor(LINE);
                g2.draw(new RoundRectangle2D.Float(.5f, .5f, getWidth() - 1, getHeight() - 1, 24, 24));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }
}
