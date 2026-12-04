package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.controllers;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.ProvinceDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services.ProvinceService;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services.RegionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.ProvinceCreateDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.RegionDTO;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.springframework.validation.BeanPropertyBindingResult;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.doThrow;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.ProvinceUpdateDTO;
import org.springframework.data.domain.Page;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.ProvinceDetailDTO;

@ExtendWith(MockitoExtension.class)
class ProvinceControllerTest {

    @Mock
    private ProvinceService provinceService;

    @Mock
    private RegionService regionService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private ProvinceController controller;

    @Test
    void listProvincesDevuelveLaVistaYLaPagina() {
        var request = PageRequest.of(0, 10, Sort.by("name"));
        var province = new ProvinceDTO(1L, "41", "Sevilla", "Andalucía");
        var page = new PageImpl<>(List.of(province), request, 1);
        var model = new ExtendedModelMap();

        when(provinceService.list(request)).thenReturn(page);

        String view = controller.listProvinces(request, null, null, model, Locale.of("es"));

        assertEquals("views/province/province-list", view);
        assertEquals(page, model.getAttribute("page"));
        assertEquals("name,asc", model.getAttribute("sortParam"));
        verify(provinceService).list(request);
    }
    @Test
    void showNewFormDevuelveElFormularioYLasComunidades() {
        var model = new ExtendedModelMap();
        var redirect = new RedirectAttributesModelMap();
        var regions = List.of(new RegionDTO(1L, "Andalucía", "01"));

        when(regionService.listAll()).thenReturn(regions);

        String view = controller.showNewForm(model, redirect, Locale.of("es"));

        assertEquals("views/province/province-form", view);
        assertInstanceOf(ProvinceCreateDTO.class, model.getAttribute("province"));
        assertEquals(regions, model.getAttribute("listRegions"));
        verify(regionService).listAll();
    }
    @Test
    void insertProvinceGuardaYRedirigeAlListado() {
        var dto = new ProvinceCreateDTO(null, "41", "Sevilla", 1L);
        var result = new BeanPropertyBindingResult(dto, "province");
        var redirect = new RedirectAttributesModelMap();
        var model = new ExtendedModelMap();

        String view = controller.insertProvince(dto, result, redirect, model, Locale.of("es"));

        assertEquals("redirect:/provinces", view);
        verify(provinceService).create(dto);
    }
    @Test
    void insertProvinceConErroresVuelveAlFormularioSinGuardar() {
        var dto = new ProvinceCreateDTO(null, "", "Sevilla", 1L);
        var result = new BeanPropertyBindingResult(dto, "province");
        result.rejectValue("code", "NotBlank");

        var redirect = new RedirectAttributesModelMap();
        var model = new ExtendedModelMap();
        var regions = List.of(new RegionDTO(1L, "Andalucía", "01"));
        when(regionService.listAll()).thenReturn(regions);

        String view = controller.insertProvince(dto, result, redirect, model, Locale.of("es"));

        assertEquals("views/province/province-form", view);
        assertEquals(regions, model.getAttribute("listRegions"));
        verifyNoInteractions(provinceService);
    }
    @Test
    void deleteProvinceBorraYRedirigeAlListado() {
        var redirect = new RedirectAttributesModelMap();

        String view = controller.deleteProvince(41L, redirect, Locale.of("es"));

        verify(provinceService).delete(41L);
        assertEquals("redirect:/provinces", view);
    }
    @Test
    void deleteProvinceConExcepcionRedirigeYDejaMensaje() {
        var redirect = new RedirectAttributesModelMap();
        var locale = Locale.of("es");
        String mensaje = "No se pudo eliminar la provincia.";

        doThrow(new IllegalStateException("Fallo simulado"))
                .when(provinceService).delete(41L);
        when(messageSource.getMessage("msg.province-controller.delete.error", null, locale))
                .thenReturn(mensaje);

        String view = controller.deleteProvince(41L, redirect, locale);

        assertEquals("redirect:/provinces", view);
        assertEquals(mensaje, redirect.getFlashAttributes().get("errorMessage"));
    }
    @Test
    void listProvincesConExcepcionMuestraElListadoVacioYUnAviso() {
        var request = PageRequest.of(0, 10, Sort.by("name"));
        var model = new ExtendedModelMap();
        var locale = Locale.of("es");
        String mensaje = "No se pudo cargar el listado.";

        when(provinceService.list(request))
                .thenThrow(new IllegalStateException("Fallo simulado"));
        when(messageSource.getMessage("msg.province-controller.list.error", null, locale))
                .thenReturn(mensaje);

        String view = controller.listProvinces(request, null, null, model, locale);

        assertEquals("views/province/province-list", view);
        assertEquals(Page.empty(request), model.getAttribute("page"));
        assertEquals(mensaje, model.getAttribute("errorMessage"));
    }

    @Test
    void showEditFormCargaLaProvinciaYLasComunidades() {
        var model = new ExtendedModelMap();
        var redirect = new RedirectAttributesModelMap();
        var province = new ProvinceUpdateDTO(41L, "41", "Sevilla", 1L);
        var regions = List.of(new RegionDTO(1L, "Andalucía", "01"));

        when(provinceService.getForEdit(41L)).thenReturn(province);
        when(regionService.listAll()).thenReturn(regions);

        String view = controller.showEditForm(41L, model, redirect, Locale.of("es"));

        assertEquals("views/province/province-form", view);
        assertEquals(province, model.getAttribute("province"));
        assertEquals(regions, model.getAttribute("listRegions"));
    }
    @Test
    void showEditFormSiNoExisteRedirigeAlListado() {
        var model = new ExtendedModelMap();
        var redirect = new RedirectAttributesModelMap();
        var locale = Locale.of("es");
        String mensaje = "Provincia no encontrada.";

        when(provinceService.getForEdit(99L))
                .thenThrow(new ResourceNotFoundException("province", "id", 99L));
        when(messageSource.getMessage("msg.province-controller.detail.notFound", null, locale))
                .thenReturn(mensaje);

        String view = controller.showEditForm(99L, model, redirect, locale);

        assertEquals("redirect:/provinces", view);
        assertEquals(mensaje, redirect.getFlashAttributes().get("errorMessage"));
    }

    @Test
    void insertProvinceConCodigoDuplicadoRedirigeAlAlta() {
        var dto = new ProvinceCreateDTO(null, "41", "Sevilla", 1L);
        var result = new BeanPropertyBindingResult(dto, "province");
        var redirect = new RedirectAttributesModelMap();
        var model = new ExtendedModelMap();
        var locale = Locale.of("es");
        String mensaje = "Ya existe una provincia con ese código.";

        doThrow(new DuplicateResourceException("province", "code", "41"))
                .when(provinceService).create(dto);
        when(messageSource.getMessage("msg.province-controller.insert.codeExist", null, locale))
                .thenReturn(mensaje);

        String view = controller.insertProvince(dto, result, redirect, model, locale);

        assertEquals("redirect:/provinces/new", view);
        assertEquals(mensaje, redirect.getFlashAttributes().get("errorMessage"));
    }
    @Test
    void updateProvinceGuardaYRedirigeAlListado() {
        var dto = new ProvinceUpdateDTO(41L, "41", "Sevilla", 1L);
        var result = new BeanPropertyBindingResult(dto, "province");
        var redirect = new RedirectAttributesModelMap();
        var model = new ExtendedModelMap();

        String view = controller.updateProvince(dto, result, redirect, model, Locale.of("es"));

        verify(provinceService).update(dto);
        assertEquals("redirect:/provinces", view);
    }

    @Test
    void updateProvinceConErroresVuelveAlFormularioSinGuardar() {
        var dto = new ProvinceUpdateDTO(41L, "", "Sevilla", 1L);
        var result = new BeanPropertyBindingResult(dto, "province");
        result.rejectValue("code", "NotBlank");

        var redirect = new RedirectAttributesModelMap();
        var model = new ExtendedModelMap();
        var regions = List.of(new RegionDTO(1L, "Andalucía", "01"));
        when(regionService.listAll()).thenReturn(regions);

        String view = controller.updateProvince(dto, result, redirect, model, Locale.of("es"));

        assertEquals("views/province/province-form", view);
        assertEquals(regions, model.getAttribute("listRegions"));
        verifyNoInteractions(provinceService);
    }

    @Test
    void updateProvinceConCodigoDuplicadoVuelveAEditar() {
        var dto = new ProvinceUpdateDTO(41L, "29", "Sevilla", 1L);
        var result = new BeanPropertyBindingResult(dto, "province");
        var redirect = new RedirectAttributesModelMap();
        var model = new ExtendedModelMap();
        var locale = Locale.of("es");
        String mensaje = "Ya existe una provincia con ese código.";

        doThrow(new DuplicateResourceException("province", "code", "29"))
                .when(provinceService).update(dto);
        when(messageSource.getMessage("msg.province-controller.update.codeExist", null, locale))
                .thenReturn(mensaje);

        String view = controller.updateProvince(dto, result, redirect, model, locale);

        assertEquals("redirect:/provinces/edit?id=41", view);
        assertEquals(mensaje, redirect.getFlashAttributes().get("errorMessage"));
    }

    @Test
    void updateProvinceSiNoExisteRedirigeAlListado() {
        var dto = new ProvinceUpdateDTO(99L, "41", "Sevilla", 1L);
        var result = new BeanPropertyBindingResult(dto, "province");
        var redirect = new RedirectAttributesModelMap();
        var model = new ExtendedModelMap();
        var locale = Locale.of("es");
        String mensaje = "Provincia no encontrada.";

        doThrow(new ResourceNotFoundException("province", "id", 99L))
                .when(provinceService).update(dto);
        when(messageSource.getMessage("msg.province-controller.detail.notFound", null, locale))
                .thenReturn(mensaje);

        String view = controller.updateProvince(dto, result, redirect, model, locale);

        assertEquals("redirect:/provinces", view);
        assertEquals(mensaje, redirect.getFlashAttributes().get("errorMessage"));
    }
    @Test
    void showDetailCargaLaProvinciaEnElModelo() {
        var model = new ExtendedModelMap();
        var redirect = new RedirectAttributesModelMap();
        var region = new RegionDTO(1L, "Andalucía", "01");
        var province = new ProvinceDetailDTO(41L, "41", "Sevilla", region);

        when(provinceService.getDetail(41L)).thenReturn(province);

        String view = controller.showDetail(41L, model, redirect, Locale.of("es"));

        assertEquals("views/province/province-detail", view);
        assertEquals(province, model.getAttribute("province"));
        verify(provinceService).getDetail(41L);
    }

    @Test
    void showDetailSiNoExisteRedirigeAlListadoConAviso() {
        var model = new ExtendedModelMap();
        var redirect = new RedirectAttributesModelMap();
        var locale = Locale.of("es");
        String mensaje = "Provincia no encontrada.";

        when(provinceService.getDetail(99L))
                .thenThrow(new ResourceNotFoundException("province", "id", 99L));
        when(messageSource.getMessage("msg.province-controller.detail.notFound", null, locale))
                .thenReturn(mensaje);

        String view = controller.showDetail(99L, model, redirect, locale);

        assertEquals("redirect:/provinces", view);
        assertEquals(mensaje, redirect.getFlashAttributes().get("errorMessage"));
    }
}