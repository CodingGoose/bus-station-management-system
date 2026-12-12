package com.example.bus_station_management_system.filter;

/** Filter for the ticket list. Number ranges: either bound may be left empty. */
public class TicketFilter extends BaseFilter {

    /** ID of the trip. */
    private String tripId;
    private Double minPrice;
    private Double maxPrice;

    public String getTripId() { return tripId; }
    public void setTripId(String tripId) { this.tripId = tripId; }

    public Double getMinPrice() { return minPrice; }
    public void setMinPrice(Double minPrice) { this.minPrice = minPrice; }

    public Double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }
}
