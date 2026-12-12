package com.example.bus_station_management_system.filter;

/** Filter for the trip manager list. Number ranges: either bound may be left empty. */
public class TripManagerFilter extends BaseFilter {

    /** Part of the trip manager's name. */
    private String name;
    private Integer minAssignments;
    private Integer maxAssignments;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getMinAssignments() { return minAssignments; }
    public void setMinAssignments(Integer minAssignments) { this.minAssignments = minAssignments; }

    public Integer getMaxAssignments() { return maxAssignments; }
    public void setMaxAssignments(Integer maxAssignments) { this.maxAssignments = maxAssignments; }
}
