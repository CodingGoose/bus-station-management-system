package com.example.bus_station_management_system.service;

import com.example.bus_station_management_system.exception.ValidationException;
import com.example.bus_station_management_system.filter.DutyAssignmentFilter;
import com.example.bus_station_management_system.model.BusTrip;
import com.example.bus_station_management_system.model.DutyAssignment;
import com.example.bus_station_management_system.repository.IRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

@Service
public class DutyAssignmentService extends BaseService<DutyAssignment, DutyAssignmentFilter> {

    private final BusTripService busTripService;
    private final DriverService driverService;
    private final TripManagerService tripManagerService;

    public DutyAssignmentService(IRepository<DutyAssignment> repository, BusTripService busTripService,
                                 DriverService driverService, TripManagerService tripManagerService) {
        super(repository);
        this.busTripService = busTripService;
        this.driverService = driverService;
        this.tripManagerService = tripManagerService;
    }

    @Override
    protected void validateForCreate(DutyAssignment assignment) {
        if (isBlank(assignment.getTripId()) || !busTripService.existsById(assignment.getTripId())) {
            throw new ValidationException("tripId", "Selected trip does not exist.");
        }
        if (isBlank(assignment.getStaffId())
                || (!driverService.existsById(assignment.getStaffId()) && !tripManagerService.existsById(assignment.getStaffId()))) {
            throw new ValidationException("staffId", "Selected staff member does not exist.");
        }
        // UML: "String? Role" — the role says how a driver works on the trip; a trip manager has none
        boolean isDriver = driverService.existsById(assignment.getStaffId());
        if (isDriver && assignment.getRole() == null) {
            throw new ValidationException("role", "A driver needs a role (primary or reserve driver).");
        }
        if (!isDriver && assignment.getRole() != DutyAssignment.RoleType.TripManager) {
            throw new ValidationException("role", "A trip manager has no driver role; choose \"Trip manager\".");
        }

        BusTrip trip = busTripService.findById(assignment.getTripId());
        if (trip.getStatus() == BusTrip.TripStatus.Completed) {
            throw new ValidationException("tripId", "Cannot add or modify duty assignments for a completed trip.");
        }

        boolean duplicateStaff = findAll().stream()
                .anyMatch(existing -> !existing.getId().equals(assignment.getId())
                        && assignment.getTripId().equals(existing.getTripId())
                        && assignment.getStaffId().equals(existing.getStaffId()));
        if (duplicateStaff) {
            throw new ValidationException("staffId", "This staff member is already assigned to the selected trip.");
        }

        if (assignment.getRole() == DutyAssignment.RoleType.PrimaryDriver) {
            boolean hasPrimary = findAll().stream()
                    .anyMatch(existing -> !existing.getId().equals(assignment.getId())
                            && assignment.getTripId().equals(existing.getTripId())
                            && existing.getRole() == DutyAssignment.RoleType.PrimaryDriver);
            if (hasPrimary) {
                throw new ValidationException("role", "This trip already has a primary driver assigned.");
            }
        }

        if (assignment.getRole() == DutyAssignment.RoleType.TripManager) {
            boolean hasManager = findAll().stream()
                    .anyMatch(existing -> !existing.getId().equals(assignment.getId())
                            && assignment.getTripId().equals(existing.getTripId())
                            && existing.getRole() == DutyAssignment.RoleType.TripManager);
            if (hasManager) {
                throw new ValidationException("role", "This trip already has a trip manager assigned.");
            }
        }
    }

    public java.util.List<DutyAssignment> findByTripId(String tripId) {
        return findAll().stream()
                .filter(assignment -> tripId.equals(assignment.getTripId()))
                .toList();
    }

    public java.util.List<DutyAssignment> findByStaffId(String staffId) {
        return findAll().stream()
                .filter(assignment -> staffId.equals(assignment.getStaffId()))
                .toList();
    }

    public java.util.Map<String, Long> countByStaffId() {
        return findAll().stream()
                .filter(assignment -> assignment.getStaffId() != null)
                .collect(java.util.stream.Collectors.groupingBy(DutyAssignment::getStaffId, java.util.stream.Collectors.counting()));
    }

    @Override
    protected String label(DutyAssignment entity) {
        return "";
    }

    public java.util.Map<String, String> staffLabels() {
        java.util.Map<String, String> staffLabels = new java.util.LinkedHashMap<>();
        driverService.labels().forEach((id, name) -> staffLabels.put(id, name + " (Driver)"));
        tripManagerService.labels().forEach((id, name) -> staffLabels.put(id, name + " (Trip manager)"));
        return staffLabels;
    }

    /** Like {@link #staffLabels()}, but each name is unique, so the staff filter can send it instead of an ID. */
    public java.util.Map<String, String> staffFilterLabels() {
        java.util.Map<String, String> staffLabels = new java.util.LinkedHashMap<>();
        driverService.distinctLabels().forEach((id, name) -> staffLabels.put(id, name + " (Driver)"));
        tripManagerService.distinctLabels().forEach((id, name) -> staffLabels.put(id, name + " (Trip manager)"));
        return staffLabels;
    }

    @Override
    protected Predicate<DutyAssignment> matcher(DutyAssignmentFilter filter) {
        java.util.Map<String, String> staffNames = staffFilterLabels(); // the names the filter sends
        return assignment -> matchesSelection(assignment.getRole(), filter.getRole())
                && matchesSelection(staffNames.get(assignment.getStaffId()), filter.getStaff());
    }

    @Override
    protected Map<String, SortField<DutyAssignment>> sortFields() {
        // Trips are looked up once; an assignment sorts by its trip's start time, then by the trip's name
        Map<String, BusTrip> trips = new HashMap<>();
        busTripService.findAll().forEach(trip -> trips.put(trip.getId(), trip));
        Comparator<DutyAssignment> byTrip = Comparator
                .comparing((DutyAssignment assignment) -> startTimeOf(trips.get(assignment.getTripId())),
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(byText(assignment -> busTripService.labelOf(assignment.getTripId())));

        Map<String, SortField<DutyAssignment>> fields = new LinkedHashMap<>();
        fields.put("trip", new SortField<>("Trip", byTrip));
        fields.put("role", new SortField<>("Role",
                Comparator.comparing(DutyAssignment::getRole, Comparator.nullsLast(Comparator.naturalOrder()))));
        return fields;
    }

    private static LocalDateTime startTimeOf(BusTrip trip) {
        return trip == null ? null : trip.getStartTime();
    }
}
