import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Custom AWT drawing component: three bars showing Available Units,
 * Busy Units and Open Incidents, read directly from the DispatchManager.
 */
public class StatusPanel extends javax.swing.JPanel {

    private final DispatchManager manager;

    public StatusPanel(DispatchManager manager) {
        this.manager = manager;
        setPreferredSize(new Dimension(260, 170));
        setBackground(Color.WHITE);
        setBorder(javax.swing.BorderFactory.createTitledBorder(
                "System Status"));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int available = manager.getAvailableUnits().size();
        int busy = manager.getUnitCount() - available;
        int open = manager.getIncidentsByStatus("OPEN").size();

        int[] values = {available, busy, open};
        String[] labels = {"Available", "Busy", "Open Inc."};
        Color[] colors = {new Color(46, 160, 67), new Color(219, 150, 30),
                new Color(205, 60, 60)};

        int max = Math.max(1, Math.max(available, Math.max(busy, open)));
        int w = getWidth();
        int h = getHeight();
        int top = 30;
        int bottom = h - 30;
        int maxBar = bottom - top - 15;
        int slot = (w - 20) / 3;
        int barW = slot - 20;

        g2.setStroke(new BasicStroke(1f));
        g2.setColor(Color.GRAY);
        g2.drawLine(10, bottom, w - 10, bottom);

        for (int i = 0; i < 3; i++) {
            int barH = values[i] * maxBar / max;
            int x = 10 + i * slot + 10;
            g2.setColor(colors[i]);
            g2.fillRect(x, bottom - barH, barW, barH);
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString(String.valueOf(values[i]), x + barW / 2 - 4,
                    bottom - barH - 4);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.drawString(labels[i], x, bottom + 15);
        }
        g2.dispose();
    }
}
