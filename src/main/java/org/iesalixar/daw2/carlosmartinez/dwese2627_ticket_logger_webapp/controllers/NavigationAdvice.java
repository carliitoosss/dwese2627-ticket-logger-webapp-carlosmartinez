package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavigationAdvice {
    @ModelAttribute("signedIn")
    boolean signedIn(HttpServletRequest request) {
        return request.getUserPrincipal() != null;
    }

    @ModelAttribute("canManageAccounts")
    boolean canManageAccounts(HttpServletRequest request) {
        return request.isUserInRole("ADMIN");
    }

    @ModelAttribute("canEditPlaces")
    boolean canEditPlaces(HttpServletRequest request) {
        return request.isUserInRole("ADMIN") || request.isUserInRole("MANAGER");
    }
}
