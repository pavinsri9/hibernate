package com.demo.SimpleWebApp.Controller;

import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class HomeController {
    @RequestMapping ("/")
    public String greet()
    {
        return "Welcome to my First Website";
    }

    @RequestMapping ("/about")
    public String about()
    {
        return "we don't teach, we educate";
    }
}
