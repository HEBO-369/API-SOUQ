package com.apisouq.backend.features.auth.service;


import com.apisouq.backend.features.auth.entity.*;
import com.apisouq.backend.features.auth.repository.AdminRepository;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
        Optional<AdminEntity> admin=adminRepository.findByAdminLevel(AdminLevel.SUPPER);
        if(admin.isPresent()){
            System.out.println("already exist one super admin");
            return;
        }
        UserEntity user1=new UserEntity();
        AdminEntity admin1=new AdminEntity();
        user1.setEmail(adminEmail);
        user1.setPassword(password);
        user1.setFirstName("admin");
        user1.setLastName("admin");
        user1.setEmailVerified(true);
        user1.setCreatedAt( LocalDateTime.now());
        user1.setUpdatedAt(LocalDateTime.now());
        user1.setAuthenticationProvider(AuthenticationProvider.LOCAL);
        user1.setAuth0UserId("1");
        user1=userRepository.save(user1);
//        System.out.println(user1.getId());
        admin1.setUser(user1);
        admin1.setAdminLevel(AdminLevel.SUPPER);
        admin1.setCreatedAt(LocalDateTime.now());
        admin1.setAdminStatus(AdminStatus.ACTIVE);
        adminRepository.save(admin1);
    }

}
