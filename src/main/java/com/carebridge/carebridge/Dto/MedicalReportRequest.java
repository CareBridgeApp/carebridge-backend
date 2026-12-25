package com.carebridge.carebridge.Dto;

import com.carebridge.carebridge.Enum.ReportType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicalReportRequest {
    private String medicalRecordId;
    private String reportName;
    private ReportType reportType;
}
