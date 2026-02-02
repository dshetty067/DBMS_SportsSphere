package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.DTO.FacilityReportDTO;
import com.SportsSpherePortal.Repository.BookingRepository;
import com.SportsSpherePortal.Repository.CourtSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final CourtSlotRepository courtSlotRepository;
    private final BookingRepository bookingRepository;

    public FacilityReportDTO generateReport(
            Long facilityId,
            Date startDate,
            Date endDate,
            String period
    ) {
        Long totalSlots =
                courtSlotRepository.countSlots(facilityId, startDate, endDate);

        Long bookedSlots =
                bookingRepository.countBookings(facilityId, startDate, endDate);

        Double revenue =
                bookingRepository.sumRevenue(facilityId, startDate, endDate);

        Long availableSlots = totalSlots - bookedSlots;

        Double bookingRate =
                totalSlots == 0 ? 0.0 :
                        (bookedSlots * 100.0) / totalSlots;

        return new FacilityReportDTO(
                facilityId,
                period,
                totalSlots,
                bookedSlots,
                availableSlots,
                revenue,
                bookingRate
        );
    }
}

