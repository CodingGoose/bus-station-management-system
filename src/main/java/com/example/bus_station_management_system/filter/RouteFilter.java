package com.example.bus_station_management_system.filter;

/** Filter for the route list. Number ranges: either bound may be left empty. */
public class RouteFilter extends BaseFilter {

    /** Name of the origin station, as {@code BusStationService.distinctLabels()} gives it, so the URL shows no ID. */
    private String origin;
    /** Name of the destination station, same form as {@link #origin}. */
    private String destination;
    private Double minDistance;
    private Double maxDistance;
    private Integer minTrips;
    private Integer maxTrips;

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public Double getMinDistance() { return minDistance; }
    public void setMinDistance(Double minDistance) { this.minDistance = minDistance; }

    public Double getMaxDistance() { return maxDistance; }
    public void setMaxDistance(Double maxDistance) { this.maxDistance = maxDistance; }

    public Integer getMinTrips() { return minTrips; }
    public void setMinTrips(Integer minTrips) { this.minTrips = minTrips; }

    public Integer getMaxTrips() { return maxTrips; }
    public void setMaxTrips(Integer maxTrips) { this.maxTrips = maxTrips; }
}
