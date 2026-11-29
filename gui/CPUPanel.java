
package gui;

import cpu.*;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class CPUPanel extends JPanel {

    private MainFrame frame;
    private String mode;

    private DefaultTableModel inputModel;
    private DefaultTableModel resultModel;

    private JTable inputTable;
    private JTable resultTable;

    private JSpinner processCount;
    private JSpinner rrQuantum;
    private JSpinner queueCount;

    private JPanel queueSettingsPanel;

    private java.util.List<JComboBox<String>> algorithmBoxes =
        new ArrayList<>();

    private GanttChartPanel ganttChart;

    private JLabel averageCTLabel;
    private JLabel averageTATLabel;
    private JLabel averageWTLabel;
    private JLabel averageRTLabel;
    private JLabel utilizationLabel;
    private JLabel throughputLabel;

    private final String[] algorithms = {
        "Round Robin (RR)",
        "First Come First Serve (FCFS)",
        "Shortest Job First (SJF)",
        "Shortest Remaining Time First (SRTF)",
        "Priority (Non-Preemptive)",
        "Priority (Preemptive)"
    };

    public CPUPanel(MainFrame frame, String mode) {

        this.frame = frame;
        this.mode = mode;

        setLayout(new BorderLayout(6, 6));

        JLabel title = new JLabel(
            mode.equals("MLQ")
                ? "MULTILEVEL QUEUE SCHEDULING"
                : "ROUND ROBIN SCHEDULING",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(UIStyle.BLUE);

        title.setBorder(
            BorderFactory.createEmptyBorder(8, 5, 8, 5)
        );

        processCount = new JSpinner(
            new SpinnerNumberModel(4, 1, 100, 1)
        );

        rrQuantum = new JSpinner(
            new SpinnerNumberModel(2, 1, 100, 1)
        );

        queueCount = new JSpinner(
            new SpinnerNumberModel(2, 2, 5, 1)
        );

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 7, 5)
        );

        controls.add(new JLabel("Number of Processes:"));
        controls.add(processCount);

        if (mode.equals("MLQ")) {
            controls.add(new JLabel("Number of Queues:"));
            controls.add(queueCount);
        }

        controls.add(new JLabel("Time Quantum (ms):"));
        controls.add(rrQuantum);

        JButton calculate = new JButton("Calculate");
        JButton sample = new JButton("Load Sample Data");
        JButton reset = new JButton("Reset");
        JButton back = new JButton("Back to Main Menu");

        UIStyle.styleButton(calculate);
        UIStyle.styleButton(sample);
        UIStyle.styleButton(reset);
        UIStyle.styleButton(back);

        controls.add(calculate);
        controls.add(sample);
        controls.add(reset);
        controls.add(back);

        JPanel north = new JPanel(new BorderLayout());

        north.add(title, BorderLayout.NORTH);
        north.add(controls, BorderLayout.CENTER);

        queueSettingsPanel = new JPanel(
            new GridLayout(0, 2, 8, 5)
        );

        if (mode.equals("MLQ")) {

            JPanel settings = new JPanel(new BorderLayout());

            settings.setBorder(
                BorderFactory.createTitledBorder(
                    "Queue Configuration"
                )
            );

            settings.add(
                queueSettingsPanel,
                BorderLayout.CENTER
            );

            north.add(settings, BorderLayout.SOUTH);

            buildQueueSettings();

            queueCount.addChangeListener(e -> {
                buildQueueSettings();
                clearResults();
            });
        }

        add(north, BorderLayout.NORTH);

        inputModel = new DefaultTableModel(
            new Object[]{
                "Process ID",
                "Arrival Time (ms)",
                "Burst Time (ms)",
                "Queue Number",
                "Priority"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column != 0;
            }
        };

        inputTable = new JTable(inputModel);
        inputTable.setRowHeight(25);

        if (mode.equals("RR")) {

            setColumnVisible(3, "Queue Number", false);
            setColumnVisible(4, "Priority", false);

        } else {

            setColumnVisible(4, "Priority", false);
        }

        JScrollPane inputScroll = new JScrollPane(inputTable);

        JPanel inputPanel = new JPanel(new BorderLayout());

        inputPanel.setBorder(
            BorderFactory.createTitledBorder("Process Input")
        );

        inputPanel.add(inputScroll, BorderLayout.CENTER);

        resultModel = new DefaultTableModel(
            new Object[]{
                "Process ID",
                "Arrival",
                "Burst",
                "Completion",
                "Turnaround",
                "Waiting",
                "Response"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultTable = new JTable(resultModel);
        resultTable.setRowHeight(25);

        resultTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        JScrollPane resultScroll = new JScrollPane(resultTable);

        JPanel resultPanel = new JPanel(new BorderLayout());

        resultPanel.setBorder(
            BorderFactory.createTitledBorder("Scheduling Results")
        );

        resultPanel.add(resultScroll, BorderLayout.CENTER);

        JSplitPane upperSplit = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            inputPanel,
            resultPanel
        );

        upperSplit.setResizeWeight(0.25);
        upperSplit.setDividerLocation(0.25);
        upperSplit.setOneTouchExpandable(false);
        upperSplit.setDividerSize(5);
        upperSplit.setContinuousLayout(true);

        ganttChart = new GanttChartPanel();

        ganttChart.setPreferredSize(
            new Dimension(1000, 220)
        );

        JPanel chartPanel = new JPanel(new BorderLayout());

        chartPanel.setBorder(
            BorderFactory.createEmptyBorder(2, 3, 2, 3)
        );

        chartPanel.add(ganttChart, BorderLayout.CENTER);

        JPanel metricsPanel = new JPanel();

        metricsPanel.setLayout(
            new BoxLayout(metricsPanel, BoxLayout.Y_AXIS)
        );

        metricsPanel.setBorder(
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );

        averageCTLabel = new JLabel("Average CT: - ms");
        averageTATLabel = new JLabel("Average TAT: - ms");
        averageWTLabel = new JLabel("Average WT: - ms");
        averageRTLabel = new JLabel("Average RT: - ms");
        utilizationLabel = new JLabel("CPU Utilization: - %");
        throughputLabel = new JLabel("Throughput: - processes/ms");

        Font metricFont = new Font("Arial", Font.BOLD, 12);

        averageCTLabel.setFont(metricFont);
        averageTATLabel.setFont(metricFont);
        averageWTLabel.setFont(metricFont);
        averageRTLabel.setFont(metricFont);
        utilizationLabel.setFont(metricFont);
        throughputLabel.setFont(metricFont);

        metricsPanel.add(averageCTLabel);
        metricsPanel.add(Box.createVerticalStrut(4));

        metricsPanel.add(averageTATLabel);
        metricsPanel.add(Box.createVerticalStrut(4));

        metricsPanel.add(averageWTLabel);
        metricsPanel.add(Box.createVerticalStrut(4));

        metricsPanel.add(averageRTLabel);
        metricsPanel.add(Box.createVerticalStrut(4));

        metricsPanel.add(utilizationLabel);
        metricsPanel.add(Box.createVerticalStrut(4));

        metricsPanel.add(throughputLabel);

        JPanel lowerPanel = new JPanel(new BorderLayout());

        lowerPanel.add(chartPanel, BorderLayout.CENTER);
        lowerPanel.add(metricsPanel, BorderLayout.SOUTH);

        JSplitPane mainSplit = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            upperSplit,
            lowerPanel
        );

        mainSplit.setResizeWeight(0.42);
        mainSplit.setDividerLocation(0.42);
        mainSplit.setOneTouchExpandable(false);
        mainSplit.setDividerSize(5);
        mainSplit.setContinuousLayout(true);

        add(mainSplit, BorderLayout.CENTER);

        processCount.addChangeListener(e -> {
            updateRows();
            clearResults();
        });

        rrQuantum.addChangeListener(e -> clearResults());

        calculate.addActionListener(e -> calculate());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());

        back.addActionListener(
            e -> frame.showScreen("MENU")
        );

        updateRows();
    }

    private void buildQueueSettings() {

        queueSettingsPanel.removeAll();
        algorithmBoxes.clear();

        queueSettingsPanel.setLayout(
            new GridLayout(0, 2, 8, 5)
        );

        queueSettingsPanel.add(new JLabel("Queue"));

        queueSettingsPanel.add(
            new JLabel("Scheduling Algorithm")
        );

        int count = (Integer) queueCount.getValue();

        for (int i = 0; i < count; i++) {

            queueSettingsPanel.add(
                new JLabel("Queue " + (i + 1))
            );

            JComboBox<String> algorithm =
                new JComboBox<>(algorithms);

            algorithm.setSelectedItem(
                i == 0 ? "Round Robin (RR)" : "First Come First Serve (FCFS)"
            );

            algorithm.addActionListener(e -> {
                updatePriorityColumnVisibility();
                clearResults();
            });

            algorithmBoxes.add(algorithm);

            queueSettingsPanel.add(algorithm);
        }

        queueSettingsPanel.revalidate();
        queueSettingsPanel.repaint();

        updatePriorityColumnVisibility();
    }

    private void updatePriorityColumnVisibility() {

        if (!mode.equals("MLQ") || inputTable == null) {
            return;
        }

        boolean needsPriority = false;

        for (JComboBox<String> box : algorithmBoxes) {

            String selected =
                (String) box.getSelectedItem();

            if ("Priority (Non-Preemptive)".equals(selected) ||
                "Priority (Preemptive)".equals(selected)) {

                needsPriority = true;
                break;
            }
        }

        setColumnVisible(
            4,
            "Priority",
            needsPriority
        );

        inputTable.revalidate();
        inputTable.repaint();
    }

    private void setColumnVisible(
            int modelIndex,
            String columnName,
            boolean visible) {

        boolean currentlyVisible = false;

        for (int i = 0;
             i < inputTable.getColumnModel().getColumnCount();
             i++) {

            TableColumn column =
                inputTable.getColumnModel().getColumn(i);

            if (column.getModelIndex() == modelIndex) {

                currentlyVisible = true;

                if (!visible) {
                    inputTable.getColumnModel().removeColumn(column);
                }

                break;
            }
        }

        if (visible && !currentlyVisible) {

            TableColumn column =
                new TableColumn(modelIndex);

            column.setHeaderValue(columnName);

            inputTable.getColumnModel().addColumn(column);
        }
    }

    private void updateRows() {

        int count = (Integer) processCount.getValue();

        while (inputModel.getRowCount() < count) {

            int row = inputModel.getRowCount();

            inputModel.addRow(new Object[]{
                "P" + (row + 1),
                "",
                "",
                "1",
                "1"
            });
        }

        while (inputModel.getRowCount() > count) {

            inputModel.removeRow(
                inputModel.getRowCount() - 1
            );
        }

        for (int i = 0; i < count; i++) {

            inputModel.setValueAt(
                "P" + (i + 1), i, 0
            );
        }
    }

    
    private java.util.List<CPUProcess> readProcesses() {

        java.util.List<CPUProcess> processes =
            new ArrayList<>();

        boolean usesPriority = false;

        if (mode.equals("MLQ")) {
            for (JComboBox<String> box : algorithmBoxes) {

                String selected = (String) box.getSelectedItem();

                if ("Priority (Non-Preemptive)".equals(selected) ||
                    "Priority (Preemptive)".equals(selected)) {

                    usesPriority = true;
                    break;
                }
            }
        }

        for (int i = 0; i < inputModel.getRowCount(); i++) {

            int arrival = Integer.parseInt(
                inputModel.getValueAt(i, 1).toString().trim()
            );

            int burst = Integer.parseInt(
                inputModel.getValueAt(i, 2).toString().trim()
            );

            if (arrival < 0 || burst <= 0) {

                throw new IllegalArgumentException(
                    "Arrival time must be non-negative " +
                    "and burst time must be positive."
                );
            }

            CPUProcess p = new CPUProcess(
                "P" + (i + 1),
                arrival,
                burst
            );

            if (mode.equals("MLQ")) {

                p.queue = Integer.parseInt(
                    inputModel.getValueAt(i, 3).toString().trim()
                );

                int queues = (Integer) queueCount.getValue();

                if (p.queue < 1 || p.queue > queues) {

                    throw new IllegalArgumentException(
                        "Queue number for " + p.id +
                        " must be between 1 and " + queues + "."
                    );
                }

                if (usesPriority) {

                    p.priority = Integer.parseInt(
                        inputModel.getValueAt(i, 4).toString().trim()
                    );

                    if (p.priority < 1) {
                        throw new IllegalArgumentException(
                            "Priority must be 1 or greater."
                        );
                    }

                } else {
                    p.priority = 1;
                }
            }

            processes.add(p);
        }

        return processes;
    }


    private void calculate() {

        try {

            if (inputTable.isEditing()) {
                inputTable.getCellEditor().stopCellEditing();
            }

            java.util.List<CPUProcess> processes =
                readProcesses();

            CPUResult result;

            if (mode.equals("RR")) {

                result = RoundRobin.run(
                    processes,
                    (Integer) rrQuantum.getValue()
                );

            } else {

                java.util.List<MultiLevelQueue.QueueSetting> settings =
                    new ArrayList<>();

                for (JComboBox<String> box : algorithmBoxes) {

                    settings.add(
                        new MultiLevelQueue.QueueSetting(
                            (String) box.getSelectedItem(),
                            (Integer) rrQuantum.getValue()
                        )
                    );
                }

                result = MultiLevelQueue.run(
                    processes,
                    settings
                );
            }

            displayResults(result);
            
        } catch (NumberFormatException e) {

            clearResults();

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid whole numbers in all required input fields. " +
                "Blank fields are not allowed.",
                "Input Error",
                JOptionPane.ERROR_MESSAGE
            );


        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Input Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void displayResults(CPUResult result) {

        resultModel.setRowCount(0);

        for (CPUProcess p : result.processes) {

            resultModel.addRow(new Object[]{
                p.id,
                p.arrival,
                p.burst,
                p.completion,
                p.turnaround(),
                p.waiting(),
                p.response()
            });
        }

        averageCTLabel.setText(String.format(
            "Average CT: %.2f ms",
            result.averageCT
        ));

        averageTATLabel.setText(String.format(
            "Average TAT: %.2f ms",
            result.averageTAT
        ));

        averageWTLabel.setText(String.format(
            "Average WT: %.2f ms",
            result.averageWT
        ));

        averageRTLabel.setText(String.format(
            "Average RT: %.2f ms",
            result.averageRT
        ));

        utilizationLabel.setText(String.format(
            "CPU Utilization: %.2f%%",
            result.utilization
        ));

        throughputLabel.setText(String.format(
            "Throughput: %.4f processes/ms",
            result.throughput
        ));

        ganttChart.setSegments(result.timeline);
    }

    private void loadSample() {

        Random random = new Random();

        int queues = mode.equals("MLQ")
            ? (Integer) queueCount.getValue()
            : 1;

        for (int i = 0; i < inputModel.getRowCount(); i++) {

            inputModel.setValueAt(
                random.nextInt(15), i, 1
            );

            inputModel.setValueAt(
                random.nextInt(9) + 1, i, 2
            );

            if (mode.equals("MLQ")) {

                inputModel.setValueAt(
                    random.nextInt(queues) + 1, i, 3
                );

                inputModel.setValueAt(
                    random.nextInt(5) + 1, i, 4
                );
            }
        }

        clearResults();
    }

    private void reset() {

        for (int i = 0; i < inputModel.getRowCount(); i++) {

            for (int j = 1;
                 j < inputModel.getColumnCount();
                 j++) {

                inputModel.setValueAt("", i, j);
            }
        }

        clearResults();
    }

    private void clearResults() {

        resultModel.setRowCount(0);

        averageCTLabel.setText("Average CT: - ms");
        averageTATLabel.setText("Average TAT: - ms");
        averageWTLabel.setText("Average WT: - ms");
        averageRTLabel.setText("Average RT: - ms");
        utilizationLabel.setText("CPU Utilization: - %");
        throughputLabel.setText("Throughput: - processes/ms");

        ganttChart.setSegments(
            Collections.emptyList()
        );
    }
}
