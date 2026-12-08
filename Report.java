import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Printable reports: a print preview with real pages (header, column titles repeated on every page,
 * page numbers, who printed it and when), portrait or landscape, then the system Print dialog,
 * where "Microsoft Print to PDF" saves a PDF.
 *
 * A report is made of parts (for example one per financial statement); each part starts on a new page.
 */
public final class Report {
    public static final int NORMAL = 0, TOTAL = 1, SECTION = 2, GRAND = 3, HEAD = 4;

    /** One titled table: columns, rows and an optional "Prepared by / Approved by" block. */
    public static final class Part {
        final String title, subtitle;
        final String[] cols;
        final float[] widths;
        final boolean[] right;
        final List<String[]> rows = new ArrayList<>();
        final List<Integer> styles = new ArrayList<>();
        String[] groups;            // optional labels over pairs of columns (the worksheet's six sections)
        int groupFrom;              // first column the groups start at
        float fontSize = 9f;
        boolean signatures;

        /** widths are relative; columns whose index is in rightAligned are numbers (right-aligned). */
        public Part(String title, String subtitle, String[] cols, float[] widths, int... rightAligned) {
            this.title = title; this.subtitle = subtitle == null ? "" : subtitle;
            this.cols = cols; this.widths = widths;
            this.right = new boolean[cols.length];
            for (int i : rightAligned) right[i] = true;
        }
        public Part row(int style, String... cells) { rows.add(cells); styles.add(style); return this; }
        public Part groups(int from, String... labels) { groupFrom = from; groups = labels; return this; }
        public Part font(float size) { fontSize = size; return this; }
        public Part signatures() { signatures = true; return this; }
    }

    private final String name;
    private final List<Part> parts = new ArrayList<>();
    private boolean landscape;
    private String printedBy = "";

    public Report(String name) { this.name = name; }
    public Report add(Part p) { parts.add(p); return this; }
    public Report landscape(boolean l) { landscape = l; return this; }

    // ================================================================ page layout
    private static final float HEADER = 64, FOOTER = 26, SIGN = 70;

    private static final class Page {
        final Part part; final int from, to; final boolean sign;
        Page(Part part, int from, int to, boolean sign) { this.part = part; this.from = from; this.to = to; this.sign = sign; }
    }

    private static float rowH(Part p) { return p.fontSize * 1.75f; }

    private List<Page> paginate(PageFormat pf) {
        List<Page> pages = new ArrayList<>();
        for (Part p : parts) {
            float rh = rowH(p);
            float body = (float) pf.getImageableHeight() - HEADER - FOOTER - rh * (p.groups != null ? 2 : 1) - 6;
            int per = Math.max(1, (int) (body / rh));
            int n = p.rows.size();
            if (n == 0) { pages.add(new Page(p, 0, 0, p.signatures)); continue; }
            for (int i = 0; i < n; i += per) {
                int to = Math.min(n, i + per);
                boolean last = to == n;
                boolean room = (per - (to - i)) * rh >= SIGN;
                pages.add(new Page(p, i, to, last && p.signatures && room));
                if (last && p.signatures && !room) pages.add(new Page(p, n, n, true));
            }
        }
        return pages;
    }

    private PageFormat defaultFormat(PrinterJob job) {
        PageFormat pf = job.defaultPage();
        Paper paper = pf.getPaper();
        double m = 36;   // half-inch margins
        paper.setImageableArea(m, m, paper.getWidth() - 2 * m, paper.getHeight() - 2 * m);
        pf.setPaper(paper);
        pf.setOrientation(landscape ? PageFormat.LANDSCAPE : PageFormat.PORTRAIT);
        return pf;
    }

    // ================================================================ drawing one page
    private static final Color NAVY = new Color(0x0B2A6F), INK = new Color(0x1B2233), SUB = new Color(0x5B6478),
            RULE = new Color(0xC9D1E3), HEAD_BG = new Color(0xE8EDF7), SECTION_BG = new Color(0xF3F6FB),
            GRAND_BG = new Color(0xFFF3C9), GOLD = new Color(0xE0A800);

    private void paintPage(Graphics2D g, PageFormat pf, List<Page> pages, int index) {
        Page pg = pages.get(index);
        Part p = pg.part;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        float x0 = (float) pf.getImageableX(), y0 = (float) pf.getImageableY();
        float w = (float) pf.getImageableWidth(), h = (float) pf.getImageableHeight();

        // brand line
        g.setFont(Ui.font(Font.BOLD, 10));
        g.setColor(NAVY);
        g.drawString("Fin", x0, y0 + 10);
        float fw = g.getFontMetrics().stringWidth("Fin");
        g.setColor(GOLD);
        g.drawString("Track", x0 + fw, y0 + 10);
        g.setFont(Ui.font(Font.PLAIN, 8));
        g.setColor(SUB);
        g.drawString("Accounting Worksheet System", x0 + fw + g.getFontMetrics(Ui.font(Font.BOLD, 10)).stringWidth("Track") + 6, y0 + 10);
        String rn = name;
        g.drawString(rn, x0 + w - g.getFontMetrics().stringWidth(rn), y0 + 10);
        g.setColor(GOLD);
        g.fill(new Rectangle2D.Float(x0, y0 + 15, w, 1.4f));

        // title block
        g.setFont(Ui.display(Font.BOLD, 15));
        g.setColor(NAVY);
        String title = p.title + (pg.from > 0 ? "  (continued)" : "");
        centre(g, title, x0, w, y0 + 36);
        g.setFont(Ui.font(Font.PLAIN, 9));
        g.setColor(SUB);
        centre(g, p.subtitle, x0, w, y0 + 50);

        // column positions
        float total = 0;
        for (float f : p.widths) total += f;
        float[] cx = new float[p.cols.length + 1];
        cx[0] = x0;
        for (int i = 0; i < p.cols.length; i++) cx[i + 1] = cx[i] + w * p.widths[i] / total;
        float rh = rowH(p), y = y0 + HEADER;
        Font plain = Ui.font(Font.PLAIN, p.fontSize), bold = Ui.font(Font.BOLD, p.fontSize);

        // column headers (repeated on every page)
        if (p.groups != null) {
            g.setColor(NAVY);
            g.fill(new Rectangle2D.Float(x0, y, w, rh));
            g.setFont(bold);
            g.setColor(Color.WHITE);
            for (int k = 0; k < p.groups.length; k++) {
                int c = p.groupFrom + k * 2;
                if (c + 1 >= cx.length) break;
                float a = cx[c], b = cx[Math.min(cx.length - 1, c + 2)];
                g.drawString(fit(g, p.groups[k], b - a - 4), a + (b - a - g.getFontMetrics().stringWidth(fit(g, p.groups[k], b - a - 4))) / 2, y + rh * 0.68f);
                if (k > 0) { g.setColor(new Color(255, 255, 255, 90)); g.draw(new Line2D.Float(a, y + 2, a, y + rh - 2)); g.setColor(Color.WHITE); }
            }
            y += rh;
        }
        g.setColor(HEAD_BG);
        g.fill(new Rectangle2D.Float(x0, y, w, rh));
        g.setFont(bold);
        g.setColor(NAVY);
        for (int i = 0; i < p.cols.length; i++) cell(g, p.cols[i], cx[i], cx[i + 1], y, rh, p.right[i]);
        g.setColor(NAVY);
        g.fill(new Rectangle2D.Float(x0, y + rh - 1f, w, 1f));
        y += rh;

        // rows
        for (int r = pg.from; r < pg.to; r++) {
            String[] cells = p.rows.get(r);
            int st = p.styles.get(r);
            if (st == SECTION) { g.setColor(SECTION_BG); g.fill(new Rectangle2D.Float(x0, y, w, rh)); }
            if (st == GRAND) { g.setColor(GRAND_BG); g.fill(new Rectangle2D.Float(x0, y, w, rh)); }
            g.setFont(st == NORMAL ? plain : bold);
            g.setColor(st == SECTION ? NAVY : INK);
            for (int i = 0; i < p.cols.length && i < cells.length; i++) cell(g, cells[i], cx[i], cx[i + 1], y, rh, p.right[i]);
            if (st == TOTAL || st == GRAND) {   // rule above the amounts, double rule under grand totals
                g.setColor(INK);
                g.setStroke(new BasicStroke(0.6f));
                for (int i = 0; i < p.cols.length && i < cells.length; i++)
                    if (p.right[i] && cells[i] != null && !cells[i].isEmpty()) {
                        g.draw(new Line2D.Float(cx[i] + 6, y + 0.5f, cx[i + 1] - 4, y + 0.5f));
                        if (st == GRAND) {
                            g.draw(new Line2D.Float(cx[i] + 6, y + rh - 2.5f, cx[i + 1] - 4, y + rh - 2.5f));
                            g.draw(new Line2D.Float(cx[i] + 6, y + rh - 1f, cx[i + 1] - 4, y + rh - 1f));
                        }
                    }
            } else {
                g.setColor(new Color(0xEDF0F6));
                g.fill(new Rectangle2D.Float(x0, y + rh - 0.5f, w, 0.5f));
            }
            y += rh;
        }
        if (p.rows.isEmpty()) {
            g.setFont(plain);
            g.setColor(SUB);
            g.drawString("Nothing to show.", x0 + 6, y + rh * 0.7f);
        }

        // signatures
        if (pg.sign) {
            float sy = y0 + h - FOOTER - 22;
            g.setFont(Ui.font(Font.PLAIN, 8.5f));
            String[] who = {"Prepared by", "Checked by", "Approved by"};
            float colW = w / 3f;
            for (int i = 0; i < 3; i++) {
                float a = x0 + i * colW + 10, b = a + colW - 30;
                g.setColor(INK);
                g.setStroke(new BasicStroke(0.7f));
                g.draw(new Line2D.Float(a, sy, b, sy));
                g.setColor(SUB);
                g.drawString(who[i], a, sy + 11);
                if (i == 0 && !printedBy.isEmpty()) {
                    g.setColor(INK);
                    g.drawString(printedBy, a, sy - 4);
                }
            }
        }

        // footer
        g.setColor(RULE);
        g.fill(new Rectangle2D.Float(x0, y0 + h - FOOTER + 6, w, 0.6f));
        g.setFont(Ui.font(Font.PLAIN, 7.5f));
        g.setColor(SUB);
        String left = "Printed " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy  h:mm a"))
                + (printedBy.isEmpty() ? "" : "  by " + printedBy) + "   ·   FinTrack " + "· " + Db.where().replaceFirst("^[^@]*@", "");
        g.drawString(left, x0, y0 + h - 6);
        String pn = "Page " + (index + 1) + " of " + pages.size();
        g.drawString(pn, x0 + w - g.getFontMetrics().stringWidth(pn), y0 + h - 6);
    }

    private static void centre(Graphics2D g, String s, float x0, float w, float y) {
        g.drawString(s, x0 + (w - g.getFontMetrics().stringWidth(s)) / 2, y);
    }

    private static void cell(Graphics2D g, String s, float a, float b, float y, float rh, boolean right) {
        if (s == null || s.isEmpty()) return;
        float pad = 5, room = b - a - pad * 2;
        String t = right ? s.trim() : s.replaceAll("\\s+$", "");
        // keep the indentation the screens use (leading spaces), but measured in this font
        int lead = 0;
        while (!right && lead < t.length() && t.charAt(lead) == ' ') lead++;
        float indent = Math.min(room / 3, lead * g.getFontMetrics().charWidth(' '));
        t = t.substring(lead);
        // shrink the text a little to fit before cutting it (amounts are never cut)
        Font base = g.getFont();
        float size = base.getSize2D();
        while (g.getFontMetrics().stringWidth(t) > room - indent && size > base.getSize2D() * (right ? 0.6f : 0.8f)) {
            size -= 0.25f;
            g.setFont(base.deriveFont(size));
        }
        if (!right) t = fit(g, t, room - indent);
        float tx = right ? b - pad - g.getFontMetrics().stringWidth(t) : a + pad + indent;
        g.drawString(t, tx, y + rh * 0.68f);
        g.setFont(base);
    }

    private static String fit(Graphics2D g, String s, float room) {
        FontMetrics fm = g.getFontMetrics();
        if (fm.stringWidth(s) <= room) return s;
        String e = "…";
        int n = s.length();
        while (n > 0 && fm.stringWidth(s.substring(0, n) + e) > room) n--;
        return s.substring(0, n) + e;
    }

    // ================================================================ preview + print
    /** Opens the print preview, starting at the first page of part startPart. */
    public void preview(Component parent, Model.User by, int startPart) {
        printedBy = by == null ? "" : by.fullName;
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (parent instanceof Window) owner = (Window) parent;
        new Preview(owner, by, startPart).setVisible(true);
    }

    private final class Preview extends JDialog {
        private final PrinterJob job = PrinterJob.getPrinterJob();
        private PageFormat pf;
        private List<Page> pages;
        private int index;
        private final JLabel pageLabel = Ui.label("", Ui.F_BOLD, Ui.INK);
        private final JComponent sheet;
        private final Model.User by;

        Preview(Window owner, Model.User by, int startPart) {
            super(owner, "Print preview - " + name, ModalityType.APPLICATION_MODAL);
            this.by = by;
            pf = defaultFormat(job);
            pages = paginate(pf);
            if (startPart > 0 && startPart < parts.size())
                for (int i = 0; i < pages.size(); i++) if (pages.get(i).part == parts.get(startPart)) { index = i; break; }

            sheet = new JComponent() {
                @Override public Dimension getPreferredSize() {
                    double s = scale();
                    return new Dimension((int) (pf.getWidth() * s) + 60, (int) (pf.getHeight() * s) + 60);
                }
                @Override protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    double s = scale();
                    int pw = (int) (pf.getWidth() * s), ph = (int) (pf.getHeight() * s);
                    int px = (getWidth() - pw) / 2, py = 30;
                    g.setColor(new Color(0, 0, 0, 40));
                    g.fillRect(px + 4, py + 6, pw, ph);
                    g.setColor(Color.WHITE);
                    g.fillRect(px, py, pw, ph);
                    g.translate(px, py);
                    g.scale(s, s);
                    g.clip(new Rectangle2D.Double(0, 0, pf.getWidth(), pf.getHeight()));
                    paintPage(g, pf, pages, index);
                    g.dispose();
                }
            };
            JScrollPane scroll = new JScrollPane(sheet);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(Ui.isDark() ? new Color(0x171A20) : new Color(0xE4E8F0));
            scroll.getVerticalScrollBar().setUnitIncrement(24);
            Ui.slim(scroll);

            Ui.Pill prev = Ui.outline("‹ Previous"), next = Ui.outline("Next ›");
            prev.addActionListener(e -> go(index - 1));
            next.addActionListener(e -> go(index + 1));
            Ui.Toggle orient = new Ui.Toggle(new String[]{"Portrait", "Landscape"}, landscape ? 1 : 0, Ui.TOGGLE_ON, Ui.TOGGLE_TEXT);
            orient.onChange(() -> {
                landscape = orient.selected() == 1;
                pf.setOrientation(landscape ? PageFormat.LANDSCAPE : PageFormat.PORTRAIT);
                pages = paginate(pf);
                go(0);
                sheet.revalidate();
            });
            Ui.Pill print = Ui.isDark() ? Ui.primary("Print…") : Ui.navy("Print…");
            print.setIcon(new Ui.Ico("print", 16, Ui.isDark() ? Ui.NAVY : Color.WHITE));
            print.setIconTextGap(8);
            print.setToolTipText("Choose a printer, or \"Microsoft Print to PDF\" to save a PDF");
            print.addActionListener(e -> print());
            Ui.Pill close = Ui.outline("Close");
            close.addActionListener(e -> dispose());

            JPanel bar = new JPanel(new BorderLayout(12, 0));
            bar.setBackground(Ui.WHITE);
            bar.setBorder(new EmptyBorder(14, 18, 14, 18));
            JPanel left = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
            left.add(Ui.label(name, Ui.F_H2, Ui.HEAD));
            left.add(Box.createHorizontalStrut(10));
            left.add(prev);
            left.add(pageLabel);
            left.add(next);
            JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.add(orient);
            right.add(print);
            right.add(close);
            bar.add(left, BorderLayout.WEST);
            bar.add(right, BorderLayout.EAST);

            JPanel root = new JPanel(new BorderLayout());
            root.add(bar, BorderLayout.NORTH);
            root.add(scroll, BorderLayout.CENTER);
            setContentPane(root);
            getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
            getRootPane().registerKeyboardAction(e -> go(index + 1), KeyStroke.getKeyStroke("PAGE_DOWN"), JComponent.WHEN_IN_FOCUSED_WINDOW);
            getRootPane().registerKeyboardAction(e -> go(index - 1), KeyStroke.getKeyStroke("PAGE_UP"), JComponent.WHEN_IN_FOCUSED_WINDOW);
            go(index);
            Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            setSize(Math.min(1180, screen.width - 40), Math.min(980, screen.height - 40));
            setLocationRelativeTo(owner);
        }

        /** Fits the page to the window width (but no bigger than 1.6x). */
        private double scale() {
            double avail = Math.max(400, getContentPane().getWidth() - 80);
            return Math.min(1.6, avail / pf.getWidth());
        }

        private void go(int i) {
            index = Math.max(0, Math.min(pages.size() - 1, i));
            pageLabel.setText("Page " + (index + 1) + " of " + pages.size());
            sheet.revalidate();
            sheet.repaint();
        }

        private void print() {
            job.setJobName("FinTrack - " + name);
            job.setPrintable((g, format, i) -> {
                List<Page> ps = paginate(format);
                if (i >= ps.size()) return Printable.NO_SUCH_PAGE;
                paintPage((Graphics2D) g, format, ps, i);
                return Printable.PAGE_EXISTS;
            }, pf);
            if (!job.printDialog()) return;
            try {
                job.print();
                if (by != null) Db.log(by, null, "printed the " + name);
                Ui.toast(getOwner(), "Sent " + name + " to the printer.");
                dispose();
            } catch (PrinterException ex) {
                Ui.error(this, "Couldn't print: " + ex.getMessage());
            }
        }
    }
}
