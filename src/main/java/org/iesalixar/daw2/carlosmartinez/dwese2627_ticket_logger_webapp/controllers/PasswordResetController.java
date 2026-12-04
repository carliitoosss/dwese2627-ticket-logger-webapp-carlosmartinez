package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.PasswordResetDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.PasswordResetRequestDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services.PasswordResetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm(Model model) {
        model.addAttribute("dto", new PasswordResetRequestDTO());
        return "views/reset-password/forgot-password";
    }

    @PostMapping("/forgot")
    public String handleForgotPassword(
            @Valid @ModelAttribute("dto") PasswordResetRequestDTO dto,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "views/reset-password/forgot-password";
        }

        passwordResetService.requestPasswordReset(
                dto.getEmail(), request.getRemoteAddr(), request.getHeader("User-Agent"));

        redirect.addFlashAttribute("successMessage",
                "Si existe una cuenta con ese correo, recibirás un enlace de recuperación.");
        return "redirect:/auth/forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam("token") String token, Model model) {
        var dto = new PasswordResetDTO();
        dto.setToken(token);
        model.addAttribute("dto", dto);
        return "views/reset-password/reset-password";
    }

    @PostMapping("/reset-password")
    public String handleResetPassword(
            @Valid @ModelAttribute("dto") PasswordResetDTO dto,
            BindingResult result,
            RedirectAttributes redirect) {
        if (!result.hasErrors() && !dto.getNewPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch",
                    "Las contraseñas no coinciden.");
        }
        if (result.hasErrors()) {
            return "views/reset-password/reset-password";
        }

        try {
            passwordResetService.resetPassword(dto.getToken(), dto.getNewPassword());
            redirect.addFlashAttribute("successMessage",
                    "Contraseña actualizada. Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMessage",
                    "No se pudo restablecer la contraseña. Solicita un enlace nuevo.");
            return "redirect:/auth/forgot-password";
        }
    }
}