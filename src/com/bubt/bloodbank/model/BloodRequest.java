package com.bubt.bloodbank.model;

public class BloodRequest {
    private int requestId;
    private String patientName;
    private String bloodGroup;
    private int quantity;
    private String hospitalName;
    private String contactNumber;
    private String status;

    // Constructor for creating a new blood request (default status: Pending)
    public BloodRequest(String patientName, String bloodGroup, int quantity,
                        String hospitalName, String contactNumber) {
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.quantity = quantity;
        this.hospitalName = hospitalName;
        this.contactNumber = contactNumber;
        this.status = "Pending";
    }

    // Constructor for loading an existing blood request (e.g., from a database)
    public BloodRequest(int requestId, String patientName, String bloodGroup,
                        int quantity, String hospitalName,
                        String contactNumber, String status) {
        this.requestId = requestId;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.quantity = quantity;
        this.hospitalName = hospitalName;
        this.contactNumber = contactNumber;
        this.status = status;
    }

    // Getters
    public int getRequestId() {
        return requestId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "BloodRequest{" +
                "requestId=" + requestId +
                ", patientName='" + patientName + '\'' +
                ", bloodGroup='" + bloodGroup + '\'' +
                ", quantity=" + quantity +
                ", hospitalName='" + hospitalName + '\'' +
                ", contactNumber='" + contactNumber + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}