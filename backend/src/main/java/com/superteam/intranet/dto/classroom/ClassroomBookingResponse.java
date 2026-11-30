package com.superteam.intranet.dto.classroom;

import com.superteam.intranet.model.school.SchoolName;
import java.time.LocalTime;

public record ClassroomBookingResponse(
        Long classId,
        String className,
        String programName,
        SchoolName school,
        LocalTime startTime,
        LocalTime endTime
) {}