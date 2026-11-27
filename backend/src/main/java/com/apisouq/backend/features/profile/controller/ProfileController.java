package com.apisouq.backend.features.profile.controller;

import com.apisouq.backend.features.profile.dto.User;
import com.apisouq.backend.features.profile.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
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
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@PostMapping("/updateEmail")
String updateEmail(@RequestParam Integer id,@RequestParam String newEmail){

    return profileService.updateEmail(id,newEmail);

}

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@PostMapping("updateFirstName")
    String updateFirstName(@RequestParam Integer id,@RequestParam String name){

    return  profileService.updateFirstName(id,name);
}

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@PostMapping("updateLastName")
String updateLastName(@RequestParam Integer id,@RequestParam String name){
    return profileService.updateLastName(id,name);

}
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@PostMapping("updatePassword")
Boolean updatePassword(@RequestParam Integer id, @RequestParam String oldPassword,@RequestParam String newPassword){
    return profileService.updatePassword(id,oldPassword,newPassword);
}

    @GetMapping("getAllUsers")
    @PreAuthorize("hasRole('ADMIN')")
    List<User> getAllUsers(){
        return profileService.getALlUsers();
    }
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("getUser")
   public User getUser(@RequestParam Integer id){
return profileService.getUserById(id);
    }

   @ExceptionHandler(AccessDeniedException.class)
   ResponseEntity<Void> handleAccessDenied() {
       return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
   }
}