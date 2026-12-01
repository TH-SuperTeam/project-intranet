package com.superteam.intranet.controller.dashboard.transport;

import com.superteam.intranet.dto.dashboard.transport.DepartureResponse;
import com.superteam.intranet.model.dashboard.transport.trafiklab.TrafikLabDepartureList;
import com.superteam.intranet.service.dashboard.transport.TransportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transport")
public class TransportController {

    private final TransportService transportService;

    public TransportController(TransportService transportService) {
        this.transportService = transportService;
    }
    // Hämtar kommande avgångar för transportwidgeten.
    @GetMapping("/departures")
    public List<DepartureResponse> getDepartures() {
        return transportService.getDepartures();
    }
}
