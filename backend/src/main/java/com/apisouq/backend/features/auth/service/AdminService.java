package com.apisouq.backend.features.auth.service;


import com.apisouq.backend.features.auth.dto.AdminDTO;
import com.apisouq.backend.features.auth.entity.*;
import com.apisouq.backend.features.auth.mapper.MapperForAdminEntityAndAdminDTO;
import com.apisouq.backend.features.auth.mapper.MapperFromUserEntityToDTO;
import com.apisouq.backend.features.auth.repository.AdminRepository;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.profile.dto.User;
import com.apisouq.backend.features.profile.mapper.MapperFromUserEntityToUserDTO;
import jakarta.validation.constraints.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdminService  {
    @Value("${supper.admin.email}")
    String adminEmail;
    @Value("${supper.admin.password}")
    String password;

    @Autowired
    AdminRepository adminRepository;
    @Autowired
    UserEntityRepository userRepository;
    public  void  createAdminAccount(){
        Optional<AdminEntity> admin=adminRepository.findByAdminLevel(AdminLevel.SUPPER_ADMIN);
        if(admin.isPresent()){
            System.out.println("already exist one super admin");
            return;
        }
        //code need refactor where by make factories for those classes
        UserEntity user1=new UserEntity();
        AdminEntity admin1=new AdminEntity();
        user1.setEmail(adminEmail);
        user1.setPassword(password);
        user1.setFirstName("admin");
        user1.setLastName("admin");
//        user1.setEmailVerified(true);
        user1.setCreatedAt( LocalDateTime.now());
        user1.setUpdatedAt(LocalDateTime.now());
        user1.setAuthenticationProvider(AuthenticationProvider.LOCAL);
//        user1.setAuth0UserId("1");
        user1=userRepository.save(user1);
//        System.out.println(user1.getId());
        admin1.setUser(user1);
        admin1.setAdminLevel(AdminLevel.SUPPER_ADMIN);
        admin1.setCreatedAt(LocalDateTime.now());
        admin1.setAdminStatus(AdminStatus.ACTIVE);
        adminRepository.save(admin1);
    }

    public List<AdminDTO>  retAllAdmins(){

        List<AdminEntity>admins=adminRepository.findAll();
        List<AdminDTO>result=new ArrayList<>();
        for(AdminEntity admin : admins){
            if (admin.getAdminLevel()==AdminLevel.SUPPER_ADMIN){
                continue;
            }
           AdminDTO adminDTO= MapperForAdminEntityAndAdminDTO.fromEntityToDTO(admin);

            result.add(adminDTO);
        }
        return  result;



    }

public void deActiveAdmin(Integer adminId){
        AdminEntity adminEntity=adminRepository.findById(adminId).orElseThrow(
                ()->new RuntimeException("not admin with this id: "+adminId));
        adminEntity.setAdminStatus(AdminStatus.NOT_ACTIVE);
        UserEntity user=adminEntity.getUser();
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        adminRepository.save(adminEntity);

}

public AdminDTO createAdmin(AdminDTO admin){
  if(userRepository.findByEmail(admin.getEmail()).isPresent()){
      System.out.println("Email is used before can not create new admin with it ");
      return null;
  }

AdminEntity adminEntity=MapperForAdminEntityAndAdminDTO.fromDTOToEntity(admin);
UserEntity userEntity=adminEntity.getUser();
userEntity.setCreatedAt(LocalDateTime.now());
userEntity.setUpdatedAt(LocalDateTime.now());
adminEntity.setCreatedAt(LocalDateTime.now());
userRepository.save(userEntity);
adminRepository.save(adminEntity);
return  admin;
}

public void activeAdmin(Integer adminId){
    AdminEntity adminEntity=adminRepository.findById(adminId).orElseThrow(
            ()->new RuntimeException("not admin with this id: "+adminId));
    adminEntity.setAdminStatus(AdminStatus.ACTIVE);
    UserEntity user=adminEntity.getUser();
    user.setUpdatedAt(LocalDateTime.now());
    userRepository.save(user);
    adminRepository.save(adminEntity);
}

}
