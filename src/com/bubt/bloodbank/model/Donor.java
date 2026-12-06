package com.bubt.bloodbank.model;

public class Donor {
    private int donorId;
    private String name;
    private int age;
    private String gender;
    private String bloodGroup;
    private String phone;
    private String address;
    private String lastDonationDate;

    // Constructor for registering a new donor (before database ID generation)
    public Donor(String name, int age, String gender, String bloodGroup,
                 String phone, String address, String lastDonationDate) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
        this.address = address;
        this.lastDonationDate = lastDonationDate;
    }

    // Constructor for loading an existing donor (e.g., from a database)
    public Donor(int donorId, String name, int age, String gender,
                 String bloodGroup, String phone, String address,
                 String lastDonationDate) {
        this.donorId = donorId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
        this.address = address;
        this.lastDonationDate = lastDonationDate;
    }

    // Getters
    public int getDonorId() {
        return donorId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getLastDonationDate() {
        return lastDonationDate;
    }

    // Setters
    public void setDonorId(int donorId) {
        this.donorId = donorId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setLastDonationDate(String lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }

    @Override
    public String toString() {
        return "Donor{" +
                "donorId=" + donorId +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", gender='" + gender + '\'' +
                ", bloodGroup='" + bloodGroup + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", lastDonationDate='" + lastDonationDate + '\'' +
                '}';
    }
}