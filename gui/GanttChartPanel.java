
package gui;

import cpu.CPUResult;
import java.awt.*;
import java.util.*;
import javax.swing.*;

public class GanttChartPanel extends JPanel {

    private java.util.List<CPUResult.Segment> segments =
        new ArrayList<>();

    public GanttChartPanel() {

        setBackground(UIStyle.WHITE);

        setBorder(
            BorderFactory.createTitledBorder(
                "Gantt Chart"
            )
        );

        setPreferredSize(new Dimension(1000, 220));
        setMinimumSize(new Dimension(500, 160));
    }

    public void setSegments(
        java.util.List<CPUResult.Segment> segments) {

        this.segments = new ArrayList<>(segments);

        int chartWidth = 1000;

        if (!this.segments.isEmpty()) {
            int firstTime = this.segments.get(0).start;
            int lastTime = this.segments.get(this.segments.size() - 1).end;
            int totalTime = Math.max(1, lastTime - firstTime);

            chartWidth = Math.max(1000, totalTime * 45 + 40);
        }

        setPreferredSize(new Dimension(chartWidth, 220));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        if (segments.isEmpty()) {

            g.setColor(UIStyle.MUTED);
            g.drawString(
                "No Chart Available",
                20,
                getHeight() / 2
            );

            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        Insets insets = getInsets();

        int left = insets.left + 15;
        int right = getWidth() - insets.right - 15;

        int availableHeight =
            getHeight() - insets.top - insets.bottom;

        int blockHeight = 42;
        int timelineSpace = 30;

        int totalChartHeight = blockHeight + timelineSpace;

        int y = insets.top +
            (availableHeight - totalChartHeight) / 2;

        y = Math.max(insets.top + 5, y);

        int firstTime = segments.get(0).start;
        int lastTime = segments.get(segments.size() - 1).end;

        int totalTime = Math.max(1, lastTime - firstTime);

        int availableWidth = Math.max(1, right - left);

        int x = left;

        Font labelFont = new Font(
            "Arial",
            Font.PLAIN,
            12
        );

        g2.setFont(labelFont);

        FontMetrics fm = g2.getFontMetrics();

        for (int i = 0; i < segments.size(); i++) {

            CPUResult.Segment s = segments.get(i);

            int width;

            if (i == segments.size() - 1) {

                width = right - x;

            } else {

                width = (int) (
                    (double) (s.end - s.start) /
                    totalTime * availableWidth
                );
            }

            width = Math.max(1, width);

            if (s.process.equals("IDLE")) {

                g2.setColor(UIStyle.IDLE);

            } else {

                g2.setColor(UIStyle.AMBER);
            }

            g2.fillRect(
                x,
                y,
                width,
                blockHeight
            );

            g2.setColor(UIStyle.CHARCOAL);

            g2.drawRect(
                x,
                y,
                width,
                blockHeight
            );

            String label = s.process;

            int textWidth = fm.stringWidth(label);
            int textX = x + (width - textWidth) / 2;

            int textY = y +
                (blockHeight - fm.getHeight()) / 2 +
                fm.getAscent();

            g2.setColor(UIStyle.CHARCOAL);

            if (width >= textWidth + 6) {

                g2.drawString(
                    label,
                    textX,
                    textY
                );
            }

            g2.drawString(
                String.valueOf(s.start),
                x,
                y + blockHeight + 20
            );

            x += width;
        }

        String finalTime = String.valueOf(lastTime);

        g2.drawString(
            finalTime,
            right - fm.stringWidth(finalTime),
            y + blockHeight + 20
        );

        g2.dispose();
    }
}
