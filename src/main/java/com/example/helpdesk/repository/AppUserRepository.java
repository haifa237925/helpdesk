package com.example.helpdesk.repository;

import com.example.helpdesk.domain.AppUser;
import com.example.helpdesk.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    List<AppUser> findByRole(Role role);
    boolean existsByEmail(String email);
}
