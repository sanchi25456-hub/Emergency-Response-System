import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;

/**
 * Assignment 4: the model is now shared between the Swing event-dispatch
 * thread and background response threads. The operations that change
 * several related fields together (dispatch, resolve, add/remove, load) and
 * the multi-field readers (report, availability / status queries, save)
 * are synchronized on the manager, so no thread can see a unit/incident
 * pair half-updated. Simple getters are deliberately not synchronized.
 */
public class DispatchManager {

    private HashMap<String, ResponseUnit> units;
    private HashMap<String, Incident> incidents;

    private DispatchPolicy policy;

    public DispatchManager() {

        units = new HashMap<String, ResponseUnit>();
        incidents = new HashMap<String, Incident>();

        policy = new DispatchPolicy();
    }

    public DispatchPolicy getPolicy() {
        return policy;
    }

    public void setPolicy(DispatchPolicy policy) {
        if (policy == null) {
            throw new InvalidOperationException(
                    "Dispatch policy cannot be null.");
        }
        this.policy = policy;
    }


    public synchronized void addUnit(ResponseUnit unit) {

        if (unit == null) {
            throw new InvalidOperationException(
                    "Response unit cannot be null.");
        }

        if (units.containsKey(unit.getId())) {
            throw new DuplicateIdException(
                    "Duplicate response unit ID: " + unit.getId());
        }

        units.put(unit.getId(), unit);
    }

    public synchronized void addIncident(Incident incident) {

        if (incident == null) {
            throw new InvalidOperationException(
                    "Incident cannot be null.");
        }

        if (incidents.containsKey(incident.getId())) {
            throw new DuplicateIdException(
                    "Duplicate incident ID: " + incident.getId());
        }

        incidents.put(incident.getId(), incident);
    }

    public ResponseUnit findUnit(String id) {
        return units.get(id);
    }

    public Incident findIncident(String id) {
        return incidents.get(id);
    }

    public synchronized void removeUnit(String id) {

        ResponseUnit unit = units.get(id);

        if (unit == null) {
            throw new InvalidOperationException(
                    "Response unit not found.");
        }

        if (!unit.isAvailable()) {
            throw new InvalidOperationException(
                    "Assigned response unit cannot be removed.");
        }

        units.remove(id);
    }

    public synchronized void removeIncident(String id) {

        Incident incident = incidents.get(id);

        if (incident == null) {
            throw new InvalidOperationException(
                    "Incident not found.");
        }

        if (incident.getStatus().equals("ASSIGNED")) {
            throw new InvalidOperationException(
                    "Assigned incident cannot be removed.");
        }

        incidents.remove(id);
    }

    public int getUnitCount() {
        return units.size();
    }

    public int getIncidentCount() {
        return incidents.size();
    }


    public ArrayList<ResponseUnit> getAllUnits() {
        return new ArrayList<ResponseUnit>(units.values());
    }

    public ArrayList<Incident> getAllIncidents() {
        return new ArrayList<Incident>(incidents.values());
    }

    public synchronized ArrayList<ResponseUnit> getAvailableUnits() {

        ArrayList<ResponseUnit> available =
                new ArrayList<ResponseUnit>();

        for (ResponseUnit unit : units.values()) {
            if (unit.isAvailable()) {
                available.add(unit);
            }
        }

        return available;
    }

    public synchronized ArrayList<Incident> getIncidentsByStatus(String status) {

        if (status == null
                || !(status.equals("OPEN")
                || status.equals("ASSIGNED")
                || status.equals("RESOLVED"))) {

            throw new InvalidOperationException(
                    "Status must be OPEN, ASSIGNED or RESOLVED.");
        }

        ArrayList<Incident> matching = new ArrayList<Incident>();

        for (Incident incident : incidents.values()) {
            if (incident.getStatus().equals(status)) {
                matching.add(incident);
            }
        }

        return matching;
    }

    public HashSet<String> getDistinctCapabilities() {

        HashSet<String> capabilities = new HashSet<String>();

        for (ResponseUnit unit : units.values()) {
            capabilities.add(unit.getCapability());
        }

        return capabilities;
    }


    public ArrayList<ResponseUnit> getUnitsSortedByDistance() {

        ArrayList<ResponseUnit> sortedUnits =
                new ArrayList<ResponseUnit>(units.values());

        Collections.sort(sortedUnits, new UnitDistanceComparator());

        return sortedUnits;
    }

    public ArrayList<Incident> getIncidentsSortedByPriority() {

        ArrayList<Incident> sortedIncidents =
                new ArrayList<Incident>(incidents.values());

        sortedIncidents.sort(new IncidentPriorityComparator());

        return sortedIncidents;
    }

    private ArrayList<ResponseUnit> getUnitsSortedById() {

        ArrayList<ResponseUnit> sortedUnits =
                new ArrayList<ResponseUnit>(units.values());

        sortedUnits.sort(new Comparator<ResponseUnit>() {
            @Override
            public int compare(ResponseUnit a, ResponseUnit b) {
                return a.getId().compareTo(b.getId());
            }
        });

        return sortedUnits;
    }

    private ArrayList<Incident> getIncidentsSortedById() {

        ArrayList<Incident> sortedIncidents =
                new ArrayList<Incident>(incidents.values());

        sortedIncidents.sort(new Comparator<Incident>() {
            @Override
            public int compare(Incident a, Incident b) {
                return a.getId().compareTo(b.getId());
            }
        });

        return sortedIncidents;
    }


    public synchronized ResponseUnit dispatchBestUnit(String incidentId) {

        Incident incident = findIncident(incidentId);

        if (incident == null) {
            throw new InvalidOperationException("Incident not found.");
        }
        if (!incident.getStatus().equals("OPEN")) {
            throw new InvalidOperationException("Only OPEN incidents can be dispatched.");
        }

        ResponseUnit bestUnit = null;
        double bestScore = Double.MAX_VALUE;

        for (ResponseUnit unit : units.values()) {

            if (!unit.isAvailable()) {
                continue;
            }

            if (!unit.canHandle(incident)) {
                continue;
            }

            if (!unit.hasResourcesFor(incident)) {
                continue;
            }

            double score =
                    unit.calculateDispatchScore(
                            incident,
                            policy);

            if (bestUnit == null
                    || score < bestScore
                    || (score == bestScore
                    && unit.getId().compareTo(bestUnit.getId()) < 0)) {

                bestUnit = unit;
                bestScore = score;
            }
        }

        if (bestUnit == null) {
            throw new NoSuitableUnitException(
                    "No suitable response unit available.");
        }

        bestUnit.assignIncident(incident.getId());
        incident.assignUnit(bestUnit.getId());
        bestUnit.move(incident.getDistanceFromBase());

        return bestUnit;
    }

    public synchronized void displayDispatchCandidates(String incidentId) {

        Incident incident = findIncident(incidentId);

        if (incident == null) {
            throw new InvalidOperationException("Incident not found.");
        }

        System.out.println("Incident: " + incident.getId());
        System.out.println(
                "Description: " + incident.getDescription());
        System.out.println(
                "Severity: " + incident.getSeverity());
        System.out.println();

        ResponseUnit bestUnit = null;
        double bestScore = Double.MAX_VALUE;

        for (ResponseUnit unit : getUnitsSortedById()) {

            if (!unit.isAvailable()) {
                System.out.println(
                        unit.getId()
                                + "   REJECTED   Currently assigned");
                continue;
            }

            if (!unit.canHandle(incident)) {
                System.out.println(
                        unit.getId()
                                + "   REJECTED   Capability mismatch");
                continue;
            }

            if (!unit.hasResourcesFor(incident)) {
                System.out.println(
                        unit.getId()
                                + "   REJECTED   "
                                + unit.getResourceShortfallReason(incident));
                continue;
            }

            double score =
                    unit.calculateDispatchScore(
                            incident,
                            policy);

            System.out.println(
                    unit.getId()
                            + "   ELIGIBLE   Score = "
                            + String.format("%.2f", score));

            if (bestUnit == null
                    || score < bestScore) {

                bestUnit = unit;
                bestScore = score;
            }
        }

        System.out.println();

        if (bestUnit != null) {
            System.out.println(
                    "Best candidate: "
                            + bestUnit.getId());
        } else {
            System.out.println(
                    "Best candidate: None");
        }
    }

    public synchronized void resolveIncident(String incidentId) {

        Incident incident = findIncident(incidentId);

        if (incident == null) {
            throw new InvalidOperationException(
                    "Incident not found.");
        }

        if (!incident.getStatus().equals("ASSIGNED")) {
            throw new InvalidOperationException(
                    "Only ASSIGNED incidents can be resolved.");
        }

        ResponseUnit unit =
                findUnit(incident.getAssignedUnitId());

        if (unit == null) {
            throw new InvalidOperationException(
                    "Assigned response unit not found.");
        }

        unit.performIncidentWork(incident);

        unit.move(incident.getDistanceFromBase());

        unit.releaseIncident();
        unit.incrementCompletedIncidents();

        incident.resolveIncident();
    }


    public void refuelAll(double amount) {

        if (amount <= 0) {
            throw new InvalidOperationException(
                    "Refuelling amount must be positive.");
        }

        for (ResponseUnit unit : units.values()) {

            if (unit instanceof FuelPowered) {

                FuelPowered fuelPowered = (FuelPowered) unit;

                double availableCapacity =
                        fuelPowered.getFuelCapacity()
                                - fuelPowered.getFuelLevel();

                double refillAmount =
                        Math.min(amount, availableCapacity);

                if (refillAmount > 0) {
                    fuelPowered.refuel(refillAmount);
                }
            }
        }
    }

    public void rechargeAll(double amount) {

        if (amount <= 0) {
            throw new InvalidOperationException(
                    "Recharge amount must be positive.");
        }

        for (ResponseUnit unit : units.values()) {

            if (unit instanceof BatteryPowered) {

                BatteryPowered batteryPowered = (BatteryPowered) unit;

                double availableCapacity =
                        batteryPowered.getBatteryCapacity()
                                - batteryPowered.getBatteryLevel();

                double rechargeAmount =
                        Math.min(amount, availableCapacity);

                if (rechargeAmount > 0) {
                    batteryPowered.recharge(rechargeAmount);
                }
            }
        }
    }

    public void refillAllWater(double amount) {

        if (amount <= 0) {
            throw new InvalidOperationException(
                    "Water amount must be positive.");
        }

        for (ResponseUnit unit : units.values()) {

            if (unit instanceof WaterCarrier) {

                WaterCarrier waterCarrier = (WaterCarrier) unit;

                double availableCapacity =
                        waterCarrier.getWaterCapacity()
                                - waterCarrier.getWaterLevel();

                double refillAmount =
                        Math.min(amount, availableCapacity);

                if (refillAmount > 0) {
                    waterCarrier.refillWater(refillAmount);
                }
            }
        }
    }

    public void restockAllSupplies(int amount) {

        if (amount <= 0) {
            throw new InvalidOperationException(
                    "Supply amount must be positive.");
        }

        for (ResponseUnit unit : units.values()) {

            if (unit instanceof SupplyCarrier) {

                SupplyCarrier supplyCarrier = (SupplyCarrier) unit;

                int availableCapacity =
                        supplyCarrier.getSupplyCapacity()
                                - supplyCarrier.getSupplyLevel();

                int restockAmount =
                        Math.min(amount, availableCapacity);

                if (restockAmount > 0) {
                    supplyCarrier.loadSupplies(restockAmount);
                }
            }
        }
    }


    private boolean isServiceable(Incident incident) {

        for (ResponseUnit unit : units.values()) {

            if (unit.isAvailable()
                    && unit.canHandle(incident)
                    && unit.hasResourcesFor(incident)) {

                return true;
            }
        }

        return false;
    }

    private boolean anyAvailableUnitCanHandle(Incident incident) {

        for (ResponseUnit unit : units.values()) {

            if (unit.isAvailable()
                    && unit.canHandle(incident)) {

                return true;
            }
        }

        return false;
    }

    public synchronized String generateReport() {

        ArrayList<ResponseUnit> availableUnits = getAvailableUnits();

        ArrayList<Incident> openIncidents =
                getIncidentsByStatus("OPEN");
        ArrayList<Incident> assignedIncidents =
                getIncidentsByStatus("ASSIGNED");
        ArrayList<Incident> resolvedIncidents =
                getIncidentsByStatus("RESOLVED");

        double totalDistance = 0.0;
        int totalCompletedIncidents = 0;

        ResponseUnit mostCompletedUnit = null;

        for (ResponseUnit unit : units.values()) {

            totalDistance += unit.getTotalDistanceTravelled();
            totalCompletedIncidents += unit.getCompletedIncidents();

            if (mostCompletedUnit == null
                    || unit.getCompletedIncidents()
                    > mostCompletedUnit.getCompletedIncidents()
                    || (unit.getCompletedIncidents()
                    == mostCompletedUnit.getCompletedIncidents()
                    && unit.getId().compareTo(
                    mostCompletedUnit.getId()) < 0)) {

                mostCompletedUnit = unit;
            }
        }

        int unresolvedHighSeverity = 0;

        for (Incident incident : openIncidents) {
            if (incident.getSeverity() >= 4) {
                unresolvedHighSeverity++;
            }
        }

        for (Incident incident : assignedIncidents) {
            if (incident.getSeverity() >= 4) {
                unresolvedHighSeverity++;
            }
        }

        Incident highestPriorityOpenIncident = null;

        if (!openIncidents.isEmpty()) {
            openIncidents.sort(new IncidentPriorityComparator());
            highestPriorityOpenIncident = openIncidents.get(0);
        }

        ResponseUnit farthestUnit = null;

        if (!units.isEmpty()) {
            farthestUnit = getUnitsSortedByDistance().get(0);
        }

        int unserviceableCount = 0;

        for (Incident incident : openIncidents) {
            if (!isServiceable(incident)) {
                unserviceableCount++;
            }
        }

        ArrayList<String> capabilities =
                new ArrayList<String>(getDistinctCapabilities());
        Collections.sort(capabilities);

        StringBuilder report = new StringBuilder();

        report.append("===== DISPATCH SYSTEM REPORT =====\n");
        report.append("Total Response Units: ")
                .append(units.size()).append("\n");
        report.append("Available Response Units: ")
                .append(availableUnits.size()).append("\n");
        report.append("Busy Response Units: ")
                .append(units.size() - availableUnits.size()).append("\n");
        report.append("Distinct Response-Unit Capabilities: ")
                .append(capabilities).append("\n");
        report.append("Total Distance Travelled: ")
                .append(totalDistance).append(" km\n");
        report.append("Total Completed Incidents: ")
                .append(totalCompletedIncidents).append("\n");

        report.append("Total Incidents: ")
                .append(incidents.size()).append("\n");
        report.append("OPEN Incidents: ")
                .append(openIncidents.size()).append("\n");
        report.append("ASSIGNED Incidents: ")
                .append(assignedIncidents.size()).append("\n");
        report.append("RESOLVED Incidents: ")
                .append(resolvedIncidents.size()).append("\n");

        report.append("Unresolved Severity 4/5 Incidents: ")
                .append(unresolvedHighSeverity).append("\n");

        if (farthestUnit != null) {
            report.append("Unit With Greatest Distance Travelled: ")
                    .append(farthestUnit.getId())
                    .append(" (")
                    .append(farthestUnit.getTotalDistanceTravelled())
                    .append(" km)\n");
        } else {
            report.append(
                    "Unit With Greatest Distance Travelled: None\n");
        }

        if (mostCompletedUnit != null) {
            report.append("Unit With Greatest Completed Count: ")
                    .append(mostCompletedUnit.getId())
                    .append(" (")
                    .append(mostCompletedUnit.getCompletedIncidents())
                    .append(")\n");
        } else {
            report.append(
                    "Unit With Greatest Completed Count: None\n");
        }

        if (highestPriorityOpenIncident != null) {
            report.append("Highest-Priority OPEN Incident: ")
                    .append(highestPriorityOpenIncident.getId())
                    .append(" (Weight = ")
                    .append(highestPriorityOpenIncident
                            .getPriorityWeight())
                    .append(")\n");
        } else {
            report.append(
                    "Highest-Priority OPEN Incident: None\n");
        }

        report.append("Currently Unserviceable Incidents: ")
                .append(unserviceableCount).append("\n");

        report.append("==================================");

        return report.toString();
    }

    public void displayUnserviceableIncidents() {

        boolean found = false;

        for (Incident incident : getIncidentsSortedById()) {

            if (!incident.getStatus().equals("OPEN")
                    || isServiceable(incident)) {
                continue;
            }

            if (!found) {
                System.out.println(
                        "Currently Unserviceable Incidents");
                System.out.println();
                found = true;
            }

            String reason =
                    anyAvailableUnitCanHandle(incident)
                            ? "Insufficient resources"
                            : "No suitable available unit";

            System.out.println(
                    incident.getId() + "   "
                            + incident.getRequiredCapability()
                            + "   " + reason);
        }

        if (!found) {
            System.out.println(
                    "No currently unserviceable incidents.");
        }
    }


    public synchronized void saveState(String prefix) {

        if (prefix == null || prefix.trim().isEmpty()) {
            throw new InvalidOperationException(
                    "File prefix cannot be null or empty.");
        }

        try (
                BufferedWriter unitWriter =
                        new BufferedWriter(
                                new FileWriter(
                                        prefix + "_units.csv"));

                BufferedWriter incidentWriter =
                        new BufferedWriter(
                                new FileWriter(
                                        prefix + "_incidents.csv"))
        ) {

            for (ResponseUnit unit : getUnitsSortedById()) {

                StringBuilder record = new StringBuilder();

                record.append(unit.getTypeCode()).append(",");
                record.append(encode(unit.getId())).append(",");
                record.append(encode(unit.getName())).append(",");
                record.append(unit.getMaxSpeed()).append(",");
                record.append(unit.getTotalDistanceTravelled()).append(",");
                record.append(unit.isAvailable()).append(",");
                record.append(encodeNullable(
                        unit.getAssignedIncidentId())).append(",");
                record.append(unit.getCompletedIncidents()).append(",");
                record.append(getTrafficFactor(unit)).append(",");
                record.append(getFuelLevel(unit)).append(",");
                record.append(getBatteryLevel(unit)).append(",");
                record.append(getWaterLevel(unit)).append(",");
                record.append(getSupplyLevel(unit)).append(",");
                record.append(getPatientCount(unit));

                unitWriter.write(record.toString());
                unitWriter.newLine();
            }

            for (Incident incident : getIncidentsSortedById()) {

                StringBuilder record = new StringBuilder();

                record.append(incident.getTypeCode()).append(",");
                record.append(encode(incident.getId())).append(",");
                record.append(encode(incident.getDescription())).append(",");
                record.append(incident.getDistanceFromBase()).append(",");
                record.append(incident.getSeverity()).append(",");
                record.append(incident.getStatus()).append(",");
                record.append(encodeNullable(
                        incident.getAssignedUnitId()));

                String extra = incident.getExtraRecordFields();

                if (!extra.isEmpty()) {
                    record.append(",").append(extra);
                }

                incidentWriter.write(record.toString());
                incidentWriter.newLine();
            }

        } catch (IOException e) {

            throw new InvalidOperationException(
                    "Unable to save system state: "
                            + e.getMessage());
        }
    }

    public synchronized void loadState(String prefix) {

        if (prefix == null || prefix.trim().isEmpty()) {
            throw new InvalidOperationException(
                    "File prefix cannot be null or empty.");
        }

        HashMap<String, ResponseUnit> loadedUnits =
                new HashMap<String, ResponseUnit>();
        HashMap<String, Incident> loadedIncidents =
                new HashMap<String, Incident>();

        try (
                BufferedReader unitReader =
                        new BufferedReader(
                                new FileReader(
                                        prefix + "_units.csv"));

                BufferedReader incidentReader =
                        new BufferedReader(
                                new FileReader(
                                        prefix + "_incidents.csv"))
        ) {

            String line;
            int lineNumber = 0;

            while ((line = unitReader.readLine()) != null) {

                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    ResponseUnit unit =
                            createUnitFromRecord(line.split(",", -1));

                    if (loadedUnits.containsKey(unit.getId())) {
                        throw new DuplicateIdException(
                                "Duplicate response unit ID: "
                                        + unit.getId());
                    }

                    loadedUnits.put(unit.getId(), unit);

                } catch (RuntimeException e) {
                    throw new InvalidOperationException(
                            "Bad unit record on line "
                                    + lineNumber + ": "
                                    + describe(e));
                }
            }

            lineNumber = 0;

            while ((line = incidentReader.readLine()) != null) {

                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    Incident incident =
                            createIncidentFromRecord(line.split(",", -1));

                    if (loadedIncidents.containsKey(incident.getId())) {
                        throw new DuplicateIdException(
                                "Duplicate incident ID: "
                                        + incident.getId());
                    }

                    loadedIncidents.put(incident.getId(), incident);

                } catch (RuntimeException e) {
                    throw new InvalidOperationException(
                            "Bad incident record on line "
                                    + lineNumber + ": "
                                    + describe(e));
                }
            }

        } catch (IOException e) {

            throw new InvalidOperationException(
                    "Unable to load system state: "
                            + e.getMessage());
        }

        units = loadedUnits;
        incidents = loadedIncidents;
    }

    private String describe(RuntimeException e) {

        if (e instanceof NumberFormatException) {
            return "invalid numeric value (" + e.getMessage() + ")";
        }

        if (e instanceof IllegalArgumentException
                && !(e instanceof NumberFormatException)
                && e.getMessage() != null
                && e.getMessage().startsWith("Illegal base64")) {
            return "corrupt encoded text";
        }

        return e.getMessage();
    }

    private double getTrafficFactor(ResponseUnit unit) {

        if (unit instanceof GroundResponseUnit) {
            return ((GroundResponseUnit) unit)
                    .getTrafficFactor();
        }

        return -1;
    }

    private double getFuelLevel(ResponseUnit unit) {

        if (unit instanceof FuelPowered) {
            return ((FuelPowered) unit).getFuelLevel();
        }

        return -1;
    }

    private double getBatteryLevel(ResponseUnit unit) {

        if (unit instanceof BatteryPowered) {
            return ((BatteryPowered) unit).getBatteryLevel();
        }

        return -1;
    }

    private double getWaterLevel(ResponseUnit unit) {

        if (unit instanceof WaterCarrier) {
            return ((WaterCarrier) unit).getWaterLevel();
        }

        return -1;
    }

    private int getSupplyLevel(ResponseUnit unit) {

        if (unit instanceof SupplyCarrier) {
            return ((SupplyCarrier) unit).getSupplyLevel();
        }

        return -1;
    }

    private int getPatientCount(ResponseUnit unit) {

        if (unit instanceof PatientCarrier) {
            return ((PatientCarrier) unit)
                    .getCurrentPatients();
        }

        return -1;
    }

    private ResponseUnit createUnitFromRecord(String[] fields) {

        if (fields.length < 14) {
            throw new InvalidOperationException(
                    "Invalid unit record.");
        }

        String type = fields[0];

        String id = decode(fields[1]);
        String name = decode(fields[2]);

        double speed =
                Double.parseDouble(fields[3]);

        double distance =
                Double.parseDouble(fields[4]);

        boolean available =
                Boolean.parseBoolean(fields[5]);

        String assignedIncidentId =
                decodeNullable(fields[6]);

        int completed =
                Integer.parseInt(fields[7]);

        double trafficFactor =
                Double.parseDouble(fields[8]);

        double fuelLevel =
                Double.parseDouble(fields[9]);

        double batteryLevel =
                Double.parseDouble(fields[10]);

        double waterLevel =
                Double.parseDouble(fields[11]);

        int supplyLevel =
                Integer.parseInt(fields[12]);

        int patientCount =
                Integer.parseInt(fields[13]);

        ResponseUnit unit;

        switch (type) {

            case "AMBULANCE":

                unit = new Ambulance(
                        id,
                        name,
                        speed,
                        trafficFactor);

                ((Ambulance) unit).restoreResourceState(
                        fuelLevel,
                        patientCount);

                break;

            case "FIRE_ENGINE":

                unit = new FireEngine(
                        id,
                        name,
                        speed,
                        trafficFactor);

                ((FireEngine) unit).restoreResourceState(
                        fuelLevel,
                        waterLevel);

                break;

            case "REPAIR_VAN":

                unit = new RepairVan(
                        id,
                        name,
                        speed,
                        trafficFactor);

                ((RepairVan) unit).restoreResourceState(
                        fuelLevel,
                        supplyLevel);

                break;

            case "SEARCH_DRONE":

                unit = new SearchDrone(
                        id,
                        name,
                        speed);

                ((SearchDrone) unit).restoreResourceState(batteryLevel);

                break;

            case "GROUND":

                unit = new GroundResponseUnit(
                        id,
                        name,
                        speed,
                        trafficFactor);

                break;

            case "RESPONSE":

                unit = new ResponseUnit(
                        id,
                        name,
                        speed);

                break;

            case "EVACUATION_BUS":

                unit = new EvacuationBus(
                        id,
                        name,
                        speed,
                        trafficFactor);

                ((EvacuationBus) unit).restoreResourceState(
                        fuelLevel,
                        patientCount);

                break;

            default:

                throw new InvalidOperationException(
                        "Unknown response unit type: "
                                + type);
        }

        unit.restoreState(
                distance,
                available,
                assignedIncidentId,
                completed);

        return unit;
    }

    private Incident createIncidentFromRecord(
            String[] fields) {

        if (fields.length < 7) {
            throw new InvalidOperationException(
                    "Invalid incident record.");
        }

        String type = fields[0];

        String id = decode(fields[1]);
        String description = decode(fields[2]);

        double distance =
                Double.parseDouble(fields[3]);

        int severity =
                Integer.parseInt(fields[4]);

        String status =
                fields[5];

        String assignedUnitId =
                decodeNullable(fields[6]);

        Incident incident;

        switch (type) {

            case "MEDICAL":

                if (fields.length < 9) {
                    throw new InvalidOperationException(
                            "Invalid medical incident record.");
                }

                incident = new MedicalIncident(
                        id,
                        description,
                        distance,
                        severity,
                        Integer.parseInt(fields[7]),
                        Integer.parseInt(fields[8]));

                break;

            case "FIRE":

                if (fields.length < 9) {
                    throw new InvalidOperationException(
                            "Invalid fire incident record.");
                }

                incident = new FireIncident(
                        id,
                        description,
                        distance,
                        severity,
                        Double.parseDouble(fields[7]),
                        Boolean.parseBoolean(fields[8]));

                break;

            case "INFRASTRUCTURE":

                if (fields.length < 9) {
                    throw new InvalidOperationException(
                            "Invalid infrastructure incident record.");
                }

                incident = new InfrastructureIncident(
                        id,
                        description,
                        distance,
                        severity,
                        Integer.parseInt(fields[7]),
                        Boolean.parseBoolean(fields[8]));

                break;

            case "SEARCH":

                if (fields.length < 9) {
                    throw new InvalidOperationException(
                            "Invalid search incident record.");
                }

                incident = new SearchIncident(
                        id,
                        description,
                        distance,
                        severity,
                        Integer.parseInt(fields[7]),
                        Double.parseDouble(fields[8]));

                break;

            case "EVACUATION":

                if (fields.length < 9) {
                    throw new InvalidOperationException(
                            "Invalid evacuation incident record.");
                }

                incident = new EvacuationIncident(
                        id,
                        description,
                        distance,
                        severity,
                        Integer.parseInt(fields[7]),
                        Boolean.parseBoolean(fields[8]));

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
                        "Unknown incident type: "
                                + type);
        }

        incident.restoreState(
                status,
                assignedUnitId);

        return incident;
    }

    private String encode(String value) {

        return Base64.getEncoder()
                .encodeToString(
                        value.getBytes());
    }

    private String encodeNullable(String value) {

        if (value == null) {
            return "";
        }

        return encode(value);
    }

    private String decode(String value) {

        return new String(
                Base64.getDecoder()
                        .decode(value));
    }

    private String decodeNullable(String value) {

        if (value == null || value.isEmpty()) {
            return null;
        }

        return decode(value);
    }
}
