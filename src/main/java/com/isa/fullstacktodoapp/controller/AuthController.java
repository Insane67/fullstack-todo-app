package com.isa.fullstacktodoapp.controller;

import com.isa.fullstacktodoapp.model.User;
import com.isa.fullstacktodoapp.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegistrationPage(Model model){

        model.addAttribute("user",new User());
        return "register";

    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model, RedirectAttributes redirectAttributes){

        try {

            User userReturned = userService.registerUser(user);
            System.out.println("All success ");

            redirectAttributes.addFlashAttribute("successMessage","You have been registered.Please login.");
            return "redirect:/login";


        }catch (Exception e){

            // Eğer username in zaten olması sebebi yüzendense
            if (e.getMessage().equalsIgnoreCase("Username already exists")){
                redirectAttributes.addFlashAttribute("errorMessage", "Registration unsuccessful due to existing username. Please try again.");
            }else {
                redirectAttributes.addFlashAttribute("errorMessage", "Registration unsuccessful. Please try again.");
            }

            model.addAttribute("user",new User());

            return "redirect:/register";
        }


    }

}
