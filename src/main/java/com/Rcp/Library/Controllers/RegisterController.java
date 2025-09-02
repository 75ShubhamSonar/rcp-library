package com.Rcp.Library.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.Rcp.Library.Entitys.RegisterEntity;
import com.Rcp.Library.Repositorys.BookRepo;
import com.Rcp.Library.Services.RegisterService;
import org.springframework.ui.Model;
@Controller
@RequestMapping
public class RegisterController {

    @Autowired
    private RegisterService registerService;
    private BookRepo bookRepo;
    
    @RequestMapping("/Register") // Loads the HTML form
    public String showForm(Model model) {
        model.addAttribute("registerEntity", new RegisterEntity());
        return "Register.html";
    }
    
    @PostMapping("/Register") // Form action in HTML
    public String handleRegistration(@ModelAttribute RegisterEntity registerEntity, Model model) {
        String result = registerService.registerUser(registerEntity);
        
        if ("Success".equals(result)) {
            model.addAttribute("message", "Registration successful!");
            
            return "redirect:/index.html"; // or success page
        } else {
            model.addAttribute("error", result);
            return "Register.html";
        }
    }
}
