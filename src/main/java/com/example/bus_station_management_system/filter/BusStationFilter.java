package com.example.bus_station_management_system.filter;

/** Filter for the bus station list. */
public class BusStationFilter extends BaseFilter {

    /** Part of the station name. */
    private String name;
    /** Part of the city name. */
    private String city;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
