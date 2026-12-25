public class RepairVan extends GroundResponseUnit
        implements FuelPowered, SupplyCarrier {

    private double fuelLevel;
    private final double fuelCapacity = 100.0;
    private final double fuelEfficiency = 10.0;

    private int supplyLevel;
    private final int supplyCapacity = 30;

    public RepairVan(
            String id,
            String name,
            double maxSpeed,
            double trafficFactor) {

        super(id, name, maxSpeed, trafficFactor);

        fuelLevel = fuelCapacity;
        supplyLevel = supplyCapacity;
    }

    @Override
    public String getTypeCode() {
        return "REPAIR_VAN";
    }

    @Override
    public String getCapability() {
        return "REPAIR";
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
    public void loadSupplies(int number) {

        if (number <= 0) {
            throw new InvalidOperationException(
                    "Supply amount must be positive.");
        }

        if (supplyLevel + number > supplyCapacity) {
            throw new InvalidOperationException(
                    "Supplies cannot exceed supply capacity.");
        }

        supplyLevel += number;
    }

    @Override
    public void useSupplies(int number) {

        if (number < 0) {
            throw new InvalidOperationException(
                    "Supply amount cannot be negative.");
        }

        if (number > supplyLevel) {
            throw new InsufficientResourceException(
                    "Insufficient supplies.");
        }

        supplyLevel -= number;
    }

    @Override
    public int getSupplyLevel() {
        return supplyLevel;
    }

    @Override
    public int getSupplyCapacity() {
        return supplyCapacity;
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

        if (supplyLevel < incident.getWorkload()) {
            return "Insufficient supplies";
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

        if (supplyLevel <
                supplyCapacity * policy.getLowSupplyThreshold()) {

            score += policy.getLowSupplyPenalty();
        }

        return score;
    }

    @Override
    public void performIncidentWork(Incident incident) {
        int requiredSupplies = (int) incident.getWorkload();
        useSupplies(requiredSupplies);
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Capability: " + getCapability());
        System.out.println("Traffic Factor: " + getTrafficFactor());
        System.out.println("Fuel: " + fuelLevel + " / " + fuelCapacity);
        System.out.println("Supplies: " + supplyLevel + " / " + supplyCapacity);
    }

    void restoreResourceState(
            double fuelLevel,
            int supplyLevel) {

        this.fuelLevel = fuelLevel;
        this.supplyLevel = supplyLevel;
    }
}