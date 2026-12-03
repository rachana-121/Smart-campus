package com.campus.smartcampus.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("COMPUTER_LAB")
public class ComputerLab extends CampusResource {

    public ComputerLab() {}

    public ComputerLab(String name, String location, int capacity, String description) {
        super(name, location, capacity, description);
    }

    @Override
    public int getMaxBookingHours() { return 2; }

    @Override
    public boolean requiresAdminApproval() { return false; }

    @Override
    public String getResourceType() { return "COMPUTER_LAB"; }
}
