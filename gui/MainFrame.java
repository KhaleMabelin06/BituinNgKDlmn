
package gui;

import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel container;

    public MainFrame() {

        UIStyle.setup();

        setTitle("CPU and Disk Scheduling Simulator");
        setSize(1200, 850);
        setMinimumSize(new Dimension(1000, 750));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        container.add(new MainMenu(this), "MENU");
        container.add(new AboutPanel(this), "ABOUT");

        container.add(new CPUPanel(this, "MLQ"), "MLQ");
        container.add(new CPUPanel(this, "RR"), "RR");

        container.add(new DiskPanel(this, "FCFS"), "FCFS");
        container.add(new DiskPanel(this, "SSTF"), "SSTF");

        UIStyle.applyTheme(container);

        add(container);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void showScreen(String name) {

        cardLayout.show(container, name);

        UIStyle.applyTheme(container);

        container.revalidate();
        container.repaint();
    }
}
