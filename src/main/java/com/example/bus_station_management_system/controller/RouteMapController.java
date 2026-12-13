package com.example.bus_station_management_system.controller;

import com.example.bus_station_management_system.model.BusStation;
import com.example.bus_station_management_system.model.BusTrip;
import com.example.bus_station_management_system.model.Route;
import com.example.bus_station_management_system.service.BusService;
import com.example.bus_station_management_system.service.BusStationService;
import com.example.bus_station_management_system.service.BusTripService;
import com.example.bus_station_management_system.service.RouteService;
import com.example.bus_station_management_system.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/route-map")
public class RouteMapController {

    private static final DateTimeFormatter START_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final BusStationService stationService;
    private final RouteService routeService;
    private final BusTripService busTripService;
    private final BusService busService;
    private final TicketService ticketService;

    public RouteMapController(BusStationService stationService,
                              RouteService routeService,
                              BusTripService busTripService,
                              BusService busService,
                              TicketService ticketService) {
        this.stationService = stationService;
        this.routeService = routeService;
        this.busTripService = busTripService;
        this.busService = busService;
        this.ticketService = ticketService;
    }

    @GetMapping
    public String viewMap(Model model) {
        model.addAttribute("section", "route");
        return "route-map/index";
    }

    @GetMapping("/data")
    @ResponseBody
    public RouteMapData getMapData() {
        List<StationDto> stations = stationService.findAll().stream()
                .map(s -> new StationDto(s.getId(), s.getName(), s.getCity()))
                .toList();

        Map<String, String> busLabels = busService.labels();
        Map<String, Long> ticketsByTrip = ticketService.countByTripId();
        Map<String, List<BusTrip>> tripsByRoute = busTripService.findAll().stream()
                .filter(t -> t.getRouteId() != null)
                .collect(Collectors.groupingBy(BusTrip::getRouteId));

        List<RouteDto> routes = routeService.findAll().stream()
                .map(route -> toRouteDto(route, tripsByRoute, busLabels, ticketsByTrip))
                .toList();

        return new RouteMapData(stations, routes);
    }

    private RouteDto toRouteDto(Route route,
                                Map<String, List<BusTrip>> tripsByRoute,
                                Map<String, String> busLabels,
                                Map<String, Long> ticketsByTrip) {
        List<TripDto> trips = tripsByRoute.getOrDefault(route.getId(), List.of()).stream()
                .map(trip -> new TripDto(
                        trip.getId(),
                        trip.getStartTime() == null ? "" : trip.getStartTime().format(START_TIME_FORMAT),
                        trip.getStatus() == null ? "Unknown" : trip.getStatus().name(),
                        busLabels.getOrDefault(trip.getBusId(), "-"),
                        ticketsByTrip.getOrDefault(trip.getId(), 0L)
                ))
                .toList();
        return new RouteDto(route.getId(), route.getOriginId(), route.getDestinationId(), route.getDistance(), trips);
    }

    public record RouteMapData(List<StationDto> stations, List<RouteDto> routes) {
    }

    public record StationDto(String id, String name, String city) {
    }

    public record RouteDto(String id, String originId, String destinationId, double distance, List<TripDto> trips) {
    }

    public record TripDto(String id, String startTime, String status, String bus, long tickets) {
    }
}
