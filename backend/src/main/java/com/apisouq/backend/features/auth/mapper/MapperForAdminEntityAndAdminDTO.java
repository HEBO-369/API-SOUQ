package com.apisouq.backend.features.auth.mapper;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.apisouq.backend.features.auth.dto.AdminDTO;
import com.apisouq.backend.features.auth.entity.AdminEntity;
import com.apisouq.backend.features.auth.entity.AdminLevel;
import com.apisouq.backend.features.auth.entity.AdminStatus;
import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;

public class MapperForAdminEntityAndAdminDTO {

    public static AdminDTO fromEntityToDTO(AdminEntity admin) {
        UserEntity user = admin.getUser();
        AdminDTO adminDto = new AdminDTO();
        adminDto.setId(admin.getUserId());
        adminDto.setEmail(user.getEmail());
        adminDto.setUsername(user.getUsername());
        adminDto.setCreatedAt(user.getCreatedAt());
        adminDto.setUpdatedAt(user.getUpdatedAt());
        adminDto.setAuthenticationProvider(user.getAuthenticationProvider());
        adminDto.setFirstName(user.getFirstName());
        adminDto.setLastName(user.getLastName());
        adminDto.setAdminLevel(admin.getAdminLevel());
        adminDto.setAdminStatus(admin.getAdminStatus());

        return adminDto;
    }

    public static AdminEntity fromDTOToEntity(AdminDTO admin) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        AdminEntity adminEntity = new AdminEntity();
        UserEntity userEntity = new UserEntity();
        userEntity.setEmail(admin.getEmail().trim().toLowerCase());
        userEntity.setUsername(admin.getUsername().trim());
        userEntity.setPassword(passwordEncoder.encode(admin.getPassword()));
        userEntity.setAuthenticationProvider(AuthenticationProvider.LOCAL);
        userEntity.setRole(Role.NORMAL_ADMIN);
        userEntity.setFirstName(admin.getFirstName());
        userEntity.setLastName(admin.getLastName());
        adminEntity.setAdminLevel(AdminLevel.NORMAL_ADMIN);
        adminEntity.setAdminStatus(AdminStatus.ACTIVE);
        adminEntity.setUser(userEntity);

        return adminEntity;
    }
}