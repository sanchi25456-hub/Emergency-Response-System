public class Incident {
    private String id;
    private String description;
    private double distanceFromBase;
    private int severity;
    private String status;
    private String assignedUnitId;

    public Incident(String id, String description, double distanceFromBase, int severity){
        if (id==null || id.trim().isEmpty()){
            throw new InvalidOperationException("Incident ID cannot be null or empty.");
        }

        if (description == null || description.trim().isEmpty()){
            throw new InvalidOperationException("Description cannot be null or empty.");
        }

        if (distanceFromBase <0){
            throw new InvalidOperationException("Distance from base cannot be negative.");
        }

        if (severity <1 || severity > 5){
            throw new InvalidOperationException("Severity must be between 1 and 5.");
        }

        this.id = id;
        this.description = description;
        this.distanceFromBase = distanceFromBase;
        this.severity = severity;

        this.status = "OPEN";
        this.assignedUnitId = null;
    }

    public String getTypeCode(){
        return "GENERAL";
    }

    public String getExtraRecordFields(){
        return "";
    }

    public String getRequiredCapability(){
        return "GENERAL";
    }

    public double getPriorityWeight(){
        return severity*5.0;
    }

    public double getWorkload(){
        return severity;
    }

    public void assignUnit(String unitId){
        if (status.equals("RESOLVED")){
            throw new InvalidOperationException("A resolved incident cannot be assigned again.");
        }

        if (unitId == null || unitId.trim().isEmpty()){
            throw new InvalidOperationException("Unit ID cannot be null or empty.");
        }

        assignedUnitId = unitId;
        status = "ASSIGNED";
    }

    public void resolveIncident(){
        if (!status.equals("ASSIGNED")){
            throw new InvalidOperationException("Only an assigned incident can be resolved.");
        }
        status = "RESOLVED";
    }

    public String getId(){
        return id;
    }

    public String getDescription(){
        return description;
    }
    public double getDistanceFromBase() {
        return distanceFromBase;
    }

    public int getSeverity() {
        return severity;
    }

    public String getStatus() {
        return status;
    }

    public String getAssignedUnitId() {
        return assignedUnitId;
    }
    public void displayInfo() {

        System.out.println("Incident ID: " + id);
        System.out.println("Description: " + description);
        System.out.println(
                "Distance From Base: " + distanceFromBase + " km");
        System.out.println("Severity: " + severity);
        System.out.println("Status: " + status);
        System.out.println("Assigned Unit: " + assignedUnitId);
        System.out.println(
                "Required Capability: " + getRequiredCapability());
        System.out.println(
                "Priority Weight: " + getPriorityWeight());
        System.out.println(
                "Workload: " + getWorkload());
    }

    void restoreState(
            String status,
            String assignedUnitId) {

        this.status = status;
        this.assignedUnitId = assignedUnitId;
    }
}