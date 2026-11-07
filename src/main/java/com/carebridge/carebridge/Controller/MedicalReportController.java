package com.carebridge.carebridge.Controller;

import com.carebridge.carebridge.Dto.MedicalReportRequest;
import com.carebridge.carebridge.Dto.MedicalReportResponse;
import com.carebridge.carebridge.Dto.MedicalReportSearchRequest;
import com.carebridge.carebridge.Dto.OverviewMedicalReportResponse;
import com.carebridge.carebridge.Repository.MedicalReportRepo;
import com.carebridge.carebridge.Repository.PatientRepo;
import com.carebridge.carebridge.Service.MedicalReportService;
import com.carebridge.carebridge.entity.PatientDetails;
import com.carebridge.carebridge.entity.UserDetails;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RequestMapping("/medical-reports")
@RestController
public class MedicalReportController {
    @Autowired
    private MedicalReportService medicalReportService;
    @Autowired
    private PatientRepo patientRepo;
    @GetMapping("/recent")
    public ResponseEntity<?> getRecentMedicalReports() {
        try{
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            ObjectId userId = userDetails.getId();
            PatientDetails patient=patientRepo.findByUserid(userId);
            ObjectId patientId = patient.getId();
            List<OverviewMedicalReportResponse>response=medicalReportService.findRecentMedicalReports(patientId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>(Map.of("message",ex.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/upload/doctor")
    public ResponseEntity<?> uploadMedicalReportByDoctor(@RequestParam("file") MultipartFile file
            ,@ModelAttribute MedicalReportRequest medicalReportRequest) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            ObjectId userId = userDetails.getId();
            MedicalReportResponse response=medicalReportService
                    .uploadMedicalReportByDoctor(medicalReportRequest,file,userId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch(Exception ex){
            return new ResponseEntity<>(Map.of("message",ex.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/upload/patient")
    public ResponseEntity<?> uploadMedicalReportByPatient(@RequestParam("file") MultipartFile file
            ,@ModelAttribute MedicalReportRequest medicalReportRequest){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            ObjectId userId = userDetails.getId();
            MedicalReportResponse response=medicalReportService.UploadMedicalReportByPatient(medicalReportRequest,file,userId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>(Map.of("message",ex.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/getReports")
    public ResponseEntity<?> getMedicalReportsByPatientId(){
        try{
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            ObjectId userId = userDetails.getId();
            List<MedicalReportResponse>response=medicalReportService.getMedicalReports(userId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>(Map.of("message",ex.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }
    @PatchMapping("/patient/{medicalRecordId}")
    public ResponseEntity<?> getReportsByMedicalRecordIdForPatient(@PathVariable("medicalRecordId") String medicalRecord_Id){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            ObjectId userId = userDetails.getId();
            ObjectId medicalRecordId = new ObjectId(medicalRecord_Id);
            List<MedicalReportResponse> response = medicalReportService.getMedicalReportForPatient(medicalRecordId,userId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>(Map.of("message",ex.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }
    @PatchMapping("/doctor/{medicalRecordId}")
    public ResponseEntity<?> getReportsByMedicalRecordIdForDoctor(@PathVariable("medicalRecordId") String medicalRecord_Id){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            ObjectId userId = userDetails.getId();
            ObjectId medicalRecordId = new ObjectId(medicalRecord_Id);
            List<MedicalReportResponse>response=medicalReportService.getMedicalReportsForDoctor(medicalRecordId,userId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>(Map.of("message",ex.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/search")
    public ResponseEntity<?> searchMedicalReports(@RequestBody MedicalReportSearchRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            ObjectId userId = userDetails.getId();
            List<MedicalReportResponse> response=medicalReportService.searchMedicalReports(request,userId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch(Exception ex){
            return new ResponseEntity<>(Map.of("message",ex.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }

}
