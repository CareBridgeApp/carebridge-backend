package com.carebridge.carebridge.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OverviewResponse {
    List<OverviewMedicalReportResponse>reports;
    List<OverviewMedicalRecordResponse>medicalRecords;
    List<AppointmentOverviewResponse>appointments;
    List<ActiveMedicineResponse>medicines;
}
