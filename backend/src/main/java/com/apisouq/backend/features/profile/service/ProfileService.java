package com.apisouq.backend.features.profile.service;

import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.profile.dto.User;
import com.apisouq.backend.features.profile.mapper.MapperFromUserEntityToUserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProfileService {
@Autowired
    UserEntityRepository userEntityRepository;

@Autowired
    PasswordEncoder passwordEncoder;
 public String updateEmail(Integer id ,String newEmail){
    verifyOwnership(id);
    UserEntity user=userEntityRepository.findById(id)
            .orElseThrow(()->new RuntimeException("this user not exist"));
    if (user.getAuthenticationProvider()==AuthenticationProvider.EXTERNAL){
        return  "can not change the email";
    }
        if (userEntityRepository.findByEmail(newEmail).isPresent()) {
            return "use another userName as " + newEmail + "repeated ";
        }
        user.setEmail(newEmail);

//    user.setEmailVerified(false);
    userEntityRepository.save(user);
    //varify(Email)              needed to implemented which take Email verfy its structure then send verfication email
    // also will need other one when user make verify it activate the email as i make it not activated
    return  newEmail;

}


    public  String updateFirstName(Integer id ,String firstName){
        verifyOwnership(id);
        UserEntity user=userEntityRepository.findById(id)
                .orElseThrow(()->new RuntimeException("this user not exist"));
        user.setFirstName(firstName);
        user.setUpdatedAt(LocalDateTime.now());
        userEntityRepository.save(user);
        return firstName;
    }


    public String updateLastName(Integer id ,String lastName){
        verifyOwnership(id);
        UserEntity user=userEntityRepository.findById(id)
                .orElseThrow(()->new RuntimeException("this user not exist"));
        user.setLastName(lastName);
        user.setUpdatedAt(LocalDateTime.now());

        userEntityRepository.save(user);
        return lastName;
    }

    public boolean updatePassword(Integer id , String oldPassword,String newPassword){
        verifyOwnership(id);
        UserEntity user=userEntityRepository.findById(id)
                .orElseThrow(()->new RuntimeException("this user not exist"));
        if(user.getAuthenticationProvider()== AuthenticationProvider.EXTERNAL){
            return false;
        }
        if ( !passwordEncoder.matches(oldPassword,user.getPassword())   ){
            return  false;
        }
        if(passwordEncoder.matches(newPassword,user.getPassword())){
            return  false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userEntityRepository.save(user);
        return  true;

    }

   public List<User> getALlUsers(){
     return userEntityRepository.findAll().stream()
             .map(MapperFromUserEntityToUserDTO::fromEntityToDTO)
             .toList();
   }
   public User getUserById(Integer id){
     verifyOwnership(id);
     UserEntity user=userEntityRepository.findById(id).orElseThrow();
     return MapperFromUserEntityToUserDTO.fromEntityToDTO(user);

}

    private void verifyOwnership(Integer id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !(authentication.getPrincipal() instanceof UserEntity currentUser)
                || !id.equals(currentUser.getId())) {
            throw new AccessDeniedException("Cannot access another user's profile.");
        }
    }

}
