package com.netflixclone.controller;

import com.netflixclone.model.AppUser;
import com.netflixclone.repository.AppUserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private static final Logger log = LoggerFactory.getLogger(ProfileController.class);
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileController(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String profileForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        AppUser user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow();
        model.addAttribute("form", ProfileForm.fromUser(user));
        return "profile";
    }

    @PostMapping
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @Valid @ModelAttribute("form") ProfileForm form,
                                BindingResult bindingResult,
                                RedirectAttributes ra) {
        AppUser user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow();

        if (form.getNewPassword() != null && !form.getNewPassword().isEmpty()) {
            if (form.getCurrentPassword() == null || form.getCurrentPassword().isEmpty()) {
                bindingResult.rejectValue("currentPassword", "password.required", "Введите текущий пароль для смены");
            } else if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPassword())) {
                bindingResult.rejectValue("currentPassword", "password.invalid", "Неверный текущий пароль");
            }
        }
        if (form.getNewPassword() != null && !form.getNewPassword().isEmpty()) {
            if (form.getNewPassword().length() < 6) {
                bindingResult.rejectValue("newPassword", "password.short", "Пароль должен быть не менее 6 символов");
            } else if (!form.getNewPassword().equals(form.getConfirmNewPassword())) {
                bindingResult.rejectValue("confirmNewPassword", "password.mismatch", "Пароли не совпадают");
            }
        }

        if (!form.getUsername().equals(user.getUsername()) && userRepository.existsByUsername(form.getUsername())) {
            bindingResult.rejectValue("username", "username.exists", "Имя пользователя уже занято");
        }

        if (!form.getEmail().equals(user.getEmail()) && userRepository.existsByEmail(form.getEmail())) {
            bindingResult.rejectValue("email", "email.exists", "Email уже используется");
        }

        if (bindingResult.hasErrors()) {
            log.warn("Profile update validation failed for user {}", user.getUsername());
            return "profile";
        }

        user.setUsername(form.getUsername());
        user.setEmail(form.getEmail());
        if (form.getNewPassword() != null && !form.getNewPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(form.getNewPassword()));
        }
        userRepository.save(user);
        log.info("Profile updated for user: {}", user.getUsername());
        ra.addFlashAttribute("message", "Профиль обновлён");
        return "redirect:/profile";
    }

    public static class ProfileForm {
        @NotBlank(message = "Имя пользователя обязательно")
        @Size(min = 3, max = 50)
        private String username;

        @NotBlank(message = "Email обязателен")
        @Email
        private String email;

        private String currentPassword;
        @Size(min = 6, max = 100, message = "Пароль должен быть 6–100 символов")
        private String newPassword;
        private String confirmNewPassword;

        public static ProfileForm fromUser(AppUser user) {
            ProfileForm f = new ProfileForm();
            f.username = user.getUsername();
            f.email = user.getEmail();
            return f;
        }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getCurrentPassword() { return currentPassword; }
        public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
        public String getConfirmNewPassword() { return confirmNewPassword; }
        public void setConfirmNewPassword(String confirmNewPassword) { this.confirmNewPassword = confirmNewPassword; }
    }
}
