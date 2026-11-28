
package gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class AboutPanel extends JPanel {

    private static final Color NAVY = new Color(32, 43, 60);
    private static final Color SLATE = new Color(55, 65, 81);
    private static final Color ORANGE = new Color(245, 158, 11);
    private static final Color BG = new Color(243, 244, 246);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(31, 41, 55);
    private static final Color MUTED = new Color(107, 114, 128);

    public AboutPanel(MainFrame frame) {

        setLayout(new BorderLayout(0, 20));
        setBackground(BG);

        // =========================
        // HEADER
        // =========================

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(NAVY);
        header.setBorder(
            BorderFactory.createEmptyBorder(30, 35, 25, 35)
        );

        JLabel title = new JLabel("ABOUT OUR GROUP");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel groupName = new JLabel("Bituin ng KDlmn");
        groupName.setFont(new Font("Arial", Font.BOLD, 22));
        groupName.setForeground(ORANGE);
        groupName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "CPU AND DISK SCHEDULING SIMULATOR"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(new Color(209, 213, 219));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel accent = new JPanel();
        accent.setBackground(ORANGE);
        accent.setMaximumSize(new Dimension(65, 5));
        accent.setPreferredSize(new Dimension(65, 5));
        accent.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(12));
        header.add(groupName);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(18));
        header.add(accent);

        // =========================
        // MEMBERS SECTION
        // =========================

        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG);
        mainContent.setBorder(
            BorderFactory.createEmptyBorder(5, 35, 20, 35)
        );

        JLabel membersTitle = new JLabel("PROJECT MEMBERS");
        membersTitle.setFont(new Font("Arial", Font.BOLD, 19));
        membersTitle.setForeground(NAVY);
        membersTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel membersSubtitle = new JLabel(
            "Meet the team behind the simulator"
        );
        membersSubtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        membersSubtitle.setForeground(MUTED);
        membersSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainContent.add(membersTitle);
        mainContent.add(Box.createVerticalStrut(5));
        mainContent.add(membersSubtitle);
        mainContent.add(Box.createVerticalStrut(22));

        // Member cards
        JPanel membersPanel = new JPanel(new GridLayout(4, 1, 0, 12));
        membersPanel.setBackground(BG);
        membersPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        membersPanel.add(createMemberCard(
            "01",
            "Dominick Cañedo",
            "TEAM LEADER",
            "FCFS DISK SCHEDULING",
            true
        ));

        membersPanel.add(createMemberCard(
            "02",
            "Kyle Enzo Carnate",
            "TEAM MEMBER",
            "MULTILEVEL QUEUE (MLQ)",
            false
        ));


        membersPanel.add(createMemberCard(
            "03",
            "Kendric Dominic Cruz",
            "TEAM MEMBER",
            "SHORTEST SEEK TIME FIRST (SSTF)",
            false
        ));

        membersPanel.add(createMemberCard(
            "04",
            "Khale Joshua Mabelin",
            "TEAM MEMBER",
            "ROUND ROBIN (RR)",
            false
        ));

        

        mainContent.add(membersPanel);

        // =========================
        // BACK BUTTON
        // =========================

        JButton backButton = new JButton("BACK TO MAIN MENU");
        backButton.setFont(new Font("Arial", Font.BOLD, 13));
        backButton.setForeground(NAVY);
        backButton.setBackground(ORANGE);
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
        backButton.setPreferredSize(new Dimension(190, 42));

        backButton.addActionListener(
            e -> frame.showScreen("MENU")
        );

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(BG);
        bottom.setBorder(
            BorderFactory.createEmptyBorder(0, 0, 18, 0)
        );
        bottom.add(backButton);

        // =========================
        // ADD COMPONENTS
        // =========================

        add(header, BorderLayout.NORTH);
        add(mainContent, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    // =========================
    // MEMBER CARD DESIGN
    // =========================

    private JPanel createMemberCard(
        String number,
        String name,
        String position,
        String responsibility,
        boolean isLeader
    ) {

        JPanel card = new JPanel(new BorderLayout(18, 0));
        card.setBackground(WHITE);

        Color accentColor = isLeader ? ORANGE : SLATE;

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                    0, 5, 0, 0, accentColor
                ),
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                        new Color(229, 231, 235)
                    ),
                    BorderFactory.createEmptyBorder(
                        14, 16, 14, 16
                    )
                )
            )
        );

        // Member number
        JLabel memberNumber = new JLabel(number);
        memberNumber.setFont(
            new Font("Arial", Font.BOLD, 20)
        );
        memberNumber.setForeground(ORANGE);

        JPanel numberPanel = new JPanel(new GridBagLayout());
        numberPanel.setBackground(WHITE);
        numberPanel.add(memberNumber);

        // Member information
        JPanel information = new JPanel();
        information.setLayout(
            new BoxLayout(information, BoxLayout.Y_AXIS)
        );
        information.setBackground(WHITE);

        JLabel memberName = new JLabel(name);
        memberName.setFont(
            new Font("Arial", Font.BOLD, 17)
        );
        memberName.setForeground(NAVY);

        JLabel memberPosition = new JLabel(position);
        memberPosition.setFont(
            new Font("Arial", Font.BOLD, 10)
        );
        memberPosition.setForeground(
            isLeader ? ORANGE : MUTED
        );

        JLabel memberResponsibility = new JLabel(responsibility);
        memberResponsibility.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );
        memberResponsibility.setForeground(SLATE);

        information.add(memberName);
        information.add(Box.createVerticalStrut(4));
        information.add(memberPosition);
        information.add(Box.createVerticalStrut(5));
        information.add(memberResponsibility);

        card.add(numberPanel, BorderLayout.WEST);
        card.add(information, BorderLayout.CENTER);

        return card;
    }
}
