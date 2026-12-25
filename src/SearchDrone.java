public class SearchDrone extends ResponseUnit
        implements BatteryPowered {

    private double batteryLevel;
    private final double batteryCapacity = 100.0;
    private final double travelConsumption = 0.6;

    public SearchDrone(
            String id,
            String name,
            double maxSpeed) {

        super(id, name, maxSpeed);

        batteryLevel = batteryCapacity;
    }

    @Override
    public String getTypeCode() {
        return "SEARCH_DRONE";
    }

    @Override
    public String getCapability() {
        return "SEARCH";
    }

    @Override
    public double estimateArrivalTime(double distance) {

        return super.estimateArrivalTime(distance) * 0.85;
    }

    @Override
    public void move(double distance) {

        if (distance < 0) {
            throw new InvalidOperationException(
                    "Distance cannot be negative.");
        }

        double requiredBattery =
                distance * travelConsumption;

        if (!hasBatteryFor(requiredBattery)) {
            throw new InsufficientResourceException(
                    "Insufficient battery for movement.");
        }

        consumeBattery(requiredBattery);

        super.move(distance);
    }

    @Override
    public void recharge(double amount) {

        if (amount <= 0) {
            throw new InvalidOperationException(
                    "Recharge amount must be positive.");
        }

        if (batteryLevel + amount > batteryCapacity) {
            throw new InvalidOperationException(
                    "Battery cannot exceed battery capacity.");
        }

        batteryLevel += amount;
    }

    @Override
    public double getBatteryLevel() {
        return batteryLevel;
    }

    @Override
    public double getBatteryCapacity() {
        return batteryCapacity;
    }

    @Override
    public double consumeBattery(double amount) {

        if (amount < 0) {
            throw new InvalidOperationException(
                    "Battery amount cannot be negative.");
        }

        if (amount > batteryLevel) {
            throw new InsufficientResourceException(
                    "Insufficient battery.");
        }

        batteryLevel -= amount;

        return amount;
    }

    @Override
    public boolean hasBatteryFor(double amount) {

        if (amount < 0) {
            return false;
        }

        return batteryLevel >= amount;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {

        return getResourceShortfallReason(incident) == null;
    }

    @Override
    public String getResourceShortfallReason(Incident incident) {

        double distance =
                incident.getDistanceFromBase();

        double requiredBattery =
                distance * travelConsumption
                        + incident.getWorkload()
                        + distance * travelConsumption;

        if (!hasBatteryFor(requiredBattery)) {
            return "Insufficient battery";
        }

        return null;
    }

    @Override
    public double calculateDispatchScore(
            Incident incident,
            DispatchPolicy policy) {

        double score =
                super.calculateDispatchScore(incident, policy);

        if (batteryLevel <
                batteryCapacity
                        * policy.getLowBatteryThreshold()) {

            score += policy.getLowBatteryPenalty();
        }

        return score;
    }

    @Override
    public void performIncidentWork(Incident incident) {
        consumeBattery(incident.getWorkload());
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Capability: " + getCapability());
        System.out.println("Battery: " + batteryLevel + " / " + batteryCapacity);
    }

    void restoreResourceState(double batteryLevel) {

        this.batteryLevel = batteryLevel;
    }
}