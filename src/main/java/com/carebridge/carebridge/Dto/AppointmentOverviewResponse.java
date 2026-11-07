package com.carebridge.carebridge.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentOverviewResponse {
    private String id;
    private String doctorName;
    private String profileUrl;
    private String location;
    private LocalDateTime dateTime;
    private String specialization;
    private String status;
}
