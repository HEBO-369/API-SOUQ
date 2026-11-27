package com.apisouq.backend.features.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CreateSuperAdminAccount implements ApplicationRunner {
    private final AdminService adminService;

    @Override
    public void run(ApplicationArguments args) {
        adminService.createAdminAccount();

    }
}
