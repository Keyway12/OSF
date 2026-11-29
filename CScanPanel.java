import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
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

/**
 * Screen for the C-SCAN disk scheduling module.
 * Owner: Kyla Marie C. Magisa
 *
 * Same layout as SSTFPanel. All computation is done by CScan.
 * Opened from the main menu (CPU_Disk_Scheduler).
 */
public class CScanPanel extends JPanel {

    private static final int DEFAULT_DISK_SIZE = 200;
    private static final int MAX_DISK_SIZE = 100000;
    private static final int MAX_REQUESTS = 100;

    private final JTextField queueField = new JTextField(35);
    private final JTextField headField = new JTextField(6);
    private final JTextField diskField = new JTextField(String.valueOf(DEFAULT_DISK_SIZE), 6);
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

    // ---------- Screen layout ----------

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

    // ---------- Button actions ----------

    private void runCScan() {
        try {
            int diskSize = parseWholeNumber(diskField.getText(), "Disk size");
            if (diskSize < 1 || diskSize > MAX_DISK_SIZE) {
                throw new IllegalArgumentException(
                        "Disk size must be between 1 and " + MAX_DISK_SIZE + ".");
            }

            int head = parseWholeNumber(headField.getText(), "Initial head position");
            checkInRange(head, diskSize, "Initial head position");

            List<Integer> requests = parseRequests(queueField.getText(), diskSize);

            CScan.Direction direction =
                    upButton.isSelected() ? CScan.Direction.UP : CScan.Direction.DOWN;

            CScan scan = new CScan();
            scan.run(head, diskSize, requests, direction);
            showResult(scan, direction);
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
        diskField.setText(String.valueOf(DEFAULT_DISK_SIZE));
        upButton.setSelected(true);
        clearOutput();
    }

    private void clearOutput() {
        tableModel.setRowCount(0);
        summaryArea.setText("");
        graph.setPath(null, 0, -1);
    }

    // ---------- Input validation (throws a clear message on bad input) ----------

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

    private List<Integer> parseRequests(String text, int diskSize) {
        if (text.trim().isEmpty()) {
            throw new IllegalArgumentException("Request queue is empty. Enter at least one cylinder number.");
        }

        String[] tokens = text.trim().split("[,\\s]+");
        List<Integer> requests = new ArrayList<>();

        for (String token : tokens) {
            if (token.isEmpty()) {
                continue; // ignore a leading comma
            }
            if (requests.size() == MAX_REQUESTS) {
                throw new IllegalArgumentException("Too many requests. The maximum is " + MAX_REQUESTS + ".");
            }
            String label = "Request \"" + token + "\"";
            int cylinder = parseWholeNumber(token, label);
            checkInRange(cylinder, diskSize, label);
            requests.add(cylinder);
        }

        if (requests.isEmpty()) {
            throw new IllegalArgumentException("Request queue is empty. Enter at least one cylinder number.");
        }
        return requests;
    }

    // ---------- Showing the results ----------

    private void showResult(CScan result, CScan.Direction direction) {
        tableModel.setRowCount(0);

        List<Integer> pathList = result.getPathForGraph();
        List<Integer> moves = result.getStepMovements();

        int[] path = new int[pathList.size()];
        StringBuilder sequence = new StringBuilder();
        for (int i = 0; i < path.length; i++) {
            path[i] = pathList.get(i);
            if (i > 0) {
                sequence.append(" -> ");
            }
            sequence.append(path[i]);
        }

        for (int i = 0; i < moves.size(); i++) {
            tableModel.addRow(new Object[]{i + 1, path[i], path[i + 1], moves.get(i)});
        }

        summaryArea.setText("Seek sequence: " + sequence
                + "\nTotal head movement: " + result.getTotalMovement()
                + "\nAverage seek distance: " + result.getTotalMovement() + " / " + moves.size()
                + " = " + String.format("%.2f", result.getAvgSeekDistance()));
        summaryArea.setCaretPosition(0);

        graph.setPath(path, result.getTrackSize(), findJumpIndex(path, result.getTrackSize(), direction));
    }

    /** Index of the step that is the return jump (end of disk -> opposite end), or -1. */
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

    // ---------- Path graph ----------

    /** Draws the head path: cylinder on the horizontal axis, steps going down. */
    private static class PathGraph extends JPanel {
        private static final int MARGIN = 30;
        private int[] path;
        private int diskSize;
        private int jumpIndex = -1;

        void setPath(int[] path, int diskSize, int jumpIndex) {
            this.path = path;
            this.diskSize = diskSize;
            this.jumpIndex = jumpIndex;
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

            // Scale labels.
            g2.setColor(Color.DARK_GRAY);
            g2.drawLine(MARGIN, MARGIN - 5, MARGIN + width, MARGIN - 5);
            g2.drawString("0", MARGIN - 3, MARGIN - 10);
            g2.drawString(String.valueOf(diskSize - 1), MARGIN + width - 10, MARGIN - 10);

            // Lines between the points (the return jump is dashed and red).
            int[] xs = new int[path.length];
            int[] ys = new int[path.length];
            for (int i = 0; i < path.length; i++) {
                xs[i] = MARGIN + path[i] * width / maxCylinder;
                ys[i] = MARGIN + i * height / (path.length - 1);
            }
            for (int i = 0; i < path.length - 1; i++) {
                if (i == jumpIndex) {
                    g2.setColor(Color.RED);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                            10f, new float[]{6f, 6f}, 0f));
                } else {
                    g2.setColor(Color.BLUE);
                    g2.setStroke(new BasicStroke(2f));
                }
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }

            // Dots and cylinder numbers.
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
