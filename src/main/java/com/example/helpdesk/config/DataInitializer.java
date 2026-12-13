package com.example.helpdesk.config;

import com.example.helpdesk.domain.AppUser;
import com.example.helpdesk.domain.Priority;
import com.example.helpdesk.domain.Role;
import com.example.helpdesk.domain.TicketStatus;
import com.example.helpdesk.dto.TicketForm;
import com.example.helpdesk.repository.AppUserRepository;
import com.example.helpdesk.service.TicketCommandService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Données de démonstration au démarrage. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository users;
    private final TicketCommandService commands;

    public DataInitializer(AppUserRepository users, TicketCommandService commands) {
        this.users = users;
        this.commands = commands;
    }

    @Override
    public void run(String... args) {
        users.save(new AppUser("Admin Système", "admin@helpdesk.local", Role.ADMIN));
        AppUser alice = users.save(new AppUser("Alice Ben Salah", "alice@client.tn", Role.CLIENT));
        AppUser karim = users.save(new AppUser("Karim Trabelsi", "karim@client.tn", Role.CLIENT));
        AppUser sarah = users.save(new AppUser("Sarah Gharbi", "sarah@helpdesk.local", Role.AGENT));
        users.save(new AppUser("Omar Jlassi", "omar@helpdesk.local", Role.AGENT));

        Long t1 = commands.create(form("Impossible de se connecter", "Erreur 500 à la connexion.", Priority.HIGH, alice));
        commands.create(form("Facture en double", "Deux prélèvements pour la même commande.", Priority.MEDIUM, karim));
        Long t3 = commands.create(form("Question sur mon abonnement", "Comment changer de formule ?", Priority.LOW, alice));

        commands.assign(t1, sarah.getId());
        commands.changeStatus(t1, TicketStatus.RESOLVED);
        commands.changeStatus(t3, TicketStatus.CLOSED);
    }

    private TicketForm form(String title, String desc, Priority p, AppUser requester) {
        TicketForm f = new TicketForm();
        f.setTitle(title);
        f.setDescription(desc);
        f.setPriority(p);
        f.setRequesterId(requester.getId());
        return f;
    }
}
