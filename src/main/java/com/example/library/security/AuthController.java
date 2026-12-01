package com.example.library.security;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new AppUser());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") AppUser user, Model model) {
        String email = user.getEmail() == null ? "" : user.getEmail().trim().toLowerCase();
        if (email.isBlank() || user.getPassword() == null || user.getPassword().length() < 6) {
            model.addAttribute("registrationError", "Укажите email и пароль длиной не менее 6 символов");
            return "register";
        }
        if (userRepository.existsByEmail(email)) {
            model.addAttribute("registrationError", "Пользователь с таким email уже существует");
            return "register";
        }

        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        userRepository.save(user);
        return "redirect:/login?registered";
    }
}
