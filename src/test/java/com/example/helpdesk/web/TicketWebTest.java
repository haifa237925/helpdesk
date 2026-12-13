package com.example.helpdesk.web;

import com.example.helpdesk.domain.Role;
import com.example.helpdesk.repository.AppUserRepository;
import com.example.helpdesk.service.TicketQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Test d'intégration : contexte Spring complet + H2 + Thymeleaf. */
@SpringBootTest
class TicketWebTest {

    @Autowired WebApplicationContext context;
    @Autowired AppUserRepository users;
    @Autowired TicketQueryService queries;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void listPageRendersSeededTickets() throws Exception {
        mvc.perform(get("/tickets"))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets/list"))
                .andExpect(result -> assertThat(result.getResponse().getContentAsString())
                        .contains("Impossible de se connecter"));
    }

    @Test
    void dashboardRenders() throws Exception {
        mvc.perform(get("/dashboard")).andExpect(status().isOk()).andExpect(view().name("dashboard"));
    }

    @Test
    void invalidFormShowsValidationErrors() throws Exception {
        mvc.perform(post("/tickets").param("title", "ab").param("description", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets/form"))
                .andExpect(model().attributeHasFieldErrors("ticketForm", "title", "description", "requesterId"))
                .andExpect(result -> assertThat(result.getResponse().getContentAsString()).contains("is-invalid"));
    }

    @Test
    void validFormCreatesTicketAndRedirects() throws Exception {
        Long clientId = users.findByRole(Role.CLIENT).get(0).getId();
        mvc.perform(post("/tickets")
                        .param("title", "Nouveau problème réseau")
                        .param("description", "Le VPN ne répond plus")
                        .param("priority", "HIGH")
                        .param("requesterId", String.valueOf(clientId)))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void detailPageRenders() throws Exception {
        Long id = queries.findAll().get(0).id();
        mvc.perform(get("/tickets/" + id)).andExpect(status().isOk()).andExpect(view().name("tickets/detail"));
    }

    @Test
    void unknownTicketReturns404() throws Exception {
        mvc.perform(get("/tickets/99999")).andExpect(status().isNotFound());
    }

    @Test
    void csvExportDownloads() throws Exception {
        mvc.perform(get("/tickets/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=tickets.csv"));
    }
}
