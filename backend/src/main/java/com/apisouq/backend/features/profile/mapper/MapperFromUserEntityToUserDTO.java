package com.apisouq.backend.features.profile.mapper;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.profile.dto.User;
import lombok.Data;

@Data
  public class MapperFromUserEntityToUserDTO {

    public static User fromEntityToDTO(UserEntity userEntity){
        User user=new User();
        user.setId(userEntity.getId());
        user.setEmail(userEntity.getEmail());
        user.setAuth0UserId(userEntity.getAuth0UserId());
        user.setAuthenticationProvider(userEntity.getAuthenticationProvider());
        user.setCreatedAt(userEntity.getCreatedAt());
        user.setEmailVerified(userEntity.getEmailVerified());
        user.setFirstName(userEntity.getFirstName());
        user.setLastName(userEntity.getLastName());
     return  user;
    }



}
