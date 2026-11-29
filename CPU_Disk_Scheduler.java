/**
 * CPU_Disk_Scheduler.java
 * Main menu that joins the four algorithms into one program.
 *
 * Algorithm classes:  PriorityNonPreemptiveScheduler, RoundRobinScheduler, SSTF, CScan
 * Screen classes:     PriorityPanel, RoundRobinPanel, SSTFPanel, CScanPanel
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CPU_Disk_Scheduler extends JFrame implements ActionListener {

    // Shown on the About screen. Fill these in before submitting.
    static final String GROUP_NUMBER = "[Group No.]";
    static final String[] MEMBERS = {
        "Yamada, Hidemi A. - Priority (Non-preemptive)",
        "Dingalan, Joelliane - Round Robin",
        "[Your Full Name] - Shortest Seek Time First (SSTF)",
        "Magisa, Kyla Marie C. - C-SCAN"
    };

    CardLayout cardLayout = new CardLayout();
    JPanel cards = new JPanel(cardLayout);

    public CPU_Disk_Scheduler() {
        super("CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cards.add(buildMenu(), "menu");
        cards.add(wrapScreen(new PriorityPanel()), "priority");
        cards.add(wrapScreen(new RoundRobinPanel()), "roundrobin");
        cards.add(wrapScreen(new SSTFPanel()), "sstf");
        cards.add(wrapScreen(new CScanPanel()), "cscan");
        cards.add(wrapScreen(buildAbout()), "about");
        add(cards);

        setSize(1150, 720);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        cardLayout.show(cards, "menu");
    }

    // Every button has an action command: the name of the screen to show (or "exit").
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        if (command.equals("exit")) {
            System.exit(0);
        } else {
            cardLayout.show(cards, command);
        }
    }

    // MAIN MENU
    JPanel buildMenu() {
        JLabel title = new JLabel("CPU and Disk Scheduling Simulator", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        JLabel subtitle = new JLabel("ICS26012 - Operating Systems", SwingConstants.CENTER);
        subtitle.setFont(subtitle.getFont().deriveFont(15f));

        JPanel cpuGroup = new JPanel(new GridLayout(0, 1, 8, 8));
        cpuGroup.setBorder(BorderFactory.createTitledBorder("CPU Scheduling"));
        cpuGroup.add(makeButton("Priority (Non-preemptive)", "priority"));
        cpuGroup.add(makeButton("Round Robin", "roundrobin"));

        JPanel diskGroup = new JPanel(new GridLayout(0, 1, 8, 8));
        diskGroup.setBorder(BorderFactory.createTitledBorder("Disk Scheduling"));
        diskGroup.add(makeButton("Shortest Seek Time First (SSTF)", "sstf"));
        diskGroup.add(makeButton("C-SCAN", "cscan"));

        JPanel bottom = new JPanel(new GridLayout(1, 2, 8, 8));
        bottom.add(makeButton("About", "about"));
        bottom.add(makeButton("Exit", "exit"));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(title);
        inner.add(subtitle);
        inner.add(Box.createVerticalStrut(20));
        inner.add(cpuGroup);
        inner.add(Box.createVerticalStrut(12));
        inner.add(diskGroup);
        inner.add(Box.createVerticalStrut(12));
        inner.add(bottom);

        JPanel menu = new JPanel(new GridBagLayout());
        menu.add(inner);
        return menu;
    }

    JButton makeButton(String text, String command) {
        JButton button = new JButton(text);
        button.setActionCommand(command);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 15f));
        button.setPreferredSize(new Dimension(380, 40));
        button.addActionListener(this);
        return button;
    }

    // ABOUT SCREEN
    JPanel buildAbout() {
        String text = "CPU and Disk Scheduling Simulator\n"
                + "ICS26012 - Operating Systems\n\n"
                + "Group Number: " + GROUP_NUMBER + "\n\n"
                + "Members:\n";
        for (int i = 0; i < MEMBERS.length; i++) {
            text = text + "  " + (i + 1) + ". " + MEMBERS[i] + "\n";
        }

        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setOpaque(false);
        area.setFont(area.getFont().deriveFont(18f));

        JPanel about = new JPanel(new GridBagLayout());
        about.add(area);
        return about;
    }

    // puts a "Back to Main Menu" button above a screen
    JPanel wrapScreen(JPanel content) {
        JButton back = new JButton("< Back to Main Menu");
        back.setActionCommand("menu");
        back.addActionListener(this);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.add(back);

        JPanel screen = new JPanel(new BorderLayout());
        screen.add(bar, BorderLayout.NORTH);
        screen.add(content, BorderLayout.CENTER);
        return screen;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CPU_Disk_Scheduler().setVisible(true));
    }
}
