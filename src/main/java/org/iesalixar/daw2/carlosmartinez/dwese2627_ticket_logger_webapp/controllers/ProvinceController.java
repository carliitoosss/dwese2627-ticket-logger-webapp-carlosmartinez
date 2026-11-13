package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.controllers;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.*;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.*;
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
@RequestMapping("/provinces")
public class ProvinceController {
    private static final Logger logger = LoggerFactory.getLogger(ProvinceController.class);
    private final ProvinceService provinceService;
    private final RegionService regionService;
    private final MessageSource messageSource;

    public ProvinceController(ProvinceService provinceService, MessageSource messageSource, RegionService regionService) {
        this.provinceService = provinceService;
        this.messageSource = messageSource;
        this.regionService = regionService;
    }

    @GetMapping
    public String listProvinces(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortField", defaultValue = "name") String sortField,
            @RequestParam(name = "sortDir", defaultValue = "asc") String sortDir,
            Model model, Locale locale) {
        if (size <= 0) size = 10;
        page = Math.max(0, Math.min(page, Integer.MAX_VALUE / size));
        if (!Set.of("id", "code", "name", "regionName").contains(sortField)) sortField = "name";
        sortDir = "desc".equalsIgnoreCase(sortDir) ? "desc" : "asc";
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortField);
        try {
            Page<ProvinceDTO> result = provinceService.list(PageRequest.of(page, size, sort));
            int lastPage = Math.max(0, result.getTotalPages() - 1);
            if (page > lastPage) {
                page = lastPage;
                result = provinceService.list(PageRequest.of(page, size, sort));
            }
            model.addAttribute("listProvinces", result.getContent());
            model.addAttribute("totalElements", result.getTotalElements());
            model.addAttribute("totalPages", result.getTotalPages());
        } catch (Exception e) {
            logger.error("Error al listar provinces", e);
            model.addAttribute("listProvinces", List.of());
            model.addAttribute("totalElements", 0L);
            model.addAttribute("totalPages", 0);
            model.addAttribute("errorMessage", message("list.error", locale));
            page = 0;
        }
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", "asc".equals(sortDir) ? "desc" : "asc");
        return "views/province/province-list";
    }

    @GetMapping("/new")
    public String showNewForm(Model model, RedirectAttributes redirectAttributes, Locale locale) {
        model.addAttribute("province", new ProvinceCreateDTO());
        return form(model, redirectAttributes, locale);
    }

    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            model.addAttribute("province", provinceService.getForEdit(id));
            return form(model, redirectAttributes, locale);
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "detail.notFound", locale);
        } catch (Exception e) {
            logger.error("Error al cargar province con ID {}", id, e);
            flash(redirectAttributes, "edit.error", locale);
        }
        return "redirect:/provinces";
    }

    @PostMapping("/insert")
    public String insertProvince(@Valid @ModelAttribute("province") ProvinceCreateDTO dto,
            BindingResult result, RedirectAttributes redirectAttributes, Model model, Locale locale) {
        if (result.hasErrors()) return form(model, redirectAttributes, locale);
        try {
            provinceService.create(dto);
            return "redirect:/provinces";
        } catch (DuplicateResourceException e) {
            flash(redirectAttributes, "insert.codeExist", locale);
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "insert.error", locale);
        } catch (Exception e) {
            logger.error("Error al insertar province", e);
            flash(redirectAttributes, "insert.error", locale);
        }
        return "redirect:/provinces/new";
    }

    @PostMapping("/update")
    public String updateProvince(@Valid @ModelAttribute("province") ProvinceUpdateDTO dto,
            BindingResult result, RedirectAttributes redirectAttributes, Model model, Locale locale) {
        if (result.hasErrors()) return form(model, redirectAttributes, locale);
        try {
            provinceService.update(dto);
            return "redirect:/provinces";
        } catch (DuplicateResourceException e) {
            flash(redirectAttributes, "update.codeExist", locale);
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "detail.notFound", locale);
            return "redirect:/provinces";
        } catch (Exception e) {
            logger.error("Error al actualizar province", e);
            flash(redirectAttributes, "update.error", locale);
        }
        return "redirect:/provinces/edit?id=" + dto.getId();
    }

    @PostMapping("/delete")
    public String deleteProvince(@RequestParam("id") Long id,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            provinceService.delete(id);
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "detail.notFound", locale);
        } catch (Exception e) {
            logger.error("Error al eliminar province con ID {}", id, e);
            flash(redirectAttributes, "delete.error", locale);
        }
        return "redirect:/provinces";
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") Long id, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            model.addAttribute("province", provinceService.getDetail(id));
            return "views/province/province-detail";
        } catch (ResourceNotFoundException e) {
            flash(redirectAttributes, "detail.notFound", locale);
        } catch (Exception e) {
            logger.error("Error al consultar province con ID {}", id, e);
            flash(redirectAttributes, "detail.error", locale);
        }
        return "redirect:/provinces";
    }

    private String form(Model model, RedirectAttributes redirectAttributes, Locale locale) {
        try {
        model.addAttribute("listRegions", regionService.listAll());
            return "views/province/province-form";
        } catch (Exception e) {
            logger.error("Error al cargar el formulario de province", e);
            flash(redirectAttributes, "edit.error", locale);
            return "redirect:/provinces";
        }
    }

    private String message(String suffix, Locale locale) {
        return messageSource.getMessage("msg.province-controller." + suffix, null, locale);
    }

    private void flash(RedirectAttributes redirectAttributes, String suffix, Locale locale) {
        redirectAttributes.addFlashAttribute("errorMessage", message(suffix, locale));
    }
}
