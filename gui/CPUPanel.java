
package gui;

import cpu.*;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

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
    private JComboBox<String> queuePreemption;

    private JPanel queueSettingsPanel;

    private java.util.List<JComboBox<String>> algorithmBoxes =
        new ArrayList<>();

    private java.util.List<JSpinner> quantumSpinners =
        new ArrayList<>();

    private GanttChartPanel ganttChart;

    private JLabel averageCTLabel;
    private JLabel averageTATLabel;
    private JLabel averageWTLabel;
    private JLabel averageRTLabel;
    private JLabel utilizationLabel;
    private JLabel throughputLabel;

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
            new SpinnerNumberModel(3, 2, 5, 1)
        );

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 7, 5)
        );

        controls.add(new JLabel("Number of Processes:"));
        controls.add(processCount);

        if (mode.equals("RR")) {
            controls.add(new JLabel("Time Quantum:"));
            controls.add(rrQuantum);
        } else {
            controls.add(new JLabel("Number of Queues:"));
            controls.add(queueCount);
        }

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
            new GridLayout(0, 3, 8, 5)
        );

        if (mode.equals("MLQ")) {

            JPanel settings = new JPanel(new BorderLayout(5, 5));

            JPanel preemptionPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 3)
            );

            preemptionPanel.add(
                new JLabel("Inter-Queue Scheduling:")
            );

            queuePreemption = new JComboBox<>(new String[]{
                "Non-Preemptive",
                "Preemptive"
            });

            queuePreemption.setSelectedItem("Non-Preemptive");
            queuePreemption.addActionListener(e -> clearResults());
            preemptionPanel.add(queuePreemption);

            settings.setBorder(
                BorderFactory.createTitledBorder(
                    "Choose a CPU Scheduling Algorithm for Each Queue"
                )
            );

            settings.add(preemptionPanel, BorderLayout.NORTH);
            settings.add(queueSettingsPanel, BorderLayout.CENTER);
            north.add(settings, BorderLayout.SOUTH);

            buildQueueSettings();

            queueCount.addChangeListener(e -> {
                buildQueueSettings();
                clearResults();
            });
        }

        add(north, BorderLayout.NORTH);

        // PROCESS INPUT TABLE

        inputModel = new DefaultTableModel(
            new Object[]{
                "Process ID",
                "Arrival Time",
                "Burst Time",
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
            inputTable.removeColumn(
                inputTable.getColumnModel().getColumn(4)
            );

            inputTable.removeColumn(
                inputTable.getColumnModel().getColumn(3)
            );
        }

        JScrollPane inputScroll = new JScrollPane(inputTable);

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(
            BorderFactory.createTitledBorder("Process Input")
        );

        inputPanel.add(inputScroll, BorderLayout.CENTER);

        // SCHEDULING RESULTS TABLE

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

        // INPUT AND RESULTS SIDE BY SIDE

        JSplitPane upperSplit = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            inputPanel,
            resultPanel
        );

        upperSplit.setResizeWeight(0.25);
        upperSplit.setDividerLocation(0.25);

        // REMOVED ORANGE ONE-TOUCH ARROW CONTROLS
        upperSplit.setOneTouchExpandable(false);
        upperSplit.setDividerSize(5);

        upperSplit.setContinuousLayout(true);

        // FULL-WIDTH GANTT CHART

        ganttChart = new GanttChartPanel();
        ganttChart.setPreferredSize(
            new Dimension(1000, 220)
        );

        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBorder(
            BorderFactory.createEmptyBorder(2, 3, 2, 3)
        );

        JScrollPane chartScroll = new JScrollPane(
            ganttChart,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        chartScroll.setBorder(BorderFactory.createEmptyBorder());
        chartScroll.getHorizontalScrollBar().setUnitIncrement(45);

        chartPanel.add(chartScroll, BorderLayout.CENTER);

        // INDIVIDUAL CPU METRICS

        JPanel metricsPanel = new JPanel();

        metricsPanel.setLayout(
            new BoxLayout(metricsPanel, BoxLayout.Y_AXIS)
        );

        metricsPanel.setBorder(
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );

        averageCTLabel = new JLabel("Average CT: -");
        averageTATLabel = new JLabel("Average TAT: -");
        averageWTLabel = new JLabel("Average WT: -");
        averageRTLabel = new JLabel("Average RT: -");
        utilizationLabel = new JLabel("CPU Utilization: -");
        throughputLabel = new JLabel("Throughput: -");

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

        // MAIN VERTICAL LAYOUT

        JSplitPane mainSplit = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            upperSplit,
            lowerPanel
        );

        mainSplit.setResizeWeight(0.42);
        mainSplit.setDividerLocation(0.42);

        // REMOVED ORANGE ONE-TOUCH ARROW CONTROLS
        mainSplit.setOneTouchExpandable(false);
        mainSplit.setDividerSize(5);

        mainSplit.setContinuousLayout(true);

        add(mainSplit, BorderLayout.CENTER);

        processCount.addChangeListener(e -> {
            updateRows();
            clearResults();
        });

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
        quantumSpinners.clear();

        queueSettingsPanel.add(new JLabel("Queue"));

        queueSettingsPanel.add(
            new JLabel("Scheduling Algorithm")
        );

        queueSettingsPanel.add(
            new JLabel("Time Quantum")
        );

        String[] options = {
            "FCFS",
            "SJF",
            "SRTF",
            "Priority",
            "Round Robin"
        };

        int count = (Integer) queueCount.getValue();

        for (int i = 0; i < count; i++) {

            queueSettingsPanel.add(
                new JLabel("Queue " + (i + 1))
            );

            JComboBox<String> algorithm =
                new JComboBox<>(options);

            algorithm.setSelectedItem(
                i == 0 ? "Round Robin" : "FCFS"
            );

            JSpinner quantum = new JSpinner(
                new SpinnerNumberModel(2, 1, 100, 1)
            );

            quantum.setEnabled(
                algorithm.getSelectedItem().equals("Round Robin")
            );

            algorithm.addActionListener(e -> {
                quantum.setEnabled(
                    algorithm.getSelectedItem().equals("Round Robin")
                );
            });

            algorithmBoxes.add(algorithm);
            quantumSpinners.add(quantum);

            queueSettingsPanel.add(algorithm);
            queueSettingsPanel.add(quantum);
        }

        queueSettingsPanel.revalidate();
        queueSettingsPanel.repaint();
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

                p.priority = Integer.parseInt(
                    inputModel.getValueAt(i, 4).toString().trim()
                );

                if (p.queue < 1 ||
                    p.queue > (Integer) queueCount.getValue()) {

                    throw new IllegalArgumentException(
                        "Queue number must be between 1 and " +
                        queueCount.getValue() + "."
                    );
                }

                if (p.priority < 1) {
                    throw new IllegalArgumentException(
                        "Priority must be 1 or greater."
                    );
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

                for (int i = 0; i < algorithmBoxes.size(); i++) {

                    String algorithm =
                        (String) algorithmBoxes.get(i).getSelectedItem();

                    int quantum =
                        (Integer) quantumSpinners.get(i).getValue();

                    settings.add(
                        new MultiLevelQueue.QueueSetting(
                            algorithm,
                            quantum
                        )
                    );
                }

                boolean preemptive =
                    queuePreemption.getSelectedItem().equals("Preemptive");

                result = MultiLevelQueue.run(
                    processes,
                    settings,
                    preemptive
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
            "Average CT: %.2f",
            result.averageCT
        ));

        averageTATLabel.setText(String.format(
            "Average TAT: %.2f",
            result.averageTAT
        ));

        averageWTLabel.setText(String.format(
            "Average WT: %.2f",
            result.averageWT
        ));

        averageRTLabel.setText(String.format(
            "Average RT: %.2f",
            result.averageRT
        ));

        utilizationLabel.setText(String.format(
            "CPU Utilization: %.2f%%",
            result.utilization
        ));

        throughputLabel.setText(String.format(
            "Throughput: %.4f processes/unit time",
            result.throughput
        ));

        ganttChart.setSegments(result.timeline);
    }

    private void loadSample() {

    if (mode.equals("MLQ")) {

        // Configure MLQ: 10 processes, 4 queues
        processCount.setValue(10);
        queueCount.setValue(4);

        // Configure each queue's scheduling algorithm
        algorithmBoxes.get(0).setSelectedItem("Round Robin");
        algorithmBoxes.get(1).setSelectedItem("SJF");
        algorithmBoxes.get(2).setSelectedItem("Priority");
        algorithmBoxes.get(3).setSelectedItem("FCFS");

        // Set time quantum for Queue 1
        quantumSpinners.get(0).setValue(2);

        // PID, Arrival, Burst, Queue, Priority
        int[][] mlqData = {
            {0, 5, 1, 2},  // P1
            {1, 4, 2, 1},  // P2
            {2, 7, 3, 3},  // P3
            {3, 3, 1, 1},  // P4
            {4, 6, 2, 2},  // P5
            {5, 2, 3, 1},  // P6
            {6, 5, 4, 2},  // P7
            {7, 4, 1, 3},  // P8
            {8, 3, 2, 1},  // P9
            {9, 6, 4, 1}   // P10
        };

        for (int i = 0; i < mlqData.length; i++) {
            inputModel.setValueAt(mlqData[i][0], i, 1);
            inputModel.setValueAt(mlqData[i][1], i, 2);
            inputModel.setValueAt(mlqData[i][2], i, 3);
            inputModel.setValueAt(mlqData[i][3], i, 4);
        }

    } else if (mode.equals("RR")) {

        // Configure Round Robin: 10 processes
        processCount.setValue(10);
        rrQuantum.setValue(2);

        // PID, Arrival, Burst
        int[][] rrData = {
            {0, 5},  // P1
            {1, 4},  // P2
            {2, 7},  // P3
            {3, 3},  // P4
            {4, 6},  // P5
            {5, 2},  // P6
            {6, 5},  // P7
            {7, 4},  // P8
            {8, 3},  // P9
            {9, 6}   // P10
        };

        for (int i = 0; i < rrData.length; i++) {
            inputModel.setValueAt(rrData[i][0], i, 1);
            inputModel.setValueAt(rrData[i][1], i, 2);
        }
    }

    clearResults();
}

    private void reset() {

        for (int i = 0; i < inputModel.getRowCount(); i++) {

            for (int j = 1; j < inputModel.getColumnCount(); j++) {
                inputModel.setValueAt("", i, j);
            }
        }

        clearResults();
    }

    private void clearResults() {

        resultModel.setRowCount(0);

        averageCTLabel.setText("Average CT: -");
        averageTATLabel.setText("Average TAT: -");
        averageWTLabel.setText("Average WT: -");
        averageRTLabel.setText("Average RT: -");
        utilizationLabel.setText("CPU Utilization: -");
        throughputLabel.setText("Throughput: -");

        ganttChart.setSegments(
            java.util.Collections.emptyList()
        );
    }
}
