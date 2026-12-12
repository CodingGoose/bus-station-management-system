package com.example.bus_station_management_system.filter;

import com.example.bus_station_management_system.model.Bus;

/** Filter for the bus list. Number ranges: either bound may be left empty. */
public class BusFilter extends BaseFilter {

    /** Part of the registration number. */
    private String registration;
    private Bus.BusStatus status;
    private Integer minCapacity;
    private Integer maxCapacity;

    public String getRegistration() { return registration; }
    public void setRegistration(String registration) { this.registration = registration; }

    public Bus.BusStatus getStatus() { return status; }
    public void setStatus(Bus.BusStatus status) { this.status = status; }

    public Integer getMinCapacity() { return minCapacity; }
    public void setMinCapacity(Integer minCapacity) { this.minCapacity = minCapacity; }

    public Integer getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(Integer maxCapacity) { this.maxCapacity = maxCapacity; }
}
