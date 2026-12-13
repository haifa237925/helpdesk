package com.example.helpdesk.web;

import com.example.helpdesk.domain.Priority;
import com.example.helpdesk.domain.Role;
import com.example.helpdesk.domain.TicketStatus;
import com.example.helpdesk.dto.TicketForm;
import com.example.helpdesk.exception.InvalidTransitionException;
import com.example.helpdesk.service.TicketCommandService;
import com.example.helpdesk.service.TicketExportService;
import com.example.helpdesk.service.TicketQueryService;
import com.example.helpdesk.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
public class TicketController {

    private final TicketQueryService queries;
    private final TicketCommandService commands;
    private final UserService users;
    private final TicketExportService exportService;

    public TicketController(TicketQueryService queries, TicketCommandService commands,
                            UserService users, TicketExportService exportService) {
        this.queries = queries;
        this.commands = commands;
        this.users = users;
        this.exportService = exportService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", queries.stats());
        return "dashboard";
    }

    @GetMapping("/tickets")
    public String list(@RequestParam(required = false) Long requesterId, Model model) {
        model.addAttribute("tickets", requesterId == null ? queries.findAll() : queries.findByRequester(requesterId));
        model.addAttribute("clients", users.findByRole(Role.CLIENT));
        model.addAttribute("selectedRequester", requesterId);
        return "tickets/list";
    }

    @GetMapping("/tickets/new")
    public String newForm(Model model) {
        model.addAttribute("ticketForm", new TicketForm());
        fillFormModel(model);
        return "tickets/form";
    }

    @PostMapping("/tickets")
    public String create(@Valid @ModelAttribute("ticketForm") TicketForm form, BindingResult result,
                         Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            fillFormModel(model);
            return "tickets/form";
        }
        Long id = commands.create(form);
        ra.addFlashAttribute("success", "Ticket #" + id + " créé.");
        return "redirect:/tickets/" + id;
    }

    @GetMapping("/tickets/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("ticket", queries.findById(id));
        model.addAttribute("agents", users.findByRole(Role.AGENT));
        model.addAttribute("priorities", Priority.values());
        return "tickets/detail";
    }

    @PostMapping("/tickets/{id}/assign")
    public String assign(@PathVariable Long id, @RequestParam Long agentId, RedirectAttributes ra) {
        try {
            commands.assign(id, agentId);
            ra.addFlashAttribute("success", "Ticket assigné.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/tickets/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam TicketStatus status, RedirectAttributes ra) {
        try {
            commands.changeStatus(id, status);
            ra.addFlashAttribute("success", "Statut mis à jour.");
        } catch (InvalidTransitionException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/tickets/{id}/escalate")
    public String escalate(@PathVariable Long id, @RequestParam Priority priority, RedirectAttributes ra) {
        commands.escalate(id, priority);
        ra.addFlashAttribute("success", "Priorité mise à jour.");
        return "redirect:/tickets/" + id;
    }

    @GetMapping("/tickets/export")
    public ResponseEntity<byte[]> export() {
        byte[] body = exportService.exportCsv().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tickets.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(body);
    }

    private void fillFormModel(Model model) {
        model.addAttribute("clients", users.findByRole(Role.CLIENT));
        model.addAttribute("priorities", Priority.values());
    }
}
