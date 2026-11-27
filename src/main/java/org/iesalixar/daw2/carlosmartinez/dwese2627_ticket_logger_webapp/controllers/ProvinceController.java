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
    public String listProvinces(@PageableDefault(size = 10, sort = "name") Pageable pageable,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortDir, Model model, Locale locale) {
        Sort.Order order = pageable.getSort().iterator().next();
        if (sortField != null) {
            String property = "regionName".equals(sortField) ? "region.name" : sortField;
            order = new Sort.Order("desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC, property);
        }
        if (!Set.of("id", "code", "name", "region.name").contains(order.getProperty())) {
            order = Sort.Order.asc("name");
        }
        PageRequest request = PageRequest.of(
                Math.min(pageable.getPageNumber(), Integer.MAX_VALUE / pageable.getPageSize()),
                pageable.getPageSize(), Sort.by(order));
        Page<ProvinceDTO> result;
        try {
            result = provinceService.list(request);
            int lastPage = Math.max(0, result.getTotalPages() - 1);
            if (request.getPageNumber() > lastPage) {
                result = provinceService.list(request.withPage(lastPage));
            }
        } catch (Exception e) {
            logger.error("Error al cargar el listado", e);
            model.addAttribute("errorMessage", message("list.error", locale));
            result = Page.empty(request.first());
        }
        model.addAttribute("page", result);
        model.addAttribute("sortParam", order.getProperty() + "," + order.getDirection().name().toLowerCase(Locale.ROOT));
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
