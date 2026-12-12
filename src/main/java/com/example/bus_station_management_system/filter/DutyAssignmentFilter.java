package com.example.bus_station_management_system.filter;

import com.example.bus_station_management_system.model.DutyAssignment;

/** Filter for the duty assignment list. */
public class DutyAssignmentFilter extends BaseFilter {

    private DutyAssignment.RoleType role;
    /** ID of the driver or trip manager. */
    private String staffId;

    public DutyAssignment.RoleType getRole() { return role; }
    public void setRole(DutyAssignment.RoleType role) { this.role = role; }

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
}
