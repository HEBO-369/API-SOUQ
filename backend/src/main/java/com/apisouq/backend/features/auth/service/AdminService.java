package com.apisouq.backend.features.auth.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.apisouq.backend.features.auth.dto.AdminDTO;
import com.apisouq.backend.features.auth.entity.AdminEntity;
import com.apisouq.backend.features.auth.entity.AdminLevel;
import com.apisouq.backend.features.auth.entity.AdminStatus;
import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.mapper.MapperForAdminEntityAndAdminDTO;
import com.apisouq.backend.features.auth.repository.AdminRepository;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;

@Service
public class AdminService {
    @Value("${supper.admin.email}")
    String adminEmail;
    @Value("${supper.admin.password}")
    String password;
    @Value("${supper.admin.username}")
    String adminUsername;

    @Autowired
    AdminRepository adminRepository;
    @Autowired
    UserEntityRepository userRepository;
    @Autowired
    PasswordEncoder passwordEncoder;

    @Transactional
    public void createAdminAccount() {
        String normalizedEmail = adminEmail.trim().toLowerCase();
        UserEntity user = userRepository.findByEmail(normalizedEmail).orElseGet(UserEntity::new);
        if (user.getId() == null) {
            String username = userRepository.existsByUsername(adminUsername) ? normalizedEmail : adminUsername;
            if (userRepository.existsByUsername(username)) {
                throw new IllegalStateException("Configured admin username and email are already in use.");
            }
            user.setUsername(username);
            user.setFirstName("admin");
            user.setLastName("admin");
        }
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.ADMIN);
        user.setAuthenticationProvider(AuthenticationProvider.LOCAL);
        user = userRepository.save(user);

        AdminEntity admin = adminRepository.findById(user.getId()).orElseGet(AdminEntity::new);
        admin.setUser(user);
        admin.setAdminLevel(AdminLevel.SUPER_ADMIN);
        admin.setAdminStatus(AdminStatus.ACTIVE);
        adminRepository.save(admin);
    }

    public List<AdminDTO> retAllAdmins() {
        List<AdminEntity> admins = adminRepository.findAll();
        List<AdminDTO> result = new ArrayList<>();
        for (AdminEntity admin : admins) {
            if (admin.getAdminLevel() == AdminLevel.SUPER_ADMIN) {
                continue;
            }
            AdminDTO adminDTO = MapperForAdminEntityAndAdminDTO.fromEntityToDTO(admin);
            result.add(adminDTO);
        }
        return result;
    }

    @Transactional
    public void deActiveAdmin(Integer adminId) {
        AdminEntity adminEntity = adminRepository.findById(adminId).orElseThrow(
                () -> new RuntimeException("not admin with this id: " + adminId));
        adminEntity.setAdminStatus(AdminStatus.NOT_ACTIVE);
        UserEntity user = adminEntity.getUser();
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        adminRepository.save(adminEntity);
    }

    @Transactional
    public AdminDTO createAdmin(AdminDTO admin) {
        String normalizedEmail = admin.getEmail().trim().toLowerCase();
        String normalizedUsername = admin.getUsername().trim();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this username already exists.");
        }

        admin.setEmail(normalizedEmail);
        admin.setUsername(normalizedUsername);

        AdminEntity adminEntity = MapperForAdminEntityAndAdminDTO.fromDTOToEntity(admin);
        UserEntity userEntity = adminEntity.getUser();
        userEntity.setCreatedAt(LocalDateTime.now());
        userEntity.setUpdatedAt(LocalDateTime.now());
        adminEntity.setCreatedAt(LocalDateTime.now());
        userRepository.save(userEntity);
        AdminEntity savedAdmin = adminRepository.save(adminEntity);
        return MapperForAdminEntityAndAdminDTO.fromEntityToDTO(savedAdmin);
    }

    @Transactional
    public void activeAdmin(Integer adminId) {
        AdminEntity adminEntity = adminRepository.findById(adminId).orElseThrow(
                () -> new RuntimeException("not admin with this id: " + adminId));
        adminEntity.setAdminStatus(AdminStatus.ACTIVE);
        UserEntity user = adminEntity.getUser();
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        adminRepository.save(adminEntity);
    }
}