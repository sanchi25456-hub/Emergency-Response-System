public class GroundResponseUnit extends ResponseUnit{
    private double trafficFactor;
    public GroundResponseUnit(String id, String name, double maxSpeed, double trafficFactor) {
        super(id, name, maxSpeed);

        if (trafficFactor<1){
            throw new InvalidOperationException("Traffic factor must be at least 1.");
        }
        this.trafficFactor = trafficFactor;
    }

    @Override
    public double estimateArrivalTime(double distance){
        if (distance<0){
            throw new InvalidOperationException("Distance cannot be negative.");
        }
        return (distance/getMaxSpeed())*trafficFactor;
    }
    @Override
    public void move(double distance){
        if (distance<0){
            throw new InvalidOperationException("Distance cannot be negative.");
        }
        super.move(distance);
        System.out.println("Ground unit travelling by road");
    }

    @Override
    public String getTypeCode(){
        return "GROUND";
    }

    public double getTrafficFactor(){
        return trafficFactor;
    }
}