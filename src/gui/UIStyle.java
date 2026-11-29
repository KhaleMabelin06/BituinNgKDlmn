
package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.JTableHeader;

public class UIStyle {

    public static final Color BG = new Color(243, 244, 246);
    public static final Color BLUE = new Color(31, 41, 55);
    public static final Color CHARCOAL = new Color(31, 41, 55);
    public static final Color DARK = new Color(55, 65, 81);
    public static final Color AMBER = new Color(245, 158, 11);
    public static final Color PALE_AMBER = new Color(253, 230, 138);
    public static final Color PALE = new Color(255, 251, 235);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(31, 41, 55);
    public static final Color MUTED = new Color(107, 114, 128);
    public static final Color GRID = new Color(229, 231, 235);
    public static final Color IDLE = new Color(229, 231, 235);

    public static void setup() {

        UIManager.put("Panel.background", BG);

        UIManager.put("OptionPane.background", BG);
        UIManager.put("OptionPane.messageForeground", TEXT);

        UIManager.put("Label.foreground", TEXT);

        UIManager.put("Button.background", AMBER);
        UIManager.put("Button.foreground", CHARCOAL);

        UIManager.put("TextField.background", WHITE);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", CHARCOAL);

        UIManager.put("TextArea.background", WHITE);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.caretForeground", CHARCOAL);

        UIManager.put("Table.background", WHITE);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.selectionBackground", PALE_AMBER);
        UIManager.put("Table.selectionForeground", CHARCOAL);
        UIManager.put("Table.gridColor", GRID);

        UIManager.put("TableHeader.background", DARK);
        UIManager.put("TableHeader.foreground", WHITE);

        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.foreground", TEXT);

        UIManager.put("Spinner.background", WHITE);
        UIManager.put("Spinner.foreground", TEXT);

        UIManager.put("ScrollPane.background", WHITE);
        UIManager.put("Viewport.background", WHITE);

        UIManager.put("TitledBorder.titleColor", CHARCOAL);

        UIManager.put(
            "TitledBorder.border",
            BorderFactory.createLineBorder(GRID, 1)
        );

        UIManager.put("Separator.foreground", GRID);
    }

    public static void styleButton(JButton button) {

        button.setBackground(AMBER);
        button.setForeground(CHARCOAL);

        button.setFont(
            button.getFont().deriveFont(Font.BOLD)
        );

        button.setFocusPainted(false);
        button.setOpaque(true);

        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(217, 119, 6)
                ),
                BorderFactory.createEmptyBorder(
                    5, 12, 5, 12
                )
            )
        );

        button.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );
    }

    public static void styleTable(JTable table) {

        table.setBackground(WHITE);
        table.setForeground(TEXT);
        table.setGridColor(GRID);

        table.setSelectionBackground(PALE_AMBER);
        table.setSelectionForeground(CHARCOAL);

        table.setRowHeight(25);

        JTableHeader header = table.getTableHeader();

        header.setBackground(DARK);
        header.setForeground(WHITE);

        header.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        header.setOpaque(true);
    }

    public static void applyTheme(Component component) {

        if (component instanceof JTable) {

            styleTable((JTable) component);
        }

        if (component instanceof JTextField ||
            component instanceof JTextArea) {

            component.setBackground(WHITE);
            component.setForeground(TEXT);
        }

        if (component instanceof JScrollPane) {

            JScrollPane scroll = (JScrollPane) component;

            scroll.setBackground(WHITE);
            scroll.getViewport().setBackground(WHITE);
        }

        if (component instanceof JSpinner ||
            component instanceof JComboBox) {

            component.setBackground(WHITE);
            component.setForeground(TEXT);
        }

        if (component instanceof Container) {

            for (Component child :
                ((Container) component).getComponents()) {

                applyTheme(child);
            }
        }
    }
}
