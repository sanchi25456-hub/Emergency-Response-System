public class EvacuationBus extends GroundResponseUnit
        implements FuelPowered, PatientCarrier {

    private double fuelLevel;
    private final double fuelCapacity = 200.0;
    private final double fuelEfficiency = 6.0;

    private final int patientCapacity = 40;
    private int currentPatients;

    public EvacuationBus(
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
        return "EVACUATION_BUS";
    }

    @Override
    public String getCapability() {
        return "EVACUATION";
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

        double requiredFuel =
                distance / fuelEfficiency;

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

        double requiredFuel =
                distance / fuelEfficiency;

        return fuelLevel >= requiredFuel;
    }

    @Override
    public void boardPatients(int number) {

        if (number < 0) {
            throw new InvalidOperationException(
                    "Passenger count cannot be negative.");
        }

        if (currentPatients + number > patientCapacity) {
            throw new InsufficientResourceException(
                    "Passenger capacity exceeded.");
        }

        currentPatients += number;
    }

    @Override
    public void releasePatients(int number) {

        if (number < 0) {
            throw new InvalidOperationException(
                    "Passenger count cannot be negative.");
        }

        if (number > currentPatients) {
            throw new InvalidOperationException(
                    "Cannot release more passengers than currently onboard.");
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
            return "Insufficient passenger capacity";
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
                super.calculateDispatchScore(
                        incident,
                        policy);

        score += 2.0 * currentPatients;

        if (fuelLevel <
                fuelCapacity * policy.getLowFuelThreshold()) {

            score += policy.getLowFuelPenalty();
        }

        return score;
    }

    @Override
    public void performIncidentWork(Incident incident) {

        int people = (int) incident.getWorkload();

        boardPatients(people);
        releasePatients(people);
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Capability: " + getCapability());
        System.out.println("Traffic Factor: " + getTrafficFactor());
        System.out.println("Fuel: " + fuelLevel + " / " + fuelCapacity);
        System.out.println("Passengers: " + currentPatients + " / " + patientCapacity);
    }

    void restoreResourceState(
            double fuelLevel,
            int currentPatients) {

        this.fuelLevel = fuelLevel;
        this.currentPatients = currentPatients;
    }
}