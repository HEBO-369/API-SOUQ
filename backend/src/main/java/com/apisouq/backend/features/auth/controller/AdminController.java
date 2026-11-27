package com.apisouq.backend.features.auth.controller;


import com.apisouq.backend.features.auth.dto.AdminDTO;
import com.apisouq.backend.features.auth.service.AdminService;
import lombok.experimental.Delegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    @Autowired
    AdminService adminService;

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/retAllAdmins")
   public List<AdminDTO> retAllAdmins(){
        return  adminService.retAllAdmins();
   }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping("/createAdmin")
    public AdminDTO createAdmin(@RequestBody AdminDTO adminDto){
   return       adminService.createAdmin(adminDto);
   }

   @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/deActiveAdmin")
    public void deActiveAdmin(@RequestParam Integer id){
        adminService.deActiveAdmin(id);
   }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
   @PutMapping("activeAdmin")
    public void activeAdmin(@RequestParam Integer id){
        adminService.activeAdmin(id);
   }



}
