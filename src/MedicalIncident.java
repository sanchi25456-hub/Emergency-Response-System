public class MedicalIncident extends Incident {

    private int patientCount;
    private int criticalPatients;

    public MedicalIncident(
            String id,
            String description,
            double distanceFromBase,
            int severity,
            int patientCount,
            int criticalPatients) {

        super(id, description, distanceFromBase, severity);

        if (patientCount < 0) {
            throw new InvalidOperationException(
                    "Patient count cannot be negative.");
        }

        if (criticalPatients < 0) {
            throw new InvalidOperationException(
                    "Critical patient count cannot be negative.");
        }

        if (criticalPatients > patientCount) {
            throw new InvalidOperationException(
                    "Critical patients cannot exceed total patients.");
        }

        this.patientCount = patientCount;
        this.criticalPatients = criticalPatients;
    }

    @Override
    public String getTypeCode() {
        return "MEDICAL";
    }

    @Override
    public String getExtraRecordFields() {
        return patientCount + "," + criticalPatients;
    }

    @Override
    public String getRequiredCapability() {
        return "MEDICAL";
    }

    @Override
    public double getPriorityWeight() {
        return 6.0 * getSeverity()
                + 3.0 * criticalPatients;
    }

    @Override
    public double getWorkload() {
        return patientCount;
    }

    public int getPatientCount() {
        return patientCount;
    }

    public int getCriticalPatients() {
        return criticalPatients;
    }

    @Override
    public void displayInfo() {

        super.displayInfo();

        System.out.println(
                "Patient Count: " + patientCount);
        System.out.println(
                "Critical Patients: " + criticalPatients);
    }
}