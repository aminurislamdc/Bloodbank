package com.bubt.bloodbank.model;

public class Donation {
    private int donationId;
    private int donorId;
    private String donationDate;
    private String bloodGroup;
    private int quantity;

    public Donation(int donorId, String donationDate,
                    String bloodGroup, int quantity) {
        this.donorId = donorId;
        this.donationDate = donationDate;
        this.bloodGroup = bloodGroup;
        this.quantity = quantity;
    }

    public Donation(int donationId, int donorId, String donationDate,
                    String bloodGroup, int quantity) {
        this.donationId = donationId;
        this.donorId = donorId;
        this.donationDate = donationDate;
        this.bloodGroup = bloodGroup;
        this.quantity = quantity;
    }

    public int getDonationId() {
        return donationId;
    }

    public int getDonorId() {
        return donorId;
    }

    public String getDonationDate() {
        return donationDate;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setDonationId(int donationId) {
        this.donationId = donationId;
    }

    public void setDonorId(int donorId) {
        this.donorId = donorId;
    }

    public void setDonationDate(String donationDate) {
        this.donationDate = donationDate;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "Donation{" +
                "donationId=" + donationId +
                ", donorId=" + donorId +
                ", donationDate='" + donationDate + '\'' +
                ", bloodGroup='" + bloodGroup + '\'' +
                ", quantity=" + quantity +
                '}';
    }
}
