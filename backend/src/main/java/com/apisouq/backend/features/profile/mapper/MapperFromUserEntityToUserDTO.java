package com.apisouq.backend.features.profile.mapper;

import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.profile.dto.User;
import lombok.Data;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Data
  public class MapperFromUserEntityToUserDTO {

    public static User fromEntityToDTO(UserEntity userEntity){
        User user=new User();
        user.setId(userEntity.getId());
        user.setEmail(userEntity.getEmail());
        user.setAuth0UserId(userEntity.getAuth0UserId());
        user.setAuthenticationProvider(userEntity.getAuthenticationProvider());
        user.setCreatedAt(userEntity.getCreatedAt());
        user.setUsername(userEntity.getUsername());
//        user.setEmailVerified(userEntity.getEmailVerified());
        user.setFirstName(userEntity.getFirstName());
        user.setLastName(userEntity.getLastName());
     return  user;
    }
    public static UserEntity fromDTOToEntity(User user){
        UserEntity userEntity=new UserEntity();
        userEntity.setEmail(user.getEmail());
        userEntity.setUsername(user.getUsername());
        userEntity.setAuth0UserId(user.getAuth0UserId());
        userEntity.setFirstName(user.getFirstName());
        userEntity.setLastName(user.getLastName());
        userEntity.setAuthenticationProvider(AuthenticationProvider.LOCAL);
        userEntity.setUpdatedAt(user.getUpdatedAt());
        userEntity.setCreatedAt(user.getCreatedAt());
        return  userEntity;
    }



}
