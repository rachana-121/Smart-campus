package com.campus.smartcampus.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("LAB_EQUIPMENT")
public class LabEquipment extends CampusResource {

    public LabEquipment() {}

    public LabEquipment(String name, String location, int capacity, String description) {
        super(name, location, capacity, description);
    }

    @Override
    public int getMaxBookingHours() { return 24; }

    @Override
    public boolean requiresAdminApproval() { return true; }

    @Override
    public String getResourceType() { return "LAB_EQUIPMENT"; }
}