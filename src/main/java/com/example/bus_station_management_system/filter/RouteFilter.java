package com.example.bus_station_management_system.filter;

/** Filter for the route list. Number ranges: either bound may be left empty. */
public class RouteFilter extends BaseFilter {

    /** ID of the origin station. */
    private String originId;
    /** ID of the destination station. */
    private String destinationId;
    private Double minDistance;
    private Double maxDistance;
    private Integer minTrips;
    private Integer maxTrips;

    public String getOriginId() { return originId; }
    public void setOriginId(String originId) { this.originId = originId; }

    public String getDestinationId() { return destinationId; }
    public void setDestinationId(String destinationId) { this.destinationId = destinationId; }

    public Double getMinDistance() { return minDistance; }
    public void setMinDistance(Double minDistance) { this.minDistance = minDistance; }

    public Double getMaxDistance() { return maxDistance; }
    public void setMaxDistance(Double maxDistance) { this.maxDistance = maxDistance; }

    public Integer getMinTrips() { return minTrips; }
    public void setMinTrips(Integer minTrips) { this.minTrips = minTrips; }

    public Integer getMaxTrips() { return maxTrips; }
    public void setMaxTrips(Integer maxTrips) { this.maxTrips = maxTrips; }
}
