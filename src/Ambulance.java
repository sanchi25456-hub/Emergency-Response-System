public class Ambulance extends GroundResponseUnit
        implements FuelPowered, PatientCarrier {

    private double fuelLevel;
    private final double fuelCapacity = 80.0;
    private final double fuelEfficiency = 12.0;

    private final int patientCapacity = 4;
    private int currentPatients;

    public Ambulance(
            String id,
            String name,
            double maxSpeed,
            double trafficFactor) {

        super(id, name, maxSpeed, trafficFactor);

        fuelLevel = fuelCapacity;
        currentPatients = 0;
    }

    @Override
    public String getTypeCode() {
        return "AMBULANCE";
    }

    @Override
    public String getCapability() {
        return "MEDICAL";
    }

    @Override
    public void move(double distance) {

        if (distance < 0) {
            throw new InvalidOperationException(
                    "Distance cannot be negative.");
        }

        if (!hasFuelFor(distance)) {
            throw new InsufficientResourceException(
                    "Insufficient fuel for movement.");
        }

        consumeFuel(distance);

        super.move(distance);
    }

    @Override
    public void refuel(double amount) {

        if (amount <= 0) {
            throw new InvalidOperationException(
                    "Refuelling amount must be positive.");
        }

        if (fuelLevel + amount > fuelCapacity) {
            throw new InvalidOperationException(
                    "Fuel cannot exceed fuel capacity.");
        }

        fuelLevel += amount;
    }

    @Override
    public double getFuelLevel() {
        return fuelLevel;
    }

    @Override
    public double getFuelCapacity() {
        return fuelCapacity;
    }

    @Override
    public double consumeFuel(double distance) {

        if (distance < 0) {
            throw new InvalidOperationException(
                    "Distance cannot be negative.");
        }

        double requiredFuel = distance / fuelEfficiency;

        if (requiredFuel > fuelLevel) {
            throw new InsufficientResourceException(
                    "Insufficient fuel.");
        }

        fuelLevel -= requiredFuel;

        return requiredFuel;
    }

    @Override
    public boolean hasFuelFor(double distance) {

        if (distance < 0) {
            return false;
        }

        double requiredFuel = distance / fuelEfficiency;

        return fuelLevel >= requiredFuel;
    }

    @Override
    public void boardPatients(int number) {

        if (number < 0) {
            throw new InvalidOperationException(
                    "Patient count cannot be negative.");
        }

        if (currentPatients + number > patientCapacity) {
            throw new InsufficientResourceException(
                    "Patient capacity exceeded.");
        }

        currentPatients += number;
    }

    @Override
    public void releasePatients(int number) {

        if (number < 0) {
            throw new InvalidOperationException(
                    "Patient count cannot be negative.");
        }

        if (number > currentPatients) {
            throw new InvalidOperationException(
                    "Cannot release more patients than currently onboard.");
        }

        currentPatients -= number;
    }

    @Override
    public int getPatientCapacity() {
        return patientCapacity;
    }

    @Override
    public int getCurrentPatients() {
        return currentPatients;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {

        return getResourceShortfallReason(incident) == null;
    }

    @Override
    public String getResourceShortfallReason(Incident incident) {

        if (patientCapacity - currentPatients
                < incident.getWorkload()) {
            return "Insufficient patient capacity";
        }

        if (!hasFuelFor(incident.getDistanceFromBase() * 2)) {
            return "Insufficient fuel";
        }

        return null;
    }

    @Override
    public double calculateDispatchScore(
            Incident incident,
            DispatchPolicy policy) {

        double score =
                super.calculateDispatchScore(incident, policy);

        score += 3.0 * currentPatients;

        if (fuelLevel <
                fuelCapacity * policy.getLowFuelThreshold()) {

            score += policy.getLowFuelPenalty();
        }

        return score;
    }

    @Override
    public void performIncidentWork(Incident incident) {

        int patients = (int) incident.getWorkload();

        boardPatients(patients);
        releasePatients(patients);
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Capability: " + getCapability());
        System.out.println("Traffic Factor: " + getTrafficFactor());
        System.out.println("Fuel: " + fuelLevel + " / " + fuelCapacity);
        System.out.println("Patients: " + currentPatients + " / " + patientCapacity);
    }

    void restoreResourceState(
            double fuelLevel,
            int currentPatients) {

        this.fuelLevel = fuelLevel;
        this.currentPatients = currentPatients;
    }
}