package com.example.bus_station_management_system.filter;

/** Filter for the driver list. Number ranges: either bound may be left empty. */
public class DriverFilter extends BaseFilter {

    /** Part of the driver's name. */
    private String name;
    private Integer minExperience;
    private Integer maxExperience;
    private Integer minAssignments;
    private Integer maxAssignments;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getMinExperience() { return minExperience; }
    public void setMinExperience(Integer minExperience) { this.minExperience = minExperience; }

    public Integer getMaxExperience() { return maxExperience; }
    public void setMaxExperience(Integer maxExperience) { this.maxExperience = maxExperience; }

    public Integer getMinAssignments() { return minAssignments; }
    public void setMinAssignments(Integer minAssignments) { this.minAssignments = minAssignments; }

    public Integer getMaxAssignments() { return maxAssignments; }
    public void setMaxAssignments(Integer maxAssignments) { this.maxAssignments = maxAssignments; }
}
