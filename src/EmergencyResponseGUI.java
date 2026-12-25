import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.TreeSet;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Swing view + controller. The DispatchManager and the domain classes are
 * the model; this class only reads input, calls the model and displays results.
 */
public class EmergencyResponseGUI extends JFrame {

    private final DispatchManager manager;

    // output area (third area)
    private final JTextArea output = new JTextArea();
    private final StatusPanel statusPanel;

    // unit form
    private final JTextField unitId = new JTextField(10);
    private final JTextField unitName = new JTextField(10);
    private final JTextField unitSpeed = new JTextField(10);
    private final JComboBox<String> unitType = new JComboBox<String>(
            new String[] {"AMBULANCE", "FIRE_ENGINE", "REPAIR_VAN",
                    "SEARCH_DRONE", "EVACUATION_BUS"});
    private final JTextField unitTraffic = new JTextField("1.0", 10);

    // incident form
    private final JTextField incId = new JTextField(10);
    private final JTextField incDesc = new JTextField(10);
    private final JTextField incDistance = new JTextField(10);
    private final JComboBox<String> incType = new JComboBox<String>(
            new String[] {"MEDICAL", "FIRE", "INFRASTRUCTURE", "SEARCH",
                    "EVACUATION"});
    private final JSlider severity = new JSlider(1, 5, 3);
    private final JLabel severityLabel = new JLabel("3");
    private final JLabel extra1Label = new JLabel();
    private final JTextField extra1 = new JTextField(10);
    private final JLabel extra2Label = new JLabel();
    private final JTextField extra2 = new JTextField(10);
    private final JCheckBox flag = new JCheckBox();

    // view / dispatch controls
    private final JRadioButton openRadio = new JRadioButton("OPEN", true);
    private final JRadioButton assignedRadio = new JRadioButton("ASSIGNED");
    private final JRadioButton resolvedRadio = new JRadioButton("RESOLVED");
    private final JTextField dispatchId = new JTextField(8);
    private String selectedStatus = "OPEN";

    // Assignment 4: incidents whose response simulation is running.
    // Only accessed on the Swing event-dispatch thread.
    private final HashSet<String> activeSimulations = new HashSet<String>();
    private final JLabel simulationStatus = new JLabel("Active responses: none");

    // what the output area is currently showing, re-run to refresh
    private Runnable currentView;

    public EmergencyResponseGUI(DispatchManager manager) {
        super("Emergency Response Control Centre");
        this.manager = manager;
        this.statusPanel = new StatusPanel(manager);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        setJMenuBar(buildMenuBar());

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        add(buildFormTabs(), BorderLayout.NORTH);
        add(buildOperationsPanel(), BorderLayout.WEST);
        add(new JScrollPane(output), BorderLayout.CENTER);

        currentView = this::showAll;
        pack();
        setSize(Math.max(getWidth(), 900), Math.max(getHeight(), 650));
        setLocationRelativeTo(null);
        refresh();
    }

    // ------------------------------------------------------------ building

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem load = new JMenuItem("Load");
        JMenuItem save = new JMenuItem("Save");
        JMenuItem exit = new JMenuItem("Exit");
        load.addActionListener(e -> loadState());
        save.addActionListener(e -> saveState());
        exit.addActionListener(e -> System.exit(0));
        file.add(load);
        file.add(save);
        file.addSeparator();
        file.add(exit);
        bar.add(file);
        return bar;
    }

    private JTabbedPane buildFormTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Add Response Unit", buildUnitForm());
        tabs.addTab("Report Incident", buildIncidentForm());
        return tabs;
    }

    private JPanel buildUnitForm() {
        JPanel form = new JPanel(new GridLayout(0, 4, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        form.add(new JLabel("Unit ID:"));
        form.add(unitId);
        form.add(new JLabel("Name:"));
        form.add(unitName);
        form.add(new JLabel("Max speed (km/h):"));
        form.add(unitSpeed);
        form.add(new JLabel("Unit type:"));
        form.add(unitType);
        form.add(new JLabel("Traffic factor (>= 1):"));
        form.add(unitTraffic);
        JButton add = new JButton("Add Unit");
        form.add(add);
        form.add(new JLabel());
        form.add(new JLabel());

        unitType.addActionListener(e -> onUnitTypeChanged());
        add.addActionListener(e -> addUnit());
        return form;
    }

    private JPanel buildIncidentForm() {
        JPanel form = new JPanel(new GridLayout(0, 4, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        form.add(new JLabel("Incident ID:"));
        form.add(incId);
        form.add(new JLabel("Description:"));
        form.add(incDesc);
        form.add(new JLabel("Distance from base (km):"));
        form.add(incDistance);
        form.add(new JLabel("Incident type:"));
        form.add(incType);

        severity.setMajorTickSpacing(1);
        severity.setPaintTicks(true);
        severity.setPaintLabels(true);
        severity.setSnapToTicks(true);
        JPanel sev = new JPanel(new BorderLayout());
        sev.add(severity, BorderLayout.CENTER);
        sev.add(severityLabel, BorderLayout.EAST);
        form.add(new JLabel("Severity (1-5):"));
        form.add(sev);

        form.add(extra1Label);
        form.add(extra1);
        form.add(extra2Label);
        form.add(extra2);
        form.add(flag);
        JButton report = new JButton("Report Incident");
        form.add(report);

        incType.addActionListener(e -> onIncidentTypeChanged());
        severity.addChangeListener(
                e -> severityLabel.setText(
                        String.valueOf(severity.getValue())));
        report.addActionListener(e -> reportIncident());
        onIncidentTypeChanged();
        return form;
    }

    private JPanel buildOperationsPanel() {
        JPanel ops = new JPanel();
        ops.setLayout(new BoxLayout(ops, BoxLayout.Y_AXIS));
        ops.setBorder(BorderFactory.createTitledBorder("Operations"));

        JPanel views = new JPanel(new GridLayout(0, 1, 3, 3));
        JButton allUnits = new JButton("Show All Units");
        JButton allInc = new JButton("Show All Incidents");
        JButton availUnits = new JButton("Show Available Units");
        JButton byStatus = new JButton("Show Incidents by Status");
        JButton report = new JButton("System Report");
        allUnits.addActionListener(e -> setView(this::showUnits));
        allInc.addActionListener(e -> setView(this::showIncidents));
        availUnits.addActionListener(e -> setView(this::showAvailableUnits));
        byStatus.addActionListener(e -> setView(this::showIncidentsByStatus));
        report.addActionListener(e -> setView(this::showReport));
        views.add(allUnits);
        views.add(allInc);
        views.add(availUnits);

        ButtonGroup group = new ButtonGroup();
        JPanel radios = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        for (JRadioButton r : new JRadioButton[] {
                openRadio, assignedRadio, resolvedRadio}) {
            group.add(r);
            radios.add(r);
            r.addActionListener(e -> selectedStatus = r.getText());
        }
        views.add(radios);
        views.add(byStatus);
        views.add(report);
        ops.add(views);
        ops.add(Box.createVerticalStrut(10));

        JPanel dispatch = new JPanel(new GridLayout(0, 1, 3, 3));
        dispatch.setBorder(BorderFactory.createTitledBorder(
                "Dispatch (incident ID)"));
        dispatch.add(dispatchId);
        JButton preview = new JButton("Preview Dispatch");
        JButton send = new JButton("Dispatch Incident");
        JButton resolve = new JButton("Resolve Incident");
        JButton start = new JButton("Start Response");
        preview.addActionListener(e -> previewDispatch());
        send.addActionListener(e -> dispatchIncident());
        resolve.addActionListener(e -> resolveIncident());
        start.addActionListener(e -> startResponse());
        dispatch.add(preview);
        dispatch.add(send);
        dispatch.add(start);
        dispatch.add(resolve);
        dispatch.add(simulationStatus);
        ops.add(dispatch);
        ops.add(Box.createVerticalStrut(10));
        ops.add(statusPanel);
        return ops;
    }

    // ------------------------------------------------------ combo listeners

    private void onUnitTypeChanged() {
        boolean ground = !"SEARCH_DRONE".equals(unitType.getSelectedItem());
        unitTraffic.setEnabled(ground);
    }

    private void onIncidentTypeChanged() {
        String t = (String) incType.getSelectedItem();
        extra2Label.setVisible(true);
        extra2.setVisible(true);
        flag.setVisible(false);
        flag.setSelected(false);
        switch (t) {
            case "MEDICAL":
                extra1Label.setText("Patient count:");
                extra2Label.setText("Critical patients:");
                break;
            case "FIRE":
                extra1Label.setText("Affected area:");
                setFlagOnly("Hazardous material present");
                break;
            case "INFRASTRUCTURE":
                extra1Label.setText("Affected users:");
                setFlagOnly("Critical service affected");
                break;
            case "SEARCH":
                extra1Label.setText("Missing persons:");
                extra2Label.setText("Search area:");
                break;
            default:
                extra1Label.setText("People to evacuate:");
                setFlagOnly("High risk");
        }
    }

    private void setFlagOnly(String text) {
        extra2Label.setVisible(false);
        extra2.setVisible(false);
        flag.setText(text);
        flag.setVisible(true);
    }

    // ---------------------------------------------------------- controllers

    private void addUnit() {
        try {
            String id = unitId.getText().trim();
            String name = unitName.getText().trim();
            double speed = parseDouble(unitSpeed, "Max speed");
            String type = (String) unitType.getSelectedItem();
            ResponseUnit unit;
            if (type.equals("SEARCH_DRONE")) {
                unit = new SearchDrone(id, name, speed);
            } else {
                double traffic = parseDouble(unitTraffic, "Traffic factor");
                switch (type) {
                    case "AMBULANCE":
                        unit = new Ambulance(id, name, speed, traffic);
                        break;
                    case "FIRE_ENGINE":
                        unit = new FireEngine(id, name, speed, traffic);
                        break;
                    case "REPAIR_VAN":
                        unit = new RepairVan(id, name, speed, traffic);
                        break;
                    default:
                        unit = new EvacuationBus(id, name, speed, traffic);
                }
            }
            manager.addUnit(unit);
            refresh();
            output.append("\nResponse unit " + id + " added.\n");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void reportIncident() {
        try {
            String id = incId.getText().trim();
            String desc = incDesc.getText().trim();
            double dist = parseDouble(incDistance, "Distance");
            int sev = severity.getValue();
            String type = (String) incType.getSelectedItem();
            Incident inc;
            switch (type) {
                case "MEDICAL":
                    inc = new MedicalIncident(id, desc, dist, sev,
                            parseInt(extra1, "Patient count"),
                            parseInt(extra2, "Critical patients"));
                    break;
                case "FIRE":
                    inc = new FireIncident(id, desc, dist, sev,
                            parseDouble(extra1, "Affected area"),
                            flag.isSelected());
                    break;
                case "INFRASTRUCTURE":
                    inc = new InfrastructureIncident(id, desc, dist, sev,
                            parseInt(extra1, "Affected users"),
                            flag.isSelected());
                    break;
                case "SEARCH":
                    inc = new SearchIncident(id, desc, dist, sev,
                            parseInt(extra1, "Missing persons"),
                            parseDouble(extra2, "Search area"));
                    break;
                default:
                    inc = new EvacuationIncident(id, desc, dist, sev,
                            parseInt(extra1, "People to evacuate"),
                            flag.isSelected());
            }
            manager.addIncident(inc);
            refresh();
            output.append("\nIncident " + id + " reported.\n");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void previewDispatch() {
        String id = dispatchId.getText().trim();
        setView(() -> {
            String text = capture(() -> manager.displayDispatchCandidates(id));
            output.setText(text);
        });
    }

    private void dispatchIncident() {
        try {
            ResponseUnit unit = manager.dispatchBestUnit(
                    dispatchId.getText().trim());
            currentView = this::showAll;
            refresh();
            output.append("\nDispatched " + unit.getId() + " to incident "
                    + dispatchId.getText().trim() + ".\n");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void resolveIncident() {
        try {
            String id = dispatchId.getText().trim();
            if (activeSimulations.contains(id)) {
                throw new InvalidOperationException("Incident " + id
                        + " has a response simulation running; "
                        + "wait for it to finish.");
            }
            manager.resolveIncident(id);
            currentView = this::showAll;
            refresh();
            output.append("\nIncident " + dispatchId.getText().trim()
                    + " resolved.\n");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    /** Starts a background response simulation for an ASSIGNED incident. */
    private void startResponse() {
        try {
            String id = dispatchId.getText().trim();
            Incident incident = manager.findIncident(id);
            if (incident == null) {
                throw new InvalidOperationException("Incident not found.");
            }
            if (!incident.getStatus().equals("ASSIGNED")) {
                throw new InvalidOperationException(
                        "Only ASSIGNED (dispatched) incidents can start a "
                                + "response simulation. Incident " + id
                                + " is " + incident.getStatus() + ".");
            }
            if (!activeSimulations.add(id)) {
                throw new InvalidOperationException(
                        "A response simulation for incident " + id
                                + " is already running.");
            }

            long delay = 2000L + 500L * incident.getSeverity();
            Runnable task = new IncidentResponseTask(manager, id, delay,
                    text -> output.append(text + "\n"),
                    () -> simulationFinished(id));
            Thread thread = new Thread(task, "response-" + id);
            thread.setDaemon(true);
            thread.start();

            updateSimulationStatus();
            output.append("\nIncident " + id + " assigned to "
                    + incident.getAssignedUnitId() + ".\n"
                    + "Response simulation for " + id + " started.\n");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    /** Runs on the event-dispatch thread when a response thread ends. */
    private void simulationFinished(String incidentId) {
        activeSimulations.remove(incidentId);
        updateSimulationStatus();
        try {
            refresh();
        } catch (RuntimeException ex) {
            output.append("ERROR: " + ex.getMessage() + "\n");
        }
    }

    private void updateSimulationStatus() {
        simulationStatus.setText(activeSimulations.isEmpty()
                ? "Active responses: none"
                : "Active responses: " + new TreeSet<String>(activeSimulations));
    }

    private void saveState() {
        String prefix = askPrefix("Save");
        if (prefix == null) {
            return;
        }
        try {
            manager.saveState(prefix);
            output.append("State saved to " + prefix + "_units.csv and "
                    + prefix + "_incidents.csv\n");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void loadState() {
        if (!activeSimulations.isEmpty()) {
            showError(new InvalidOperationException(
                    "Cannot load while response simulations are active: "
                            + new TreeSet<String>(activeSimulations)));
            return;
        }
        String prefix = askPrefix("Load");
        if (prefix == null) {
            return;
        }
        try {
            manager.loadState(prefix);
            currentView = this::showAll;
            refresh();
            output.append("\nState loaded from prefix \"" + prefix + "\".\n");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private String askPrefix(String action) {
        return JOptionPane.showInputDialog(this,
                "File prefix (uses <prefix>_units.csv and "
                        + "<prefix>_incidents.csv):",
                action + " State", JOptionPane.QUESTION_MESSAGE);
    }

    // ----------------------------------------------------------------- views

    private void setView(Runnable view) {
        currentView = view;
        try {
            refresh();
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    /** Re-runs the current view and repaints the status component. */
    private void refresh() {
        synchronized (manager) {   // consistent snapshot of the model
            currentView.run();
        }
        statusPanel.repaint();
    }

    private void showAll() {
        output.setText("=== Response Units ===\n"
                + capture(() -> printUnits(manager.getAllUnits()))
                + "\n=== Incidents ===\n"
                + capture(() -> printIncidents(manager.getAllIncidents())));
    }

    private void showUnits() {
        output.setText("=== Response Units ===\n"
                + capture(() -> printUnits(manager.getAllUnits())));
    }

    private void showIncidents() {
        output.setText("=== Incidents ===\n"
                + capture(() -> printIncidents(manager.getAllIncidents())));
    }

    private void showAvailableUnits() {
        output.setText("=== Available Response Units ===\n"
                + capture(() -> printUnits(manager.getAvailableUnits())));
    }

    private void showIncidentsByStatus() {
        String status = selectedStatus;
        output.setText("=== " + status + " Incidents ===\n"
                + capture(() -> printIncidents(
                        manager.getIncidentsByStatus(status))));
    }

    private void showReport() {
        output.setText(manager.generateReport());
    }

    private void printUnits(ArrayList<ResponseUnit> list) {
        if (list.isEmpty()) {
            System.out.println("(none)");
        }
        for (ResponseUnit u : list) {
            u.displayInfo();
            System.out.println();
        }
    }

    private void printIncidents(ArrayList<Incident> list) {
        if (list.isEmpty()) {
            System.out.println("(none)");
        }
        for (Incident i : list) {
            i.displayInfo();
            System.out.println();
        }
    }

    // --------------------------------------------------------------- helpers

    /** The model prints with System.out; capture that text for the GUI. */
    private String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }

    private double parseDouble(JTextField field, String name) {
        try {
            return Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidOperationException(
                    name + " must be a valid number.");
        }
    }

    private int parseInt(JTextField field, String name) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidOperationException(
                    name + " must be a valid whole number.");
        }
    }

    private void showError(RuntimeException ex) {
        output.append("ERROR: " + ex.getMessage() + "\n");
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
