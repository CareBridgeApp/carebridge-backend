package com.carebridge.carebridge.Controller;

import com.carebridge.carebridge.Dto.OverviewResponse;
import com.carebridge.carebridge.Service.OverviewService;
import com.carebridge.carebridge.entity.UserDetails;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/overview")
public class OverviewController {
    @Autowired
    private OverviewService overviewService;
    @GetMapping
    public ResponseEntity<?> getOverview(){
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails user = (UserDetails) auth.getPrincipal();
            ObjectId userId=user.getId();
            OverviewResponse response=overviewService.getOverview(userId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","Patient information unavailable"),HttpStatus.BAD_REQUEST);
        }
    }
}
