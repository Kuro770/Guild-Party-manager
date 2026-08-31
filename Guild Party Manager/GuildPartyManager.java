import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

abstract class GuildMember {
    private String name;
    private String role;
    private int level;

    public GuildMember(String name, String role, int level) {
        this.name = name;
        this.role = role;
        this.level = level;
    }

    public String getName() { return name; }
    public String getRole() { return role; }
    public int getLevel() { return level; }

    public void setName(String name) { this.name = name; }
    public void setRole(String role) { this.role = role; }
    public void setLevel(int level) { this.level = level; }

    public abstract String getSpecialAbilityLog();

    public String toJson() {
        return "{\"name\":\"" + name + "\",\"role\":\"" + role
                + "\",\"level\":" + level + "}";
    }

    public String toString() {
        return name + " | " + role + " | Level " + level;
    }
}

class Warrior extends GuildMember {
    public Warrior(String name, int level) {
        super(name, "Warrior", level);
    }

    public String getSpecialAbilityLog() {
        return getName() + " uses POWER STRIKE!";
    }
}

class Mage extends GuildMember {
    public Mage(String name, int level) {
        super(name, "Mage", level);
    }

    public String getSpecialAbilityLog() {
        return getName() + " casts FIREBALL!";
    }
}

class Healer extends GuildMember {
    public Healer(String name, int level) {
        super(name, "Healer", level);
    }

    public String getSpecialAbilityLog() {
        return getName() + " uses DIVINE HEAL!";
    }
}

class GuildParty {
    private ArrayList<GuildMember> members = new ArrayList<>();
    private int capacity;

    public GuildParty(int capacity) {
        this.capacity = capacity;
    }

    public ArrayList<GuildMember> getMembers() {
        return members;
    }

    public boolean addMember(GuildMember member) {
        if (members.size() >= capacity) return false;
        members.add(member);
        return true;
    }

    public void removeMember(int index) {
        if (index >= 0 && index < members.size()) {
            members.remove(index);
        }
    }

    public void clearMembers() {
        members.clear();
    }

    public int getCapacity() {
        return capacity;
    }

    public void saveToJsonFile(File file) throws IOException {
        PrintWriter writer = new PrintWriter(file);

        writer.println("{");
        writer.println("  \"members\": [");

        for (int i = 0; i < members.size(); i++) {
            writer.print("    " + members.get(i).toJson());
            if (i < members.size() - 1) writer.println(",");
            else writer.println();
        }

        writer.println("  ]");
        writer.println("}");
        writer.close();
    }

    public void loadFromJsonFile(File file) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(file));
        clearMembers();

        String line;

        while ((line = reader.readLine()) != null) {
            line = line.trim();

            if (!line.startsWith("{\"name\"")) continue;

            String[] parts = line.split("\"");

            if (parts.length < 9) continue;

            String name = parts[3];
            String role = parts[7];

            String levelText = line.substring(line.lastIndexOf(":") + 1)
                    .replace("}", "")
                    .replace(",", "")
                    .trim();

            int level = Integer.parseInt(levelText);

            GuildMember member = null;

            if (role.equals("Warrior"))
                member = new Warrior(name, level);
            else if (role.equals("Mage"))
                member = new Mage(name, level);
            else if (role.equals("Healer"))
                member = new Healer(name, level);

            if (member != null && members.size() < capacity)
                members.add(member);
        }

        reader.close();
    }
}

class RPG {
    static final Color BACKGROUND = new Color(18, 18, 23);
    static final Color PANEL = new Color(27, 27, 32);
    static final Color PANEL2 = new Color(35, 34, 40);
    static final Color GOLD = new Color(218, 166, 65);
    static final Color GOLD_DARK = new Color(113, 76, 25);
    static final Color RED = new Color(145, 45, 32);
    static final Color BLUE = new Color(38, 87, 145);
    static final Color PURPLE = new Color(91, 47, 129);
    static final Color GREEN = new Color(47, 105, 43);
    static final Color TEXT = new Color(235, 225, 195);
}

public class GuildPartyManager extends JFrame {

    private GuildParty party = new GuildParty(6);

    private JTextField nameField;
    private JComboBox<String> roleBox;
    private JSpinner levelSpinner;

    private DefaultListModel<GuildMember> listModel;
    private JList<GuildMember> memberList;
    private JTextArea console;

    private JLabel partyCount;

    public GuildPartyManager() {
        setTitle("Guild Party Manager");
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createGUI();
        autoLoad();
    }

    private void createGUI() {

        JPanel background = new JPanel(new BorderLayout(10, 10));
        background.setBackground(RPG.BACKGROUND);
        background.setBorder(new EmptyBorder(10, 12, 10, 12));
        setContentPane(background);

        background.add(createTitle(), BorderLayout.NORTH);
        background.add(createCenter(), BorderLayout.CENTER);
        background.add(createBottom(), BorderLayout.SOUTH);
    }

    private JPanel createTitle() {

        JPanel title = new JPanel(new BorderLayout());
        title.setBackground(new Color(12, 12, 17));
        title.setBorder(new CompoundBorder(
                new LineBorder(RPG.GOLD_DARK, 2),
                new EmptyBorder(8, 15, 8, 15)
        ));

        JLabel name = new JLabel("⚔  GUILD PARTY MANAGER");
        name.setForeground(RPG.GOLD);
        name.setFont(new Font("Serif", Font.BOLD, 30));

        JLabel subtitle = new JLabel("RPG GUILD • PARTY COMMAND");
        subtitle.setForeground(new Color(160, 150, 125));
        subtitle.setFont(new Font("Serif", Font.BOLD, 13));

        title.add(name, BorderLayout.WEST);
        title.add(subtitle, BorderLayout.EAST);

        return title;
    }

    private JPanel createCenter() {

        JPanel center = new JPanel(new GridLayout(1, 3, 10, 0));
        center.setBackground(RPG.BACKGROUND);

        center.add(createPartyPanel());
        center.add(createMemberPanel());
        center.add(createConsolePanel());

        return center;
    }

    private JPanel createPartyPanel() {

        JPanel panel = makePanel("⚔ ACTIVE PARTY");

        listModel = new DefaultListModel<>();
        memberList = new JList<>(listModel);

        memberList.setBackground(new Color(15, 15, 19));
        memberList.setForeground(RPG.TEXT);
        memberList.setSelectionBackground(RPG.GOLD_DARK);
        memberList.setSelectionForeground(Color.WHITE);
        memberList.setFont(new Font("Serif", Font.BOLD, 15));
        memberList.setFixedCellHeight(52);

        JScrollPane scroll = new JScrollPane(memberList);
        scroll.setBorder(new LineBorder(RPG.GOLD_DARK));

        panel.add(scroll, BorderLayout.CENTER);

        JPanel status = new JPanel(new GridLayout(2, 1));
        status.setBackground(RPG.PANEL);
        status.setBorder(new EmptyBorder(8, 8, 4, 8));

        partyCount = new JLabel("♥ Members: 0 / 6");
        partyCount.setForeground(RPG.GOLD);
        partyCount.setFont(new Font("Serif", Font.BOLD, 16));

        JLabel power = new JLabel("★ Party ready for adventure");
        power.setForeground(new Color(170, 170, 160));

        status.add(partyCount);
        status.add(power);

        panel.add(status, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMemberPanel() {

        JPanel outer = makePanel("✦ ADD NEW MEMBER");

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(RPG.PANEL);

        nameField = new JTextField();
        roleBox = new JComboBox<>(
                new String[]{"Warrior", "Mage", "Healer"}
        );
        levelSpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 100, 1)
        );

        addField(form, "CHARACTER NAME", nameField);
        addField(form, "ROLE", roleBox);
        addField(form, "LEVEL", levelSpinner);

        JButton add = rpgButton("✚  ADD MEMBER", RPG.GREEN);
        add.setAlignmentX(Component.CENTER_ALIGNMENT);
        add.addActionListener(e -> addMember());

        form.add(Box.createVerticalStrut(15));
        form.add(add);

        JLabel hint = new JLabel(
                "<html><center>Build your party and<br>"
                + "prepare for combat!</center></html>"
        );
        hint.setForeground(new Color(150, 145, 130));
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        hint.setBorder(new EmptyBorder(30, 0, 0, 0));

        form.add(hint);

        outer.add(form, BorderLayout.CENTER);

        return outer;
    }

    private void addField(JPanel panel, String label, JComponent field) {

        JLabel l = new JLabel(label);
        l.setForeground(RPG.GOLD);
        l.setFont(new Font("Serif", Font.BOLD, 13));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        field.setBackground(new Color(14, 14, 18));
        field.setForeground(RPG.TEXT);
        field.setBorder(new CompoundBorder(
                new LineBorder(RPG.GOLD_DARK),
                new EmptyBorder(5, 8, 5, 8)
        ));

        panel.add(l);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(15));
    }

    private JPanel createConsolePanel() {

        JPanel panel = makePanel("☠ ACTIVITY LOG");

        console = new JTextArea();
        console.setEditable(false);
        console.setLineWrap(true);
        console.setWrapStyleWord(true);
        console.setBackground(new Color(10, 10, 13));
        console.setForeground(new Color(120, 220, 95));
        console.setCaretColor(Color.WHITE);
        console.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        console.setBorder(new EmptyBorder(10, 10, 10, 10));

        panel.add(new JScrollPane(console), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottom() {

        JPanel panel = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 8, 5
        ));
        panel.setBackground(RPG.BACKGROUND);

        JButton remove = rpgButton(
                "▣ REMOVE SELECTED", RPG.RED
        );

        JButton save = rpgButton(
                "▣ SAVE PARTY", RPG.BLUE
        );

        JButton load = rpgButton(
                "▣ LOAD PARTY", RPG.BLUE
        );

        JButton combat = rpgButton(
                "⚔ INITIATE COMBAT", RPG.PURPLE
        );

        remove.addActionListener(e -> removeMember());
        save.addActionListener(e -> saveParty());
        load.addActionListener(e -> loadParty());
        combat.addActionListener(e -> combat());

        panel.add(remove);
        panel.add(save);
        panel.add(load);
        panel.add(combat);

        return panel;
    }

    private JPanel makePanel(String title) {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(RPG.PANEL);

        panel.setBorder(new CompoundBorder(
                new LineBorder(RPG.GOLD_DARK, 2),
                new TitledBorder(
                        new EmptyBorder(8, 8, 8, 8),
                        title,
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Serif", Font.BOLD, 17),
                        RPG.GOLD
                )
        ));

        return panel;
    }

    private JButton rpgButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Serif", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(new CompoundBorder(
                new LineBorder(RPG.GOLD_DARK, 1),
                new EmptyBorder(9, 14, 9, 14)
        ));

        return button;
    }

    private void addMember() {

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter a character name first."
            );
            return;
        }

        String role = (String) roleBox.getSelectedItem();
        int level = (Integer) levelSpinner.getValue();

        GuildMember member;

        if (role.equals("Warrior"))
            member = new Warrior(name, level);
        else if (role.equals("Mage"))
            member = new Mage(name, level);
        else
            member = new Healer(name, level);

        if (party.addMember(member)) {

            listModel.addElement(member);
            log("⚔ " + name + " joined the guild.");

            nameField.setText("");
            levelSpinner.setValue(1);
            updateCount();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Party is full! Maximum 6 members."
            );
        }
    }

    private void removeMember() {

        int index = memberList.getSelectedIndex();

        if (index == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a member first."
            );
            return;
        }

        GuildMember member = party.getMembers().get(index);

        party.removeMember(index);
        listModel.remove(index);

        log("✖ " + member.getName() + " left the party.");
        updateCount();
    }

    private void saveParty() {

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("party_data.json"));

        if (chooser.showSaveDialog(this)
                == JFileChooser.APPROVE_OPTION) {

            try {
                party.saveToJsonFile(
                        chooser.getSelectedFile()
                );

                log("▣ Party saved successfully.");

            } catch (IOException e) {

                log("ERROR: Could not save party.");
            }
        }
    }

    private void loadParty() {

        JFileChooser chooser = new JFileChooser();

        if (chooser.showOpenDialog(this)
                == JFileChooser.APPROVE_OPTION) {

            try {

                party.loadFromJsonFile(
                        chooser.getSelectedFile()
                );

                refreshList();

                log("▣ Party loaded successfully.");

            } catch (Exception e) {

                log("ERROR: Could not load party.");
            }
        }
    }

    private void autoLoad() {

        File file = new File("party_data.json");

        if (!file.exists()) {
            log("Welcome to the Guild!");
            log("No saved party found.");
            return;
        }

        try {

            party.loadFromJsonFile(file);
            refreshList();

            log("▣ Auto-loaded party_data.json.");

        } catch (Exception e) {

            log("ERROR: Auto-load failed.");
        }
    }

    private void combat() {

        if (party.getMembers().size() == 0) {

            log("No heroes available for combat!");
            return;
        }

        log("");
        log("========== ⚔ COMBAT START ==========");

        for (GuildMember member : party.getMembers()) {

            log("★ " + member.getSpecialAbilityLog());
        }

        log("========== ⚔ COMBAT END ==========");
        log("");
    }

    private void refreshList() {

        listModel.clear();

        for (GuildMember member : party.getMembers()) {
            listModel.addElement(member);
        }

        updateCount();
    }

    private void updateCount() {

        partyCount.setText(
                "♥ Members: "
                + party.getMembers().size()
                + " / "
                + party.getCapacity()
        );
    }

    private void log(String text) {

        console.append(text + "\n");
        console.setCaretPosition(
                console.getDocument().getLength()
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception ignored) {}

            new GuildPartyManager().setVisible(true);
        });
    }
}
