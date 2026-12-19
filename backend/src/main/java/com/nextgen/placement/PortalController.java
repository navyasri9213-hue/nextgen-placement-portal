package com.nextgen.placement;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PortalController {

    @Autowired private UserRepository userRepo;
    @Autowired private JobRepository jobRepo;
    @Autowired private ApplicationRepository appRepo;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping({"/auth/register", "/register"})
    public User register(@RequestBody User user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userRepo.save(user);
    }

    @PostMapping({"/auth/login", "/login"})
    public ResponseEntity<?> login(@RequestBody User req) {
        return userRepo.findByEmailAndRole(req.getEmail(), req.getRole())
                .filter(u -> u.getPassword() != null && (
                        u.getPassword().equals(req.getPassword()) ||
                        passwordEncoder.matches(req.getPassword(), u.getPassword())
                ))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(401).body("Invalid credentials"));
    }

    @GetMapping("/jobs")
    public List<Job> getAllJobs() {
        return jobRepo.findAll();
    }

    @PostMapping("/jobs")
    public Job createJob(@RequestBody Job job) {
        job.setId(null);
        return jobRepo.save(job);
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id) {
        if (!jobRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        jobRepo.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/applications")
    public List<Application> getAllApplications() {
        return appRepo.findAll();
    }

    @PostMapping("/applications")
    public Application applyJob(@RequestBody Application app) {
        app.setId(null);
        return appRepo.save(app);
    }

    @DeleteMapping("/applications/{id}")
    public ResponseEntity<?> deleteApplication(@PathVariable Long id) {
        if (!appRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        appRepo.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/applications/{id}/shortlist")
    public Application shortlist(@PathVariable Long id) {
        Application app = appRepo.findById(id).orElseThrow();
        app.setStatus("Shortlisted");
        return appRepo.save(app);
    }

    @PutMapping("/applications/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return appRepo.findById(id).map(app -> {
            String newStatus = body.getOrDefault("status", "Applied");
            app.setStatus(newStatus);
            return ResponseEntity.ok(appRepo.save(app));
        }).orElse(ResponseEntity.notFound().build());
    }
}