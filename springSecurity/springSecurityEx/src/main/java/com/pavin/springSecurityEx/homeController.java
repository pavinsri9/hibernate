package com.pavin.springSecurityEx;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class homeController {

    @GetMapping("/")
    public String greet(HttpServletRequest request)
    {
        return "welcome to spring security " + request.getSession().getId();
    }
}
