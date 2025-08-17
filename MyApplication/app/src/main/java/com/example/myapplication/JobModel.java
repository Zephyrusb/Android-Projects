package com.example.myapplication;

public class JobModel {
    private String jobId;
    private String truckType;
    private String wheels;
    private String brand;
    private String from;
    private String to;
    private String jobNature;
    private String salary;
    private String ownerId;

    public JobModel() {
        // Default constructor required for Firebase
    }

    public JobModel(String jobId, String truckType, String wheels, String brand,
                    String from, String to, String jobNature, String salary, String ownerId) {
        this.jobId = jobId;
        this.truckType = truckType;
        this.wheels = wheels;
        this.brand = brand;
        this.from = from;
        this.to = to;
        this.jobNature = jobNature;
        this.salary = salary;
        this.ownerId = ownerId;
    }

    // Getters and Setters (optional if needed by Firebase)
    public String getJobId() { return jobId; }
    public String getTruckType() { return truckType; }
    public String getWheels() { return wheels; }
    public String getBrand() { return brand; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getJobNature() { return jobNature; }
    public String getSalary() { return salary; }
    public String getOwnerId() {
        return ownerId;
    }
}
