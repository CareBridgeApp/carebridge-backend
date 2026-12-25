package com.carebridge.carebridge.entity;

import com.carebridge.carebridge.Enum.ReportType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "medical_documents")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicalReports {
    @Id
    private ObjectId id;
    private ObjectId patientId;
    private ObjectId doctorId;
    private ObjectId medicalRecordId;
    private ObjectId uploadedById;
    private String reportName;
    private ReportType reportType;
    private String cloudinaryPublicId;
    private String cloudinaryPublicUrl;
    private LocalDateTime uploadedAt;
    private String uploadedByName;
}