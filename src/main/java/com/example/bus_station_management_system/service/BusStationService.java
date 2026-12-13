package com.example.bus_station_management_system.service;

import com.example.bus_station_management_system.exception.ValidationException;
import com.example.bus_station_management_system.filter.BusStationFilter;
import com.example.bus_station_management_system.model.BusStation;
import com.example.bus_station_management_system.repository.IRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

@Service
public class BusStationService extends BaseService<BusStation, BusStationFilter> {

    private final RouteService routeService;

    public BusStationService(IRepository<BusStation> repository, @Lazy RouteService routeService) {
        super(repository);
        this.routeService = routeService;
    }

    @Override
    protected void validateForCreate(BusStation station) {
        requireNonBlank(station.getName(), "name", "Station name must not be blank.");
        requireNonBlank(station.getCity(), "city", "City must not be blank.");

        String normalizedName = station.getName().trim();
        String normalizedCity = station.getCity().trim();
        boolean duplicate = findAll().stream()
                .anyMatch(existing -> !existing.getId().equals(station.getId())
                        && existing.getName() != null && existing.getName().trim().equalsIgnoreCase(normalizedName)
                        && existing.getCity() != null && existing.getCity().trim().equalsIgnoreCase(normalizedCity));
        if (duplicate) {
            throw new ValidationException("name", "A station with this name and city already exists.");
        }
    }

    @Override
    protected void validateForDelete(String id) {
        boolean inUse = routeService.findAll().stream()
                .anyMatch(route -> id.equals(route.getOriginId()) || id.equals(route.getDestinationId()));
        if (inUse) {
            throw new ValidationException("Cannot delete bus station because it is used by an existing route.");
        }
    }

    @Override
    protected String label(BusStation station) {
        return station.getName();
    }

    @Override
    protected String labelDetail(BusStation station) {
        return station.getCity();
    }

    @Override
    protected Predicate<BusStation> matcher(BusStationFilter filter) {
        return station -> containsText(station.getName(), filter.getName())
                && containsText(station.getCity(), filter.getCity());
    }

    @Override
    protected Map<String, SortField<BusStation>> sortFields() {
        Map<String, SortField<BusStation>> fields = new LinkedHashMap<>();
        fields.put("name", new SortField<>("Name", byText(BusStation::getName)));
        fields.put("city", new SortField<>("City", byText(BusStation::getCity)));
        return fields;
    }
}
