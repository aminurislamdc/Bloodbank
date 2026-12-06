package com.bubt.bloodbank.model;

public class BloodStock {
    public static final String[] VALID_GROUPS = {
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    };

    private int stockId;
    private String bloodGroup;
    private int quantity;

    // Constructor for loading an existing stock record
    public BloodStock(int stockId, String bloodGroup, int quantity) {
        this.stockId = stockId;
        this.bloodGroup = bloodGroup;
        this.quantity = quantity;
    }

    // Constructor for creating a new stock record (before database ID generation)
    public BloodStock(String bloodGroup, int quantity) {
        this.bloodGroup = bloodGroup;
        this.quantity = quantity;
    }

    // Getters
    public int getStockId() {
        return stockId;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getQuantity() {
        return quantity;
    }

    // Setters
    public void setStockId(int stockId) {
        this.stockId = stockId;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Validation helper
    public static boolean isValidBloodGroup(String bloodGroup) {
        if (bloodGroup == null) {
            return false;
        }
        for (String group : VALID_GROUPS) {
            if (group.equalsIgnoreCase(bloodGroup.trim())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return "BloodStock{" +
                "stockId=" + stockId +
                ", bloodGroup='" + bloodGroup + '\'' +
                ", quantity=" + quantity +
                '}';
    }
}