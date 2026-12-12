package com.example.bus_station_management_system.filter;

/**
 * Values of the filter-and-sort form on a list page. Spring fills the fields from the URL parameters
 * by name; an empty form field arrives as null, which means "this filter is not used".
 * Every entity filter extends this class, so each one also carries the selected sort.
 */
public abstract class BaseFilter {

    /** Key of the attribute to sort by (one of the service's sort fields); null keeps the stored order. */
    private String sort;
    /** "asc" or "desc". */
    private String dir = "asc";

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }

    public String getDir() { return dir; }
    public void setDir(String dir) { this.dir = dir; }

    public boolean isDescending() {
        return "desc".equalsIgnoreCase(dir);
    }
}
