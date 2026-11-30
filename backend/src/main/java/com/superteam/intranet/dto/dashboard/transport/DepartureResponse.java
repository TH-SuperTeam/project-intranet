package com.superteam.intranet.dto.dashboard.transport;

import java.time.LocalDateTime;

public record DepartureResponse (
    String lineNumber,
    String destination,
    LocalDateTime scheduledDeparture,
    LocalDateTime estimatedDeparture
    ) {
}
