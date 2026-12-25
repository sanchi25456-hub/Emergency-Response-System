import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class Main {

    private static Scanner scanner =
            new Scanner(System.in);

    private static DispatchManager manager =
            new DispatchManager();

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(
                () -> new EmergencyResponseGUI(new DispatchManager())
                        .setVisible(true));
    }

    // Assignment 2 console menu, kept for development/debugging.
    public static void runConsole() {

        boolean running = true;

        while (running) {

            displayMenu();

            int choice = readInt(
                    "Enter your choice: ");

            try {

                switch (choice) {

                    case 1:
                        addResponseUnit();
                        break;

                    case 2:
                        removeResponseUnit();
                        break;

                    case 3:
                        findResponseUnit();
                        break;

                    case 4:
                        reportNewIncident();
                        break;

                    case 5:
                        removeIncident();
                        break;

                    case 6:
                        findIncident();
                        break;

                    case 7:
                        listAllResponseUnits();
                        break;

                    case 8:
                        listAvailableUnits();
                        break;

                    case 9:
                        listAllIncidents();
                        break;

                    case 10:
                        listIncidentsByStatus();
                        break;

                    case 11:
                        previewDispatchCandidates();
                        break;

                    case 12:
                        dispatchBestUnit();
                        break;

                    case 13:
                        resolveIncident();
                        break;

                    case 14:
                        displayUnitsSortedByDistance();
                        break;

                    case 15:
                        displayIncidentsSortedByPriority();
                        break;

                    case 16:
                        displayDistinctCapabilities();
                        break;

                    case 17:
                        generateSystemReport();
                        break;

                    case 18:
                        saveState();
                        break;

                    case 19:
                        loadState();
                        break;

                    case 21:
                        refuelFuelPoweredUnits();
                        break;

                    case 22:
                        rechargeBatteryPoweredUnits();
                        break;

                    case 23:
                        refillWaterCarriers();
                        break;

                    case 24:
                        restockSupplyCarriers();
                        break;

                    case 25:
                        displayUnserviceableIncidents();
                        break;

                    case 20:
                        running = false;
                        System.out.println(
                                "Exiting Emergency Dispatch System.");
                        break;

                    default:
                        System.out.println(
                                "Invalid menu choice.");
                }

            } catch (RuntimeException e) {

                System.out.println(
                        "Error: " + e.getMessage());
            }

            System.out.println();
        }

        scanner.close();
    }

    private static void displayMenu() {

        System.out.println(
                "================ EMERGENCY DISPATCH SYSTEM ================");
        System.out.println();
        System.out.println("1.  Add Response Unit");
        System.out.println("2.  Remove Response Unit");
        System.out.println("3.  Find Response Unit");
        System.out.println();
        System.out.println("4.  Report Incident");
        System.out.println("5.  Remove Incident");
        System.out.println("6.  Find Incident");
        System.out.println();
        System.out.println("7.  List All Response Units");
        System.out.println("8.  List Available Response Units");
        System.out.println();
        System.out.println("9.  List All Incidents");
        System.out.println("10. List Incidents by Status");
        System.out.println();
        System.out.println("11. Preview Dispatch Candidates");
        System.out.println("12. Dispatch Incident");
        System.out.println("13. Resolve Incident");
        System.out.println();
        System.out.println("14. Display Units Sorted by Distance");
        System.out.println("15. Display Incidents Sorted by Priority");
        System.out.println();
        System.out.println("16. Display Distinct Capabilities");
        System.out.println("17. Generate System Report");
        System.out.println();
        System.out.println("18. Save State");
        System.out.println("19. Load State");
        System.out.println();
        System.out.println("20. Exit");
        System.out.println();
        System.out.println("--- Assignment 1 operations ---");
        System.out.println("21. Refuel Fuel-Powered Units");
        System.out.println("22. Recharge Battery-Powered Units");
        System.out.println("23. Refill Water Carriers");
        System.out.println("24. Restock Supply Carriers");
        System.out.println("25. Display Unserviceable Incidents");
        System.out.println(
                "============================================================");
    }

    private static int readInt(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine();

            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Please enter a valid number.");
            }
        }
    }

    private static boolean readBoolean(String message) {

        while (true) {

            System.out.print(message);

            String input =
                    scanner.nextLine().trim().toLowerCase();

            if (input.equals("true")
                    || input.equals("yes")
                    || input.equals("y")) {

                return true;
            }

            if (input.equals("false")
                    || input.equals("no")
                    || input.equals("n")) {

                return false;
            }

            System.out.println(
                    "Please enter yes/no or true/false.");
        }
    }

    private static String readNonEmptyString(
            String message) {

        while (true) {

            System.out.print(message);

            String input =
                    scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.println(
                    "Input cannot be empty.");
        }
    }

    private static double readNonNegativeDouble(
            String message) {

        while (true) {

            double value = readDouble(message);

            if (value >= 0) {
                return value;
            }

            System.out.println(
                    "Value cannot be negative.");
        }
    }

    private static int readNonNegativeInt(
            String message) {

        while (true) {

            int value = readInt(message);

            if (value >= 0) {
                return value;
            }

            System.out.println(
                    "Value cannot be negative.");
        }
    }

    private static int readSeverity() {

        while (true) {

            int severity =
                    readInt("Enter severity (1-5): ");

            if (severity >= 1 && severity <= 5) {
                return severity;
            }

            System.out.println(
                    "Severity must be between 1 and 5.");
        }
    }

    private static void addResponseUnit() {

        System.out.println(
                "--- Add Response Unit ---");

        String type =
                readNonEmptyString(
                        "Enter unit type " +
                                "(AMBULANCE/FIRE_ENGINE/REPAIR_VAN/SEARCH_DRONE/EVACUATION_BUS): ")
                        .toUpperCase();

        String id =
                readNonEmptyString(
                        "Enter unit ID: ");

        String name =
                readNonEmptyString(
                        "Enter unit name: ");

        double speed =
                readDouble(
                        "Enter maximum speed (km/h): ");

        if (speed <= 0) {
            throw new InvalidOperationException(
                    "Maximum speed must be greater than zero.");
        }

        ResponseUnit unit;

        switch (type) {

            case "AMBULANCE":

                double ambulanceTraffic =
                        readDouble(
                                "Enter traffic factor: ");

                unit = new Ambulance(
                        id,
                        name,
                        speed,
                        ambulanceTraffic);

                break;

            case "FIRE_ENGINE":

                double fireTraffic =
                        readDouble(
                                "Enter traffic factor: ");

                unit = new FireEngine(
                        id,
                        name,
                        speed,
                        fireTraffic);

                break;

            case "REPAIR_VAN":

                double repairTraffic =
                        readDouble(
                                "Enter traffic factor: ");

                unit = new RepairVan(
                        id,
                        name,
                        speed,
                        repairTraffic);

                break;

            case "SEARCH_DRONE":

                unit = new SearchDrone(
                        id,
                        name,
                        speed);

                break;

            case "EVACUATION_BUS":

                double evacuationTraffic =
                        readDouble(
                                "Enter traffic factor: ");

                unit = new EvacuationBus(
                        id,
                        name,
                        speed,
                        evacuationTraffic);

                break;

            default:

                throw new InvalidOperationException(
                        "Unsupported response-unit type.");
        }

        manager.addUnit(unit);

        System.out.println(
                "Response unit added successfully.");
    }

    private static void removeResponseUnit() {

        String id =
                readNonEmptyString(
                        "Enter response unit ID: ");

        manager.removeUnit(id);

        System.out.println(
                "Response unit removed successfully.");
    }

    private static void reportNewIncident() {

        System.out.println(
                "--- Report New Incident ---");

        String type =
                readNonEmptyString(
                        "Enter incident type " +
                                "(MEDICAL/FIRE/INFRASTRUCTURE/SEARCH/EVACUATION/GENERAL): ")
                        .toUpperCase();

        String id =
                readNonEmptyString(
                        "Enter incident ID: ");

        String description =
                readNonEmptyString(
                        "Enter description: ");

        double distance =
                readNonNegativeDouble(
                        "Enter distance from base (km): ");

        int severity =
                readSeverity();

        Incident incident;

        switch (type) {

            case "MEDICAL":

                int patientCount =
                        readNonNegativeInt(
                                "Enter patient count: ");

                int criticalPatients =
                        readNonNegativeInt(
                                "Enter critical patient count: ");

                incident = new MedicalIncident(
                        id,
                        description,
                        distance,
                        severity,
                        patientCount,
                        criticalPatients);

                break;

            case "FIRE":

                double affectedArea =
                        readNonNegativeDouble(
                                "Enter affected area: ");

                boolean hazardousMaterial =
                        readBoolean(
                                "Hazardous material present? ");

                incident = new FireIncident(
                        id,
                        description,
                        distance,
                        severity,
                        affectedArea,
                        hazardousMaterial);

                break;

            case "INFRASTRUCTURE":

                int affectedUsers =
                        readNonNegativeInt(
                                "Enter affected users: ");

                boolean criticalService =
                        readBoolean(
                                "Critical service? ");

                incident = new InfrastructureIncident(
                        id,
                        description,
                        distance,
                        severity,
                        affectedUsers,
                        criticalService);

                break;

            case "SEARCH":

                int missingPersons =
                        readNonNegativeInt(
                                "Enter missing persons: ");

                double searchArea =
                        readNonNegativeDouble(
                                "Enter search area: ");

                incident = new SearchIncident(
                        id,
                        description,
                        distance,
                        severity,
                        missingPersons,
                        searchArea);

                break;

            case "EVACUATION":

                int peopleToEvacuate =
                        readNonNegativeInt(
                                "Enter people to evacuate: ");

                boolean highRisk =
                        readBoolean(
                                "High-risk evacuation? ");

                incident = new EvacuationIncident(
                        id,
                        description,
                        distance,
                        severity,
                        peopleToEvacuate,
                        highRisk);

                break;

            case "GENERAL":

                incident = new Incident(
                        id,
                        description,
                        distance,
                        severity);

                break;

            default:

                throw new InvalidOperationException(
                        "Unsupported incident type.");
        }

        manager.addIncident(incident);

        System.out.println(
                "Incident reported successfully.");
    }

    private static void removeIncident() {

        String id =
                readNonEmptyString(
                        "Enter incident ID: ");

        manager.removeIncident(id);

        System.out.println(
                "Incident removed successfully.");
    }

    private static void findResponseUnit() {

        String id =
                readNonEmptyString(
                        "Enter response unit ID: ");

        ResponseUnit unit =
                manager.findUnit(id);

        if (unit == null) {
            System.out.println(
                    "Response unit not found.");
            return;
        }

        unit.displayInfo();
    }

    private static void findIncident() {

        String id =
                readNonEmptyString(
                        "Enter incident ID: ");

        Incident incident =
                manager.findIncident(id);

        if (incident == null) {
            System.out.println(
                    "Incident not found.");
            return;
        }

        incident.displayInfo();
    }

    private static void showUnits(ArrayList<ResponseUnit> list) {

        if (list.isEmpty()) {
            System.out.println("(none)");
            return;
        }

        for (ResponseUnit unit : list) {
            unit.displayInfo();
            System.out.println();
        }
    }

    private static void showIncidents(ArrayList<Incident> list) {

        if (list.isEmpty()) {
            System.out.println("(none)");
            return;
        }

        for (Incident incident : list) {
            incident.displayInfo();
            System.out.println();
        }
    }

    private static void listAllResponseUnits() {

        System.out.println("--- Response Units ---");
        showUnits(manager.getAllUnits());
    }

    private static void listAvailableUnits() {

        System.out.println("--- Available Response Units ---");
        showUnits(manager.getAvailableUnits());
    }

    private static void listAllIncidents() {

        System.out.println("--- Incidents ---");
        showIncidents(manager.getAllIncidents());
    }

    private static void listIncidentsByStatus() {

        String status =
                readNonEmptyString(
                        "Enter status (OPEN/ASSIGNED/RESOLVED): ")
                        .toUpperCase();

        ArrayList<Incident> matching =
                manager.getIncidentsByStatus(status);

        System.out.println("--- " + status + " Incidents ---");
        showIncidents(matching);
    }

    private static void displayUnitsSortedByDistance() {

        System.out.println(
                "--- Units by Distance Travelled (highest first) ---");

        ArrayList<ResponseUnit> sorted =
                manager.getUnitsSortedByDistance();

        if (sorted.isEmpty()) {
            System.out.println("(none)");
        }

        for (ResponseUnit unit : sorted) {
            System.out.println(unit.getId() + "   "
                    + unit.getTotalDistanceTravelled() + " km   "
                    + unit.getName());
        }
    }

    private static void displayIncidentsSortedByPriority() {

        System.out.println(
                "--- Incidents by Priority (highest first) ---");

        ArrayList<Incident> sorted =
                manager.getIncidentsSortedByPriority();

        if (sorted.isEmpty()) {
            System.out.println("(none)");
        }

        for (Incident incident : sorted) {
            System.out.println(incident.getId()
                    + "   priority " + incident.getPriorityWeight()
                    + "   " + incident.getDistanceFromBase() + " km   "
                    + incident.getStatus() + "   "
                    + incident.getDescription());
        }
    }

    private static void displayDistinctCapabilities() {

        System.out.println("--- Distinct Capabilities ---");

        ArrayList<String> sorted =
                new ArrayList<String>(
                        manager.getDistinctCapabilities());

        Collections.sort(sorted);

        if (sorted.isEmpty()) {
            System.out.println("(none)");
        }

        for (String capability : sorted) {
            System.out.println(capability);
        }
    }

    private static void previewDispatchCandidates() {

        String id =
                readNonEmptyString(
                        "Enter incident ID: ");

        manager.displayDispatchCandidates(id);
    }

    private static void dispatchBestUnit() {

        String id =
                readNonEmptyString(
                        "Enter incident ID: ");

        ResponseUnit unit =
                manager.dispatchBestUnit(id);

        System.out.println(
                "Incident dispatched to unit "
                        + unit.getId() + ".");
    }

    private static void resolveIncident() {

        String id =
                readNonEmptyString(
                        "Enter incident ID: ");

        manager.resolveIncident(id);

        System.out.println(
                "Incident resolved successfully.");
    }

    private static void refuelFuelPoweredUnits() {

        double amount =
                readDouble(
                        "Enter refuelling amount: ");

        manager.refuelAll(amount);

        System.out.println(
                "Fuel-powered units refuelled.");
    }

    private static void rechargeBatteryPoweredUnits() {

        double amount =
                readDouble(
                        "Enter recharge amount: ");

        manager.rechargeAll(amount);

        System.out.println(
                "Battery-powered units recharged.");
    }

    private static void refillWaterCarriers() {

        double amount =
                readDouble(
                        "Enter water refill amount: ");

        manager.refillAllWater(amount);

        System.out.println(
                "Water carriers refilled.");
    }

    private static void restockSupplyCarriers() {

        int amount =
                readInt(
                        "Enter supply restock amount: ");

        manager.restockAllSupplies(amount);

        System.out.println(
                "Supply carriers restocked.");
    }

    private static void generateSystemReport() {

        System.out.println(
                manager.generateReport());
    }

    private static void displayUnserviceableIncidents() {

        manager.displayUnserviceableIncidents();
    }

    private static void saveState() {

        String prefix =
                readNonEmptyString(
                        "Enter save file prefix: ");

        manager.saveState(prefix);

        System.out.println(
                "System state saved successfully.");
    }

    private static void loadState() {

        String prefix =
                readNonEmptyString(
                        "Enter load file prefix: ");

        manager.loadState(prefix);

        System.out.println(
                "System state loaded successfully.");
    }
}
