package com.carebridge.carebridge.Service;

import com.carebridge.carebridge.Dto.MedicalReportRequest;
import com.carebridge.carebridge.Dto.MedicalReportResponse;
import com.carebridge.carebridge.Dto.MedicalReportSearchRequest;
import com.carebridge.carebridge.Dto.OverviewMedicalReportResponse;
import com.carebridge.carebridge.Repository.*;
import com.carebridge.carebridge.Utils.MedicalReportValidator;
import com.carebridge.carebridge.entity.DoctorDetails;
import com.carebridge.carebridge.entity.MedicalRecord;
import com.carebridge.carebridge.entity.MedicalReports;
import com.carebridge.carebridge.entity.PatientDetails;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class MedicalReportService {
    @Autowired
    private MedicalReportValidator ReportValidator;
    @Autowired
    private DoctorPatientRelationshipRepo relationshipRepo;
    @Autowired
    private DoctorRepo doctorRepo;
    @Autowired
    private PatientRepo patientRepo;
    @Autowired
    private CloudinaryService cloudinaryService;
    @Autowired
    private MedicalReportRepo medicalReportRepo;
    @Autowired
    private MedicalRecordRepo medicalRecordRepo;
    @Autowired
    private MongoTemplate mongoTemplate;
    private String buildTitleRegex(String title) {
        StringBuilder regex = new StringBuilder();

        for (char c : title.trim().toCharArray()) {
            if (Character.isWhitespace(c) || c == '-') {
                continue;
            }

            if ("\\.[]{}()*+?^$|".indexOf(c) >= 0) {
                regex.append('\\');
            }

            regex.append(c).append("[\\s-]*");
        }

        return regex.toString();
    }
    public MedicalReportResponse uploadMedicalReportByDoctor(MedicalReportRequest request, MultipartFile file, ObjectId userId) throws IOException {
        ReportValidator.validate(file);
        DoctorDetails doctor=doctorRepo.findByUserid(userId);
        if(doctor==null){
            throw new RuntimeException("You are not authorised to upload medical report");
        }
        ObjectId doctorId=doctor.getId();
        ObjectId medicalRecordId=new  ObjectId(request.getMedicalRecordId());
        MedicalRecord record=medicalRecordRepo.findById(medicalRecordId).orElse(null);
        if(record==null){
            throw new RuntimeException("Medical record not found for this report");
        }
        ObjectId patientId=record.getPatientId();
        if(relationshipRepo.findByDoctorIdAndPatientId(doctorId,patientId).isEmpty()){
            throw new RuntimeException("You are not authorised to upload medical report");
        }
        Map<?,?> result=cloudinaryService.uploadReport(file,"carebridge/MedicalReports");
        MedicalReports report=new MedicalReports();
        report.setDoctorId(doctorId);
        report.setPatientId(patientId);
        report.setUploadedAt(LocalDateTime.now());
        report.setUploadedById(doctorId);
        report.setReportType(request.getReportType());
        report.setCloudinaryPublicUrl(result.get("url").toString());
        report.setCloudinaryPublicId(result.get("publicId").toString());
        report.setReportName(request.getReportName());
        report.setReportType(request.getReportType());
        report.setMedicalRecordId(medicalRecordId);
        report.setUploadedByName("Dr."+doctor.getName());
        report=medicalReportRepo.save(report);
        MedicalReportResponse response=new MedicalReportResponse();
        response.setReportType(request.getReportType());
        response.setReportName(request.getReportName());
        response.setUploadedDate(LocalDateTime.now());
        response.setUrl(result.get("url").toString());
        response.setMedicalRecordId(medicalRecordId.toString());
        response.setId(report.getId().toString());
        return response;
    }
    public List<OverviewMedicalReportResponse> findRecentMedicalReports(ObjectId patientId) {
        List<MedicalReports>reports=medicalReportRepo.findTop3ByPatientIdOrderByUploadedAtDesc(patientId);
        if(reports==null|| reports.isEmpty()){
            return List.of();
        }
        return reports.stream().map(report->{
            OverviewMedicalReportResponse response=new OverviewMedicalReportResponse();
            response.setId(report.getId().toHexString());
            response.setDate(report.getUploadedAt());
            response.setType(String.valueOf(report.getReportType()));
            response.setTitle(report.getReportName());
            response.setDoctorName(report.getUploadedByName());
            return response;
        }).toList();
    }
    public MedicalReportResponse UploadMedicalReportByPatient(MedicalReportRequest request, MultipartFile file, ObjectId userId) throws IOException {
        PatientDetails patient=patientRepo.findByUserid(userId);
        if(patient==null){
            throw new RuntimeException("You are not authorised to upload medical report");
        }
        ObjectId patientId=patient.getId();
        Map<?,?> result=cloudinaryService.uploadReport(file,"carebridge/MedicalReports");
        MedicalReports report=new MedicalReports();
        report.setPatientId(patientId);
        report.setUploadedAt(LocalDateTime.now());
        report.setUploadedById(patientId);
        report.setReportType(request.getReportType());
        report.setCloudinaryPublicUrl(result.get("url").toString());
        report.setCloudinaryPublicId(result.get("publicId").toString());
        report.setReportName(request.getReportName());
        report.setUploadedAt(LocalDateTime.now());
        report.setUploadedByName(patient.getName());
        medicalReportRepo.save(report);
        MedicalReportResponse response=new MedicalReportResponse();
        response.setUploadedBy(patient.getName());
        response.setReportType(request.getReportType());
        response.setUploadedDate(report.getUploadedAt());
        response.setUrl(report.getCloudinaryPublicUrl());
        response.setReportName(request.getReportName());
        return response;
    }
    public List<MedicalReportResponse> getMedicalReports(ObjectId userId) {
        PatientDetails patient=patientRepo.findByUserid(userId);
        if(patient==null){
            throw new RuntimeException("You are not authorised to access medical reports");
        }
        ObjectId patientId=patient.getId();
        List<MedicalReports>reports=medicalReportRepo.findByPatientIdOrderByUploadedAtDesc(patientId);
        if(reports==null|| reports.isEmpty()){
            return List.of();
        }
        return reports.stream().map(report->{
            MedicalReportResponse response=new MedicalReportResponse();
            response.setReportName(report.getReportName());
            response.setReportType(report.getReportType());
            response.setUploadedDate(report.getUploadedAt());
            response.setUrl(report.getCloudinaryPublicUrl());
            response.setUploadedBy(report.getUploadedByName());
            return response;
        }).toList();
    }
    public List<MedicalReportResponse> getMedicalReportForPatient(ObjectId medicalRecordId,ObjectId userId) {
        PatientDetails patient=patientRepo.findByUserid(userId);
        if(patient==null){
            throw new RuntimeException("You are not authorised to access medical reports");
        }
        MedicalRecord record=medicalRecordRepo.findById(medicalRecordId).get();
        if(!patient.getId().equals(record.getPatientId())){
            throw new RuntimeException("You are not authorised to access medical reports");
        }
        List<MedicalReports> reports=medicalReportRepo.findByMedicalRecordId(medicalRecordId);
        return reports.stream().map(report->{
            MedicalReportResponse response=new MedicalReportResponse();
            response.setReportName(report.getReportName());
            response.setReportType(report.getReportType());
            response.setUploadedDate(report.getUploadedAt());
            response.setUrl(report.getCloudinaryPublicUrl());
            response.setUploadedBy(report.getUploadedByName());
            return response;
        }).toList();
    }
    public List<MedicalReportResponse> getMedicalReportsForDoctor(ObjectId medicalRecordId,ObjectId userId) {
        DoctorDetails doctor=doctorRepo.findByUserid(userId);
        if(doctor==null){
            throw new RuntimeException("You are not authorised to access this patient's medical reports");
        }
        ObjectId doctorId=doctor.getId();
        MedicalRecord record=medicalRecordRepo.findById(medicalRecordId).get();
        ObjectId patientId=record.getPatientId();
        if(relationshipRepo.findByDoctorIdAndPatientId(doctorId,patientId).isEmpty()){
            throw new RuntimeException("You are not authorised to access this patient's medical reports");
        }
        List<MedicalReports>reports=medicalReportRepo.findByMedicalRecordId(medicalRecordId);
        if(reports==null|| reports.isEmpty()){
            return List.of();
        }
        return reports.stream().map(report->{
            MedicalReportResponse response=new MedicalReportResponse();
            response.setReportName(report.getReportName());
            response.setReportType(report.getReportType());
            response.setUploadedDate(report.getUploadedAt());
            response.setUrl(report.getCloudinaryPublicUrl());
            response.setUploadedBy(report.getUploadedByName());
            return response;
        }).toList();
    }
    public List<MedicalReportResponse> searchMedicalReports(MedicalReportSearchRequest request,ObjectId userId) {
        PatientDetails patient=patientRepo.findByUserid(userId);
        if(patient==null){
            throw new RuntimeException("You are not authorised to access medical reports");
        }
        ObjectId patientId=patient.getId();
        Query query=new Query();
        query.addCriteria(
                Criteria.where("patientId").is(patientId)
        );
        if(request.getReportType() != null){
            query.addCriteria(Criteria.where("reportType").is(request.getReportType()));
        }
        if(request.getReportName()!=null && !request.getReportName().isBlank()){
            query.addCriteria(Criteria.where("reportName").regex(buildTitleRegex(request.getReportName()),"i"));
        }
        List<MedicalReports>reports=mongoTemplate.find(query,MedicalReports.class);
        if(reports.isEmpty()){
            return List.of();
        }
        return reports.stream().map(report->{
            MedicalReportResponse response=new MedicalReportResponse();
            response.setId(report.getId().toString());
            response.setReportName(report.getReportName());
            response.setReportType(report.getReportType());
            response.setUploadedDate(report.getUploadedAt());
            response.setUrl(report.getCloudinaryPublicUrl());
            response.setUploadedBy(report.getUploadedByName());
            return response;
        }).toList();
    }
}
