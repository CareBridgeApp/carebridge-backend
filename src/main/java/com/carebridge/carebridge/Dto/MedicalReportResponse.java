package com.carebridge.carebridge.Dto;

import com.carebridge.carebridge.Enum.ReportType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicalReportResponse {
    private String id;
    private ReportType reportType;
    private String reportName;
    private LocalDateTime uploadedDate;
    private String uploadedBy;
    private String url;
    private String medicalRecordId;
}
