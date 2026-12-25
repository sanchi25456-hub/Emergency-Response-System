public class EvacuationIncident extends Incident {

    private int peopleToEvacuate;
    private boolean highRisk;

    public EvacuationIncident(
            String id,
            String description,
            double distanceFromBase,
            int severity,
            int peopleToEvacuate,
            boolean highRisk) {

        super(id, description, distanceFromBase, severity);

        if (peopleToEvacuate < 0) {
            throw new InvalidOperationException(
                    "People to evacuate cannot be negative.");
        }

        this.peopleToEvacuate = peopleToEvacuate;
        this.highRisk = highRisk;
    }

    @Override
    public String getTypeCode() {
        return "EVACUATION";
    }

    @Override
    public String getExtraRecordFields() {
        return peopleToEvacuate + "," + highRisk;
    }

    @Override
    public String getRequiredCapability() {
        return "EVACUATION";
    }

    @Override
    public double getPriorityWeight() {

        double weight =
                5.0 * getSeverity()
                        + peopleToEvacuate / 50.0;

        if (highRisk) {
            weight += 15.0;
        }

        return weight;
    }

    @Override
    public double getWorkload() {
        return peopleToEvacuate;
    }

    public int getPeopleToEvacuate() {
        return peopleToEvacuate;
    }

    public boolean isHighRisk() {
        return highRisk;
    }

    @Override
    public void displayInfo() {

        super.displayInfo();

        System.out.println(
                "People To Evacuate: "
                        + peopleToEvacuate);

        System.out.println(
                "High Risk: " + highRisk);
    }
}