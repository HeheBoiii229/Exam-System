package com.exam.examsystem.controller;

import com.exam.examsystem.entity.Exam;
import com.exam.examsystem.entity.Registration;
import com.exam.examsystem.entity.User;
import com.exam.examsystem.repository.ExamRepository;
import com.exam.examsystem.repository.RegistrationRepository;
import com.exam.examsystem.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class RegistrationController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ExamRepository examRepo;

    @Autowired
    private RegistrationRepository regRepo;

    /* -------------------------------------------------
       LOAD REGISTRATION PAGE
       ------------------------------------------------- */
    @GetMapping("/")
    public String showRegistrationForm(Model model) {

        // Fetch all exams from DB
        List<Exam> exams = examRepo.findAll();

        // DEBUG (you can remove later)
        System.out.println("EXAMS FROM DB = " + exams.size());

        // Send exam list to HTML
        model.addAttribute("exams", exams);

        return "register"; // register.html
    }

    /* -------------------------------------------------
       HANDLE FORM SUBMISSION
       ------------------------------------------------- */
    @PostMapping("/register")
    public String registerCandidate(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam int examId,
            Model model) {

        // Check if user already exists
        User user = userRepo.findByEmail(email);
        if (user == null) {
            user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPhone(phone);
            userRepo.save(user);
        }

        // Fetch exam safely
        Exam exam = examRepo.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        // Create registration
        Registration registration = new Registration();
        registration.setUser(user);
        registration.setExam(exam);
        registration.setRollNumber("ROLL-" + System.currentTimeMillis());

        regRepo.save(registration);

        // Send registration details to success page
        model.addAttribute("reg", registration);

        return "success"; // success.html
    }

    /* -------------------------------------------------
       DEBUG ENDPOINT (VERY IMPORTANT)
       ------------------------------------------------- */
    @GetMapping("/debug-exams")
    @ResponseBody
    public List<Exam> debugExams() {
        return examRepo.findAll();
    }
    @GetMapping("/prove-db")
    @ResponseBody
    public String proveDb() {
        return examRepo.findAll().toString();
    }

}





