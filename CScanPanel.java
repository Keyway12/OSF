//Kyla Marie C. Magisa
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class CScanPanel extends JPanel {

    private static final int DEFAULT_DISK_SIZE = 200;
    private static final int MAX_DISK_SIZE = 100000;
    private static final int MAX_REQUESTS = 100;

    private final JTextField queueField = new JTextField(35);
    private final JTextField headField = new JTextField(6);
    private final JTextField diskField = new JTextField(6);
    private final JRadioButton upButton = new JRadioButton("Toward higher cylinders", true);
    private final JRadioButton downButton = new JRadioButton("Toward lower cylinders");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Step", "From", "To", "Head Movement"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTextArea summaryArea = new JTextArea(5, 30);
    private final PathGraph graph = new PathGraph();

    public CScanPanel() {
        ButtonGroup directionGroup = new ButtonGroup();
        directionGroup.add(upButton);
        directionGroup.add(downButton);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildInputPanel(), BorderLayout.NORTH);
        add(buildOutputPanel(), BorderLayout.CENTER);
    }


    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("C-SCAN Disk Scheduling - Input"));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Request queue (separate with commas or spaces):"));
        row1.add(queueField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Initial head position:"));
        row2.add(headField);
        row2.add(new JLabel("Disk size (cylinders 0 to N-1):"));
        row2.add(diskField);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row3.add(new JLabel("Initial direction:"));
        row3.add(upButton);
        row3.add(downButton);

        JButton runButton = new JButton("Run C-SCAN");
        JButton sampleButton = new JButton("Load Sample Data");
        JButton resetButton = new JButton("Reset / Clear");
        runButton.addActionListener(e -> runCScan());
        sampleButton.addActionListener(e -> loadSample());
        resetButton.addActionListener(e -> reset());

        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row4.add(runButton);
        row4.add(sampleButton);
        row4.add(resetButton);

        panel.add(row1);
        panel.add(row2);
        panel.add(row3);
        panel.add(row4);
        return panel;
    }

    private JPanel buildOutputPanel() {
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);

        JPanel left = new JPanel(new BorderLayout(5, 5));
        left.setBorder(BorderFactory.createTitledBorder("Output"));
        left.add(new JScrollPane(summaryArea), BorderLayout.NORTH);
        left.add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        graph.setBorder(BorderFactory.createTitledBorder("Head Path (dashed line = return jump)"));

        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.add(left);
        panel.add(graph);
        return panel;
    }


    private void runCScan() {
        try {
            String diskText = diskField.getText().trim();
            int diskSize = diskText.isEmpty()
                    ? DEFAULT_DISK_SIZE
                    : parseWholeNumber(diskText, "Disk size");
            if (diskSize < 1 || diskSize > MAX_DISK_SIZE) {
                throw new IllegalArgumentException(
                        "Disk size must be between 1 and " + MAX_DISK_SIZE + ".");
            }

            int head = parseWholeNumber(headField.getText(), "Initial head position");
            checkInRange(head, diskSize, "Initial head position");

            int[] requests = parseRequests(queueField.getText(), diskSize);

            CScan_Algo.Direction direction =
                    upButton.isSelected() ? CScan_Algo.Direction.UP : CScan_Algo.Direction.DOWN;

            CScan_Algo cscan = new CScan_Algo();
            cscan.run(requests, head, diskSize, direction);
            showResult(cscan, diskSize);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSample() {
        queueField.setText("95, 180, 34, 119, 11, 123, 62, 64, 145, 22, "
                + "174, 88, 5, 156, 102, 47, 190, 79, 133, 16");
        headField.setText("73");
        diskField.setText("200");
        upButton.setSelected(true);
        clearOutput();
    }

    private void reset() {
        queueField.setText("");
        headField.setText("");
        diskField.setText("");
        upButton.setSelected(true);
        clearOutput();
    }

    private void clearOutput() {
        tableModel.setRowCount(0);
        summaryArea.setText("");
        graph.setPath(null, 0, -1);
    }

    private int parseWholeNumber(String text, String label) {
        String value = text.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(label + " is empty. Please enter a value.");
        }
        int number;
        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a whole number (digits only).");
        }
        if (number < 0) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        return number;
    }

    private void checkInRange(int cylinder, int diskSize, String label) {
        if (cylinder >= diskSize) {
            throw new IllegalArgumentException(label + " must be between 0 and "
                    + (diskSize - 1) + " (disk size is " + diskSize + ").");
        }
    }

    private int[] parseRequests(String text, int diskSize) {
        if (text.trim().isEmpty()) {
            throw new IllegalArgumentException("Request queue is empty. Enter at least one cylinder number.");
        }

        String[] tokens = text.trim().split("[,\\s]+");
        int[] requests = new int[tokens.length];
        int count = 0;

        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }
            if (count == MAX_REQUESTS) {
                throw new IllegalArgumentException("Too many requests. The maximum is " + MAX_REQUESTS + ".");
            }
            String label = "Request \"" + token + "\"";
            int cylinder = parseWholeNumber(token, label);
            checkInRange(cylinder, diskSize, label);
            requests[count++] = cylinder;
        }

        if (count == 0) {
            throw new IllegalArgumentException("Request queue is empty. Enter at least one cylinder number.");
        }


    private void showResult(CScan_Algo result, int diskSize) {
        tableModel.setRowCount(0);

        int[] path = new int[result.order.length + 1];
        path[0] = result.startHead;
        StringBuilder sequence = new StringBuilder(String.valueOf(result.startHead));

        int from = result.startHead;
        for (int i = 0; i < result.order.length; i++) {
            int to = result.order[i];
            tableModel.addRow(new Object[]{i + 1, from, to, result.movement[i]});
            path[i + 1] = to;
            sequence.append(" -> ").append(to);
            from = to;
        }

        summaryArea.setText("Seek sequence: " + sequence
                + "\nTotal head movement: " + result.total
                + "\nAverage seek distance: " + result.total + " / " + result.order.length
                + " = " + String.format("%.2f", result.average));
        summaryArea.setCaretPosition(0);

        graph.setPath(path, diskSize, result.jumpStep);
    }

    private int findJumpIndex(int[] path, int diskSize, CScan.Direction direction) {
        boolean movingUp = (direction == CScan.Direction.UP);
        int sweepEnd = movingUp ? diskSize - 1 : 0;
        int wrapTarget = movingUp ? 0 : diskSize - 1;

        for (int i = 0; i < path.length - 1; i++) {
            if (path[i] == sweepEnd && path[i + 1] == wrapTarget) {
                return i;
            }
        }
        return -1;
    }


    private static class PathGraph extends JPanel {
        private static final int MARGIN = 30;
        private int[] path;
        private int diskSize;
        private int jumpStep = -1;

        void setPath(int[] path, int diskSize, int jumpStep) {
            this.path = path;
            this.diskSize = diskSize;
            this.jumpStep = jumpStep;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (path == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth() - 2 * MARGIN;
            int height = getHeight() - 2 * MARGIN;
            int maxCylinder = Math.max(1, diskSize - 1);

            g2.setColor(Color.DARK_GRAY);
            g2.drawLine(MARGIN, MARGIN - 5, MARGIN + width, MARGIN - 5);
            g2.drawString("0", MARGIN - 3, MARGIN - 10);
            g2.drawString(String.valueOf(diskSize - 1), MARGIN + width - 10, MARGIN - 10);

            // Lines between the points (the return jump is dashed and red)
            int[] xs = new int[path.length];
            int[] ys = new int[path.length];
            for (int i = 0; i < path.length; i++) {
                xs[i] = MARGIN + path[i] * width / maxCylinder;
                ys[i] = MARGIN + i * height / (path.length - 1);
            }

            BasicStroke solid = new BasicStroke(2f);
            BasicStroke dashed = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{6f, 6f}, 0f);
            for (int i = 0; i < path.length - 1; i++) {
                if (i == jumpStep) {
                    g2.setColor(Color.RED);
                    g2.setStroke(dashed);
                } else {
                    g2.setColor(Color.BLUE);
                    g2.setStroke(solid);
                }
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }

            // Dots and cylinder numbers
            g2.setStroke(new BasicStroke(1f));
            for (int i = 0; i < path.length; i++) {
                g2.setColor(i == 0 ? Color.RED : Color.BLUE);
                g2.fillOval(xs[i] - 3, ys[i] - 3, 7, 7);
                g2.setColor(Color.BLACK);
                g2.drawString(String.valueOf(path[i]), xs[i] + 6, ys[i] + 4);
            }
        }
    }
}
