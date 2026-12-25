public class FireEngine extends GroundResponseUnit
        implements FuelPowered, WaterCarrier {

    private double fuelLevel;
    private final double fuelCapacity = 150.0;
    private final double fuelEfficiency = 5.0;

    private double waterLevel;
    private final double waterCapacity = 3000.0;

    public FireEngine(
            String id,
            String name,
            double maxSpeed,
            double trafficFactor) {

        super(id, name, maxSpeed, trafficFactor);

        fuelLevel = fuelCapacity;
        waterLevel = waterCapacity;
    }

    @Override
    public String getTypeCode() {
        return "FIRE_ENGINE";
    }

    @Override
    public String getCapability() {
        return "FIRE";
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
    public void refillWater(double amount) {

        if (amount <= 0) {
            throw new InvalidOperationException(
                    "Water amount must be positive.");
        }

        if (waterLevel + amount > waterCapacity) {
            throw new InvalidOperationException(
                    "Water cannot exceed water capacity.");
        }

        waterLevel += amount;
    }

    @Override
    public void useWater(double amount) {

        if (amount < 0) {
            throw new InvalidOperationException(
                    "Water amount cannot be negative.");
        }

        if (amount > waterLevel) {
            throw new InsufficientResourceException(
                    "Insufficient water.");
        }

        waterLevel -= amount;
    }

    @Override
    public double getWaterLevel() {
        return waterLevel;
    }

    @Override
    public double getWaterCapacity() {
        return waterCapacity;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {

        return getResourceShortfallReason(incident) == null;
    }

    @Override
    public String getResourceShortfallReason(Incident incident) {

        if (!hasFuelFor(incident.getDistanceFromBase() * 2)) {
            return "Insufficient fuel";
        }

        if (waterLevel < incident.getWorkload()) {
            return "Insufficient water";
        }

        return null;
    }

    @Override
    public double calculateDispatchScore(
            Incident incident,
            DispatchPolicy policy) {

        double score =
                super.calculateDispatchScore(incident, policy);

        if (fuelLevel <
                fuelCapacity * policy.getLowFuelThreshold()) {

            score += policy.getLowFuelPenalty();
        }

        if (waterLevel <
                waterCapacity * policy.getLowWaterThreshold()) {

            score += policy.getLowWaterPenalty();
        }

        return score;
    }

    @Override
    public void performIncidentWork(Incident incident) {
        useWater(incident.getWorkload());
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Capability: " + getCapability());
        System.out.println("Traffic Factor: " + getTrafficFactor());
        System.out.println("Fuel: " + fuelLevel + " / " + fuelCapacity);
        System.out.println("Water: " + waterLevel + " / " + waterCapacity);
    }

    void restoreResourceState(
            double fuelLevel,
            double waterLevel) {

        this.fuelLevel = fuelLevel;
        this.waterLevel = waterLevel;
    }
}