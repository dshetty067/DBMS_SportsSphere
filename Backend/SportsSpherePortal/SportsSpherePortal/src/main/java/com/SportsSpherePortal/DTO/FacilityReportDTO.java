package com.SportsSpherePortal.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FacilityReportDTO {

    private Long facilityId;

    private String period; // "WEEK" or "MONTH"

    private Long totalSlots;

    private Long bookedSlots;

    private Long availableSlots;

    private Double totalRevenue;

    private Double bookingRate; // percentage
}
