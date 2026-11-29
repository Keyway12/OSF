//Owner: Yamada, Hidemi A.

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PriorityPanel extends JPanel implements ActionListener {

    static final int MIN_PROCESSES = 1;
    static final int MAX_PROCESSES = 20;
    static final int MAX_VALUE = 999;

    JTextField numField = new JTextField("4", 4);
    JButton setRowsButton = new JButton("Set Rows");
    JButton computeButton = new JButton("Compute");
    JButton sampleButton = new JButton("Load Sample Data");
    JButton resetButton = new JButton("Reset");
    JRadioButton lowRadio = new JRadioButton("Lower number = higher priority", true);
    JRadioButton highRadio = new JRadioButton("Higher number = higher priority");
    JLabel messageLabel = new JLabel(" ");

    JPanel inputGrid = new JPanel();
    JTextField[] arrivalFields;
    JTextField[] burstFields;
    JTextField[] priorityFields;
    int rows = 0;

    GanttPanel ganttPanel = new GanttPanel();
    JTable resultsTable;
    JTextArea summaryArea = new JTextArea(8, 30);

    String error = "";

    public PriorityPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("No. of processes [" + MIN_PROCESSES + "-" + MAX_PROCESSES + "]:"));
        top.add(numField);
        top.add(setRowsButton);
        top.add(computeButton);
        top.add(sampleButton);
        top.add(resetButton);

        JPanel rule = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        rule.add(new JLabel("Priority rule:"));
        rule.add(lowRadio);
        rule.add(highRadio);
        ButtonGroup group = new ButtonGroup();
        group.add(lowRadio);
        group.add(highRadio);

        JPanel controls = new JPanel(new GridLayout(2, 1));
        controls.add(top);
        controls.add(rule);

        messageLabel.setFont(messageLabel.getFont().deriveFont(Font.BOLD));

        JPanel north = new JPanel(new BorderLayout());
        north.add(controls, BorderLayout.NORTH);
        north.add(messageLabel, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        JPanel inputWrapper = new JPanel(new BorderLayout());
        inputWrapper.add(inputGrid, BorderLayout.NORTH);
        JScrollPane inputScroll = new JScrollPane(inputWrapper);
        inputScroll.setBorder(BorderFactory.createTitledBorder("Process input"));
        inputScroll.setPreferredSize(new Dimension(330, 300));
        add(inputScroll, BorderLayout.WEST);

        JScrollPane ganttScroll = new JScrollPane(ganttPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt chart"));
        ganttScroll.setPreferredSize(new Dimension(500, 135));

        resultsTable = new JTable(new String[0][0], tableHeaders());
        resultsTable.setDefaultEditor(Object.class, null);
        JScrollPane tableScroll = new JScrollPane(resultsTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Results"));

        summaryArea.setEditable(false);
        summaryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        summaryScroll.setBorder(BorderFactory.createTitledBorder("Averages and performance"));

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(ganttScroll, BorderLayout.NORTH);
        center.add(tableScroll, BorderLayout.CENTER);
        center.add(summaryScroll, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        setRowsButton.addActionListener(this);
        computeButton.addActionListener(this);
        sampleButton.addActionListener(this);
        resetButton.addActionListener(this);
        lowRadio.addActionListener(this);
        highRadio.addActionListener(this);

        setRows(4);
    }

    String[] tableHeaders() {
        return new String[]{"Process", "Arrival", "Burst", "Priority", "Completion", "Turnaround", "Waiting", "Response"};
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == setRowsButton) {
            onSetRows();
        } else if (source == computeButton) {
            onCompute();
        } else if (source == sampleButton) {
            onLoadSample();
        } else if (source == resetButton) {
            onReset();
        } else if (source == lowRadio || source == highRadio) {
            onRuleChanged();
        }
    }

    void onRuleChanged() {
        clearOutput();
        showInfo("Priority rule changed. Click Compute.");
    }

    void onSetRows() {
        int n = readInt(numField.getText(), "Number of processes", MIN_PROCESSES, MAX_PROCESSES);
        if (n == -1) {
            showError(error);
            return;
        }
        setRows(n);
        clearOutput();
        showInfo("Rows ready. Enter arrival, burst and priority, then click Compute.");
    }

    void onCompute() {

        int n = readInt(numField.getText(), "Number of processes", MIN_PROCESSES, MAX_PROCESSES);
        if (n == -1) {
            showError(error);
            return;
        }
        if (n != rows) {
            showError("You changed the number of processes. Click 'Set Rows' first.");
            return;
        }

        int[] pid = new int[n];
        int[] arrival = new int[n];
        int[] burst = new int[n];
        int[] priority = new int[n];
        for (int i = 0; i < n; i++) {
            pid[i] = i + 1;

            arrival[i] = readInt(arrivalFields[i].getText(), "Arrival time of P" + (i + 1), 0, MAX_VALUE);
            if (arrival[i] == -1) {
                showError(error);
                return;
            }

            burst[i] = readInt(burstFields[i].getText(), "Burst time of P" + (i + 1), 1, MAX_VALUE);
            if (burst[i] == -1) {
                showError(error);
                return;
            }

            priority[i] = readInt(priorityFields[i].getText(), "Priority of P" + (i + 1), 0, MAX_VALUE);
            if (priority[i] == -1) {
                showError(error);
                return;
            }
        }

        PriorityNonPreemptiveScheduler ps = new PriorityNonPreemptiveScheduler();
        ps.higherNumberFirst = highRadio.isSelected();
        ps.run(pid, arrival, burst, priority);

        ganttPanel.showResult(ps);
        fillTable(ps);
        fillSummary(ps);
        showInfo("Computed successfully.");
    }

    void onLoadSample() {
        int[] at = {0, 1, 2, 3, 30};
        int[] bt = {8, 4, 9, 5, 3};
        int[] pr = {3, 1, 4, 2, 1};

        lowRadio.setSelected(true);
        numField.setText("" + at.length);
        setRows(at.length);
        for (int i = 0; i < at.length; i++) {
            arrivalFields[i].setText("" + at[i]);
            burstFields[i].setText("" + bt[i]);
            priorityFields[i].setText("" + pr[i]);
        }
        clearOutput();
        showInfo("Sample data loaded. Click Compute.");
    }

    void onReset() {
        numField.setText("4");
        lowRadio.setSelected(true);
        setRows(4);
        clearOutput();
        showInfo(" ");
    }

    void setRows(int n) {
        rows = n;
        arrivalFields = new JTextField[n];
        burstFields = new JTextField[n];
        priorityFields = new JTextField[n];

        inputGrid.removeAll();
        inputGrid.setLayout(new GridLayout(n + 1, 4, 6, 6));
        inputGrid.add(new JLabel("Process"));
        inputGrid.add(new JLabel("Arrival"));
        inputGrid.add(new JLabel("Burst"));
        inputGrid.add(new JLabel("Priority"));
        for (int i = 0; i < n; i++) {
            arrivalFields[i] = new JTextField(4);
            burstFields[i] = new JTextField(4);
            priorityFields[i] = new JTextField(4);
            inputGrid.add(new JLabel("P" + (i + 1)));
            inputGrid.add(arrivalFields[i]);
            inputGrid.add(burstFields[i]);
            inputGrid.add(priorityFields[i]);
        }
        inputGrid.revalidate();
        inputGrid.repaint();
    }

    int readInt(String text, String name, int min, int max) {
        text = text.trim();

        if (text.length() == 0) {
            error = name + " is empty. Please enter a number.";
            return -1;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                error = name + " must be a whole number (no letters, decimals or negative signs).";
                return -1;
            }
        }
        if (text.length() > 6) {
            error = name + " is too large. Use a number from " + min + " to " + max + ".";
            return -1;
        }
        int value = Integer.parseInt(text);
        if (value < min || value > max) {
            error = name + " must be from " + min + " to " + max + ".";
            return -1;
        }
        return value;
    }

    void showError(String text) {
        messageLabel.setForeground(new Color(190, 0, 0));
        messageLabel.setText(text);
    }

    void showInfo(String text) {
        messageLabel.setForeground(new Color(0, 120, 0));
        messageLabel.setText(text);
    }

    void fillTable(PriorityNonPreemptiveScheduler ps) {
        String[][] data = new String[ps.n][8];
        for (int i = 0; i < ps.n; i++) {
            data[i][0] = "P" + ps.pid[i];
            data[i][1] = "" + ps.arrival[i];
            data[i][2] = "" + ps.burst[i];
            data[i][3] = "" + ps.priority[i];
            data[i][4] = "" + ps.completion[i];
            data[i][5] = "" + ps.turnaround[i];
            data[i][6] = "" + ps.waiting[i];
            data[i][7] = "" + ps.response[i];
        }
        resultsTable.setModel(new javax.swing.table.DefaultTableModel(data, tableHeaders()));
        resultsTable.setDefaultEditor(Object.class, null);
    }

    void fillSummary(PriorityNonPreemptiveScheduler ps) {
        String text = "";
        if (ps.higherNumberFirst) {
            text = text + "Priority rule            : higher number = higher priority\n";
        } else {
            text = text + "Priority rule            : lower number = higher priority\n";
        }
        text = text + "Total time              : " + ps.totalTime + "\n";
        text = text + "Avg. Completion Time    : " + format(ps.avgCompletion) + " ms\n";
        text = text + "Avg. Turnaround Time    : " + format(ps.avgTurnaround) + " ms\n";
        text = text + "Avg. Waiting Time       : " + format(ps.avgWaiting) + " ms\n";
        text = text + "Avg. Response Time      : " + format(ps.avgResponse) + " ms\n";
        text = text + "CPU Utilization         : " + format(ps.cpuUtilization) + " %\n";
        text = text + "Throughput              : " + format(ps.throughput) + " process/ms";
        summaryArea.setText(text);
    }

    String format(double value) {
        return String.format("%.2f", value);
    }

    void clearOutput() {
        ganttPanel.showResult(null);
        resultsTable.setModel(new javax.swing.table.DefaultTableModel(new String[0][0], tableHeaders()));
        summaryArea.setText("");
    }

    class GanttPanel extends JPanel {

        PriorityNonPreemptiveScheduler result = null;

        Color[] colors = {
            new Color(244, 143, 177), new Color(129, 199, 132), new Color(100, 181, 246),
            new Color(255, 213, 79), new Color(186, 104, 200), new Color(255, 138, 101)
        };

        void showResult(PriorityNonPreemptiveScheduler r) {
            result = r;
            if (r == null) {
                setPreferredSize(new Dimension(400, 90));
            } else {
                setPreferredSize(new Dimension(40 + r.totalTime * unit(), 90));
            }
            revalidate();
            repaint();
        }

        int unit() {
            if (result == null || result.totalTime <= 60) return 30;
            if (result.totalTime <= 200) return 12;
            return 6;
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (result == null) {
                g.setColor(Color.GRAY);
                g.drawString("The Gantt chart will appear here after you click Compute.", 20, 40);
                return;
            }

            int left = 20;
            int top = 15;
            int height = 40;
            int u = unit();
            FontMetrics fm = g.getFontMetrics();

            for (int k = 0; k < result.ganttCount; k++) {
                int x = left + result.ganttStart[k] * u;
                int w = (result.ganttEnd[k] - result.ganttStart[k]) * u;
                String label = result.ganttLabel[k];

                if (label.equals("IDLE")) {
                    g.setColor(new Color(224, 224, 224));
                } else {
                    int pidNumber = Integer.parseInt(label.substring(1));
                    g.setColor(colors[(pidNumber - 1) % colors.length]);
                }
                g.fillRect(x, top, w, height);

                g.setColor(Color.BLACK);
                g.drawRect(x, top, w, height);

                int textX = x + (w - fm.stringWidth(label)) / 2;
                int textY = top + (height + fm.getAscent()) / 2 - 2;
                g.drawString(label, textX, textY);

                String startText = "" + result.ganttStart[k];
                g.drawString(startText, x - fm.stringWidth(startText) / 2, top + height + 16);
            }

            int last = result.ganttCount - 1;
            String endText = "" + result.ganttEnd[last];
            int endX = left + result.ganttEnd[last] * u;
            g.drawString(endText, endX - fm.stringWidth(endText) / 2, top + height + 16);
        }
    }
}