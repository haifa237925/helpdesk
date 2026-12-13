package com.example.helpdesk.service;

import com.example.helpdesk.domain.AppUser;
import com.example.helpdesk.domain.Role;
import com.example.helpdesk.dto.UserForm;
import com.example.helpdesk.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final AppUserRepository repository;

    public UserServiceImpl(AppUserRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppUser> findAll() { return repository.findAll(); }

    @Override
    @Transactional(readOnly = true)
    public List<AppUser> findByRole(Role role) { return repository.findByRole(role); }

    @Override
    @Transactional
    public AppUser create(UserForm form) {
        if (repository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException("Cet email existe déjà.");
        }
        return repository.save(new AppUser(form.getFullName(), form.getEmail(), form.getRole()));
    }
}
