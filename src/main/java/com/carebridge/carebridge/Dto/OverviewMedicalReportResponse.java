package com.carebridge.carebridge.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OverviewMedicalReportResponse {
    private String id;
    private String title;
    private String type;
    private String doctorName;
    private LocalDateTime date;
}
