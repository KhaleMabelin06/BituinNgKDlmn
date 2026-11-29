
package gui;

import disk.*;
import java.awt.*;
import java.util.*;
import javax.swing.*;

public class DiskPanel extends JPanel {

    private MainFrame frame;
    private String algorithm;

    private JTextField diskSize;
    private JTextField initialHead;
    private JTextField seekRate;
    private JTextArea requestInput;

    private DiskResultPanel results;
    private DiskChartPanel chart;

    private JLabel sequenceLabel;
    private JLabel movementLabel;
    private JLabel averageLabel;
    private JLabel timeLabel;

    public DiskPanel(MainFrame frame, String algorithm) {

        this.frame = frame;
        this.algorithm = algorithm;

        setLayout(new BorderLayout(5, 5));
        setBackground(UIStyle.BG);

        // =========================
        // TITLE
        // =========================

        JLabel title = new JLabel(
            algorithm.equals("FCFS")
                ? "FIRST COME FIRST SERVE (DISK)"
                : "SHORTEST SEEK TIME FIRST (SSTF)",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(UIStyle.BLUE);

        title.setBorder(
            BorderFactory.createEmptyBorder(8, 5, 8, 5)
        );

        // =========================
        // INPUT CONTROLS
        // =========================

        diskSize = new JTextField("200", 5);
        initialHead = new JTextField("50", 5);
        seekRate = new JTextField("4", 5);

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 5)
        );

        controls.setBackground(UIStyle.BG);

        controls.add(new JLabel("Disk Size:"));
        controls.add(diskSize);

        controls.add(new JLabel("Initial Head:"));
        controls.add(initialHead);

        controls.add(new JLabel("Seek Rate (ms/cylinder):"));
        controls.add(seekRate);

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

        JPanel top = new JPanel(new BorderLayout());

        top.setBackground(UIStyle.BG);
        top.add(title, BorderLayout.NORTH);
        top.add(controls, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        // =========================
        // REQUEST QUEUE INPUT
        // =========================

        requestInput = new JTextArea(4, 20);

        requestInput.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        requestInput.setLineWrap(true);
        requestInput.setWrapStyleWord(true);
        requestInput.setBackground(Color.WHITE);
        requestInput.setForeground(UIStyle.TEXT);
        requestInput.setBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );

        JPanel inputPanel = new JPanel();

        inputPanel.setLayout(
            new BoxLayout(inputPanel, BoxLayout.Y_AXIS)
        );

        inputPanel.setBackground(Color.WHITE);

        inputPanel.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UIStyle.GRID),
                "Input"
            )
        );

        JLabel requestLabel = new JLabel(
            "<html><b>Request Queue</b><br>" +
            "Cylinders separated by spaces or commas:</html>"
        );

        requestLabel.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );

        requestLabel.setForeground(UIStyle.TEXT);
        requestLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JScrollPane requestScroll = new JScrollPane(requestInput);

        requestScroll.setPreferredSize(
            new Dimension(400, 115)
        );

        requestScroll.setMinimumSize(
            new Dimension(150, 115)
        );

        requestScroll.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 115)
        );

        requestScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        inputPanel.add(requestLabel);
        inputPanel.add(Box.createVerticalStrut(6));
        inputPanel.add(requestScroll);
        inputPanel.add(Box.createVerticalGlue());

        // =========================
        // SCHEDULING RESULTS
        // =========================

        results = new DiskResultPanel();

        // =========================
        // INPUT AND RESULTS SPLIT
        // =========================

        JSplitPane upperSplit = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            inputPanel,
            results
        );

        upperSplit.setResizeWeight(0.38);
        upperSplit.setDividerSize(5);
        upperSplit.setOneTouchExpandable(false);
        upperSplit.setContinuousLayout(true);
        upperSplit.setBorder(null);

        // =========================
        // DISK MOVEMENT CHART
        // =========================

        chart = new DiskChartPanel();

        JPanel chartPanel = new JPanel(new BorderLayout());

        chartPanel.setBackground(Color.WHITE);
        chartPanel.add(chart, BorderLayout.CENTER);

        // =========================
        // SUMMARY INFORMATION
        // =========================

        JPanel summaryPanel = new JPanel();

        summaryPanel.setLayout(
            new BoxLayout(summaryPanel, BoxLayout.Y_AXIS)
        );

        summaryPanel.setBackground(UIStyle.BG);

        summaryPanel.setBorder(
            BorderFactory.createEmptyBorder(5, 8, 8, 8)
        );

        sequenceLabel = new JLabel("Seek Sequence: -");
        movementLabel = new JLabel("Total Head Movement: -");
        averageLabel = new JLabel("Average Seek Distance: -");
        timeLabel = new JLabel("Total Seek Time: -");

        Font summaryFont = new Font(
            "Arial",
            Font.BOLD,
            12
        );

        sequenceLabel.setFont(summaryFont);
        movementLabel.setFont(summaryFont);
        averageLabel.setFont(summaryFont);
        timeLabel.setFont(summaryFont);

        summaryPanel.add(sequenceLabel);
        summaryPanel.add(Box.createVerticalStrut(3));
        summaryPanel.add(movementLabel);
        summaryPanel.add(Box.createVerticalStrut(3));
        summaryPanel.add(averageLabel);
        summaryPanel.add(Box.createVerticalStrut(3));
        summaryPanel.add(timeLabel);

        // =========================
        // CHART AND SUMMARY
        // =========================

        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.setBackground(UIStyle.BG);
        bottomPanel.add(chartPanel, BorderLayout.CENTER);
        bottomPanel.add(summaryPanel, BorderLayout.SOUTH);

        // =========================
        // MAIN VERTICAL SPLIT
        // =========================

        JSplitPane mainSplit = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            upperSplit,
            bottomPanel
        );

        mainSplit.setResizeWeight(0.38);
        mainSplit.setDividerSize(5);
        mainSplit.setOneTouchExpandable(false);
        mainSplit.setContinuousLayout(true);
        mainSplit.setBorder(null);

        add(mainSplit, BorderLayout.CENTER);

        // =========================
        // BUTTON ACTIONS
        // =========================

        calculate.addActionListener(e -> calculate());

        sample.addActionListener(e -> loadSample());

        reset.addActionListener(e -> {
            requestInput.setText("");
            clearResults();
        });

        back.addActionListener(
            e -> frame.showScreen("MENU")
        );

        // Set initial split positions after layout
        SwingUtilities.invokeLater(() -> {
            upperSplit.setDividerLocation(0.38);
            mainSplit.setDividerLocation(0.38);
        });
    }

    // =========================
    // CALCULATE SCHEDULING
    // =========================

    private void calculate() {

        try {

            int size = Integer.parseInt(
                diskSize.getText().trim()
            );

            int head = Integer.parseInt(
                initialHead.getText().trim()
            );

            double rate = Double.parseDouble(
                seekRate.getText().trim()
            );

            if (size <= 0 || head < 0 || head >= size) {

                throw new IllegalArgumentException(
                    "Disk size must be positive and initial head " +
                    "must be between 0 and disk size - 1."
                );
            }

            if (rate <= 0) {

                throw new IllegalArgumentException(
                    "Seek rate must be greater than zero."
                );
            }

            String text = requestInput.getText().trim();

            if (text.isEmpty()) {

                throw new IllegalArgumentException(
                    "Please enter at least one cylinder request."
                );
            }

            String[] tokens = text.split("[,\\s]+");

            java.util.List<Integer> requests =
                new ArrayList<>();

            for (String token : tokens) {

                int value = Integer.parseInt(token);

                if (value < 0 || value >= size) {

                    throw new IllegalArgumentException(
                        "Cylinder requests must be between 0 and " +
                        (size - 1) + "."
                    );
                }

                requests.add(value);
            }

            DiskResult result;

            if (algorithm.equals("FCFS")) {

                result = disk.FCFS.run(head, requests);

            } else {

                result = SSTF.run(head, requests);
            }

            displayResults(result, size, rate);

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numbers.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================
    // DISPLAY RESULTS
    // =========================

    private void displayResults(
        DiskResult result,
        int size,
        double rate) {

        results.display(result);

        chart.setPath(result.sequence, size);

        sequenceLabel.setText(
            "Seek Sequence: " + result.sequence
        );

        movementLabel.setText(
            "Total Head Movement: " +
            result.totalMovement + " cylinders"
        );

        averageLabel.setText(
            String.format(
                "Average Seek Distance: %.2f cylinders",
                result.averageSeek
            )
        );

        double totalSeekTime = result.totalMovement * rate;

        timeLabel.setText(
            String.format(
                "Total Seek Time: %.2f ms",
                totalSeekTime
            )
        );
    }

    // =========================
    // LOAD SAMPLE DATA
    // =========================

    private void loadSample() {

        try {

            int size = Integer.parseInt(
                diskSize.getText().trim()
            );

            int head = Integer.parseInt(
                initialHead.getText().trim()
            );

            if (size <= 0 || head < 0 || head >= size) {

                throw new IllegalArgumentException(
                    "Enter a valid disk size and initial head first."
                );
            }

            Random random = new Random();

            StringBuilder sample = new StringBuilder();

            for (int i = 0; i < 8; i++) {

                if (i > 0) {
                    sample.append(" ");
                }

                sample.append(random.nextInt(size));
            }

            requestInput.setText(sample.toString());

            clearResults();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid whole numbers for disk size " +
                "and initial head.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================
    // CLEAR RESULTS
    // =========================

    private void clearResults() {

        results.clear();

        chart.setPath(
            java.util.Collections.emptyList(),
            200
        );

        sequenceLabel.setText("Seek Sequence: -");
        movementLabel.setText("Total Head Movement: -");
        averageLabel.setText("Average Seek Distance: -");
        timeLabel.setText("Total Seek Time: -");
    }
}
