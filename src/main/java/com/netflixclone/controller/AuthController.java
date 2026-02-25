package com.netflixclone.controller;

import com.netflixclone.model.AppUser;
import com.netflixclone.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("form") RegistrationForm form,
                               BindingResult bindingResult,
                               Model model) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Пароли не совпадают");
        }

        if (userRepository.existsByUsername(form.getUsername())) {
            bindingResult.rejectValue("username", "username.exists", "Имя пользователя уже занято");
        }

        if (userRepository.existsByEmail(form.getEmail())) {
            bindingResult.rejectValue("email", "email.exists", "Email уже используется");
        }

        if (bindingResult.hasErrors()) {
            log.warn("Registration validation failed: {}", bindingResult.getAllErrors());
            return "register";
        }

        AppUser user = new AppUser(
                form.getUsername(),
                form.getEmail(),
                passwordEncoder.encode(form.getPassword()),
                AppUser.Role.USER
        );

        userRepository.save(user);
        log.info("User registered: username={}", form.getUsername());

        return "redirect:/login?registered";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam String email, RedirectAttributes ra) {
        var userOpt = userRepository.findByEmail(email.trim());
        if (userOpt.isPresent()) {
            AppUser user = userOpt.get();
            String token = java.util.UUID.randomUUID().toString().replace("-", "");
            user.setResetToken(token);
            user.setResetTokenExpiry(java.time.Instant.now().plusSeconds(3600));
            userRepository.save(user);
            log.info("Password reset requested for {}, token: {}", email, token);
            // В реальном приложении отправить email. Для демо — ссылка в логах и на странице
            ra.addFlashAttribute("resetLink", "/reset-password?token=" + token);
        }
        ra.addFlashAttribute("message", "Если аккаунт с таким email существует, инструкция отправлена на почту.");
        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm(@RequestParam(required = false) String token, Model model) {
        if (token == null || token.isBlank()) {
            return "redirect:/login";
        }
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token,
                               @RequestParam String newPassword,
                               @RequestParam String confirmPassword,
                               RedirectAttributes ra) {
        if (!newPassword.equals(confirmPassword)) {
            ra.addFlashAttribute("error", "Пароли не совпадают");
            return "redirect:/reset-password?token=" + token;
        }
        if (newPassword.length() < 6) {
            ra.addFlashAttribute("error", "Пароль должен быть не менее 6 символов");
            return "redirect:/reset-password?token=" + token;
        }
        var userOpt = userRepository.findByResetToken(token);
        if (userOpt.isEmpty() || userOpt.get().getResetTokenExpiry() == null
                || userOpt.get().getResetTokenExpiry().isBefore(java.time.Instant.now())) {
            ra.addFlashAttribute("error", "Ссылка недействительна или истекла");
            return "redirect:/login";
        }
        AppUser user = userOpt.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
        log.info("Password reset completed for user: {}", user.getUsername());
        ra.addFlashAttribute("message", "Пароль успешно изменён. Войдите с новым паролем.");
        return "redirect:/login";
    }

    public static class RegistrationForm {

        @NotBlank(message = "Имя пользователя обязательно")
        @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
        private String username;

        @NotBlank(message = "Email обязателен")
        @Email(message = "Некорректный формат email")
        private String email;

        @NotBlank(message = "Пароль обязателен")
        @Size(min = 6, max = 100, message = "Пароль должен быть не менее 6 символов")
        private String password;

        @NotBlank(message = "Подтверждение пароля обязательно")
        private String confirmPassword;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getConfirmPassword() {
            return confirmPassword;
        }

        public void setConfirmPassword(String confirmPassword) {
            this.confirmPassword = confirmPassword;
        }

    }
}

