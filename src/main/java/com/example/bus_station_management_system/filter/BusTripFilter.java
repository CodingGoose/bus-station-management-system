package com.example.bus_station_management_system.filter;

import com.example.bus_station_management_system.model.BusTrip;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Filter for the bus trip list. Ranges: either bound may be left empty. */
public class BusTripFilter extends BaseFilter {

    private BusTrip.TripStatus status;
    /** First day of the start-date range; the browser's date field sends yyyy-MM-dd. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startFrom;
    /** Last day of the start-date range (inclusive). */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startTo;
    private Integer minTickets;
    private Integer maxTickets;

    public BusTrip.TripStatus getStatus() { return status; }
    public void setStatus(BusTrip.TripStatus status) { this.status = status; }

    public LocalDate getStartFrom() { return startFrom; }
    public void setStartFrom(LocalDate startFrom) { this.startFrom = startFrom; }

    public LocalDate getStartTo() { return startTo; }
    public void setStartTo(LocalDate startTo) { this.startTo = startTo; }

    public Integer getMinTickets() { return minTickets; }
    public void setMinTickets(Integer minTickets) { this.minTickets = minTickets; }

    public Integer getMaxTickets() { return maxTickets; }
    public void setMaxTickets(Integer maxTickets) { this.maxTickets = maxTickets; }
}
