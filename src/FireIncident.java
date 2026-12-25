public class FireIncident extends Incident {

    private double affectedArea;
    private boolean hazardousMaterial;

    public FireIncident(
            String id,
            String description,
            double distanceFromBase,
            int severity,
            double affectedArea,
            boolean hazardousMaterial) {

        super(id, description, distanceFromBase, severity);

        if (affectedArea < 0) {
            throw new InvalidOperationException(
                    "Affected area cannot be negative.");
        }

        this.affectedArea = affectedArea;
        this.hazardousMaterial = hazardousMaterial;
    }

    @Override
    public String getTypeCode() {
        return "FIRE";
    }

    @Override
    public String getExtraRecordFields() {
        return affectedArea + "," + hazardousMaterial;
    }

    @Override
    public String getRequiredCapability() {
        return "FIRE";
    }

    @Override
    public double getPriorityWeight() {

        double weight = 7.0 * getSeverity();

        if (hazardousMaterial) {
            weight += 15.0;
        }

        return weight;
    }

    @Override
    public double getWorkload() {
        return 300.0 * getSeverity()
                + 0.2 * affectedArea;
    }

    public double getAffectedArea() {
        return affectedArea;
    }

    public boolean hasHazardousMaterial() {
        return hazardousMaterial;
    }

    @Override
    public void displayInfo() {

        super.displayInfo();

        System.out.println(
                "Affected Area: " + affectedArea);
        System.out.println(
                "Hazardous Material: " + hazardousMaterial);
    }
}
