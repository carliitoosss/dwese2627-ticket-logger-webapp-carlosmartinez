package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.controllers;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.UserProfileFormDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services.UserProfileService;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.Principal;
import java.util.Locale;

@Controller
@RequestMapping("/profile")
public class UserProfileController {
    private static final Logger logger = LoggerFactory.getLogger(UserProfileController.class);
    private final UserProfileService service;
    private final MessageSource messages;
    public UserProfileController(UserProfileService service, MessageSource messages) {
        this.service = service;
        this.messages = messages;
    }
    @InitBinder("userProfileForm")
    void bindProfile(WebDataBinder binder) {
        binder.setAllowedFields("firstName", "lastName", "phoneNumber", "bio", "locale");
    }

    @GetMapping("/edit")
    public String showProfileForm(Model model, Locale locale, Principal principal) {
        model.addAttribute("userProfileForm", new UserProfileFormDTO());
        try {
            model.addAttribute("userProfileForm", service.getForm(principal.getName()));
        } catch (ResourceNotFoundException e) {
            model.addAttribute("errorMessage", messages.getMessage("error.notfound.description", null, locale));
        } catch (Exception e) {
            logger.error("Error al cargar el perfil", e);
            model.addAttribute("errorMessage", messages.getMessage("msg.userProfile.error", null, locale));
        }
        return "views/user-profile/user-profile-form";
    }
    @PostMapping("/update")
    public String updateProfile(@Valid @ModelAttribute("userProfileForm") UserProfileFormDTO dto, BindingResult result,
            @RequestParam(value = "profileImageFile", required = false) MultipartFile profileImageFile,
                RedirectAttributes redirect, Locale locale, Principal principal) {
        String key;
        try {
            if (result.hasErrors()) {
                UserProfileFormDTO current = service.getForm(principal.getName());
                dto.setEmail(current.getEmail());
                dto.setProfileImage(current.getProfileImage());
                return "views/user-profile/user-profile-form";
            }
            service.updateProfile(principal.getName(), dto, profileImageFile);
            redirect.addFlashAttribute("successMessage", messages.getMessage("msg.userProfile.success", null, locale));
            return "redirect:/profile/edit";
        } catch (ResourceNotFoundException e) {
            key = "error.notfound.description";
        } catch (InvalidFileException e) {
            key = "msg.userProfile.image.invalid";
        } catch (Exception e) {
            logger.error("Error al guardar el perfil", e);
            key = "msg.userProfile.error";
        }
        redirect.addFlashAttribute("errorMessage", messages.getMessage(key, null, locale));
        return "redirect:/profile/edit";
    }
}
