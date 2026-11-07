package com.carebridge.carebridge.Service;

import com.carebridge.carebridge.Dto.ActiveMedicineResponse;
import com.carebridge.carebridge.Dto.OverviewResponse;
import com.carebridge.carebridge.Repository.PatientRepo;
import com.carebridge.carebridge.entity.PatientDetails;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OverviewService {
    @Autowired
    private PatientRepo patientRepo;
    @Autowired
    private PrescriptionService prescriptionService;
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private MedicalRecordService medicalRecordService;
    @Autowired
    private MedicalReportService medicalReportService;
    public OverviewResponse getOverview(ObjectId userId){
        PatientDetails patient=patientRepo.findByUserid(userId);
        if(patient==null){
            throw new RuntimeException("Patient information unavailable");
        }
        ObjectId patientId=patient.getId();
        OverviewResponse response=new OverviewResponse();
        response.setMedicines(prescriptionService.getActiveMedicines(patientId));
        response.setAppointments(appointmentService.getUpcomingAppointments(patientId));
        response.setReports(medicalReportService.findRecentMedicalReports(patientId));
        response.setMedicalRecords(medicalRecordService.getRecentMedicalRecords(patientId));
        return response;
    }
}
