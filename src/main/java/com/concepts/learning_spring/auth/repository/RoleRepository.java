package com.concepts.learning_spring.auth.repository;

import com.concepts.learning_spring.auth.entity.Role;

import java.util.Optional;

public interface RoleRepository {
    Optional<Role> findByName(Role.Name name);
}


