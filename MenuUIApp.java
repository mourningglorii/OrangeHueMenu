import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MenuUIApp {
    private final JFrame frame = new JFrame("User Interface II");
    private final JPanel panel = new JPanel(new BorderLayout());
    private final JTextArea textArea = new JTextArea(10, 40);

    private final JMenuItem dateTimeItem = new JMenuItem("Insert date and time");
    private final JMenuItem writeLogItem = new JMenuItem("Write text to log.txt");
    private final JMenuItem orangeHueItem = new JMenuItem("Set background to an orange hue");
    private final JMenuItem exitItem = new JMenuItem("Exit");

    private boolean orangeInitialized = false;
    private Color storedOrange = null; // chosen once per run

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MenuUIApp().start());
    }

    private void start() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // Text box setup
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setOpaque(false);              // let background show through
        textArea.setBackground(new Color(0,0,0,0)); // fully transparent background

        panel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        panel.add(textArea, BorderLayout.CENTER);

        frame.setJMenuBar(buildMenuBar());
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("Actions");
        bar.add(menu);

        dateTimeItem.addActionListener(e -> insertDateTime());
        writeLogItem.addActionListener(e -> writeLog());
        orangeHueItem.addActionListener(e -> applyOrangeHue());
        exitItem.addActionListener(e -> System.exit(0));

        menu.add(dateTimeItem);
        menu.add(writeLogItem);
        menu.add(orangeHueItem);
        menu.addSeparator();
        menu.add(exitItem);

        return bar;
    }

    private void insertDateTime() {
        String stamp = LocalDateTime.now().format(fmt);
        if (textArea.getText().isEmpty()) {
            textArea.setText(stamp);
        } else {
            textArea.append(System.lineSeparator() + stamp);
        }
    }

    private void writeLog() {
        try (BufferedWriter w = new BufferedWriter(new FileWriter("log.txt"))) {
            w.write(textArea.getText());
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void applyOrangeHue() {
        if (!orangeInitialized) {
            storedOrange = pickVisibleOrange();            // pick a clearly orange color
            orangeHueItem.setText("Set background to Orange " + toHex(storedOrange));
            orangeInitialized = true;
        }
        panel.setBackground(storedOrange);
        frame.getContentPane().setBackground(storedOrange);
        panel.repaint();
    }

    // Pick from a small palette of strong oranges so it's never “white-ish”
    private static Color pickVisibleOrange() {
        Color[] oranges = new Color[] {
            new Color(0xFF,0xA5,0x00), // #FFA500
            new Color(0xFF,0x8C,0x00), // #FF8C00
            new Color(0xFF,0x7F,0x24), // #FF7F24
            new Color(0xFF,0x66,0x00), // #FF6600
            new Color(0xFF,0x99,0x33)  // #FF9933
        };
        int i = (int)(Math.random() * oranges.length);
        return oranges[i];
    }

    private static String toHex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }
}
