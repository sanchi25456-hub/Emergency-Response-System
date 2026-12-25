import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;

public class TestEmergencyResponseSystem {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String label, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  PASS: " + label);
        } else {
            failed++;
            System.out.println("  FAIL: " + label);
        }
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1e-6;
    }

    private static Ambulance amb(String id, double speed) {
        return new Ambulance(id, "Ambulance " + id, speed, 1.0);
    }

    private static String ids(ArrayList<ResponseUnit> list) {
        StringBuilder sb = new StringBuilder();
        for (ResponseUnit u : list) {
            sb.append(u.getId()).append(' ');
        }
        return sb.toString().trim();
    }

    private static String incidentIds(ArrayList<Incident> list) {
        StringBuilder sb = new StringBuilder();
        for (Incident i : list) {
            sb.append(i.getId()).append(' ');
        }
        return sb.toString().trim();
    }

    public static void main(String[] args) {

        System.out.println("===== EMERGENCY RESPONSE SYSTEM TESTS (ASSIGNMENT 2) =====");

        test1HashMapLookup();
        test2DuplicateId();
        test3DynamicStorage();
        test4ArrayListQuery();
        test5HashSet();
        test6UnitSorting();
        test7IncidentSorting();
        test8Dispatch();
        test9SaveAndLoad();
        test10Extension();
        testLoadingErrors();
        testEncapsulationAndValidation();

        System.out.println("\n===== " + passed + " passed, "
                + failed + " failed =====");
    }

    private static void test1HashMapLookup() {
        System.out.println("\nTEST 1 - HashMap Lookup");

        DispatchManager m = new DispatchManager();
        m.addUnit(new Ambulance("U101", "Ambulance", 60, 1.2));
        m.addUnit(new FireEngine("U102", "Fire Engine", 50, 1.3));
        m.addUnit(new SearchDrone("U103", "Search Drone", 80));
        m.addUnit(new RepairVan("U104", "Repair Van", 55, 1.1));
        m.addIncident(new MedicalIncident("I201", "Crash", 10, 3, 2, 1));
        m.addIncident(new FireIncident("I202", "Fire", 12, 4, 100, false));

        check("U102 retrieved directly by ID as a FireEngine",
                m.findUnit("U102") instanceof FireEngine);
        check("U103 retrieved as a SearchDrone", m.findUnit("U103") instanceof SearchDrone);
        check("I202 retrieved as a FireIncident", m.findIncident("I202") instanceof FireIncident);
        check("unknown unit ID returns null", m.findUnit("U999") == null);
        check("unknown incident ID returns null", m.findIncident("I999") == null);

        m.removeUnit("U104");
        check("removed unit no longer found, others untouched",
                m.findUnit("U104") == null && m.findUnit("U101") != null
                        && m.getUnitCount() == 3);

        m.dispatchBestUnit("I201");
        boolean unitRejected = false;
        try {
            m.removeUnit("U101");
        } catch (InvalidOperationException e) {
            unitRejected = true;
        }
        check("assigned unit cannot be removed", unitRejected);

        boolean incidentRejected = false;
        try {
            m.removeIncident("I201");
        } catch (InvalidOperationException e) {
            incidentRejected = true;
        }
        check("assigned incident cannot be removed", incidentRejected);

        m.removeIncident("I202");
        check("open incident can be removed", m.findIncident("I202") == null);
    }

    private static void test2DuplicateId() {
        System.out.println("\nTEST 2 - Duplicate ID");

        DispatchManager m = new DispatchManager();
        Ambulance first = amb("A1", 60);
        m.addUnit(first);

        boolean unitRejected = false;
        try {
            m.addUnit(amb("A1", 50));
        } catch (DuplicateIdException e) {
            unitRejected = true;
        }
        check("duplicate unit ID rejected", unitRejected);
        check("original unit still stored (not overwritten)",
                m.findUnit("A1") == first && m.getUnitCount() == 1);

        m.addIncident(new MedicalIncident("I1", "x", 5, 2, 1, 0));
        boolean incidentRejected = false;
        try {
            m.addIncident(new FireIncident("I1", "y", 5, 2, 10, false));
        } catch (DuplicateIdException e) {
            incidentRejected = true;
        }
        check("duplicate incident ID rejected", incidentRejected);

        boolean nullUnit = false;
        try {
            m.addUnit(null);
        } catch (InvalidOperationException e) {
            nullUnit = true;
        }
        boolean nullIncident = false;
        try {
            m.addIncident(null);
        } catch (InvalidOperationException e) {
            nullIncident = true;
        }
        check("null unit and null incident rejected", nullUnit && nullIncident);
    }

    private static void test3DynamicStorage() {
        System.out.println("\nTEST 3 - Dynamic Storage");

        DispatchManager m = new DispatchManager();
        for (int i = 0; i < 500; i++) {
            m.addUnit(amb("A" + i, 60));
        }
        for (int i = 0; i < 1000; i++) {
            m.addIncident(new Incident("I" + i, "d", 1, 1));
        }
        check("500 units stored (Assignment 1 limit was 50)", m.getUnitCount() == 500);
        check("1000 incidents stored (Assignment 1 limit was 100)", m.getIncidentCount() == 1000);
        check("units at both ends still retrievable",
                m.findUnit("A0") != null && m.findUnit("A499") != null);
        check("all 500 units reported by getAllUnits()", m.getAllUnits().size() == 500);
    }

    private static void test4ArrayListQuery() {
        System.out.println("\nTEST 4 - ArrayList Query");

        DispatchManager m = new DispatchManager();
        m.addUnit(amb("A1", 60));
        m.addUnit(amb("A2", 60));
        m.addUnit(amb("A3", 60));
        m.addUnit(new SearchDrone("D1", "Drone", 80));

        m.addIncident(new MedicalIncident("I1", "a", 5, 3, 1, 0));
        m.addIncident(new MedicalIncident("I2", "b", 5, 3, 1, 0));
        m.addIncident(new MedicalIncident("I3", "c", 5, 3, 1, 0));

        ArrayList<ResponseUnit> before = m.getAvailableUnits();
        check("4 units available initially", before.size() == 4);

        m.dispatchBestUnit("I1");
        ArrayList<ResponseUnit> after = m.getAvailableUnits();
        check("a new query result reflects the dispatch (3 available)",
                after.size() == 3);
        check("earlier result list was a snapshot and is unchanged",
                before.size() == 4);
        check("returned list holds the same objects stored in the manager",
                after.contains(m.findUnit("D1")) && after.get(0) == m.findUnit(after.get(0).getId()));

        m.dispatchBestUnit("I2");
        m.resolveIncident("I1");

        check("OPEN query returns only I3",
                incidentIds(m.getIncidentsByStatus("OPEN")).equals("I3"));
        check("ASSIGNED query returns only I2",
                incidentIds(m.getIncidentsByStatus("ASSIGNED")).equals("I2"));
        check("RESOLVED query returns only I1",
                incidentIds(m.getIncidentsByStatus("RESOLVED")).equals("I1"));

        boolean bad = false;
        try {
            m.getIncidentsByStatus("BOGUS");
        } catch (InvalidOperationException e) {
            bad = true;
        }
        check("invalid status rejected", bad);
    }

    private static void test5HashSet() {
        System.out.println("\nTEST 5 - HashSet");

        DispatchManager m = new DispatchManager();
        for (int i = 0; i < 5; i++) {
            m.addUnit(amb("A" + i, 60));
        }
        for (int i = 0; i < 3; i++) {
            m.addUnit(new FireEngine("F" + i, "Fire", 50, 1.0));
        }
        for (int i = 0; i < 2; i++) {
            m.addUnit(new SearchDrone("D" + i, "Drone", 80));
        }
        for (int i = 0; i < 4; i++) {
            m.addUnit(new RepairVan("R" + i, "Van", 55, 1.0));
        }

        HashSet<String> caps = m.getDistinctCapabilities();
        System.out.println("  capabilities: " + caps);
        check("14 units give exactly 4 capabilities", caps.size() == 4);
        check("set holds MEDICAL, FIRE, SEARCH, REPAIR",
                caps.contains("MEDICAL") && caps.contains("FIRE")
                        && caps.contains("SEARCH") && caps.contains("REPAIR"));

        m.addUnit(new EvacuationBus("E1", "Bus", 50, 1.0));
        m.addUnit(new EvacuationBus("E2", "Bus 2", 50, 1.0));
        check("extension capability EVACUATION appears automatically (once)",
                m.getDistinctCapabilities().size() == 5
                        && m.getDistinctCapabilities().contains("EVACUATION"));
    }

    private static void test6UnitSorting() {
        System.out.println("\nTEST 6 - Unit Sorting");

        DispatchManager m = new DispatchManager();
        String[] unitIds = {"U05", "U01", "U04", "U02", "U03"};
        double[] dist = {40, 10, 25, 25, 0};
        for (int i = 0; i < unitIds.length; i++) {
            m.addUnit(amb(unitIds[i], 60));
        }
        for (int i = 0; i < unitIds.length; i++) {
            if (dist[i] > 0) {
                ResponseUnit u = m.findUnit(unitIds[i]);
                u.move(dist[i]);
            }
        }

        String sorted = ids(m.getUnitsSortedByDistance());
        System.out.println("  order: " + sorted);
        check("descending by distance, tie (U02/U04 at 25 km) broken by ID",
                sorted.equals("U05 U02 U04 U01 U03"));
        check("sorting uses a temporary list (map untouched)",
                m.getUnitCount() == 5 && m.findUnit("U03") != null);
    }

    private static void test7IncidentSorting() {
        System.out.println("\nTEST 7 - Incident Sorting");

        DispatchManager m = new DispatchManager();
        m.addIncident(new Incident("I1", "low", 10, 1));
        m.addIncident(new Incident("I2", "high far", 20, 5));
        m.addIncident(new Incident("I3", "high near", 5, 5));
        m.addIncident(new Incident("I4", "high tie B", 5, 5));
        m.addIncident(new Incident("I5", "mid", 8, 3));
        m.addIncident(new FireIncident("I6", "fire", 1, 3, 10, false));

        String sorted = incidentIds(m.getIncidentsSortedByPriority());
        System.out.println("  order: " + sorted);
        check("priority desc, then distance asc, then ID asc",
                sorted.equals("I3 I4 I2 I6 I5 I1"));
    }

    private static void test8Dispatch() {
        System.out.println("\nTEST 8 - Dispatch (Assignment 1 behaviour after migration)");

        DispatchManager m = new DispatchManager();
        m.addUnit(amb("A1", 40));
        m.addUnit(amb("A2", 100));
        m.addUnit(new FireEngine("F1", "Fire", 60, 1.0));
        m.addUnit(new SearchDrone("D1", "Drone", 80));

        Incident medical = new MedicalIncident("I1", "Crash", 20, 5, 2, 1);
        m.addIncident(medical);
        check("lowest dispatch score wins (A2), wrong capabilities ignored",
                m.dispatchBestUnit("I1").getId().equals("A2"));
        check("incident ASSIGNED to A2 and A2 busy",
                medical.getStatus().equals("ASSIGNED") && !m.findUnit("A2").isAvailable());

        Incident second = new MedicalIncident("I2", "Crash 2", 20, 5, 2, 1);
        m.addIncident(second);
        check("busy unit skipped: next dispatch picks A1",
                m.dispatchBestUnit("I2").getId().equals("A1"));

        Incident third = new MedicalIncident("I3", "Crash 3", 20, 5, 2, 1);
        m.addIncident(third);
        boolean none = false;
        try {
            m.dispatchBestUnit("I3");
        } catch (NoSuitableUnitException e) {
            none = true;
        }
        check("no free capable unit: NoSuitableUnitException, incident stays OPEN",
                none && third.getStatus().equals("OPEN"));

        DispatchManager t = new DispatchManager();
        t.addUnit(amb("U07", 60));
        t.addUnit(amb("U04", 60));
        t.addUnit(amb("U05", 60));
        t.addIncident(new MedicalIncident("T1", "Tie", 10, 3, 1, 0));
        check("tie broken by lexicographically smaller ID (U04)",
                t.dispatchBestUnit("T1").getId().equals("U04"));

        DispatchManager r = new DispatchManager();
        r.addUnit(new FireEngine("F1", "Fire", 60, 1.0));
        r.addIncident(new FireIncident("I1", "Huge", 10, 5, 30000, false));
        boolean rejected = false;
        try {
            r.dispatchBestUnit("I1");
        } catch (NoSuitableUnitException e) {
            rejected = true;
        }
        check("insufficient water rejects the fire engine", rejected);

        DispatchManager x = new DispatchManager();
        FireEngine f = new FireEngine("F1", "Fire", 60, 1.0);
        x.addUnit(f);
        x.addIncident(new FireIncident("I1", "Warehouse", 20, 3, 100, false));
        x.dispatchBestUnit("I1");
        x.resolveIncident("I1");
        check("resolve: water (920 L) and round-trip fuel (8 L) consumed",
                near(f.getWaterLevel(), 2080) && near(f.getFuelLevel(), 142));
        check("resolve: unit free, counter 1, incident RESOLVED",
                f.isAvailable() && f.getCompletedIncidents() == 1
                        && x.findIncident("I1").getStatus().equals("RESOLVED"));
        x.addIncident(new FireIncident("I2", "Another", 5, 2, 10, false));
        check("redispatch of the returned unit works",
                x.dispatchBestUnit("I2").getId().equals("F1"));

        Incident general = new Incident("G", "General", 10, 3);
        boolean all = true;
        ResponseUnit[] types = {amb("A", 60), new FireEngine("F", "f", 60, 1),
                new RepairVan("R", "r", 60, 1), new SearchDrone("D", "d", 60),
                new EvacuationBus("E", "e", 60, 1)};
        for (ResponseUnit u : types) {
            all = all && u.canHandle(general) && u.hasResourcesFor(general);
        }
        check("GENERAL incident can be handled by every unit type", all);

        boolean negative = true;
        for (ResponseUnit u : types) {
            try {
                u.move(-1);
                negative = false;
            } catch (InvalidOperationException e) {
            }
        }
        check("polymorphic move(-1) rejected with InvalidOperationException on all types",
                negative);
    }

    private static void test9SaveAndLoad() {
        System.out.println("\nTEST 9 - Save and Load");

        DispatchManager m1 = new DispatchManager();
        m1.addUnit(new Ambulance("U01", "Central Ambulance", 110, 1.2));
        FireEngine fe = new FireEngine("U02", "Fire Engine, East", 60, 1.1);
        m1.addUnit(fe);
        m1.addUnit(new RepairVan("U03", "Repair Van", 55, 1.0));
        SearchDrone dr = new SearchDrone("U04", "Search Drone", 80);
        m1.addUnit(dr);
        EvacuationBus bus = new EvacuationBus("U05", "Evacuation Bus", 50, 1.3);
        m1.addUnit(bus);

        m1.addIncident(new MedicalIncident("I01", "Road accident", 12.5, 4, 2, 1));
        m1.addIncident(new FireIncident("I02", "Chemical fire, warehouse", 22.0, 5, 400, true));
        m1.addIncident(new InfrastructureIncident("I03", "Power failure", 8, 3, 1200, true));
        m1.addIncident(new SearchIncident("I04", "Missing hikers", 15, 3, 3, 10));
        m1.addIncident(new EvacuationIncident("I05", "Flood evacuation", 18, 4, 30, true));
        m1.addIncident(new Incident("I06", "General request", 3, 1));

        m1.dispatchBestUnit("I01");
        m1.resolveIncident("I01");
        m1.dispatchBestUnit("I02");
        m1.dispatchBestUnit("I04");
        m1.dispatchBestUnit("I05");

        m1.saveState("sample");

        DispatchManager m2 = new DispatchManager();
        m2.loadState("sample");

        check("5 units and 6 incidents reconstructed",
                m2.getUnitCount() == 5 && m2.getIncidentCount() == 6);

        ResponseUnit u1 = m2.findUnit("U01");
        FireEngine fe2 = (FireEngine) m2.findUnit("U02");
        SearchDrone dr2 = (SearchDrone) m2.findUnit("U04");
        EvacuationBus bus2 = (EvacuationBus) m2.findUnit("U05");

        check("correct subclasses restored into the HashMap",
                u1 instanceof Ambulance && m2.findUnit("U03") instanceof RepairVan
                        && fe2 != null && dr2 != null && bus2 != null);
        check("name containing a comma restored", fe2.getName().equals("Fire Engine, East"));
        check("fuel, water and battery levels restored",
                near(fe2.getFuelLevel(), fe.getFuelLevel())
                        && near(fe2.getWaterLevel(), fe.getWaterLevel())
                        && near(dr2.getBatteryLevel(), dr.getBatteryLevel())
                        && near(bus2.getFuelLevel(), bus.getFuelLevel()));
        check("busy flag and assignment restored",
                !fe2.isAvailable() && "I02".equals(fe2.getAssignedIncidentId()));
        check("completed count, distance and traffic factor restored",
                u1.getCompletedIncidents() == 1
                        && near(u1.getTotalDistanceTravelled(),
                        m1.findUnit("U01").getTotalDistanceTravelled())
                        && near(bus2.getTrafficFactor(), 1.3));
        check("incident subclasses restored",
                m2.findIncident("I01") instanceof MedicalIncident
                        && m2.findIncident("I02") instanceof FireIncident
                        && m2.findIncident("I03") instanceof InfrastructureIncident
                        && m2.findIncident("I04") instanceof SearchIncident
                        && m2.findIncident("I05") instanceof EvacuationIncident
                        && m2.findIncident("I06") != null);
        check("incident statuses, assignments and descriptions restored",
                m2.findIncident("I01").getStatus().equals("RESOLVED")
                        && m2.findIncident("I02").getStatus().equals("ASSIGNED")
                        && "U02".equals(m2.findIncident("I02").getAssignedUnitId())
                        && m2.findIncident("I03").getStatus().equals("OPEN")
                        && m2.findIncident("I02").getDescription().equals("Chemical fire, warehouse"));
        check("subtype-specific data restored (priority weights equal)",
                near(m2.findIncident("I05").getPriorityWeight(),
                        m1.findIncident("I05").getPriorityWeight())
                        && near(m2.findIncident("I03").getWorkload(),
                        m1.findIncident("I03").getWorkload()));
        check("sorted views identical before and after reload",
                ids(m1.getUnitsSortedByDistance()).equals(ids(m2.getUnitsSortedByDistance()))
                        && incidentIds(m1.getIncidentsSortedByPriority())
                        .equals(incidentIds(m2.getIncidentsSortedByPriority())));
        check("distinct capabilities identical after reload",
                m1.getDistinctCapabilities().equals(m2.getDistinctCapabilities()));

        m2.resolveIncident("I02");
        check("loaded state fully usable (resolve works)",
                m2.findIncident("I02").getStatus().equals("RESOLVED"));
    }

    private static void test10Extension() {
        System.out.println("\nTEST 10 - Assignment 1 Extension (Large-Scale Evacuation)");

        DispatchManager m = new DispatchManager();
        EvacuationBus bus1 = new EvacuationBus("EB1", "Bus 1", 50, 1.2);
        EvacuationBus bus2 = new EvacuationBus("EB2", "Bus 2", 70, 1.0);
        m.addUnit(bus1);
        m.addUnit(bus2);
        m.addUnit(amb("A1", 60));

        check("stored and found by ID", m.findUnit("EB1") == bus1);
        check("EVACUATION capability in the set",
                m.getDistinctCapabilities().contains("EVACUATION"));

        Incident e1 = new EvacuationIncident("E1", "Stadium", 20, 5, 30, true);
        Incident e2 = new EvacuationIncident("E2", "District", 20, 5, 50, true);
        Incident e3 = new EvacuationIncident("E3", "Street", 5, 2, 10, false);
        m.addIncident(e1);
        m.addIncident(e2);
        m.addIncident(e3);

        check("incident sorting by priority: E2 (41.0), E1 (40.6), E3 (10.2)",
                incidentIds(m.getIncidentsSortedByPriority()).equals("E2 E1 E3"));

        check("successful dispatch: faster bus EB2 chosen for 30 people",
                m.dispatchBestUnit("E1").getId().equals("EB2"));

        boolean none = false;
        try {
            m.dispatchBestUnit("E2");
        } catch (NoSuitableUnitException e) {
            none = true;
        }
        check("unsuccessful dispatch: 50 people exceed capacity 40", none);

        m.resolveIncident("E1");
        check("bus empty and available after resolution",
                bus2.isAvailable() && bus2.getCurrentPatients() == 0
                        && bus2.getCompletedIncidents() == 1);

        m.saveState("ext_tmp");
        DispatchManager loaded = new DispatchManager();
        loaded.loadState("ext_tmp");
        check("extension survives save/load",
                loaded.findUnit("EB2") instanceof EvacuationBus
                        && loaded.findIncident("E1") instanceof EvacuationIncident
                        && loaded.findIncident("E1").getStatus().equals("RESOLVED"));
        new java.io.File("ext_tmp_units.csv").delete();
        new java.io.File("ext_tmp_incidents.csv").delete();
    }

    private static void write(String name, String content) {
        try (FileWriter w = new FileWriter(name)) {
            w.write(content);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean loadFails(DispatchManager m, String prefix) {
        try {
            m.loadState(prefix);
            return false;
        } catch (InvalidOperationException e) {
            System.out.println("    message: " + e.getMessage());
            return true;
        }
    }

    private static void testLoadingErrors() {
        System.out.println("\nEXTRA - Loading errors (missing, malformed, duplicate, numeric, unknown type)");

        DispatchManager m = new DispatchManager();
        m.addUnit(amb("KEEP", 60));

        String goodUnit = "AMBULANCE,VTAx,QW1i,60.0,0.0,true,,0,1.0,80.0,-1.0,-1.0,-1,0\n";

        check("missing file reported", loadFails(m, "does_not_exist"));

        write("bad1_units.csv", "AMBULANCE,garbage\n");
        write("bad1_incidents.csv", "");
        check("malformed record reported", loadFails(m, "bad1"));

        write("bad2_units.csv", goodUnit + goodUnit);
        write("bad2_incidents.csv", "");
        check("duplicate unit ID reported", loadFails(m, "bad2"));

        write("bad3_units.csv", "AMBULANCE,VTAx,QW1i,fast,0.0,true,,0,1.0,80.0,-1.0,-1.0,-1,0\n");
        write("bad3_incidents.csv", "");
        check("invalid numeric value reported", loadFails(m, "bad3"));

        write("bad4_units.csv", "HOVERCRAFT,VTAx,QW1i,60.0,0.0,true,,0,1.0,80.0,-1.0,-1.0,-1,0\n");
        write("bad4_incidents.csv", "");
        check("unknown unit type reported", loadFails(m, "bad4"));

        write("bad5_units.csv", goodUnit);
        write("bad5_incidents.csv", "VOLCANO,STE=,RGVzYw==,1.0,3,OPEN,\n");
        check("unknown incident type reported", loadFails(m, "bad5"));

        write("bad6_units.csv", goodUnit);
        write("bad6_incidents.csv",
                "GENERAL,STE=,RGVzYw==,1.0,3,OPEN,\nGENERAL,STE=,RGVzYw==,1.0,3,OPEN,\n");
        check("duplicate incident ID reported", loadFails(m, "bad6"));

        check("after every failed load the previous state is untouched",
                m.getUnitCount() == 1 && m.findUnit("KEEP") != null);

        for (int i = 1; i <= 6; i++) {
            new java.io.File("bad" + i + "_units.csv").delete();
            new java.io.File("bad" + i + "_incidents.csv").delete();
        }
    }

    private static void testEncapsulationAndValidation() {
        System.out.println("\nEXTRA - Report, validation, encapsulation");

        DispatchManager m = new DispatchManager();
        m.addUnit(amb("A1", 60));
        m.addUnit(amb("A2", 60));
        m.addUnit(new SearchDrone("D1", "Drone", 80));
        m.addIncident(new MedicalIncident("I1", "a", 10, 4, 1, 0));
        m.addIncident(new MedicalIncident("I2", "b", 10, 2, 1, 0));
        m.addIncident(new FireIncident("I3", "c", 10, 3, 10, false));
        m.dispatchBestUnit("I1");

        String report = m.generateReport();
        System.out.println(report);
        check("report: total/available/busy units",
                report.contains("Total Response Units: 3")
                        && report.contains("Available Response Units: 2")
                        && report.contains("Busy Response Units: 1"));
        check("report: total/open/assigned/resolved incidents",
                report.contains("Total Incidents: 3") && report.contains("OPEN Incidents: 2")
                        && report.contains("ASSIGNED Incidents: 1")
                        && report.contains("RESOLVED Incidents: 0"));
        check("report: distinct capabilities",
                report.contains("[MEDICAL, SEARCH]"));
        check("report: highest-priority OPEN incident is I3 (21 > 17)",
                report.contains("Highest-Priority OPEN Incident: I3"));
        check("report: unit with greatest distance is the dispatched one",
                report.contains("Unit With Greatest Distance Travelled: A1"));

        ArrayList<ResponseUnit> copy = m.getAllUnits();
        copy.clear();
        check("clearing a returned list does not change the manager", m.getUnitCount() == 3);

        boolean bad = false;
        try {
            new Incident("X", "bad", 1, 6);
        } catch (InvalidOperationException e) {
            bad = true;
        }
        check("severity validation still works", bad);
    }
}
