package com.apisouq.backend.features.seller.mapper;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.seller.entity.SellerEntity;

public class SellerMapper {

    public static SellerEntity createSeller(UserEntity userEntity){
        return  SellerEntity.builder()
                .user(userEntity)
                .build();

    }
}
