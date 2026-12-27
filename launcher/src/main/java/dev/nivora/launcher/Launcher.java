package dev.nivora.launcher;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class Launcher extends JPanel {
    private static final Color ICE = new Color(0x9FD8FF), NAVY = new Color(0x101C2E), DEEP = new Color(0x060B16);
    private static final String[] MAP = {
        ".....#.....", "...#.#.#...", "....###....", ".#...#...#.", "..#.###.#..",
        "###########", "..#.###.#..", ".#...#...#.", "....###....", "...#.#.#...", ".....#....."
    };

    private final float[][] snow = new float[70][3];
    private volatile int target;
    private volatile String status = "Закройте официальный лаунчер перед установкой";
    private float shown, time;
    private final JComboBox<String> profile = new JComboBox<>(Installer.profiles());
    private final JButton play = new JButton("Установить и открыть");

    private Launcher() {
        setLayout(null);
        setPreferredSize(new Dimension(760, 460));
        Random random = new Random();
        for (float[] f : snow) { f[0] = random.nextInt(760); f[1] = random.nextInt(460); f[2] = 0.3f + random.nextFloat(); }

        profile.setEditable(true);
        place(profile, 40, 270, 300, 34);
        place(style(play), 40, 316, 300, 46);
        play.addActionListener(e -> install());

        JTextArea log = new JTextArea(resource("/changelog.txt"));
        log.setEditable(false);
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        log.setOpaque(false);
        log.setForeground(new Color(0xD6E6F5));
        JScrollPane scroll = new JScrollPane(log);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(ICE),
                "Что нового", 0, 0, null, ICE));
        place(scroll, 400, 30, 330, 340);

        Properties links = new Properties();
        try { links.load(new StringReader(resource("/links.properties"))); } catch (IOException ignored) { }
        int x = 400;
        for (String[] link : new String[][]{{"youtube", "YouTube"}, {"discord", "Discord"}}) {
            String url = links.getProperty(link[0], "").trim();
            if (url.isEmpty()) continue;
            JButton button = style(new JButton(link[1]));
            button.addActionListener(e -> {
                try { Desktop.getDesktop().browse(URI.create(url)); }
                catch (Exception ex) { status = "Не удалось открыть " + url; }
            });
            place(button, x, 382, 156, 34);
            x += 174;
        }

        new javax.swing.Timer(16, e -> {
            time += 0.016f;
            shown += (target - shown) * 0.1f;
            for (float[] f : snow) {
                f[1] = (f[1] + f[2]) % 460;
                f[0] = (f[0] + (float) Math.sin(time + f[2] * 9) * 0.3f + 760) % 760;
            }
            repaint();
        }).start();
    }

    private void place(JComponent c, int x, int y, int w, int h) { c.setBounds(x, y, w, h); add(c); }

    private static JButton style(JButton b) {
        b.setBackground(ICE);
        b.setForeground(DEEP);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 15f));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static String resource(String name) {
        try (InputStream in = Launcher.class.getResourceAsStream(name)) {
            return in == null ? "" : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    private static BufferedImage logo(int cell) {
        BufferedImage image = new BufferedImage(11 * cell, 11 * cell, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setColor(ICE);
        for (int y = 0; y < 11; y++)
            for (int x = 0; x < 11; x++)
                if (MAP[y].charAt(x) == '#') g.fillRect(x * cell, y * cell, cell, cell);
        g.dispose();
        return image;
    }

    private void install() {
        String name = Installer.clean(String.valueOf(profile.getEditor().getItem()));
        play.setEnabled(false);
        profile.setEnabled(false);
        target = 0;
        new Thread(() -> {
            try {
                var bytes = new ByteArrayOutputStream();
                ImageIO.write(logo(12), "png", bytes);
                String icon = "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes.toByteArray());
                Installer.install(name, icon, (p, m) -> { target = p; status = m; });
                target = 100;
                status = Installer.openOfficial()
                        ? "Готово. Выберите «Nivora " + name + "» и нажмите «Играть»"
                        : "Готово. Откройте официальный лаунчер вручную";
            } catch (Exception e) {
                status = "Установка не удалась";
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, e.getMessage()));
            }
            SwingUtilities.invokeLater(() -> { play.setEnabled(true); profile.setEnabled(true); });
        }).start();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, NAVY, 0, getHeight(), DEEP));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(159, 216, 255, 90));
        for (float[] f : snow) g.fillOval((int) f[0], (int) f[1], (int) (f[2] * 3) + 1, (int) (f[2] * 3) + 1);
        int glow = 70 + (int) (6 * Math.sin(time * 2));
        g.setColor(new Color(159, 216, 255, 28));
        g.fillOval(106 - glow, 100 - glow, glow * 2, glow * 2);
        g.drawImage(logo(9), 57, 51, null);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 42));
        g.drawString("Nivora", 40, 210);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        g.drawString("Fabric 1.21.11", 42, 235);
        g.drawString("Профиль", 40, 262);
        g.setColor(new Color(0x24344D));
        g.fillRoundRect(40, 424, 690, 8, 8, 8);
        g.setColor(ICE);
        g.fillRoundRect(40, 424, (int) (690 * shown / 100), 8, 8, 8);
        g.drawString(Math.round(shown) + "%  " + status, 40, 412);
        g.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Nivora");
            frame.setIconImage(logo(6));
            frame.setContentPane(new Launcher());
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
