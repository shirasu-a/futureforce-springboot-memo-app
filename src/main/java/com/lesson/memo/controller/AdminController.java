package com.lesson.memo.controller;

import jakarta.validation.Valid;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.lesson.memo.form.AdminForm;
import com.lesson.memo.model.Admin;
import com.lesson.memo.repository.AdminRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("adminForm", new AdminForm());
        return "admin-signup";
    }

    @PostMapping("/signup")
    public String signup(
            @ModelAttribute("adminForm") @Valid AdminForm form,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "admin-signup";
        }

        if (adminRepository.findByEmail(form.getEmail()).isPresent()) {
            result.rejectValue("email", "duplicate",
                    "このメールアドレスは既に登録されています");
            return "admin-signup";
        }

        Admin admin = new Admin();
        admin.setLastName(form.getLastName());
        admin.setFirstName(form.getFirstName());
        admin.setEmail(form.getEmail());

        // パスワードをハッシュ化して保存
        admin.setPassword(passwordEncoder.encode(form.getPassword()));

        adminRepository.save(admin);

        return "redirect:/admin/signin";
    }

    @GetMapping("/signin")
    public String showSigninForm() {
        return "admin-signin";
    }
}