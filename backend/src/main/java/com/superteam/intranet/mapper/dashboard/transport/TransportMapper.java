package com.superteam.intranet.mapper.dashboard.transport;

import com.superteam.intranet.dto.dashboard.transport.DepartureResponse;
import com.superteam.intranet.model.dashboard.transport.trafiklab.TrafikLabDeparture;
import org.springframework.stereotype.Component;

@Component
public class TransportMapper {

    public DepartureResponse toDepartureResponse(TrafikLabDeparture trafikLabDeparture) {
        return new DepartureResponse(
                trafikLabDeparture.getRoute().getDesignation(),
                trafikLabDeparture.getRoute().getDestination().getName(),
                trafikLabDeparture.getScheduled(),
                trafikLabDeparture.getRealtime()
        );
    }
}
