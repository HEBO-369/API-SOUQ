package com.apisouq.backend.features.profile.controller;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.profile.dto.User;
import com.apisouq.backend.features.profile.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProfileController {
@Autowired
    ProfileService profileService;
//@PreAuthorize("hasRole('user')")
@PostMapping("/updateEmail")
String updateEmail(@RequestParam Long id,@RequestParam String newEmail){

    return profileService.updateEmail(id,newEmail);

}

    //@PreAuthorize("hasRole('user')")
@PostMapping("updateFirstName")
    String updateFirstName(@RequestParam Long id,@RequestParam String name){

    return  profileService.updateFirstName(id,name);
}

    //@PreAuthorize("hasRole('user')")
@PostMapping("updateLastName")
String updateLastName(@RequestParam Long id,@RequestParam String name){
    return profileService.updateLastName(id,name);

}
    //@PreAuthorize("hasRole('user')")
@PostMapping("updatePassword")
Boolean updatePassword(@RequestParam Long id, @RequestParam String oldPassword,@RequestParam String newPassword){
    return profileService.updatePassword(id,oldPassword,newPassword);
}

    @GetMapping("getAllUsers")
    List<UserEntity>  getAllUsers(){
        return profileService.getALlUsers();
    }

    @GetMapping("getUser")
   public User getUser(@RequestParam Long id){
return profileService.getUserById(id);
    }
}