package com.example.bus_station_management_system.controller;
import com.example.bus_station_management_system.filter.BusFilter;
import com.example.bus_station_management_system.model.Bus;
import com.example.bus_station_management_system.service.BusService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/bus")
public class BusController extends BaseController<Bus, BusFilter> {

    public BusController(BusService service) {
        super(service, "bus", "bus", "buses", "Bus");
    }

    @Override
    protected Bus createEmptyEntity() {
        return new Bus();
    }

    @Override
    protected void addListData(Model model) {
        model.addAttribute("statuses", Bus.BusStatus.values());
    }
}
