package com.apisouq.backend.features.auth.service;


import com.apisouq.backend.features.auth.dto.AdminDTO;
import com.apisouq.backend.features.auth.entity.*;
import com.apisouq.backend.features.auth.mapper.MapperForAdminEntityAndAdminDTO;
import com.apisouq.backend.features.auth.repository.AdminRepository;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.auth.service.factory.AdminEntityFactory;
import com.apisouq.backend.features.auth.service.factory.UserEntityFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdminService  {
    @Value("${super.admin.email}")
    String adminEmail;

    @Value("${super.admin.password}")
    String adminPassword;
    @Value("${super.admin.username}")
    String adminUsername;

    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    AdminRepository adminRepository;
    @Autowired
    UserEntityRepository userRepository;

    @Transactional
    public void createAdminAccount() {
        Optional<AdminEntity> admin=adminRepository.findByAdminLevel(AdminLevel.SUPER_ADMIN);
        if(admin.isPresent()){
            System.out.println("already exist one super admin");
            return;
        }
        System.out.println(adminEmail);
        System.out.println(adminUsername);
        System.out.println(adminPassword);
        UserEntity user1= UserEntityFactory.createUserEntity(adminEmail,
                adminUsername,passwordEncoder.encode(adminPassword) ,Role.SUPER_ADMIN,"admin","admin");
        user1.setAuthenticationProvider(AuthenticationProvider.LOCAL);
        AdminEntity admin1= AdminEntityFactory.createSuperAdmin(user1);
        userRepository.save(user1);
        adminRepository.save(admin1);
    }

    public List<AdminDTO>  retAllAdmins(){

        List<AdminEntity>admins=adminRepository.findAll();
//      List<Ad>  adminRepository.findAll()
        System.out.println("this mean it is working truely ");

        List<AdminDTO>result=new ArrayList<>();

        for(AdminEntity admin : admins){
            if (admin.getAdminLevel()==AdminLevel.SUPER_ADMIN){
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
        if(userRepository.findByUsername(admin.getEmail()).isPresent()){
            System.out.println("Email is used before can not create new admin with it ");
            return null;
        }
        UserEntity userEntity =UserEntityFactory.createUserEntity(admin.getEmail(),
                admin.getUsername(),     passwordEncoder.encode(admin.getPassword()),Role.NORMAL_ADMIN,admin.getFirstName(),admin.getLastName() );
        userEntity.setAuthenticationProvider(AuthenticationProvider.LOCAL);
        AdminEntity adminEntity=AdminEntityFactory.createNormalAdmin(userEntity);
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
