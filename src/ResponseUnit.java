public class ResponseUnit {
    private String id;
    private String name;
    private double maxSpeed;
    private double totalDistanceTravelled;
    private boolean available;
    private String assignedIncidentId;
    private int completedIncidents;



    public ResponseUnit(String id, String name, double maxSpeed) {
        if (id==null || id.trim().isEmpty()){
            throw new InvalidOperationException("ID cannot be null or empty.");
        }

        if (name==null || name.trim().isEmpty()){
            throw new InvalidOperationException("Name cannot be null or empty.");
        }

        if (maxSpeed<=0){
            throw new InvalidOperationException("Maximum speed must be greater than zero.");
        }

        this.id = id;
        this.name = name;
        this.maxSpeed = maxSpeed;

        this.totalDistanceTravelled = 0;
        this.available = true;
        this.assignedIncidentId = null;
        this.completedIncidents = 0;
    }

    public void move(double distance){
        if (distance <0){
            throw new InvalidOperationException("Distance cannot be negative.");
        }
        totalDistanceTravelled +=distance;
        System.out.println("Unit "+ id+ " travelling "+distance+" km.");
    }
    public double estimateArrivalTime(double distance){
        if (distance<0){
            throw new InvalidOperationException("Distance cannot be negative.");
        }

        return distance/maxSpeed;
    }
    public String getTypeCode(){
        return "RESPONSE";
    }

    public String getCapability(){
        return "GENERAL";
    }

    public boolean canHandle(Incident incident){
        if (incident == null){
            return false;
        }
        if (incident.getRequiredCapability().equals("GENERAL")){
            return true;
        }

        return getCapability().equals(incident.getRequiredCapability());
    }

    public boolean hasResourcesFor(Incident incident){
        return true;
    }

    public String getResourceShortfallReason(Incident incident){
        return "Insufficient resources";
    }

    public double calculateDispatchScore(Incident incident, DispatchPolicy policy){
        double arrivalTimeInMinutes= estimateArrivalTime(incident.getDistanceFromBase())*60;

        return arrivalTimeInMinutes - incident.getPriorityWeight();
    }

    public void assignIncident(String incidentId){
        if (!available){
            throw new InvalidOperationException("Unit is already assigned to an incident.");
        }
        if (incidentId == null || incidentId.trim().isEmpty()){
            throw new InvalidOperationException("Incident ID cannot be null or empty.");
        }

        assignedIncidentId = incidentId;
        available = false;
    }

    public void releaseIncident(){
        assignedIncidentId = null;
        available = true;
    }

    public boolean isAvailable(){
        return available;
    }

    public String getAssignedIncidentId(){
        return assignedIncidentId;
    }
    public void incrementCompletedIncidents(){
        completedIncidents++;
    }
    public int getCompletedIncidents(){
        return completedIncidents;
    }
    public String getId(){
        return id;
    }
    public String getName(){
        return name;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getTotalDistanceTravelled(){
        return totalDistanceTravelled;
    }

    public void performIncidentWork(Incident incident){
    }

    public void displayInfo(){
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Max Speed: " + maxSpeed + " km/h");
        System.out.println("Total Distance Travelled: "+ totalDistanceTravelled + "km");
        System.out.println("Available: " + available);
        System.out.println("Assigned Incident: " + assignedIncidentId);
        System.out.println("Completed Incidents: "+ completedIncidents);
    }

    void restoreState(
            double totalDistanceTravelled,
            boolean available,
            String assignedIncidentId,
            int completedIncidents) {

        this.totalDistanceTravelled = totalDistanceTravelled;
        this.available = available;
        this.assignedIncidentId = assignedIncidentId;
        this.completedIncidents = completedIncidents;
    }
}