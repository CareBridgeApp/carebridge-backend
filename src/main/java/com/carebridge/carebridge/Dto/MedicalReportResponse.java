package com.carebridge.carebridge.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicalReportResponse {
    private String id;
    private String reportType;
    private String reportName;
    private LocalDateTime uploadedDate;
    private String uploadedBy;
    private String url;
    private String medicalRecordId;
}
