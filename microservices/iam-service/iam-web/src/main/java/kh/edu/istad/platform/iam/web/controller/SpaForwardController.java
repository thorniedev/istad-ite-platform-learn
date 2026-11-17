package kh.edu.istad.platform.iam.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardController {

    @GetMapping({
            "/",
            "/login",
            "/register",
            "/account/**",
            "/admin/**",
            "/profile/**"
    })
    public String forwardSpa() {
        return "forward:/index.html";
    }
}