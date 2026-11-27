package com.apisouq.backend.features.auth.service.factory;

import com.apisouq.backend.features.auth.entity.AdminEntity;
import com.apisouq.backend.features.auth.entity.AdminLevel;
import com.apisouq.backend.features.auth.entity.AdminStatus;
import com.apisouq.backend.features.auth.entity.UserEntity;

import java.time.LocalDateTime;

public class AdminEntityFactory {

    public static AdminEntity createSuperAdmin(UserEntity user){
        return AdminEntity.builder()
                .user(user)
                .adminLevel(AdminLevel.SUPPER_ADMIN)
                .adminStatus(AdminStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

    }


    public static AdminEntity createNormalAdmin(UserEntity user){
        return AdminEntity.builder()
                .user(user)
                .adminLevel(AdminLevel.NORMAL_ADMIN)
                .adminStatus(AdminStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

    }


}
