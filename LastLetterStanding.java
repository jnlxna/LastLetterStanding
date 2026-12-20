import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.font.GlyphVector;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

/**
 * LAST LETTER STANDING - a Hangman-style word game (Java Swing).
 *
 * Optional assets (the game runs without them, using drawn placeholders):
 *   assets/logo.png, foods.png, films.png, science.png, objects.png
 *   assets/music.wav          (looping background music; otherwise a built-in tune plays)
 *   assets/fonts/*.ttf        (Kirang Haerang, Klee One, Poppins)
 *
 * Compile:  javac -encoding UTF-8 LastLetterStanding.java
 * Run:      java LastLetterStanding
 */
public class LastLetterStanding extends JFrame {

    // ------------------------------------------------------------------ data
    static final String[] ROUNDS = {"Easy", "Medium", "Hard"};
    static final int WORDS_PER_ROUND = 5;
    static final int MAX_LIVES = 6;

    enum Cat {
        FOODS("Foods", "Foods", 0xFF8080, "foods", new String[][][]{
            {{"Cake", "Usually you\u2019ll see it in a birthday celebration."},
             {"Chocolate", "Ground cacao turned into the world\u2019s favourite treat."},
             {"Mango", "It is the national fruit of the Philippines."},
             {"Pineapple", "Spiky outside, sweet yellow rings inside."},
             {"Popcorn", "Kernels that explode when heated."}},
            {{"Honey", "A sweet, viscous liquid made by bees from flower nectar."},
             {"Mozzarella", "Soft white cheese that stretches when melted."},
             {"Soup", "A primarily liquid food made by simmering meat, fish, vegetables, legumes, or grains in water, stock, or broth\u2014usually served hot."},
             {"Strawberry", "Red berry that wears its seeds on the outside."},
             {"Tempura", "Light batter, hot oil, vegetables or prawns."}},
            {{"Curry", "Spiced sauce dish with countless regional forms; also a common recipe for chicken."},
             {"Dumpling", "Filling wrapped in dough and steamed or fried."},
             {"Pumpkin", "Autumn squash that also becomes a lantern."},
             {"Salmon", "Pink oily fish that swims upstream to spawn."},
             {"Waffle", "Batter cooked in a grid that holds syrup."}}}),

        FILMS("Films", "Films", 0xFFDE6B, "films", new String[][][]{
            {{"Audition", "What actors do to get the part/character they want."},
             {"Dialogue", "What the characters say to each other."},
             {"Ovation", "When the audience stands up."},
             {"Poster", "The whole film in one image."},
             {"Voiceover", "A narrator you hear but never see."}},
            {{"Cinematography", "How the film is lit and framed."},
             {"Closeup", "Everything that matters is in the face."},
             {"Mystery", "The audience is a detective too."},
             {"Splice", "Joining two shots together."},
             {"Trilogy", "Three films, one story."}},
            {{"Biopic", "A real life, compressed to two hours."},
             {"Blockbuster", "Built to fill every screen at once."},
             {"Clapperboard", "Snaps to sync picture and sound."},
             {"Franchise", "When the story becomes a business."},
             {"Screenplay", "The script, formatted to the page-per-minute rule."}}}),

        SCIENCE("Science", "Science", 0xABFF94, "science", new String[][][]{
            {{"Ecosystem", "Everything living in a place, plus the place."},
             {"Photosynthesis", "Light, water and carbon dioxide become sugar."},
             {"Organism", "Any individual living thing."},
             {"Oxygen", "Essential for life; its atomic number in the periodic table is 8."},
             {"Solution", "One substance dissolved evenly in another."}},
            {{"Calcium", "The element your bones are built from."},
             {"Frequency", "How many times something happens per second."},
             {"Graphite", "Pure carbon, and the lead in a pencil."},
             {"Mercury", "The only metal liquid at room temperature."},
             {"Virus", "Cannot reproduce without a host cell."}},
            {{"Chlorophyll", "The pigment that makes plants green."},
             {"Galaxy", "Billions of stars held together by gravity."},
             {"Paleontology", "Scientific study of ancient life on Earth."},
             {"Oscillation", "Repetitive back-and-forth variation."},
             {"Thermodynamics", "Heat, work, and energy transfer."}}}),

        OBJECTS("Everyday Objects", "Everyday\nObjects", 0x8FADFF, "objects", new String[][][]{
            {{"Bed", "A piece of furniture used for sleeping, resting, or relaxing."},
             {"Camera", "An electronic device that is used to capture your favorite moments."},
             {"Fridge", "Where foods and beverages are usually stored."},
             {"Key", "Used to unlock doors and padlocks."},
             {"Saucer", "A small, shallow, round dish that is commonly placed under a tea or coffee cup to catch drips and protect surfaces."}},
            {{"Cassette", "A compact, sealed plastic housing containing magnetic tape used to record, store, or play back audio, video, or data."},
             {"Headphones", "Worn around the head over the ears that can be used for music listening, gaming, office calls, etc."},
             {"Kettle", "Used to boil water for coffee, tea, or instant noodles."},
             {"Notebook", "A blank book where one can write anything they want."},
             {"Toothbrush", "An oral hygiene tool that should be replaced every three (3) months."}},
            {{"Blinds", "A window covering that rolls or folds up out of the way."},
             {"Bucket", "Carrying water for mopping, washing cars, or pairing with a dipper."},
             {"Shelf", "Can be used to store items; usually books are stored here."},
             {"Tumbler", "A container that can be used for water, coffee, or iced drinks."},
             {"Whisk", "Used for beating eggs, emulsifying dressings, making batters, or whipping cream."}}});

        final String label, menuLabel, asset;
        final Color color;
        final String[][][] words; // [round][word][0=answer,1=clue]

        Cat(String label, String menuLabel, int rgb, String asset, String[][][] words) {
            this.label = label; this.menuLabel = menuLabel; this.color = new Color(rgb);
            this.asset = asset; this.words = words;
        }
    }

    // ---------------------------------------------------------------- styling
    static final Color PURPLE = new Color(0x9B6AC4);
    static final Color CREAM = new Color(0xFFDFAA);
    static final Color TITLE_YELLOW = new Color(0xF4FF8A);
    static final Color BTN_PURPLE = new Color(0xC986FF);
    static final Color QUIT_RED = new Color(0xFF0000);
    static final Color KEY_COLOR = new Color(0xE8F8D0);
    static final Color FIELD_COLOR = new Color(0xDDB6EE);
    static final Color GUESS_COLOR = new Color(0xEDE6B8);

    static final class Fonts {
        static final Set<String> FAMILIES = new HashSet<>();
        static {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            File[] fs = new File("assets/fonts").listFiles((d, n) -> {
                String l = n.toLowerCase();
                return l.endsWith(".ttf") || l.endsWith(".otf");
            });
            if (fs != null) for (File f : fs) {
                try { ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, f)); } catch (Exception ignored) { }
            }
            FAMILIES.addAll(Arrays.asList(ge.getAvailableFontFamilyNames()));
        }
        static Font pick(int style, float size, String... names) {
            for (String n : names) if (FAMILIES.contains(n)) return new Font(n, Font.PLAIN, 1).deriveFont(style, size);
            return new Font("SansSerif", Font.PLAIN, 1).deriveFont(style, size);
        }
        /** Headings: Kirang Haerang */
        static Font display(float s) { return pick(Font.PLAIN, s, "Kirang Haerang", "Comic Sans MS", "Chalkboard SE"); }
        /** Body text: Klee One */
        static Font body(float s) { return pick(Font.BOLD, s, "Klee One", "Comic Sans MS"); }
        /** UI (keys, input, buttons): Poppins */
        static Font ui(float s, int style) { return pick(style, s, "Poppins", "Segoe UI", "SansSerif"); }
    }

    static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    static void drawOutlined(Graphics2D g, String line, Font f, float x, float y,
                             Color fill, Color outline, float stroke) {
        GlyphVector gv = f.createGlyphVector(g.getFontRenderContext(), line);
        Shape s = gv.getOutline(x, y);
        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.translate(2, 3);
        g.setColor(new Color(0, 0, 0, 90));
        g.draw(s); g.fill(s);
        g.translate(-2, -3);
        g.setColor(outline); g.draw(s);
        g.setColor(fill); g.fill(s);
        g.setStroke(old);
    }

    static List<String> wrap(String text, FontMetrics fm, int maxW) {
        List<String> out = new ArrayList<>();
        for (String para : text.split("\n")) {
            StringBuilder cur = new StringBuilder();
            for (String w : para.split(" ")) {
                String test = cur.length() == 0 ? w : cur + " " + w;
                if (cur.length() > 0 && fm.stringWidth(test) > maxW) {
                    out.add(cur.toString());
                    cur = new StringBuilder(w);
                } else cur = new StringBuilder(test);
            }
            out.add(cur.toString());
        }
        return out;
    }

    static final Map<String, Image> IMAGES = new HashMap<>();
    static Image image(String name) {
        if (!IMAGES.containsKey(name)) {
            Image img = null;
            try {
                File f = new File("assets/" + name + ".png");
                if (f.exists()) img = ImageIO.read(f);
            } catch (Exception ignored) { }
            IMAGES.put(name, img);
        }
        return IMAGES.get(name);
    }

    static void drawImageFit(Graphics2D g, Image img, int x, int y, int w, int h) {
        double s = Math.min(w / (double) img.getWidth(null), h / (double) img.getHeight(null));
        int iw = (int) (img.getWidth(null) * s), ih = (int) (img.getHeight(null) * s);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(img, x + (w - iw) / 2, y + (h - ih) / 2, iw, ih, null);
    }

    // ------------------------------------------------------------- components
    /** Outlined, optionally clickable text (multi-line / word wrapped). */
    static class OutlineLabel extends JComponent {
        String text; Color fill, outline = Color.BLACK; float stroke = 5f;
        Runnable onClick; boolean hover;

        OutlineLabel(String text, Font f, Color fill) {
            this.text = text; this.fill = fill; setFont(f); setOpaque(false);
        }
        OutlineLabel clickable(Runnable r) {
            onClick = r; setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                public void mousePressed(MouseEvent e) { if (onClick != null) onClick.run(); }
            });
            return this;
        }
        void setText(String t) { text = t; repaint(); }
        @Override public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) return super.getPreferredSize();
            FontMetrics fm = getFontMetrics(getFont());
            String[] ls = text.split("\n");
            int w = 0;
            for (String l : ls) w = Math.max(w, fm.stringWidth(l));
            return new Dimension(w + 30, fm.getHeight() * ls.length + 16);
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            Font f = getFont(); FontMetrics fm = g.getFontMetrics(f);
            List<String> lines = wrap(text, fm, getWidth() - 14);
            if (hover) {
                g.translate(getWidth() / 2.0, getHeight() / 2.0);
                g.scale(1.07, 1.07);
                g.translate(-getWidth() / 2.0, -getHeight() / 2.0);
            }
            int total = lines.size() * fm.getHeight();
            float y = (getHeight() - total) / 2f + fm.getAscent();
            for (String line : lines) {
                drawOutlined(g, line, f, (getWidth() - fm.stringWidth(line)) / 2f, y, fill, outline, stroke);
                y += fm.getHeight();
            }
            g.dispose();
        }
    }

    /** Rounded button used for keyboard letters and GUESS. */
    static class RoundButton extends JButton {
        Color fill; int state; // 0 normal, 1 correct, 2 wrong
        RoundButton(String t, Font f, Color fill) {
            super(t); this.fill = fill; setFont(f);
            setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(0, 0, 0, 0));
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            Color c = fill;
            if (state == 1) c = new Color(0x7ED957);
            else if (state == 2) c = new Color(0xF4A0A0);
            else if (getModel().isRollover() && isEnabled()) c = c.darker();
            int w = getWidth(), h = getHeight();
            g.setColor(c); g.fillRoundRect(1, 1, w - 3, h - 3, h, h);
            g.setColor(Color.BLACK); g.setStroke(new BasicStroke(1.8f));
            g.drawRoundRect(1, 1, w - 3, h - 3, h, h);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(state == 0 ? Color.BLACK : new Color(0, 0, 0, 150));
            g.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    /** Rounded lavender text field. */
    static class RoundField extends JTextField {
        RoundField(Font f) {
            setFont(f); setOpaque(false); setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
            setHorizontalAlignment(CENTER);
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            g.setColor(FIELD_COLOR); g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, getHeight(), getHeight());
            g.setColor(Color.BLACK); g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, getHeight(), getHeight());
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /** On/Off music switch. */
    static class ToggleSwitch extends JComponent {
        boolean on = true;
        ToggleSwitch(java.util.function.Consumer<Boolean> listener) {
            setPreferredSize(new Dimension(130, 70));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) { on = !on; repaint(); listener.accept(on); }
            });
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            int w = getWidth() - 4, h = 50, y = (getHeight() - h) / 2;
            g.setColor(on ? new Color(0x33EE4D) : new Color(0xC8C8C8));
            g.fillRoundRect(2, y, w, h, h, h);
            g.setColor(new Color(0x222222)); g.setStroke(new BasicStroke(3f));
            g.drawRoundRect(2, y, w, h, h, h);
            int d = 62, kx = on ? getWidth() - d - 2 : 2;
            g.setColor(new Color(0x202020));
            g.fillOval(kx, getHeight() / 2 - d / 2, d, d);
            g.dispose();
        }
    }

    /** Back arrow on the category screen. */
    static class BackArrow extends JComponent {
        BackArrow(Runnable r) {
            setPreferredSize(new Dimension(110, 90));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) { r.run(); }
            });
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            Path2D p = new Path2D.Double();
            p.moveTo(10, 30); p.lineTo(45, 5); p.lineTo(45, 20);
            p.curveTo(85, 10, 105, 40, 95, 80);
            p.curveTo(88, 50, 70, 42, 45, 46);
            p.lineTo(45, 58); p.closePath();
            g.translate(2, 3); g.setColor(new Color(0, 0, 0, 90)); g.fill(p); g.translate(-2, -3);
            g.setColor(new Color(0xFFFF9E)); g.fill(p);
            g.setColor(Color.BLACK); g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
            g.dispose();
        }
    }

    // --------------------------------------------------------------- icons
    static void outline(Graphics2D g, Shape s, Color c) {
        g.setColor(c); g.fill(s);
        g.setColor(new Color(0x2A1A10)); g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(s);
    }

    static void drawIcon(Graphics2D g0, Cat cat, int x, int y, int w, int h) {
        Image img = image(cat.asset);
        if (img != null) { drawImageFit(g0, img, x, y, w, h); return; }
        Graphics2D g = (Graphics2D) g0.create(); aa(g);
        double s = Math.min(w, h) / 200.0;
        g.translate(x + w / 2.0, y + h / 2.0); g.scale(s, s);
        switch (cat) {
            case FOODS:
                outline(g, new Arc2D.Double(-80, -80, 160, 130, 0, 180, Arc2D.CHORD), new Color(0xE8A04A));
                outline(g, new RoundRectangle2D.Double(-85, -15, 170, 22, 22, 22), new Color(0x7ED957));
                outline(g, new RoundRectangle2D.Double(-80, 7, 160, 24, 24, 24), new Color(0x7A3E1C));
                outline(g, new RoundRectangle2D.Double(-78, 31, 156, 30, 24, 24), new Color(0xE8A04A));
                break;
            case FILMS:
                g.rotate(-0.12);
                outline(g, new Rectangle2D.Double(-80, -25, 160, 95), new Color(0x222222));
                g.setColor(new Color(0xE0A030)); g.setStroke(new BasicStroke(3f));
                g.drawLine(-70, 5, 70, 5); g.drawLine(-70, 40, 70, 40);
                g.drawLine(-25, -20, -25, 65); g.drawLine(25, -20, 25, 65);
                g.rotate(-0.1, -80, -25);
                for (int i = 0; i < 8; i++)
                    outline(g, new Rectangle2D.Double(-80 + i * 20, -58, 20, 30), i % 2 == 0 ? new Color(0xC0392B) : Color.WHITE);
                break;
            case SCIENCE:
                outline(g, new Ellipse2D.Double(-75, -70, 110, 110), new Color(0x3DB8F5));
                g.setColor(new Color(0x7ED957));
                g.fill(new Ellipse2D.Double(-60, -45, 38, 28)); g.fill(new Ellipse2D.Double(-25, -20, 40, 34));
                outline(g, new Ellipse2D.Double(-70, 40, 60, 24), new Color(0x7A4A28));
                outline(g, new Ellipse2D.Double(-70, 5, 36, 24), new Color(0x4FB84A));
                Path2D flask = new Path2D.Double();
                flask.moveTo(25, -30); flask.lineTo(60, -30); flask.lineTo(60, 5);
                flask.lineTo(88, 60); flask.lineTo(0, 60); flask.lineTo(25, 5); flask.closePath();
                outline(g, flask, new Color(0xFAF3E6));
                g.setColor(new Color(0x7ED957)); g.fill(new Rectangle2D.Double(8, 36, 72, 20));
                break;
            default: // OBJECTS - backpack
                outline(g, new Arc2D.Double(-25, -85, 50, 40, 0, 180, Arc2D.OPEN), new Color(0x333333));
                outline(g, new RoundRectangle2D.Double(-62, -65, 124, 140, 50, 50), new Color(0x2F5BE0));
                outline(g, new RoundRectangle2D.Double(-42, 5, 84, 55, 20, 20), new Color(0x2448B8));
                g.setColor(new Color(0xFFC21A)); g.fill(new Rectangle2D.Double(-62, -20, 124, 8));
                g.setColor(new Color(0xFF3D78));
                g.fill(new Ellipse2D.Double(-22, 16, 24, 24)); g.fill(new Ellipse2D.Double(0, 16, 24, 24));
                g.fill(new Polygon(new int[]{-21, 23, 1}, new int[]{33, 33, 56}, 3));
        }
        g.dispose();
    }

    /** One clickable category on the "Choose Category" screen. */
    static class CategoryCard extends JComponent {
        final Cat cat; boolean hover;
        CategoryCard(Cat cat, Runnable r) {
            this.cat = cat;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                public void mousePressed(MouseEvent e) { r.run(); }
            });
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            if (hover) {
                g.translate(getWidth() / 2.0, getHeight() / 2.0); g.scale(1.07, 1.07);
                g.translate(-getWidth() / 2.0, -getHeight() / 2.0);
            }
            int iconH = (int) (getHeight() * 0.62);
            drawIcon(g, cat, 10, 0, getWidth() - 20, iconH);
            Font f = Fonts.display(44);
            FontMetrics fm = g.getFontMetrics(f);
            List<String> lines = wrap(cat.menuLabel, fm, getWidth());
            float y = iconH + 10 + fm.getAscent();
            for (String l : lines) {
                drawOutlined(g, l, f, (getWidth() - fm.stringWidth(l)) / 2f, y, cat.color, Color.BLACK, 5f);
                y += fm.getHeight() - 8;
            }
            g.dispose();
        }
    }

    static class LogoComponent extends JComponent {
        LogoComponent() { setPreferredSize(new Dimension(440, 320)); }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            Image img = image("logo");
            if (img != null) { drawImageFit(g, img, 0, 0, getWidth(), getHeight()); g.dispose(); return; }
            RoundRectangle2D blob = new RoundRectangle2D.Double(20, 15, getWidth() - 40, getHeight() - 40, 70, 70);
            g.translate(6, 6); g.setColor(Color.WHITE); g.fill(blob); g.translate(-6, -6);
            g.setColor(CREAM); g.fill(blob);
            g.setColor(Color.BLACK); g.setStroke(new BasicStroke(4f)); g.draw(blob);
            String[] t = {"LAST", "LETTER", "STANDING"};
            float[] sz = {46, 64, 70};
            int y = 80;
            for (int i = 0; i < 3; i++) {
                Font f = Fonts.display(sz[i]);
                FontMetrics fm = g.getFontMetrics(f);
                g.setFont(f); g.setColor(Color.BLACK);
                g.drawString(t[i], (getWidth() - fm.stringWidth(t[i])) / 2, y);
                y += i == 0 ? 58 : 66;
            }
            // little hanging stickman
            int cx = getWidth() - 70;
            g.setColor(new Color(0xB5481E)); g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(cx, 30, cx, 55); g.drawOval(cx - 9, 55, 18, 18);
            g.drawLine(cx, 73, cx, 110); g.drawLine(cx, 82, cx - 14, 98); g.drawLine(cx, 82, cx + 14, 98);
            g.drawLine(cx, 110, cx - 12, 135); g.drawLine(cx, 110, cx + 12, 135);
            g.dispose();
        }
    }

    static class HangmanCanvas extends JComponent {
        int wrong;
        int lives = MAX_LIVES;
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            double s = Math.min(getWidth() / 270.0, getHeight() / 300.0);
            g.translate((getWidth() - 270 * s) / 2, (getHeight() - 300 * s) / 2); g.scale(s, s);
            g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(0x6B5233));
            g.drawLine(10, 290, 250, 290); g.drawLine(60, 290, 60, 20);
            g.drawLine(60, 20, 200, 20); g.drawLine(200, 20, 200, 60);
            g.setColor(Color.RED); g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (wrong >= 1) g.draw(new Ellipse2D.Double(175, 60, 50, 50));
            if (wrong >= 2) g.drawLine(200, 110, 200, 190);
            if (wrong >= 3) g.drawLine(200, 130, 165, 165);
            if (wrong >= 4) g.drawLine(200, 130, 235, 165);
            if (wrong >= 5) g.drawLine(200, 190, 170, 250);
            if (wrong >= 6) g.drawLine(200, 190, 230, 250);
            g.dispose();
        }
    }

    static class WordPanel extends JComponent {
        String word = ""; Set<Character> guessed = new HashSet<>(); boolean revealAll;
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create(); aa(g);
            int n = word.length(); if (n == 0) { g.dispose(); return; }
            int gap = 12, slot = Math.min(72, (getWidth() - 10 - gap * (n - 1)) / n);
            int total = n * slot + gap * (n - 1), x0 = (getWidth() - total) / 2, y = getHeight() - 14;
            for (int i = 0; i < n; i++) {
                int x = x0 + i * (slot + gap);
                g.setColor(Color.BLACK); g.setStroke(new BasicStroke(4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                g.drawLine(x, y, x + slot, y);
                char c = word.charAt(i);
                boolean hit = guessed.contains(c);
                if (hit || revealAll) {
                    String t = String.valueOf(Character.toUpperCase(c));
                    Font f = Fonts.display(Math.min(50f, slot * 0.85f));
                    FontMetrics fm = g.getFontMetrics(f);
                    drawOutlined(g, t, f, x + (slot - fm.stringWidth(t)) / 2f, y - 10,
                            hit ? Color.WHITE : new Color(0xFF3030), Color.BLACK, 3f);
                }
            }
            g.dispose();
        }
    }

    // ----------------------------------------------------------------- music
    static class Music {
        private volatile int gen = 0;
        private volatile boolean on = false;
        private Clip clip;

        void setEnabled(boolean enable) { if (enable) start(); else stop(); }

        void start() {
            if (on) return;
            on = true; final int my = ++gen;
            File wav = new File("assets/music.wav");
            if (wav.exists()) {
                try {
                    clip = AudioSystem.getClip();
                    clip.open(AudioSystem.getAudioInputStream(wav));
                    clip.loop(Clip.LOOP_CONTINUOUSLY);
                    return;
                } catch (Exception ignored) { clip = null; }
            }
            Thread t = new Thread(() -> synth(my), "bg-music");
            t.setDaemon(true); t.start();
        }

        void stop() {
            on = false; gen++;
            if (clip != null) { clip.stop(); clip.close(); clip = null; }
        }

        private void synth(int my) {
            double[] notes = {523.25, 659.25, 783.99, 659.25, 880.00, 783.99, 659.25, 587.33,
                              523.25, 659.25, 783.99, 1046.5, 880.00, 783.99, 659.25, 587.33};
            float rate = 22050f;
            try {
                AudioFormat fmt = new AudioFormat(rate, 16, 1, true, false);
                SourceDataLine line = AudioSystem.getSourceDataLine(fmt);
                line.open(fmt, 8192); line.start();
                while (on && gen == my) {
                    for (double f : notes) {
                        if (!(on && gen == my)) break;
                        int len = (int) (rate * 0.22);
                        byte[] b = new byte[len * 2];
                        for (int i = 0; i < len; i++) {
                            double env = Math.min(1, i / 300.0) * Math.exp(-3.0 * i / len);
                            double v = Math.sin(2 * Math.PI * f * i / rate) * 0.6
                                     + Math.sin(2 * Math.PI * f * 2 * i / rate) * 0.15;
                            short sv = (short) (v * env * 5000);
                            b[2 * i] = (byte) (sv & 0xFF); b[2 * i + 1] = (byte) ((sv >> 8) & 0xFF);
                        }
                        line.write(b, 0, b.length);
                    }
                }
                line.stop(); line.close();
            } catch (Exception ignored) { }
        }
    }

    // ================================================================ screens
    final CardLayout cards = new CardLayout();
    final JPanel root = new JPanel(cards);
    final Music music = new Music();
    GamePanel game; ResultPanel result;

    LastLetterStanding() {
        super("Last Letter Standing");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        root.setPreferredSize(new Dimension(1100, 650));
        game = new GamePanel(); result = new ResultPanel();
        root.add(buildMenu(), "menu");
        root.add(buildCategories(), "categories");
        root.add(game, "game");
        root.add(result, "result");
        setContentPane(root);
        pack(); setResizable(false); setLocationRelativeTo(null);
        music.start();
        cards.show(root, "menu");
    }

    JPanel buildMenu() {
        JPanel p = new JPanel(new GridBagLayout()); p.setBackground(PURPLE);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.insets = new Insets(0, 0, 10, 0);
        p.add(new LogoComponent(), c);
        c.gridy = 1;
        p.add(new OutlineLabel("Start", Fonts.display(64), TITLE_YELLOW) {{ stroke = 6f; }}
                .clickable(() -> cards.show(root, "categories")), c);
        c.gridy = 2; c.gridwidth = 1; c.insets = new Insets(0, 0, 0, 10);
        p.add(new OutlineLabel("Music", Fonts.display(54), TITLE_YELLOW), c);
        c.gridx = 1; c.insets = new Insets(0, 0, 0, 0);
        p.add(new ToggleSwitch(music::setEnabled), c);
        return p;
    }

    JPanel buildCategories() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(PURPLE);
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(14, 20, 0, 20));
        top.add(new BackArrow(() -> cards.show(root, "menu")), BorderLayout.WEST);
        JPanel titles = new JPanel(); titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        OutlineLabel t = new OutlineLabel("Choose Category", Fonts.display(66), TITLE_YELLOW);
        t.setPreferredSize(new Dimension(700, 85)); t.setAlignmentX(0.5f);
        OutlineLabel sub = new OutlineLabel("3 rounds, 5 words each. Miss one word and it\u2019s over.", Fonts.body(20), Color.WHITE);
        sub.stroke = 3f; sub.setPreferredSize(new Dimension(700, 40)); sub.setAlignmentX(0.5f);
        titles.add(t); titles.add(sub);
        top.add(titles, BorderLayout.CENTER);
        top.add(Box.createHorizontalStrut(110), BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 4, 10, 0)); grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(30, 30, 40, 30));
        for (Cat c : Cat.values()) grid.add(new CategoryCard(c, () -> startGame(c)));
        p.add(grid, BorderLayout.CENTER);
        return p;
    }

    void startGame(Cat c) { game.start(c); cards.show(root, "game"); }

    // ------------------------------------------------------------ game panel
    class GamePanel extends JPanel {
        Cat cat; int round, idx, wrong;
        String word = ""; boolean locked;
        final Set<Character> guessed = new HashSet<>();

        final OutlineLabel title = new OutlineLabel("", Fonts.display(58), Color.WHITE);
        final OutlineLabel clue = new OutlineLabel("", Fonts.body(30), Color.WHITE);
        final HangmanCanvas canvas = new HangmanCanvas();
        final WordPanel wordPanel = new WordPanel();
        final RoundButton[] keys = new RoundButton[26];
        final RoundField field = new RoundField(Fonts.ui(18, Font.PLAIN));
        final RoundButton guessBtn = new RoundButton("GUESS", Fonts.ui(20, Font.BOLD), GUESS_COLOR);
        final JLabel status = new JLabel(" ", SwingConstants.CENTER);
        final JLabel livesLabel = new JLabel("", SwingConstants.CENTER);

        GamePanel() {
            setLayout(new BorderLayout());
            clue.stroke = 4f;
            title.setPreferredSize(new Dimension(1000, 100));
            add(title, BorderLayout.NORTH);

            JPanel body = new JPanel(new GridBagLayout()); body.setOpaque(false);
            body.setBorder(BorderFactory.createEmptyBorder(0, 40, 20, 40));
            GridBagConstraints c = new GridBagConstraints();
            c.fill = GridBagConstraints.BOTH;

            // left: hangman + lives + keyboard
            JPanel left = new JPanel(new BorderLayout()); left.setOpaque(false);
            livesLabel.setFont(Fonts.ui(16, Font.BOLD));
            left.add(canvas, BorderLayout.CENTER);
            left.add(livesLabel, BorderLayout.SOUTH);
            c.gridx = 0; c.gridy = 0; c.weightx = 0.45; c.weighty = 0.72;
            body.add(left, c);

            JPanel kb = new JPanel(new GridBagLayout()); kb.setOpaque(false);
            String[] rows = {"ABCDEFGHI", "JKLMNOPQR", "STUVWXYZ"};
            GridBagConstraints k = new GridBagConstraints();
            k.insets = new Insets(2, 2, 2, 2); k.ipadx = 0;
            for (int r = 0; r < rows.length; r++) {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0)); row.setOpaque(false);
                for (char ch : rows[r].toCharArray()) {
                    RoundButton b = new RoundButton(String.valueOf(ch), Fonts.ui(13, Font.BOLD), KEY_COLOR);
                    b.setPreferredSize(new Dimension(52, 40));
                    final char lc = Character.toLowerCase(ch);
                    b.addActionListener(e -> guessLetter(lc));
                    keys[ch - 'A'] = b; row.add(b);
                }
                k.gridx = 0; k.gridy = r; kb.add(row, k);
            }
            c.gridx = 0; c.gridy = 1; c.weighty = 0.28;
            body.add(kb, c);

            // right: clue + word
            JPanel rightTop = new JPanel(new BorderLayout()); rightTop.setOpaque(false);
            clue.setPreferredSize(new Dimension(500, 170));
            rightTop.add(clue, BorderLayout.NORTH);
            rightTop.add(wordPanel, BorderLayout.CENTER);
            c.gridx = 1; c.gridy = 0; c.weightx = 0.55; c.weighty = 0.72;
            body.add(rightTop, c);

            // right-bottom: status + input
            JPanel in = new JPanel(); in.setOpaque(false); in.setLayout(new BoxLayout(in, BoxLayout.Y_AXIS));
            status.setFont(Fonts.body(17)); status.setAlignmentX(0f);
            status.setPreferredSize(new Dimension(500, 26));
            JLabel cap = new JLabel("Type a letter or a word:");
            cap.setFont(Fonts.ui(17, Font.BOLD | Font.ITALIC)); cap.setAlignmentX(0f);
            JPanel row = new JPanel(new BorderLayout(18, 0)); row.setOpaque(false); row.setAlignmentX(0f);
            field.setPreferredSize(new Dimension(300, 48));
            guessBtn.setPreferredSize(new Dimension(150, 52));
            row.add(field, BorderLayout.CENTER); row.add(guessBtn, BorderLayout.EAST);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
            in.add(status); in.add(Box.createVerticalStrut(4)); in.add(cap); in.add(Box.createVerticalStrut(6)); in.add(row);
            c.gridx = 1; c.gridy = 1; c.weighty = 0.28;
            body.add(in, c);
            add(body, BorderLayout.CENTER);

            ActionListener submit = e -> submit();
            guessBtn.addActionListener(submit); field.addActionListener(submit);
        }

        void start(Cat c) {
            cat = c; round = 0; idx = 0; // always restart from the EASY round
            setBackground(cat.color);
            Color deep = cat.color.darker().darker();
            status.setForeground(Color.BLACK); livesLabel.setForeground(Color.BLACK);
            loadWord(null);
        }

        void loadWord(String message) {
            String[] w = cat.words[round][idx];
            word = w[0].toLowerCase(); guessed.clear(); wrong = 0; locked = false;
            title.setText(cat.label + " | " + ROUNDS[round] + " | " + (idx + 1) + " of " + WORDS_PER_ROUND);
            clue.setText(w[1]);
            wordPanel.word = word; wordPanel.guessed = guessed; wordPanel.revealAll = false;
            for (RoundButton b : keys) { b.state = 0; b.setEnabled(true); b.repaint(); }
            field.setText(""); field.setEnabled(true); guessBtn.setEnabled(true);
            status.setText(message == null ? " " : message);
            refresh();
            SwingUtilities.invokeLater(field::requestFocusInWindow);
        }

        void refresh() {
            canvas.wrong = wrong; canvas.repaint(); wordPanel.repaint();
            livesLabel.setText("Lives: " + (MAX_LIVES - wrong) + " / " + MAX_LIVES);
        }

        void setStatus(String s) { status.setText(s); }

        void submit() {
            if (locked) return;
            String raw = field.getText().trim();
            field.setText(""); field.requestFocusInWindow();
            if (raw.isEmpty()) { setStatus("Type a letter or a word first. No life lost."); return; }
            if (!raw.matches("[A-Za-z]+")) { setStatus("Letters only, please. No life lost."); return; }
            String g = raw.toLowerCase();
            if (g.length() == 1) guessLetter(g.charAt(0)); else guessWord(g);
        }

        void guessLetter(char c) {
            if (locked) return;
            if (guessed.contains(c)) {
                setStatus("You already tried \"" + Character.toUpperCase(c) + "\". No life lost."); return;
            }
            guessed.add(c);
            RoundButton key = keys[c - 'a']; key.setEnabled(false);
            if (word.indexOf(c) >= 0) {
                key.state = 1; setStatus("Nice! \"" + Character.toUpperCase(c) + "\" is in the word.");
                refresh();
                if (allRevealed()) solved();
            } else {
                key.state = 2; wrong++;
                setStatus("No \"" + Character.toUpperCase(c) + "\" in this word.");
                refresh();
                if (wrong >= MAX_LIVES) failed();
            }
            key.repaint();
        }

        void guessWord(String g) {
            if (locked) return;
            if (g.equals(word)) {
                for (char ch : word.toCharArray()) guessed.add(ch);
                refresh(); solved();
            } else {
                wrong++; setStatus("\"" + g.toUpperCase() + "\" is not the word.");
                refresh();
                if (wrong >= MAX_LIVES) failed();
            }
        }

        boolean allRevealed() {
            for (char ch : word.toCharArray()) if (!guessed.contains(ch)) return false;
            return true;
        }

        void lockInput() {
            locked = true; field.setEnabled(false); guessBtn.setEnabled(false);
            for (RoundButton b : keys) b.setEnabled(false);
        }

        void solved() {
            lockInput();
            setStatus("Correct! The word is " + word.toUpperCase() + ".");
            Timer t = new Timer(1200, e -> advance());
            t.setRepeats(false); t.start();
        }

        void advance() {
            idx++;
            String msg = null;
            if (idx >= WORDS_PER_ROUND) {
                idx = 0; round++;
                if (round >= ROUNDS.length) {
                    result.show(cat, cat.label, true, null); cards.show(root, "result"); return;
                }
                msg = ROUNDS[round - 1] + " round cleared! On to " + ROUNDS[round] + ".";
            }
            loadWord(msg);
        }

        void failed() {
            lockInput(); wordPanel.revealAll = true; wordPanel.repaint();
            setStatus("Out of lives!");
            final String header = cat.label + " | " + ROUNDS[round] + " | " + (idx + 1) + " of " + WORDS_PER_ROUND;
            final String answer = word;
            Timer t = new Timer(1400, e -> { result.show(cat, header, false, answer); cards.show(root, "result"); });
            t.setRepeats(false); t.start();
        }
    }

    // ---------------------------------------------------------- result panel
    class ResultPanel extends JPanel {
        final OutlineLabel header = new OutlineLabel("", Fonts.display(58), Color.WHITE);
        final OutlineLabel big = new OutlineLabel("", Fonts.display(84), Color.WHITE);
        final OutlineLabel msg = new OutlineLabel("", Fonts.body(40), Color.WHITE);
        Cat cat;

        ResultPanel() {
            setLayout(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = 0; c.insets = new Insets(0, 0, 10, 0);
            header.setPreferredSize(new Dimension(1000, 90)); add(header, c);
            c.gridy = 1; big.setPreferredSize(new Dimension(800, 110)); add(big, c);
            c.gridy = 2; msg.stroke = 3.5f; msg.setPreferredSize(new Dimension(800, 150)); add(msg, c);

            JPanel row = new JPanel(new GridLayout(1, 3, 60, 0)); row.setOpaque(false);
            OutlineLabel again = new OutlineLabel("Start\nOver", Fonts.display(54), BTN_PURPLE);
            again.clickable(() -> startGame(cat));
            OutlineLabel change = new OutlineLabel("Change\nCategory", Fonts.display(54), BTN_PURPLE);
            change.clickable(() -> cards.show(root, "categories"));
            OutlineLabel quit = new OutlineLabel("Quit", Fonts.display(54), QUIT_RED);
            quit.outline = Color.WHITE; quit.clickable(() -> { dispose(); System.exit(0); });
            for (OutlineLabel b : new OutlineLabel[]{again, change, quit}) {
                b.setPreferredSize(new Dimension(230, 150)); row.add(b);
            }
            c.gridy = 3; c.insets = new Insets(10, 0, 0, 0); add(row, c);
        }

        void show(Cat cat, String headerText, boolean win, String answer) {
            this.cat = cat; setBackground(cat.color);
            header.setText(headerText);
            if (win) {
                big.setText("You win!");
                msg.setText("You cleared every round of " + cat.label + " category!");
            } else {
                big.setText("Game Over!");
                msg.setText("The correct answer is\n\u201C" + answer + "\u201D.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LastLetterStanding().setVisible(true));
    }
}
