package com.example.bus_station_management_system.filter;

/** Filter for the ticket list. Number ranges: either bound may be left empty. */
public class TicketFilter extends BaseFilter {

    /** Name of the trip, as {@code BusTripService.distinctLabels()} gives it, so the URL shows no ID. */
    private String trip;
    private Double minPrice;
    private Double maxPrice;

    public String getTrip() { return trip; }
    public void setTrip(String trip) { this.trip = trip; }

    public Double getMinPrice() { return minPrice; }
    public void setMinPrice(Double minPrice) { this.minPrice = minPrice; }

    public Double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }
}
