package com.carebridge.carebridge.Controller;

import com.carebridge.carebridge.Dto.UserSignupRequest;
import com.carebridge.carebridge.Enum.IntentType;
import com.carebridge.carebridge.Repository.DoctorRepo;
import com.carebridge.carebridge.Repository.PatientRepo;
import com.carebridge.carebridge.Repository.UserRepo;
import com.carebridge.carebridge.Service.IntentClassificationService;
import com.carebridge.carebridge.Service.UserService;
import com.carebridge.carebridge.Utils.JWTutil;
import com.carebridge.carebridge.Dto.LoginEntry;
import com.carebridge.carebridge.entity.DoctorDetails;
import com.carebridge.carebridge.entity.PatientDetails;
import com.carebridge.carebridge.entity.UserDetails;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping("/public")
@RestController
@Slf4j
public class PublicController {
    @Autowired
    private UserService userService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JWTutil jwtutil;
    @Autowired
    private PatientRepo patientRepo;
    @Autowired
    private DoctorRepo doctorRepo;
    @Autowired
    private UserRepo  userRepo;
    @Autowired
    private IntentClassificationService classifier;
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody UserSignupRequest userDetails) {
        UserDetails user = userRepo.findByEmail(userDetails.getEmail());
        UserDetails userDetails1=new UserDetails();
        if (user!=null) {
            ObjectId userId = user.getId();
            PatientDetails patient = patientRepo.findByUserid(userId);
            if (patient != null) {
                return new ResponseEntity<>(Map.of("message", "Profile already exists for this user"), HttpStatus.BAD_REQUEST);
            } else {
                DoctorDetails doctor =
                        doctorRepo.findByUserid(userId);
                if (doctor != null) {
                    return new ResponseEntity<>(
                            Map.of("message", "Profile already exists for this user"),
                            HttpStatus.BAD_REQUEST
                    );
                }
                userDetails1 =userService.saveUserDetails(userDetails);
                return new ResponseEntity<>(
                        Map.of(
                                "message", "User Details have been successfully updated!",
                                "userId", userDetails1.getId().toHexString()
                        ), HttpStatus.CREATED
                );
            }
        }
        userDetails1= userService.saveUserDetails(userDetails);
        return new ResponseEntity<>(
                Map.of("userId", userDetails1.getId().toHexString()),
                HttpStatus.OK
        );
    }
    @PostMapping("/login1")
    public ResponseEntity<?> login_user(@RequestBody LoginEntry loginEntry) {
        try{
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginEntry.getEmail(), loginEntry.getPassword()));
            UserDetails userDetails=userRepo.findByEmail(loginEntry.getEmail());
            String userid=userDetails.getId().toString();
            String jwt = jwtutil.generateToken(userid);
            return new ResponseEntity<>(jwt, HttpStatus.OK);
        }catch(Exception e){
            log.error("Error occurred while signing up",e);
            return new ResponseEntity<>(Map.of("message","Error occurred while signing up!"),HttpStatus.UNAUTHORIZED);
        }
    }
    @PostMapping("/patientSignup")
    public ResponseEntity<?> patientSignup(@RequestBody PatientDetails patientDetails) {
        try {
            patientRepo.save(patientDetails);
            return new ResponseEntity<>(Map.of("message", "Signup Successful!"), HttpStatus.OK);
        }catch(Exception e){
            return new ResponseEntity<>(Map.of("message", "Signup Failed!"), HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/doctorSignup")
    public ResponseEntity<?> doctorSignup(@RequestBody DoctorDetails doctorDetails) {
        try {
            doctorRepo.save(doctorDetails);
            return new ResponseEntity<>(Map.of("message","Signup Successful!"), HttpStatus.OK);
        }catch(Exception e){
            return new ResponseEntity<>(Map.of("message", "Signup Failed!"), HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/intent")
    public Map<String, String> test(
            @RequestBody Map<String, String> body) {

        IntentType intent = classifier.classify(
                body.get("message")
        );

        return Map.of("intent", intent.name());
    }
    @GetMapping("/awake")
    public ResponseEntity<?> awake() {
        return new ResponseEntity<>(HttpStatus.OK);
    }
    @GetMapping("/run")
    public ResponseEntity<?> running() {
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
