public class DispatchPolicy {

    private double lowFuelThreshold;
    private double lowFuelPenalty;

    private double lowBatteryThreshold;
    private double lowBatteryPenalty;

    private double lowWaterThreshold;
    private double lowWaterPenalty;

    private double lowSupplyThreshold;
    private double lowSupplyPenalty;

    public DispatchPolicy() {

        lowFuelThreshold = 0.25;
        lowFuelPenalty = 12.0;

        lowBatteryThreshold = 0.30;
        lowBatteryPenalty = 15.0;

        lowWaterThreshold = 0.40;
        lowWaterPenalty = 20.0;

        lowSupplyThreshold = 0.25;
        lowSupplyPenalty = 10.0;
    }

    public double getLowFuelThreshold() {
        return lowFuelThreshold;
    }

    public double getLowFuelPenalty() {
        return lowFuelPenalty;
    }

    public double getLowBatteryThreshold() {
        return lowBatteryThreshold;
    }

    public double getLowBatteryPenalty() {
        return lowBatteryPenalty;
    }

    public double getLowWaterThreshold() {
        return lowWaterThreshold;
    }

    public double getLowWaterPenalty() {
        return lowWaterPenalty;
    }

    public double getLowSupplyThreshold() {
        return lowSupplyThreshold;
    }

    public double getLowSupplyPenalty() {
        return lowSupplyPenalty;
    }

    public void setLowFuelThreshold(double threshold) {
        if (threshold < 0 || threshold > 1) {
            throw new InvalidOperationException(
                    "Threshold must be between 0 and 1.");
        }

        lowFuelThreshold = threshold;
    }

    public void setLowFuelPenalty(double penalty) {
        if (penalty < 0) {
            throw new InvalidOperationException(
                    "Penalty cannot be negative.");
        }

        lowFuelPenalty = penalty;
    }

    public void setLowBatteryThreshold(double threshold) {
        if (threshold < 0 || threshold > 1) {
            throw new InvalidOperationException(
                    "Threshold must be between 0 and 1.");
        }

        lowBatteryThreshold = threshold;
    }

    public void setLowBatteryPenalty(double penalty) {
        if (penalty < 0) {
            throw new InvalidOperationException(
                    "Penalty cannot be negative.");
        }

        lowBatteryPenalty = penalty;
    }

    public void setLowWaterThreshold(double threshold) {
        if (threshold < 0 || threshold > 1) {
            throw new InvalidOperationException(
                    "Threshold must be between 0 and 1.");
        }

        lowWaterThreshold = threshold;
    }

    public void setLowWaterPenalty(double penalty) {
        if (penalty < 0) {
            throw new InvalidOperationException(
                    "Penalty cannot be negative.");
        }

        lowWaterPenalty = penalty;
    }

    public void setLowSupplyThreshold(double threshold) {
        if (threshold < 0 || threshold > 1) {
            throw new InvalidOperationException(
                    "Threshold must be between 0 and 1.");
        }

        lowSupplyThreshold = threshold;
    }

    public void setLowSupplyPenalty(double penalty) {
        if (penalty < 0) {
            throw new InvalidOperationException(
                    "Penalty cannot be negative.");
        }

        lowSupplyPenalty = penalty;
    }
}
