package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.controllers;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.*;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Controlador MVC: validación del formulario, vistas y mensajes internacionalizados. */
@Controller
@RequestMapping("/regions")
public class RegionController {
    private static final Logger logger = LoggerFactory.getLogger(RegionController.class);
    private final RegionService regionService;
    private final MessageSource messageSource;

    public RegionController(RegionService regionService, MessageSource messageSource) {
        this.regionService = regionService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String listRegions(@PageableDefault(size = 10, sort = "name") Pageable pageable,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortDir, Model model, Locale locale) {
        Sort.Order order = pageable.getSort().iterator().next();
        if (sortField != null) {
            String property = sortField;
            order = new Sort.Order("desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC, property);
        }
        if (!Set.of("id", "code", "name").contains(order.getProperty())) {
            order = Sort.Order.asc("name");
        }
        PageRequest request = PageRequest.of(
                Math.min(pageable.getPageNumber(), Integer.MAX_VALUE / pageable.getPageSize()),
                pageable.getPageSize(), Sort.by(order));
        Page<RegionDTO> result;
        try {
            result = regionService.list(request);
            int lastPage = Math.max(0, result.getTotalPages() - 1);
            if (request.getPageNumber() > lastPage) {
                result = regionService.list(request.withPage(lastPage));
            }
        } catch (Exception e) {
            logger.error("Error al cargar el listado", e);
            model.addAttribute("errorMessage", message("list.error", locale));
            result = Page.empty(request.first());
        }
        model.addAttribute("page", result);
        model.addAttribute("sortParam", order.getProperty() + "," + order.getDirection().name().toLowerCase(Locale.ROOT));
        return "views/region/region-list";
    }

    @GetMapping("/new")
    public String showNewForm(Model model, RedirectAttributes redirectAttributes, Locale locale) {
        model.addAttribute("region", new RegionCreateDTO());
        return form(model, redirectAttributes, locale);
    }

    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            model.addAttribute("region", regionService.getForEdit(id));
            return form(model, redirectAttributes, locale);
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "detail.notFound", locale);
        } catch (Exception e) {
            logger.error("Error al cargar region con ID {}", id, e);
            flash(redirectAttributes, "edit.error", locale);
        }
        return "redirect:/regions";
    }

    @PostMapping("/insert")
    public String insertRegion(@Valid @ModelAttribute("region") RegionCreateDTO dto,
            BindingResult result, RedirectAttributes redirectAttributes, Model model, Locale locale) {
        if (result.hasErrors()) return form(model, redirectAttributes, locale);
        try {
            regionService.create(dto);
            return "redirect:/regions";
        } catch (DuplicateResourceException e) {
            flash(redirectAttributes, "insert.codeExist", locale);
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "insert.error", locale);
        } catch (Exception e) {
            logger.error("Error al insertar region", e);
            flash(redirectAttributes, "insert.error", locale);
        }
        return "redirect:/regions/new";
    }

    @PostMapping("/update")
    public String updateRegion(@Valid @ModelAttribute("region") RegionUpdateDTO dto,
            BindingResult result, RedirectAttributes redirectAttributes, Model model, Locale locale) {
        if (result.hasErrors()) return form(model, redirectAttributes, locale);
        try {
            regionService.update(dto);
            return "redirect:/regions";
        } catch (DuplicateResourceException e) {
            flash(redirectAttributes, "update.codeExist", locale);
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "detail.notFound", locale);
            return "redirect:/regions";
        } catch (Exception e) {
            logger.error("Error al actualizar region", e);
            flash(redirectAttributes, "update.error", locale);
        }
        return "redirect:/regions/edit?id=" + dto.getId();
    }

    @PostMapping("/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteRegion(@RequestParam("id") Long id,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            regionService.delete(id);
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "detail.notFound", locale);
        } catch (Exception e) {
            logger.error("Error al eliminar region con ID {}", id, e);
            flash(redirectAttributes, "delete.error", locale);
        }
        return "redirect:/regions";
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") Long id, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            model.addAttribute("region", regionService.getDetail(id));
            return "views/region/region-detail";
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "detail.notFound", locale);
        } catch (Exception e) {
            logger.error("Error al consultar region con ID {}", id, e);
            flash(redirectAttributes, "detail.error", locale);
        }
        return "redirect:/regions";
    }

    private String form(Model model, RedirectAttributes redirectAttributes, Locale locale) {
        try {
            return "views/region/region-form";
        } catch (Exception e) {
            logger.error("Error al cargar el formulario de region", e);
            flash(redirectAttributes, "edit.error", locale);
            return "redirect:/regions";
        }
    }

    private String message(String suffix, Locale locale) {
        return messageSource.getMessage("msg.region-controller." + suffix, null, locale);
    }

    private void flash(RedirectAttributes redirectAttributes, String suffix, Locale locale) {
        redirectAttributes.addFlashAttribute("errorMessage", message(suffix, locale));
    }
}
