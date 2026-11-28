
package gui;

import java.awt.*;
import java.util.*;
import javax.swing.*;

public class DiskChartPanel extends JPanel {

    private java.util.List<Integer> path =
        new ArrayList<>();

    private int diskSize = 200;

    public DiskChartPanel() {

        setBackground(UIStyle.WHITE);

        setBorder(
            BorderFactory.createTitledBorder(
                "Disk Head Movement Chart"
            )
        );

        setPreferredSize(new Dimension(700, 400));
        setMinimumSize(new Dimension(350, 250));
    }

    public void setPath(
        java.util.List<Integer> path,
        int diskSize) {

        this.path = new ArrayList<>(path);
        this.diskSize = Math.max(1, diskSize);

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        if (path.isEmpty()) {

            g.setColor(UIStyle.MUTED);
            g.drawString("No Chart Available", 20, 50);

            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setFont(
            new Font("Arial", Font.PLAIN, 11)
        );

        int left = 45;
        int right = getWidth() - 45;

        int top = 65;
        int bottom = getHeight() - 35;

        int width = Math.max(1, right - left);
        int height = Math.max(1, bottom - top);

        int maxCylinder = Math.max(1, diskSize - 1);

        // Chart heading
        g2.setColor(UIStyle.CHARCOAL);

        g2.drawString(
            "Head Path (Cylinder Position vs. Step)",
            15,
            43
        );

        // Cylinder scale
        g2.setColor(UIStyle.GRID);

        g2.drawLine(
            left,
            top,
            right,
            top
        );

        g2.setColor(UIStyle.MUTED);

        g2.drawString(
            "0",
            left,
            top - 10
        );

        String maxText = String.valueOf(maxCylinder);

        g2.drawString(
            maxText,
            right - g2.getFontMetrics().stringWidth(maxText),
            top - 10
        );

        int count = path.size();

        int[] x = new int[count];
        int[] y = new int[count];

        // Calculate point positions
        for (int i = 0; i < count; i++) {

            x[i] = left + (int) (
                (double) path.get(i) / maxCylinder * width
            );

            y[i] = top + (int) (
                (double) i / Math.max(1, count - 1) * height
            );
        }

        // Draw amber connecting lines
        g2.setColor(UIStyle.AMBER);
        g2.setStroke(new BasicStroke(2.5f));

        for (int i = 0; i < count - 1; i++) {

            g2.drawLine(
                x[i],
                y[i],
                x[i + 1],
                y[i + 1]
            );
        }

        // Draw request points
        for (int i = 0; i < count; i++) {

            if (i == 0) {

                g2.setColor(new Color(22, 163, 74));

            } else {

                g2.setColor(new Color(217, 119, 6));
            }

            g2.fillOval(
                x[i] - 5,
                y[i] - 5,
                10,
                10
            );
        }

        // Draw labels without overlapping where possible
        FontMetrics fm = g2.getFontMetrics();

        java.util.List<Rectangle> occupied =
            new ArrayList<>();

        int[][] offsets = {
            {9, -12},
            {9, 17},
            {-35, -12},
            {-35, 17},
            {9, -25},
            {9, 30},
            {-35, -25},
            {-35, 30},
            {0, -38},
            {0, 43}
        };

        for (int i = 0; i < count; i++) {

            String label = String.valueOf(path.get(i));

            int labelWidth = fm.stringWidth(label);
            int labelHeight = fm.getHeight();

            Rectangle chosen = null;

            for (int[] offset : offsets) {

                int labelX = x[i] + offset[0];
                int labelY = y[i] + offset[1];

                labelX = Math.max(
                    left,
                    Math.min(labelX, right - labelWidth)
                );

                labelY = Math.max(
                    top + labelHeight,
                    Math.min(labelY, bottom)
                );

                Rectangle candidate = new Rectangle(
                    labelX - 3,
                    labelY - labelHeight + 2,
                    labelWidth + 6,
                    labelHeight + 4
                );

                boolean overlaps = false;

                for (Rectangle previous : occupied) {

                    if (candidate.intersects(previous)) {
                        overlaps = true;
                        break;
                    }
                }

                if (!overlaps) {
                    chosen = candidate;
                    break;
                }
            }

            // Fallback position
            if (chosen == null) {

                int labelX = Math.max(
                    left,
                    Math.min(x[i] + 9, right - labelWidth)
                );

                int labelY = y[i] +
                    (i % 2 == 0 ? -15 : 25);

                labelY = Math.max(
                    top + labelHeight,
                    Math.min(labelY, bottom)
                );

                chosen = new Rectangle(
                    labelX - 3,
                    labelY - labelHeight + 2,
                    labelWidth + 6,
                    labelHeight + 4
                );
            }

            occupied.add(chosen);

            int textX = chosen.x + 3;
            int textY = chosen.y + labelHeight - 2;

            int centerX = chosen.x + chosen.width / 2;
            int centerY = chosen.y + chosen.height / 2;

            // Connector line if label is away from its point
            if (Math.abs(centerX - x[i]) > 12 ||
                Math.abs(centerY - y[i]) > 12) {

                g2.setColor(UIStyle.MUTED);
                g2.setStroke(new BasicStroke(1f));

                g2.drawLine(
                    x[i],
                    y[i],
                    centerX,
                    centerY
                );
            }

            // Label background
            g2.setColor(UIStyle.PALE);

            g2.fillRect(
                chosen.x,
                chosen.y,
                chosen.width,
                chosen.height
            );

            g2.setColor(UIStyle.CHARCOAL);

            g2.drawString(
                label,
                textX,
                textY
            );
        }

        g2.dispose();
    }
}
