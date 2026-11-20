package com.apisouq.backend.features.profile.controller;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.profile.dto.User;
import com.apisouq.backend.features.profile.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api")
//@RequestMapping("/profile")
public class ProfileController {
@Autowired
    ProfileService profileService;
@PreAuthorize("hasRole('USER')")
@PostMapping("/updateEmail")
String updateEmail(@RequestParam Integer id,@RequestParam String newEmail){

    return profileService.updateEmail(id,newEmail);

}

    @PreAuthorize("hasRole('USER')")
@PostMapping("updateFirstName")
    String updateFirstName(@RequestParam Integer id,@RequestParam String name){

    return  profileService.updateFirstName(id,name);
}

    @PreAuthorize("hasRole('USER')")
@PostMapping("updateLastName")
String updateLastName(@RequestParam Integer id,@RequestParam String name){
    return profileService.updateLastName(id,name);

}
    @PreAuthorize("hasRole('USER')")
@PostMapping("updatePassword")
Boolean updatePassword(@RequestParam Integer id, @RequestParam String oldPassword,@RequestParam String newPassword){
    return profileService.updatePassword(id,oldPassword,newPassword);
}

    @GetMapping("getAllUsers")
    List<UserEntity>  getAllUsers(){
        return profileService.getALlUsers();
    }
    @PreAuthorize("hasRole('USER')")
    @GetMapping("getUser")
   public User getUser(@RequestParam Integer id){
return profileService.getUserById(id);
    }
}