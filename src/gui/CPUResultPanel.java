package gui;

import cpu.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CPUResultPanel extends JPanel {

    private DefaultTableModel model;
    private JTable table;
    private GanttChartPanel chart;

    private JLabel average1;
    private JLabel average2;
    private JLabel average3;

    public CPUResultPanel() {
        setLayout(new BorderLayout(5, 5));

        setBorder(
            BorderFactory.createTitledBorder("Scheduling Results")
        );

        model = new DefaultTableModel(
            new Object[]{
                "Process ID",
                "Arrival",
                "Burst",
                "Completion",
                "Turnaround",
                "Waiting",
                "Response"
            }, 0
        );

        table = new JTable(model);
        table.setRowHeight(25);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JScrollPane tableScroll = new JScrollPane(table);

        chart = new GanttChartPanel();

        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.add(chart, BorderLayout.CENTER);

        JPanel metrics = new JPanel();
        metrics.setLayout(new BoxLayout(metrics, BoxLayout.Y_AXIS));
        metrics.setBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );

        average1 = new JLabel("Average CT: - | Average TAT: -");
        average2 = new JLabel("Average WT: - | Average RT: -");
        average3 = new JLabel(
            "CPU Utilization: - | Throughput: -"
        );

        Font metricFont = new Font("Arial", Font.BOLD, 12);

        average1.setFont(metricFont);
        average2.setFont(metricFont);
        average3.setFont(metricFont);

        metrics.add(average1);
        metrics.add(Box.createVerticalStrut(4));
        metrics.add(average2);
        metrics.add(Box.createVerticalStrut(4));
        metrics.add(average3);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(chartContainer, BorderLayout.CENTER);
        bottom.add(metrics, BorderLayout.SOUTH);

        JSplitPane verticalSplit = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            tableScroll,
            bottom
        );

        verticalSplit.setResizeWeight(0.50);
        verticalSplit.setDividerLocation(0.50);
        verticalSplit.setOneTouchExpandable(true);

        add(verticalSplit, BorderLayout.CENTER);
    }

    public void display(CPUResult result) {
        model.setRowCount(0);

        for (CPUProcess p : result.processes) {
            model.addRow(new Object[]{
                p.id,
                p.arrival,
                p.burst,
                p.completion,
                p.turnaround(),
                p.waiting(),
                p.response()
            });
        }

        average1.setText(String.format(
            "Average CT: %.2f | Average TAT: %.2f",
            result.averageCT,
            result.averageTAT
        ));

        average2.setText(String.format(
            "Average WT: %.2f | Average RT: %.2f",
            result.averageWT,
            result.averageRT
        ));

        average3.setText(String.format(
            "CPU Utilization: %.2f%% | Throughput: %.4f processes/unit time",
            result.utilization,
            result.throughput
        ));

        chart.setSegments(result.timeline);
    }

    public void clear() {
        model.setRowCount(0);

        average1.setText("Average CT: - | Average TAT: -");
        average2.setText("Average WT: - | Average RT: -");
        average3.setText("CPU Utilization: - | Throughput: -");

        chart.setSegments(java.util.Collections.emptyList());
    }
}