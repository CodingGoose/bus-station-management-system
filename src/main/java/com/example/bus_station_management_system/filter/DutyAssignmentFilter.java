package com.example.bus_station_management_system.filter;

import com.example.bus_station_management_system.model.DutyAssignment;

/** Filter for the duty assignment list. */
public class DutyAssignmentFilter extends BaseFilter {

    private DutyAssignment.RoleType role;
    /** Name of the driver or trip manager, as {@code DutyAssignmentService.staffFilterLabels()} gives it, so the URL shows no ID. */
    private String staff;

    public DutyAssignment.RoleType getRole() { return role; }
    public void setRole(DutyAssignment.RoleType role) { this.role = role; }

    public String getStaff() { return staff; }
    public void setStaff(String staff) { this.staff = staff; }
}
