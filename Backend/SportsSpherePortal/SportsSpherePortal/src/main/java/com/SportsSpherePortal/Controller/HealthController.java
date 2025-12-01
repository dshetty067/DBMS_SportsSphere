package com.SportsSpherePortal.Controller;


import com.SportsSpherePortal.Entity.HealthProfile;
import com.SportsSpherePortal.Service.HealthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @Autowired
    private HealthService healthService;

    @GetMapping("/user/{id}")
    public HealthProfile getHealthByStudentId(@PathVariable Long id){
        return healthService.getHealthForUser(id);
    }
}
