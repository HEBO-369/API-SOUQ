package com.apisouq.backend.features.profile.service;

import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.profile.dto.User;
import com.apisouq.backend.features.profile.mapper.MapperFromUserEntityToUserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class ProfileService {
@Autowired
    UserEntityRepository userEntityRepository;

    MapperFromUserEntityToUserDTO mapper=new MapperFromUserEntityToUserDTO();
@Autowired
    PasswordEncoder passwordEncoder;
 public String updateEmail(Integer id ,String newEmail){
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
        UserEntity user=userEntityRepository.findById(id)
                .orElseThrow(()->new RuntimeException("this user not exist"));
        user.setFirstName(firstName);
        user.setUpdatedAt(LocalDateTime.now());
System.out.println(firstName);
        userEntityRepository.save(user);
        return firstName;
    }


    public String updateLastName(Integer id ,String lastName){
        UserEntity user=userEntityRepository.findById(id)
                .orElseThrow(()->new RuntimeException("this user not exist"));
        user.setLastName(lastName);
        user.setUpdatedAt(LocalDateTime.now());

        userEntityRepository.save(user);
        return lastName;
    }

    public boolean updatePassword(Integer id , String oldPassword,String newPassword){
        UserEntity user=userEntityRepository.findById(id)
                .orElseThrow(()->new RuntimeException("this user not exist"));
        if(user.getAuthenticationProvider()== AuthenticationProvider.EXTERNAL){
            return false;
        }
        System.out.println(user.getEmail());
System.out.println("oldPassword: "+passwordEncoder.encode(oldPassword));
System.out.println(user.getPassword());
//        System.out.println("currentPassword"+passwordEncoder);
        if ( !passwordEncoder.matches(oldPassword,user.getPassword())   ){
            System.out.println("not same old with current");
            return  false;
        }
        if(passwordEncoder.matches(newPassword,user.getPassword())){
            return  false;
        }
        user.setPassword(newPassword);
        user.setUpdatedAt(LocalDateTime.now());
        userEntityRepository.save(user);
        return  true;

    }

   public List<UserEntity> getALlUsers(){
     return userEntityRepository.findAll();
   }
   public User getUserById(Integer id){
     UserEntity user=userEntityRepository.findById(id).orElseThrow();
     return MapperFromUserEntityToUserDTO.fromEntityToDTO(user);

}

}
