import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Swing screen for the C-SCAN disk scheduling module.
 * Owner: Kyla Marie C. Magisa
 *
 * Only handles input, validation messages and display.
 * All computation is done by CScan.
 */
public class CScanPanel extends JPanel {

    private static final int DEFAULT_TRACK_SIZE = 200;
    private static final int DEFAULT_REQUEST_COUNT = 20;
    private static final int MAX_REQUESTS = 50;

    private final JTextField headField = new JTextField(8);
    private final JTextField trackField = new JTextField(String.valueOf(DEFAULT_TRACK_SIZE), 8);
    private final JTextField countField = new JTextField(String.valueOf(DEFAULT_REQUEST_COUNT), 8);
    private final JRadioButton upButton = new JRadioButton("Toward higher cylinders", true);
    private final JRadioButton downButton = new JRadioButton("Toward lower cylinders");

    private final JPanel locsPanel = new JPanel(new GridLayout(0, 2, 6, 4));
    private final List<JTextField> locFields = new ArrayList<>();

    private final JTextArea resultArea = new JTextArea();
    private final PathPanel pathPanel = new PathPanel();

    public CScanPanel() {
        ButtonGroup directionGroup = new ButtonGroup();
        directionGroup.add(upButton);
        directionGroup.add(downButton);

        buildLayout();
        generateLocFields(DEFAULT_REQUEST_COUNT);
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    private void buildLayout() {
        // Input fields
        JPanel inputGrid = new JPanel(new GridLayout(0, 2, 6, 8));
        inputGrid.add(new JLabel("Current Position:"));
        inputGrid.add(headField);
        inputGrid.add(new JLabel("Track Size:"));
        inputGrid.add(trackField);
        inputGrid.add(new JLabel("Number of Requests:"));
        inputGrid.add(countField);
        inputGrid.add(new JLabel("Initial Direction:"));

        JPanel directionPanel = new JPanel(new GridLayout(2, 1));
        directionPanel.add(upButton);
        directionPanel.add(downButton);
        inputGrid.add(directionPanel);

        JButton generateButton = new JButton("Generate Locs");
        generateButton.addActionListener(e -> onGenerate());

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.add(inputGrid, BorderLayout.CENTER);
        top.add(generateButton, BorderLayout.SOUTH);

        // Request list (scrollable)
        JPanel locsWrapper = new JPanel(new BorderLayout());
        locsWrapper.add(locsPanel, BorderLayout.NORTH);
        JScrollPane locScroll = new JScrollPane(locsWrapper);
        locScroll.setBorder(BorderFactory.createTitledBorder("Request Queue (cylinder numbers)"));
        locScroll.getVerticalScrollBar().setUnitIncrement(16);

        // Action buttons
        JButton runButton = new JButton("Run C-SCAN");
        JButton sampleButton = new JButton("Load Sample Data");
        JButton resetButton = new JButton("Reset / Clear");
        runButton.addActionListener(e -> onRun());
        sampleButton.addActionListener(e -> onLoadSample());
        resetButton.addActionListener(e -> onReset());

        JPanel buttons = new JPanel(new GridLayout(1, 3, 6, 0));
        buttons.add(runButton);
        buttons.add(sampleButton);
        buttons.add(resetButton);

        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        left.add(top, BorderLayout.NORTH);
        left.add(locScroll, BorderLayout.CENTER);
        left.add(buttons, BorderLayout.SOUTH);
        left.setPreferredSize(new Dimension(430, 0));

        // Output: results text + path graph
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Results"));

        JScrollPane graphScroll = new JScrollPane(pathPanel);
        graphScroll.setBorder(BorderFactory.createTitledBorder("Graph of the Head's Path"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, resultScroll, graphScroll);
        split.setResizeWeight(0.4);

        setLayout(new BorderLayout());
        add(left, BorderLayout.WEST);
        add(split, BorderLayout.CENTER);
    }

    /** Rebuilds the Loc fields, keeping any values already typed. */
    private void generateLocFields(int count) {
        List<String> oldValues = new ArrayList<>();
        for (JTextField field : locFields) {
            oldValues.add(field.getText());
        }

        locsPanel.removeAll();
        locFields.clear();

        for (int i = 0; i < count; i++) {
            JTextField field = new JTextField(i < oldValues.size() ? oldValues.get(i) : "", 8);
            locFields.add(field);
            locsPanel.add(new JLabel("Loc " + (i + 1) + ":"));
            locsPanel.add(field);
        }

        locsPanel.revalidate();
        locsPanel.repaint();
    }

    // ------------------------------------------------------------------
    // Button actions
    // ------------------------------------------------------------------

    private void onGenerate() {
        try {
            int count = parseInt(countField.getText(), "Number of requests");
            if (count < 1 || count > MAX_REQUESTS) {
                throw new IllegalArgumentException(
                        "Number of requests must be between 1 and " + MAX_REQUESTS + ".");
            }
            generateLocFields(count);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void onRun() {
        try {
            int head = parseInt(headField.getText(), "Current position");
            int trackSize = parseInt(trackField.getText(), "Track size");
            int count = parseInt(countField.getText(), "Number of requests");

            if (count != locFields.size()) {
                throw new IllegalArgumentException(
                        "The number of requests changed. Click Generate Locs to update the list.");
            }

            List<Integer> requests = new ArrayList<>();
            for (int i = 0; i < locFields.size(); i++) {
                requests.add(parseInt(locFields.get(i).getText(), "Loc " + (i + 1)));
            }

            CScan.Direction direction =
                    upButton.isSelected() ? CScan.Direction.UP : CScan.Direction.DOWN;

            CScan scan = new CScan();
            scan.run(head, trackSize, requests, direction);
            showResults(scan, direction);

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void onLoadSample() {
        int[] sample = {
            95, 180, 34, 119, 11, 123, 62, 64, 145, 22,
            174, 88, 5, 156, 102, 47, 190, 79, 133, 16
        };

        headField.setText("73");
        trackField.setText("200");
        countField.setText(String.valueOf(sample.length));
        upButton.setSelected(true);

        for (JTextField field : locFields) {
            field.setText("");
        }
        generateLocFields(sample.length);
        for (int i = 0; i < sample.length; i++) {
            locFields.get(i).setText(String.valueOf(sample[i]));
        }

        resultArea.setText("");
        pathPanel.clear();
    }

    private void onReset() {
        headField.setText("");
        trackField.setText(String.valueOf(DEFAULT_TRACK_SIZE));
        countField.setText(String.valueOf(DEFAULT_REQUEST_COUNT));
        upButton.setSelected(true);

        for (JTextField field : locFields) {
            field.setText("");
        }
        generateLocFields(DEFAULT_REQUEST_COUNT);

        resultArea.setText("");
        pathPanel.clear();
    }

    // ------------------------------------------------------------------
    // Output
    // ------------------------------------------------------------------

    private void showResults(CScan results, CScan.Direction direction) {
        List<Integer> path = results.getPathForGraph();
        List<Integer> moves = results.getStepMovements();
        int jumpIndex = findJumpIndex(path, results.getTrackSize(), direction);

        StringBuilder sb = new StringBuilder();
        sb.append("Algorithm: C-SCAN\n");
        sb.append("Initial head position: ").append(results.getInitialHead()).append('\n');
        sb.append("Disk size: ").append(results.getTrackSize())
          .append(" (cylinders 0 to ").append(results.getTrackSize() - 1).append(")\n");
        sb.append("Direction: ")
          .append(direction == CScan.Direction.UP
                  ? "Toward higher cylinders" : "Toward lower cylinders")
          .append("\n\n");

        sb.append("Seek Sequence: ").append(results.getSeekSequence()).append("\n\n");

        sb.append("Step   From -> To     Movement\n");
        for (int i = 0; i < moves.size(); i++) {
            sb.append(String.format("%-6d %-4d -> %-4d   %d%s%n",
                    i + 1, path.get(i), path.get(i + 1), moves.get(i),
                    i == jumpIndex ? "   (return jump)" : ""));
        }

        sb.append('\n');
        sb.append("Total head movement: ").append(results.getTotalMovement()).append('\n');
        sb.append(String.format("Average seek distance: %.2f (total movement / number of steps)%n",
                results.getAvgSeekDistance()));

        resultArea.setText(sb.toString());
        resultArea.setCaretPosition(0);
        pathPanel.setPath(path, results.getTrackSize(), jumpIndex);
    }

    /** Index of the step that is the return jump (end of disk -> opposite end), or -1. */
    private int findJumpIndex(List<Integer> path, int trackSize, CScan.Direction direction) {
        boolean movingUp = (direction == CScan.Direction.UP);
        int sweepEnd = movingUp ? trackSize - 1 : 0;
        int wrapTarget = movingUp ? 0 : trackSize - 1;

        for (int i = 0; i < path.size() - 1; i++) {
            if (path.get(i) == sweepEnd && path.get(i + 1) == wrapTarget) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Parses a whole number, throwing a clear message for empty or non-numeric input. */
    private int parseInt(String text, String fieldName) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Graph of the head's path
    // ------------------------------------------------------------------

    /** Cylinders on the horizontal axis, steps going down. Dashed line = return jump. */
    private static class PathPanel extends JPanel {

        private static final int LEFT = 40;
        private static final int RIGHT = 50;
        private static final int TOP = 50;
        private static final int ROW = 22;
        private static final int BOTTOM = 20;
        private static final int WIDTH = 820;

        private List<Integer> path = new ArrayList<>();
        private int trackSize;
        private int jumpIndex = -1;

        PathPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(WIDTH, 200));
        }

        void setPath(List<Integer> path, int trackSize, int jumpIndex) {
            this.path = new ArrayList<>(path);
            this.trackSize = trackSize;
            this.jumpIndex = jumpIndex;
            setPreferredSize(new Dimension(WIDTH, TOP + path.size() * ROW + BOTTOM));
            revalidate();
            repaint();
        }

        void clear() {
            path = new ArrayList<>();
            jumpIndex = -1;
            setPreferredSize(new Dimension(WIDTH, 200));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (path.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("Run C-SCAN to see the head's path.", LEFT, TOP);
                g2.dispose();
                return;
            }

            int width = getWidth() - LEFT - RIGHT;
            int span = Math.max(1, trackSize - 1);
            int axisY = TOP - 20;
            int bottomY = TOP + (path.size() - 1) * ROW;

            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));

            // Axis, ticks and light grid lines
            g2.setColor(Color.DARK_GRAY);
            g2.drawLine(LEFT, axisY, LEFT + width, axisY);
            for (int k = 0; k <= 8; k++) {
                int value = (int) Math.round(span * k / 8.0);
                int x = LEFT + (int) Math.round(value * (double) width / span);
                g2.setColor(new Color(225, 225, 225));
                g2.drawLine(x, axisY, x, bottomY);
                g2.setColor(Color.DARK_GRAY);
                g2.drawLine(x, axisY - 3, x, axisY);
                g2.drawString(String.valueOf(value), x - 8, axisY - 6);
            }
            g2.drawString("Dashed line = return jump", LEFT, 12);

            // Path segments
            Stroke solid = new BasicStroke(2f);
            Stroke dashed = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[] {6f, 6f}, 0f);

            for (int i = 0; i < path.size() - 1; i++) {
                int x1 = xFor(path.get(i), width, span);
                int x2 = xFor(path.get(i + 1), width, span);
                int y1 = TOP + i * ROW;
                int y2 = TOP + (i + 1) * ROW;

                if (i == jumpIndex) {
                    g2.setStroke(dashed);
                    g2.setColor(new Color(200, 60, 60));
                } else {
                    g2.setStroke(solid);
                    g2.setColor(new Color(30, 90, 190));
                }
                g2.drawLine(x1, y1, x2, y2);
            }

            // Points and labels
            g2.setStroke(new BasicStroke(1f));
            for (int i = 0; i < path.size(); i++) {
                int x = xFor(path.get(i), width, span);
                int y = TOP + i * ROW;

                g2.setColor(i == 0 ? new Color(30, 150, 60) : new Color(30, 90, 190));
                g2.fillOval(x - 4, y - 4, 8, 8);

                g2.setColor(Color.BLACK);
                String label = (i == 0) ? path.get(i) + " (start)" : String.valueOf(path.get(i));
                g2.drawString(label, x + 7, y + 4);
            }

            g2.dispose();
        }

        private int xFor(int cylinder, int width, int span) {
            return LEFT + (int) Math.round(cylinder * (double) width / span);
        }
    }
}
