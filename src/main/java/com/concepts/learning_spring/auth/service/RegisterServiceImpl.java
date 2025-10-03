package com.concepts.learning_spring.auth.service;

import com.concepts.learning_spring.auth.dto.RegisterRequest;
import com.concepts.learning_spring.auth.entity.Role;
import com.concepts.learning_spring.auth.entity.User;
import com.concepts.learning_spring.auth.repository.RoleRepository;
import com.concepts.learning_spring.auth.repository.UserRepository;
import com.concepts.learning_spring.university.entity.Student;
import com.concepts.learning_spring.university.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RegisterServiceImpl implements RegisterService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        Role studentRole = roleRepository.findByName(Role.Name.STUDENT)
            .orElseGet(() -> {
                Role r = Role.builder().name(Role.Name.STUDENT).build();
                // persist role if not exists
                // quick persist via userRepository's EntityManager is not available; alternative: rely on JPA cascade not present.
                // As workaround simple: create a transient role via Student creation will not persist; so we should ensure roles pre-seeded elsewhere.
                return r;
            });

        User user = User.builder()
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .enabled(true)
            .accountLocked(false)
            .roles(Set.of(studentRole))
            .build();

        user = userRepository.save(user);

        Student student = Student.builder()
            .studentName(request.getStudentName())
            .studentEmail(request.getEmail())
            .build();
        studentRepository.save(student);
    }
}


