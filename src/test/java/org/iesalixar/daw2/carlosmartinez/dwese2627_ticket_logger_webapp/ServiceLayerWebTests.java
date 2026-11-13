package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.controllers.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.config.LocaleConfig;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.daos.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.dao.DataAccessResourceFailureException;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Recorre MVC, servicios reales y mapeadores; solo el acceso a datos se simula. */
@WebMvcTest({RegionController.class, ProvinceController.class})
@Import({LocaleConfig.class, RegionServiceImpl.class, ProvinceServiceImpl.class})
class ServiceLayerWebTests {
    @Autowired MockMvc mvc;
    @MockitoBean RegionDAO regions;
    @MockitoBean ProvinceDAO provinces;
    Region region;
    Province province;

    @BeforeEach void prepare() {
        region = new Region("01", "Andalucía"); region.setId(1L);
        province = new Province("41", "Sevilla", region); province.setId(41L);
        region.getProvinces().add(province);
        when(regions.getRegionById(1L)).thenReturn(region);
        when(regions.listAllRegions()).thenReturn(List.of(region));
        when(regions.countRegions()).thenReturn(1L);
        when(regions.listRegionsPage(anyInt(), anyInt(), anyString(), anyString())).thenReturn(List.of(region));
        when(provinces.getProvinceById(41L)).thenReturn(province);
        when(provinces.countProvinces()).thenReturn(1L);
        when(provinces.listProvincesPage(anyInt(), anyInt(), anyString(), anyString())).thenReturn(List.of(province));
    }
    @Test void pagesRenderWithDtosAndRelations() throws Exception {
        for (String url : List.of("/regions", "/regions/new", "/regions/edit?id=1", "/regions/detail?id=1",
                "/provinces", "/provinces/new", "/provinces/edit?id=41", "/provinces/detail?id=41")) {
            mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().string(not(containsString("??"))));
        }
    }
    @Test void createRegionAndProvince() throws Exception {
        mvc.perform(post("/regions/insert").param("code", "ZZ").param("name", "Prueba"))
                .andExpect(redirectedUrl("/regions"));
        verify(regions).insertRegion(argThat(r -> r.getId() == null && r.getCode().equals("ZZ")));
        mvc.perform(post("/provinces/insert").param("code", "ZZ").param("name", "Prueba").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces"));
        verify(provinces).insertProvince(argThat(p -> p.getRegion() == region));
    }
    @Test void duplicateCodesBecomeFlashMessages() throws Exception {
        when(regions.existsRegionByCode("01")).thenReturn(true);
        when(provinces.existsProvinceByCode("41")).thenReturn(true);
        mvc.perform(post("/regions/insert").param("code", "01").param("name", "Duplicada"))
                .andExpect(redirectedUrl("/regions/new")).andExpect(flash().attributeExists("errorMessage"));
        mvc.perform(post("/provinces/insert").param("code", "41").param("name", "Duplicada").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces/new")).andExpect(flash().attributeExists("errorMessage"));
        verify(regions, never()).insertRegion(any()); verify(provinces, never()).insertProvince(any());
    }
    @Test void duplicateUpdatesAreNotPersisted() throws Exception {
        when(regions.existsRegionByCodeAndNotId("02", 1L)).thenReturn(true);
        when(provinces.existsProvinceByCodeAndNotId("42", 41L)).thenReturn(true);
        mvc.perform(post("/regions/update").param("id", "1").param("code", "02").param("name", "Duplicada"))
                .andExpect(redirectedUrl("/regions/edit?id=1")).andExpect(flash().attributeExists("errorMessage"));
        mvc.perform(post("/provinces/update").param("id", "41").param("code", "42").param("name", "Duplicada").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces/edit?id=41")).andExpect(flash().attributeExists("errorMessage"));
        verify(regions, never()).updateRegion(any()); verify(provinces, never()).updateProvince(any());
    }
    @Test void missingResourcesRedirectInsteadOfRenderingNullForms() throws Exception {
        for (String base : List.of("regions", "provinces")) {
            for (String action : List.of("edit", "detail")) {
                mvc.perform(get("/" + base + "/" + action).param("id", "999"))
                        .andExpect(redirectedUrl("/" + base)).andExpect(flash().attributeExists("errorMessage"));
            }
            mvc.perform(post("/" + base + "/delete").param("id", "999"))
                    .andExpect(redirectedUrl("/" + base)).andExpect(flash().attributeExists("errorMessage"));
        }
        verify(regions, never()).deleteRegion(any()); verify(provinces, never()).deleteProvince(any());
    }
    @Test void updateChecksExistenceBeforeSaving() throws Exception {
        mvc.perform(post("/regions/update").param("id", "999").param("code", "ZZ").param("name", "Ausente"))
                .andExpect(redirectedUrl("/regions")).andExpect(flash().attributeExists("errorMessage"));
        mvc.perform(post("/provinces/update").param("id", "999").param("code", "ZZ").param("name", "Ausente").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces")).andExpect(flash().attributeExists("errorMessage"));
        verify(regions, never()).updateRegion(any()); verify(provinces, never()).updateProvince(any());
    }
    @Test void updatesKeepRelationsAndUseExistingEntities() throws Exception {
        mvc.perform(post("/regions/update").param("id", "1").param("code", "01").param("name", "Actualizada"))
                .andExpect(redirectedUrl("/regions"));
        verify(regions).updateRegion(argThat(r -> r == region && r.getProvinces().size() == 1));
        mvc.perform(post("/provinces/update").param("id", "41").param("code", "41").param("name", "Actualizada").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces"));
        verify(provinces).updateProvince(argThat(p -> p == province && p.getRegion() == region));
    }
    @Test void formValidationKeepsProvinceRegionOptions() throws Exception {
        mvc.perform(post("/provinces/insert").param("code", "").param("name", ""))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("province", "code", "name", "regionId"))
                .andExpect(model().attribute("listRegions", hasSize(1)));
        mvc.perform(post("/regions/insert").param("code", "").param("name", ""))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("region", "code", "name"));
        verify(provinces, never()).insertProvince(any()); verify(regions, never()).insertRegion(any());
    }
    @Test void unknownRegionDoesNotCreateProvince() throws Exception {
        mvc.perform(post("/provinces/insert").param("code", "ZZ").param("name", "Prueba").param("regionId", "999"))
                .andExpect(redirectedUrl("/provinces/new")).andExpect(flash().attributeExists("errorMessage"));
        verify(provinces, never()).insertProvince(any());
    }
    @Test void paginationAndSortReachTheDaoUnchanged() throws Exception {
        when(regions.countRegions()).thenReturn(100L);
        when(provinces.countProvinces()).thenReturn(100L);
        mvc.perform(get("/regions").param("page", "2").param("size", "5").param("sortField", "code").param("sortDir", "desc"))
                .andExpect(status().isOk()).andExpect(model().attribute("currentPage", 2));
        verify(regions).listRegionsPage(2, 5, "code", "DESC");
        mvc.perform(get("/provinces").param("page", "2").param("size", "5").param("sortField", "regionName").param("sortDir", "desc"))
                .andExpect(status().isOk()).andExpect(model().attribute("currentPage", 2));
        verify(provinces).listProvincesPage(2, 5, "regionName", "DESC");
    }
    @Test void deleteDelegatesAfterExistenceCheck() throws Exception {
        mvc.perform(post("/provinces/delete").param("id", "41")).andExpect(redirectedUrl("/provinces"));
        verify(provinces).deleteProvince(41L);
        mvc.perform(post("/regions/delete").param("id", "1")).andExpect(redirectedUrl("/regions"));
        verify(regions).deleteRegion(1L);
    }
    @Test void databaseErrorStillRendersListWithoutPrivateDetails() throws Exception {
        when(regions.countRegions()).thenThrow(new DataAccessResourceFailureException("private-error"));
        mvc.perform(get("/regions")).andExpect(status().isOk()).andExpect(model().attributeExists("errorMessage"))
                .andExpect(content().string(not(containsString("private-error"))));
    }
}
