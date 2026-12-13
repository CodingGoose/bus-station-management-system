package com.example.bus_station_management_system.service;

import com.example.bus_station_management_system.exception.ValidationException;
import com.example.bus_station_management_system.filter.RouteFilter;
import com.example.bus_station_management_system.model.Route;
import com.example.bus_station_management_system.repository.IRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

@Service
public class RouteService extends BaseService<Route, RouteFilter> {

    private final BusStationService stationService;
    private final BusTripService busTripService;

    public RouteService(IRepository<Route> repository, BusStationService stationService,
                        @Lazy BusTripService busTripService) {
        super(repository);
        this.stationService = stationService;
        this.busTripService = busTripService;
    }

    @Override
    protected void validateForCreate(Route route) {
        String originId = route.getOriginId();
        if (isBlank(originId) || !stationService.existsById(originId)) {
            throw new ValidationException("originId", "Selected origin station does not exist.");
        }
        String destinationId = route.getDestinationId();
        if (isBlank(destinationId) || !stationService.existsById(destinationId)) {
            throw new ValidationException("destinationId", "Selected destination station does not exist.");
        }
        if (originId.equals(destinationId)) {
            throw new ValidationException("destinationId", "Destination station must be different from origin station.");
        }
        if (route.getDistance() <= 0) {
            throw new ValidationException("distance", "Distance must be greater than 0.");
        }
    }

    @Override
    protected void validateForDelete(String id) {
        boolean inUse = busTripService.findAll().stream()
                .anyMatch(trip -> id.equals(trip.getRouteId()));
        if (inUse) {
            throw new ValidationException("Cannot delete route because it is used by an existing bus trip.");
        }
    }

    @Override
    protected String label(Route route) {
        return stationService.labelOf(route.getOriginId()) + " → " + stationService.labelOf(route.getDestinationId());
    }

    public java.util.Set<String> findIdsByStationId(String stationId) {
        return findAll().stream()
                .filter(route -> stationId.equals(route.getOriginId())
                        || stationId.equals(route.getDestinationId()))
                .map(Route::getId)
                .collect(java.util.stream.Collectors.toSet());
    }

    @Override
    protected Predicate<Route> matcher(RouteFilter filter) {
        Map<String, Long> tripCounts = busTripService.countByRouteId(); // counted once for all routes
        Map<String, String> stationNames = stationService.distinctLabels(); // the names the filter sends
        return route -> matchesSelection(stationNames.get(route.getOriginId()), filter.getOrigin())
                && matchesSelection(stationNames.get(route.getDestinationId()), filter.getDestination())
                && inRange(route.getDistance(), filter.getMinDistance(), filter.getMaxDistance())
                && inRange(tripCounts.getOrDefault(route.getId(), 0L), filter.getMinTrips(), filter.getMaxTrips());
    }

    @Override
    protected Map<String, SortField<Route>> sortFields() {
        Map<String, Long> tripCounts = busTripService.countByRouteId();
        Map<String, SortField<Route>> fields = new LinkedHashMap<>();
        fields.put("trips", new SortField<>("Number of trips",
                Comparator.comparingLong(route -> tripCounts.getOrDefault(route.getId(), 0L))));
        fields.put("distance", new SortField<>("Distance", Comparator.comparingDouble(Route::getDistance)));
        return fields;
    }
}
