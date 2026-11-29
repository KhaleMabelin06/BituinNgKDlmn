
package gui;

import disk.DiskResult;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DiskResultPanel extends JPanel {

    private DefaultTableModel model;
    private JTable table;

    public DiskResultPanel() {

        setLayout(new BorderLayout(5, 5));

        setBorder(
            BorderFactory.createTitledBorder("Scheduling Results")
        );

        model = new DefaultTableModel(
            new Object[]{
                "Step",
                "From",
                "To",
                "Head Movement"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(25);

        table.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        table.setAutoResizeMode(
            JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void display(DiskResult result) {

        model.setRowCount(0);

        for (int i = 0; i < result.from.size(); i++) {

            model.addRow(new Object[]{
                i + 1,
                result.from.get(i),
                result.to.get(i),
                result.movement.get(i)
            });
        }
    }

    public void clear() {
        model.setRowCount(0);
    }
}
