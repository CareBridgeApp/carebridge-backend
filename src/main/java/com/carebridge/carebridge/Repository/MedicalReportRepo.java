package com.carebridge.carebridge.Repository;

import com.carebridge.carebridge.entity.MedicalReports;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MedicalReportRepo extends MongoRepository <MedicalReports, ObjectId> {
    List<MedicalReports> findTop3ByPatientIdOrderByUploadedAtDesc(ObjectId patientId);
    List<MedicalReports>findByPatientIdOrderByUploadedAtDesc(ObjectId patientId);
    List<MedicalReports> findByMedicalRecordId(ObjectId medicalRecordId);
}
