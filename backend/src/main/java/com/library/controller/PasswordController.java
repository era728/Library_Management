package com.library.controller;

import com.library.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PasswordController {

    @Autowired
    private PasswordUtil passwordUtil;

    @GetMapping("/api/password/generate")
    public String generatePasswordHash(@RequestParam String password) {
        return passwordUtil.encryptPassword(password);
    }
}
