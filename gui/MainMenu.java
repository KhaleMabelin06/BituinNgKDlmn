
package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class MainMenu extends JPanel {

    // Color palette
    private static final Color NAVY = new Color(31, 41, 55);
    private static final Color DARK = new Color(55, 65, 81);
    private static final Color ORANGE = new Color(245, 158, 11);
    private static final Color BG = new Color(243, 244, 246);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(31, 41, 55);
    private static final Color MUTED = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);

    private static final Font FONT = new Font("Arial", Font.PLAIN, 14);

    public MainMenu(MainFrame frame) {

        setLayout(new BorderLayout(0, 22));
        setBackground(BG);

        setBorder(
            BorderFactory.createEmptyBorder(22, 25, 18, 25)
        );

        // =========================
        // HEADER
        // =========================

        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(NAVY);
        header.setBorder(
            BorderFactory.createEmptyBorder(28, 32, 28, 32)
        );

        JPanel headerText = new JPanel();
        headerText.setLayout(
            new BoxLayout(headerText, BoxLayout.Y_AXIS)
        );
        headerText.setBackground(NAVY);

        JLabel eyebrow = new JLabel("OPERATING SYSTEMS PROJECT");
        eyebrow.setFont(new Font("Arial", Font.BOLD, 11));
        eyebrow.setForeground(ORANGE);

        JLabel title = new JLabel("Scheduling Simulator");
        title.setFont(new Font("Arial", Font.BOLD, 31));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
            "CPU and Disk Scheduling Algorithms"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(new Color(209, 213, 219));

        headerText.add(eyebrow);
        headerText.add(Box.createVerticalStrut(9));
        headerText.add(title);
        headerText.add(Box.createVerticalStrut(7));
        headerText.add(subtitle);

        // Header right label
        JPanel headerRight = new JPanel();
        headerRight.setLayout(
            new BoxLayout(headerRight, BoxLayout.Y_AXIS)
        );
        headerRight.setBackground(NAVY);
        headerRight.setAlignmentY(Component.CENTER_ALIGNMENT);

        JLabel version = new JLabel("JAVA DESKTOP APPLICATION");
        version.setFont(new Font("Arial", Font.BOLD, 10));
        version.setForeground(new Color(209, 213, 219));
        version.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel project = new JLabel("CPU  /  DISK");
        project.setFont(new Font("Arial", Font.BOLD, 15));
        project.setForeground(ORANGE);
        project.setAlignmentX(Component.RIGHT_ALIGNMENT);

        headerRight.add(version);
        headerRight.add(Box.createVerticalStrut(8));
        headerRight.add(project);

        header.add(headerText, BorderLayout.CENTER);
        header.add(headerRight, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // =========================
        // MAIN CONTENT
        // =========================

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(BG);

        JPanel sectionHeading = new JPanel();
        sectionHeading.setLayout(
            new BoxLayout(sectionHeading, BoxLayout.Y_AXIS)
        );
        sectionHeading.setBackground(BG);

        JLabel heading = new JLabel("Choose a Scheduling Module");
        heading.setFont(new Font("Arial", Font.BOLD, 21));
        heading.setForeground(NAVY);

        JLabel description = new JLabel(
            "Select an algorithm to configure and run a scheduling simulation."
        );
        description.setFont(FONT);
        description.setForeground(MUTED);

        sectionHeading.add(heading);
        sectionHeading.add(Box.createVerticalStrut(5));
        sectionHeading.add(description);

        center.add(sectionHeading, BorderLayout.NORTH);

        // =========================
        // MODULE CARDS
        // =========================

        JPanel modules = new JPanel(
            new GridLayout(1, 2, 20, 0)
        );
        modules.setBackground(BG);

        JPanel cpuCard = createModuleCard(
            "01",
            "CPU SCHEDULING",
            "Manage process execution and CPU allocation.",
            "PROCESS MANAGEMENT"
        );

        JPanel diskCard = createModuleCard(
            "02",
            "DISK SCHEDULING",
            "Manage disk requests and optimize head movement.",
            "STORAGE MANAGEMENT"
        );

        // CPU algorithms
        addAlgorithmButton(
            cpuCard,
            "Multilevel Queue (MLQ)",
            "Multiple queues with configurable scheduling policies",
            "MLQ",
            true,
            () -> frame.showScreen("MLQ")
        );

        addAlgorithmButton(
            cpuCard,
            "Round Robin (RR)",
            "Time-sliced scheduling using a fixed time quantum",
            "RR",
            false,
            () -> frame.showScreen("RR")
        );

        // Disk algorithms
        addAlgorithmButton(
            diskCard,
            "First Come First Serve (FCFS)",
            "Services disk requests in their arrival order",
            "FCFS",
            false,
            () -> frame.showScreen("FCFS")
        );

        addAlgorithmButton(
            diskCard,
            "Shortest Seek Time First (SSTF)",
            "Selects the pending request nearest to the current head",
            "SSTF",
            true,
            () -> frame.showScreen("SSTF")
        );

        modules.add(cpuCard);
        modules.add(diskCard);

        center.add(modules, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // =========================
        // FOOTER
        // =========================

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG);

        JLabel footerText = new JLabel(
            "Bituin ng KDlmn  |  CPU and Disk Scheduling Simulator"
        );
        footerText.setFont(new Font("Arial", Font.PLAIN, 11));
        footerText.setForeground(MUTED);

        JPanel footerButtons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        footerButtons.setBackground(BG);

        JButton about = createFooterButton(
            "ABOUT OUR GROUP",
            false
        );

        JButton exit = createFooterButton(
            "EXIT APPLICATION",
            true
        );

        about.addActionListener(
            e -> frame.showScreen("ABOUT")
        );

        exit.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit the application?",
                "Exit Simulator",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );

            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        footerButtons.add(about);
        footerButtons.add(exit);

        footer.add(footerText, BorderLayout.WEST);
        footer.add(footerButtons, BorderLayout.EAST);

        add(footer, BorderLayout.SOUTH);
    }

    // =========================
    // MODULE CARD
    // =========================

    private JPanel createModuleCard(
        String number,
        String title,
        String description,
        String category
    ) {

        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBackground(WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            )
        );

        JPanel headingPanel = new JPanel(
            new BorderLayout(10, 0)
        );
        headingPanel.setBackground(WHITE);

        JPanel headingText = new JPanel();
        headingText.setLayout(
            new BoxLayout(headingText, BoxLayout.Y_AXIS)
        );
        headingText.setBackground(WHITE);

        JLabel categoryLabel = new JLabel(category);
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 10));
        categoryLabel.setForeground(ORANGE);

        JLabel moduleTitle = new JLabel(title);
        moduleTitle.setFont(new Font("Arial", Font.BOLD, 19));
        moduleTitle.setForeground(NAVY);

        JLabel moduleDescription = new JLabel(description);
        moduleDescription.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );
        moduleDescription.setForeground(MUTED);

        headingText.add(categoryLabel);
        headingText.add(Box.createVerticalStrut(7));
        headingText.add(moduleTitle);
        headingText.add(Box.createVerticalStrut(5));
        headingText.add(moduleDescription);

        JLabel numberLabel = new JLabel(number);
        numberLabel.setFont(new Font("Arial", Font.BOLD, 27));
        numberLabel.setForeground(new Color(209, 213, 219));

        headingPanel.add(headingText, BorderLayout.CENTER);
        headingPanel.add(numberLabel, BorderLayout.EAST);

        JPanel algorithmPanel = new JPanel(
            new GridLayout(2, 1, 0, 13)
        );
        algorithmPanel.setBackground(WHITE);

        card.add(headingPanel, BorderLayout.NORTH);
        card.add(algorithmPanel, BorderLayout.CENTER);

        // Store the panel for adding algorithm buttons
        card.putClientProperty("algorithmPanel", algorithmPanel);

        return card;
    }

    // =========================
    // ALGORITHM BUTTON
    // =========================

    private void addAlgorithmButton(
        JPanel card,
        String title,
        String description,
        String abbreviation,
        boolean highlighted,
        Runnable action
    ) {

        JPanel algorithmPanel = (JPanel)
            card.getClientProperty("algorithmPanel");

        JButton button = new JButton();
        button.setLayout(new BorderLayout(14, 0));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        Color normal = highlighted ? ORANGE : DARK;
        Color normalText = highlighted ? NAVY : WHITE;

        button.setBackground(normal);
        button.setBorder(
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        );

        // Algorithm abbreviation
        JLabel code = new JLabel(abbreviation);
        code.setFont(new Font("Arial", Font.BOLD, 15));
        code.setForeground(normalText);

        JPanel codePanel = new JPanel(new GridBagLayout());
        codePanel.setBackground(
            highlighted
                ? new Color(255, 183, 45)
                : new Color(75, 85, 99)
        );
        codePanel.setPreferredSize(new Dimension(55, 48));
        codePanel.add(code);

        // Algorithm text
        JPanel textPanel = new JPanel();
        textPanel.setLayout(
            new BoxLayout(textPanel, BoxLayout.Y_AXIS)
        );
        textPanel.setBackground(normal);

        JLabel algorithmTitle = new JLabel(title);
        algorithmTitle.setFont(
            new Font("Arial", Font.BOLD, 15)
        );
        algorithmTitle.setForeground(normalText);

        JLabel algorithmDescription = new JLabel(description);
        algorithmDescription.setFont(
            new Font("Arial", Font.PLAIN, 11)
        );
        algorithmDescription.setForeground(
            highlighted
                ? new Color(75, 65, 45)
                : new Color(229, 231, 235)
        );

        textPanel.add(algorithmTitle);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(algorithmDescription);

        JLabel arrow = new JLabel(">");
        arrow.setFont(new Font("Arial", Font.BOLD, 21));
        arrow.setForeground(normalText);

        button.add(codePanel, BorderLayout.WEST);
        button.add(textPanel, BorderLayout.CENTER);
        button.add(arrow, BorderLayout.EAST);

        // Hover effect
        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(
                    highlighted
                        ? new Color(251, 191, 36)
                        : new Color(75, 85, 99)
                );
                textPanel.setBackground(button.getBackground());
                button.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normal);
                textPanel.setBackground(normal);
                button.repaint();
            }
        });

        button.addActionListener(e -> action.run());

        algorithmPanel.add(button);
    }

    // =========================
    // FOOTER BUTTON
    // =========================

    private JButton createFooterButton(
        String text,
        boolean primary
    ) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        if (primary) {
            button.setBackground(NAVY);
            button.setForeground(WHITE);
            button.setBorder(
                BorderFactory.createEmptyBorder(11, 20, 11, 20)
            );
        } else {
            button.setBackground(WHITE);
            button.setForeground(NAVY);
            button.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
                )
            );
        }

        return button;
    }
}
