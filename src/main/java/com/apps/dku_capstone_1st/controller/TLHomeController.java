package com.apps.dku_capstone_1st.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TLHomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
    
    @GetMapping("/home")
    public String homePage() {
        return "redirect:/dashboard";
    }
}
