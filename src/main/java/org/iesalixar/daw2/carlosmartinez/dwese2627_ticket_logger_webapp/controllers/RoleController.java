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
@RequestMapping("/roles")
public class RoleController {
    private static final Logger logger = LoggerFactory.getLogger(RoleController.class);
    private final RoleService service;
    private final MessageSource messages;
    public RoleController(RoleService service, MessageSource messages) {
        this.service = service; this.messages = messages;
    }
    @InitBinder("role")
    public void initBinder(WebDataBinder binder) { binder.setAllowedFields("id", "name", "displayName", "description"); }
    @GetMapping
    public String listRoles(@PageableDefault(size = 10, sort = "name") Pageable pageable,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortDir, Model model, Locale locale) {
        Sort.Order order = pageable.getSort().iterator().next();
        if (sortField != null) {
            String property = sortField;
            order = new Sort.Order("desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC, property);
        }
        if (!Set.of("id", "name").contains(order.getProperty())) {
            order = Sort.Order.asc("name");
        }
        PageRequest request = PageRequest.of(
                Math.min(pageable.getPageNumber(), Integer.MAX_VALUE / pageable.getPageSize()),
                pageable.getPageSize(), Sort.by(order));
        Page<RoleDTO> result;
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
        return "views/role/role-list";
    }

    @GetMapping("/new")
    public String showNewForm(Model model) {
        model.addAttribute("role", new RoleCreateDTO());
        return form(model);
    }
    @GetMapping("/edit")
    public String showEditForm(@RequestParam Long id, Model model, RedirectAttributes redirect, Locale locale) {
        try {
            model.addAttribute("role", service.getForEdit(id));
            return form(model);
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("errorMessage", message("error.notfound.description", locale));
        } catch (DataAccessException e) {
            redirect.addFlashAttribute("errorMessage", message("error.database.description", locale));
        }
        return "redirect:/roles";
    }
    @GetMapping("/detail")
    public String showDetail(@RequestParam Long id, Model model, RedirectAttributes redirect, Locale locale) {
        try {
            model.addAttribute("role", service.getDetail(id));
            return "views/role/role-detail";
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("errorMessage", message("error.notfound.description", locale));
        } catch (DataAccessException e) {
            redirect.addFlashAttribute("errorMessage", message("error.database.description", locale));
        }
        return "redirect:/roles";
    }
    @PostMapping("/insert")
    public String insertRole(@Valid @ModelAttribute("role") RoleCreateDTO dto, BindingResult result,
            Model model, RedirectAttributes redirect, Locale locale) {
        dto.setId(null);
        return save(dto, result, model, redirect, locale);
    }
    @PostMapping("/update")
    public String updateRole(@Valid @ModelAttribute("role") RoleUpdateDTO dto, BindingResult result,
            Model model, RedirectAttributes redirect, Locale locale) {
        return save(dto, result, model, redirect, locale);
    }
    private String save(Object dto, BindingResult result, Model model, RedirectAttributes redirect, Locale locale) {
        if (!result.hasErrors()) {
            try {
                if (dto instanceof RoleCreateDTO create) service.create(create);
                else service.update((RoleUpdateDTO) dto);
                redirect.addFlashAttribute("successMessage", message("saved", locale));
                return "redirect:/roles";
            } catch (DuplicateResourceException | DuplicateKeyException e) {
                result.rejectValue("name", "role.name.duplicate");
            } catch (ResourceNotFoundException e) {
                redirect.addFlashAttribute("errorMessage", message("error.notfound.description", locale));
                return "redirect:/roles";
            } catch (DataAccessException e) {
                logger.error("Error al guardar role", e);
                model.addAttribute("errorMessage", message("save.error", locale));
            }
        }
        return form(model);
    }
    @PostMapping("/delete")
    public String deleteRole(@RequestParam Long id, RedirectAttributes redirect, Locale locale) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("successMessage", message("deleted", locale));
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("errorMessage", message("error.notfound.description", locale));
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("errorMessage", message("role.assigned", locale));
        } catch (DataAccessException e) {
            logger.error("Error al eliminar role", e);
            redirect.addFlashAttribute("errorMessage", message("delete.error", locale));
        }
        return "redirect:/roles";
    }
    private String form(Model model) {
        return "views/role/role-form";
    }
    private String message(String key, Locale locale) { return messages.getMessage(key, null, locale); }
}
