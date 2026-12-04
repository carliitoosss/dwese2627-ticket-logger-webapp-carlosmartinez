package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.controllers;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.*;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.dao.*;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;

@Controller
@RequestMapping("/users")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService service;
    private final RoleService roleService;
    private final MessageSource messages;
    public UserController(UserService service, MessageSource messages, RoleService roleService) {
        this.service = service; this.messages = messages; this.roleService = roleService;
    }
    @InitBinder("user")
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields("id", "email", "passwordHash", "active", "accountNonLocked", "lastPasswordChange", "passwordExpiresAt",
                "failedLoginAttempts", "emailVerified", "mustChangePassword", "roleIds", "roleIds[*]"
        );
    }
    @GetMapping
    public String listUsers(@PageableDefault(size = 10, sort = "email") Pageable pageable,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortDir, Model model, Locale locale) {
        Sort.Order order = pageable.getSort().iterator().next();
        if (sortField != null) {
            String property = sortField;
            order = new Sort.Order("desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC, property);
        }
        if (!Set.of("id", "email", "active").contains(order.getProperty())) {
            order = Sort.Order.asc("email");
        }
        PageRequest request = PageRequest.of(
                Math.min(pageable.getPageNumber(), Integer.MAX_VALUE / pageable.getPageSize()),
                pageable.getPageSize(), Sort.by(order));
        Page<UserDTO> result;
        try {
            result = service.list(request);
            int lastPage = Math.max(0, result.getTotalPages() - 1);
            if (request.getPageNumber() > lastPage) {
                result = service.list(request.withPage(lastPage));
            }
        } catch (Exception e) {
            logger.error("Error al cargar el listado", e);
            model.addAttribute("errorMessage", message("error.database.description", locale));
            result = Page.empty(request.first());
        }
        model.addAttribute("page", result);
        model.addAttribute("sortParam", order.getProperty() + "," + order.getDirection().name().toLowerCase(Locale.ROOT));
        return "views/user/user-list";
    }

    @GetMapping("/new")
    public String showNewForm(Model model, RedirectAttributes redirect, Locale locale) {
        model.addAttribute("user", new UserCreateDTO());
        return formOrRedirect(model, redirect, locale);
    }
    @GetMapping("/edit")
    public String showEditForm(@RequestParam Long id, Model model, RedirectAttributes redirect, Locale locale) {
        try {
            model.addAttribute("user", service.getForEdit(id));
            return formOrRedirect(model, redirect, locale);
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("errorMessage", message("error.notfound.description", locale));
        } catch (DataAccessException e) {
            redirect.addFlashAttribute("errorMessage", message("error.database.description", locale));
        }
        return "redirect:/users";
    }
    @GetMapping("/detail")
    public String showDetail(@RequestParam Long id, Model model, RedirectAttributes redirect, Locale locale) {
        try {
            model.addAttribute("user", service.getDetail(id));
            return "views/user/user-detail";
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("errorMessage", message("error.notfound.description", locale));
        } catch (DataAccessException e) {
            redirect.addFlashAttribute("errorMessage", message("error.database.description", locale));
        }
        return "redirect:/users";
    }
    @PostMapping("/insert")
    public String insertUser(@Valid @ModelAttribute("user") UserCreateDTO dto, BindingResult result,
            Model model, RedirectAttributes redirect, Locale locale) {
        dto.setId(null);
        return save(dto, result, model, redirect, locale);
    }
    @PostMapping("/update")
    public String updateUser(@Valid @ModelAttribute("user") UserUpdateDTO dto, BindingResult result,
            Model model, RedirectAttributes redirect, Locale locale) {
        return save(dto, result, model, redirect, locale);
    }
    private String save(Object dto, BindingResult result, Model model, RedirectAttributes redirect, Locale locale) {
        if (!result.hasErrors()) {
            try {
                if (dto instanceof UserCreateDTO create) service.create(create);
                else service.update((UserUpdateDTO) dto);
                redirect.addFlashAttribute("successMessage", message("saved", locale));
                return "redirect:/users";
            } catch (DuplicateResourceException | DuplicateKeyException e) {
                result.rejectValue("email", "user.email.duplicate");
            } catch (ResourceNotFoundException e) {
                if ("roleIds".equals(e.getField())) result.rejectValue("roleIds", "user.roles.invalid");
                else {
                    redirect.addFlashAttribute("errorMessage", message("error.notfound.description", locale));
                    return "redirect:/users";
                }
            } catch (IllegalArgumentException e) {
                result.rejectValue("passwordDatesValid", "user.dates.order");
            } catch (DataAccessException e) {
                logger.error("Error al guardar user", e);
                model.addAttribute("errorMessage", message("save.error", locale));
            }
        }
        if (dto instanceof UserCreateDTO create) create.setPasswordHash(null);
        else ((UserUpdateDTO) dto).setPasswordHash(null);
        return formOrRedirect(model, redirect, locale);
    }
    @PostMapping("/delete")
    public String deleteUser(@RequestParam Long id, RedirectAttributes redirect, Locale locale) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("successMessage", message("deleted", locale));
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("errorMessage", message("error.notfound.description", locale));
        } catch (DataAccessException e) {
            logger.error("Error al eliminar user", e);
            redirect.addFlashAttribute("errorMessage", message("delete.error", locale));
        }
        return "redirect:/users";
    }
    private String formOrRedirect(Model model, RedirectAttributes redirect, Locale locale) {
        try {
            return form(model);
        } catch (DataAccessException e) {
            logger.error("Error al cargar los roles", e);
            redirect.addFlashAttribute("errorMessage", message("error.database.description", locale));
            return "redirect:/users";
        }
    }
    private String form(Model model) {
        model.addAttribute("listRoles", roleService.listAll());
        return "views/user/user-form";
    }
    private String message(String key, Locale locale) {
        return messages.getMessage(key, null, locale);
    }
}
