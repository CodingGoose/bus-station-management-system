package com.example.bus_station_management_system.filter;

/** Filter for the passenger list. Number ranges: either bound may be left empty. */
public class PassengerFilter extends BaseFilter {

    /** Part of the passenger's name. */
    private String name;
    private String currency;
    private Integer minTickets;
    private Integer maxTickets;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Integer getMinTickets() { return minTickets; }
    public void setMinTickets(Integer minTickets) { this.minTickets = minTickets; }

    public Integer getMaxTickets() { return maxTickets; }
    public void setMaxTickets(Integer maxTickets) { this.maxTickets = maxTickets; }
}
