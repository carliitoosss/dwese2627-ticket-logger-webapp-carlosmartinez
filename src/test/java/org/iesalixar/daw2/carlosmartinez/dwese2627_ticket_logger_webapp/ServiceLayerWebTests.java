package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.controllers.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.config.LocaleConfig;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.config.SecurityConfig;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.*;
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
import java.util.Optional;
import org.springframework.data.domain.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Recorre MVC, servicios reales y mapeadores; solo el acceso a datos se simula. */
@WebMvcTest({RegionController.class, ProvinceController.class})
@Import({LocaleConfig.class, SecurityConfig.class, FileStorageService.class, RegionServiceImpl.class, ProvinceServiceImpl.class})
class ServiceLayerWebTests {
    @Autowired MockMvc mvc;
    @MockitoBean RegionRepository regions;
    @MockitoBean ProvinceRepository provinces;
    @MockitoBean UserRepository users;
    Region region;
    Province province;

    @BeforeEach void prepare() {
        region = new Region("01", "Andalucía"); region.setId(1L);
        province = new Province("41", "Sevilla", region); province.setId(41L);
        region.getProvinces().add(province);
        when(regions.findById(1L)).thenReturn(Optional.of(region));
        when(regions.findDetailById(1L)).thenReturn(Optional.of(region));
        when(regions.findAll(any(Sort.class))).thenReturn(List.of(region));
        when(regions.findAll(any(Pageable.class))).thenAnswer(invocation ->
                new PageImpl<>(List.of(region), invocation.getArgument(0), 100));
        when(provinces.findById(41L)).thenReturn(Optional.of(province));
        when(provinces.findAll(any(Pageable.class))).thenAnswer(invocation ->
                new PageImpl<>(List.of(province), invocation.getArgument(0), 100));
    }
    @Test void pagesRenderWithDtosAndRelations() throws Exception {
        for (String url : List.of("/regions", "/regions/new", "/regions/edit?id=1", "/regions/detail?id=1",
                "/provinces", "/provinces/new", "/provinces/edit?id=41", "/provinces/detail?id=41")) {
            mvc.perform(get(url).with(user("test-admin").roles("ADMIN"))).andExpect(status().isOk()).andExpect(content().string(not(containsString("??"))));
        }
    }
    @Test void createRegionAndProvince() throws Exception {
        mvc.perform(post("/regions/insert").with(user("test-admin").roles("ADMIN")).with(csrf()).param("code", "ZZ").param("name", "Prueba"))
                .andExpect(redirectedUrl("/regions"));
        verify(regions).save(argThat(r -> r.getId() == null && r.getCode().equals("ZZ")));
        mvc.perform(post("/provinces/insert").with(user("test-admin").roles("ADMIN")).with(csrf()).param("code", "ZZ").param("name", "Prueba").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces"));
        verify(provinces).save(argThat(p -> p.getRegion() == region));
    }
    @Test void duplicateCodesBecomeFlashMessages() throws Exception {
        when(regions.existsByCode("01")).thenReturn(true);
        when(provinces.existsByCode("41")).thenReturn(true);
        mvc.perform(post("/regions/insert").with(user("test-admin").roles("ADMIN")).with(csrf()).param("code", "01").param("name", "Duplicada"))
                .andExpect(redirectedUrl("/regions/new")).andExpect(flash().attributeExists("errorMessage"));
        mvc.perform(post("/provinces/insert").with(user("test-admin").roles("ADMIN")).with(csrf()).param("code", "41").param("name", "Duplicada").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces/new")).andExpect(flash().attributeExists("errorMessage"));
        verify(regions, never()).save(any()); verify(provinces, never()).save(any());
    }
    @Test void duplicateUpdatesAreNotPersisted() throws Exception {
        when(regions.existsByCodeAndIdNot("02", 1L)).thenReturn(true);
        when(provinces.existsByCodeAndIdNot("42", 41L)).thenReturn(true);
        mvc.perform(post("/regions/update").with(user("test-admin").roles("ADMIN")).with(csrf()).param("id", "1").param("code", "02").param("name", "Duplicada"))
                .andExpect(redirectedUrl("/regions/edit?id=1")).andExpect(flash().attributeExists("errorMessage"));
        mvc.perform(post("/provinces/update").with(user("test-admin").roles("ADMIN")).with(csrf()).param("id", "41").param("code", "42").param("name", "Duplicada").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces/edit?id=41")).andExpect(flash().attributeExists("errorMessage"));
        verify(regions, never()).save(any()); verify(provinces, never()).save(any());
    }
    @Test void missingResourcesRedirectInsteadOfRenderingNullForms() throws Exception {
        for (String base : List.of("regions", "provinces")) {
            for (String action : List.of("edit", "detail")) {
                mvc.perform(get("/" + base + "/" + action).with(user("test-admin").roles("ADMIN")).param("id", "999"))
                        .andExpect(redirectedUrl("/" + base)).andExpect(flash().attributeExists("errorMessage"));
            }
            mvc.perform(post("/" + base + "/delete").with(user("test-admin").roles("ADMIN")).with(csrf()).param("id", "999"))
                    .andExpect(redirectedUrl("/" + base)).andExpect(flash().attributeExists("errorMessage"));
        }
        verify(regions, never()).deleteById(any()); verify(provinces, never()).deleteById(any());
    }
    @Test void updateChecksExistenceBeforeSaving() throws Exception {
        mvc.perform(post("/regions/update").with(user("test-admin").roles("ADMIN")).with(csrf()).param("id", "999").param("code", "ZZ").param("name", "Ausente"))
                .andExpect(redirectedUrl("/regions")).andExpect(flash().attributeExists("errorMessage"));
        mvc.perform(post("/provinces/update").with(user("test-admin").roles("ADMIN")).with(csrf()).param("id", "999").param("code", "ZZ").param("name", "Ausente").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces")).andExpect(flash().attributeExists("errorMessage"));
        verify(regions, never()).save(any()); verify(provinces, never()).save(any());
    }
    @Test void updatesKeepRelationsAndUseExistingEntities() throws Exception {
        mvc.perform(post("/regions/update").with(user("test-admin").roles("ADMIN")).with(csrf()).param("id", "1").param("code", "01").param("name", "Actualizada"))
                .andExpect(redirectedUrl("/regions"));
        verify(regions).save(argThat(r -> r == region && r.getProvinces().size() == 1));
        mvc.perform(post("/provinces/update").with(user("test-admin").roles("ADMIN")).with(csrf()).param("id", "41").param("code", "41").param("name", "Actualizada").param("regionId", "1"))
                .andExpect(redirectedUrl("/provinces"));
        verify(provinces).save(argThat(p -> p == province && p.getRegion() == region));
    }
    @Test void formValidationKeepsProvinceRegionOptions() throws Exception {
        mvc.perform(post("/provinces/insert").with(user("test-admin").roles("ADMIN")).with(csrf()).param("code", "").param("name", ""))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("province", "code", "name", "regionId"))
                .andExpect(model().attribute("listRegions", hasSize(1)));
        mvc.perform(post("/regions/insert").with(user("test-admin").roles("ADMIN")).with(csrf()).param("code", "").param("name", ""))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("region", "code", "name"));
        verify(provinces, never()).save(any()); verify(regions, never()).save(any());
    }
    @Test void unknownRegionDoesNotCreateProvince() throws Exception {
        mvc.perform(post("/provinces/insert").with(user("test-admin").roles("ADMIN")).with(csrf()).param("code", "ZZ").param("name", "Prueba").param("regionId", "999"))
                .andExpect(redirectedUrl("/provinces/new")).andExpect(flash().attributeExists("errorMessage"));
        verify(provinces, never()).save(any());
    }
    @Test void paginationAndSortReachSpringData() throws Exception {
        mvc.perform(get("/regions").with(user("test-admin").roles("ADMIN")).param("page", "2").param("size", "5").param("sortField", "code").param("sortDir", "desc"))
                .andExpect(status().isOk()).andExpect(model().attribute("page", hasProperty("number", is(2))));
        verify(regions).findAll(PageRequest.of(2, 5, Sort.by(Sort.Direction.DESC, "code")));
        mvc.perform(get("/provinces").with(user("test-admin").roles("ADMIN")).param("page", "2").param("size", "5").param("sortField", "regionName").param("sortDir", "desc"))
                .andExpect(status().isOk()).andExpect(model().attribute("page", hasProperty("number", is(2))));
        verify(provinces).findAll(PageRequest.of(2, 5, Sort.by(Sort.Direction.DESC, "region.name")));
    }
    @Test void deleteDelegatesAfterExistenceCheck() throws Exception {
        mvc.perform(post("/provinces/delete").with(user("test-admin").roles("ADMIN")).with(csrf()).param("id", "41")).andExpect(redirectedUrl("/provinces"));
        verify(provinces).deleteById(41L);
        mvc.perform(post("/regions/delete").with(user("test-admin").roles("ADMIN")).with(csrf()).param("id", "1")).andExpect(redirectedUrl("/regions"));
        verify(regions).deleteById(1L);
    }
    @Test void databaseErrorStillRendersListWithoutPrivateDetails() throws Exception {
        when(regions.findAll(any(Pageable.class))).thenThrow(new DataAccessResourceFailureException("private-error"));
        mvc.perform(get("/regions").with(user("test-admin").roles("ADMIN"))).andExpect(status().isOk()).andExpect(model().attributeExists("errorMessage"))
                .andExpect(content().string(not(containsString("private-error"))));
    }
}
