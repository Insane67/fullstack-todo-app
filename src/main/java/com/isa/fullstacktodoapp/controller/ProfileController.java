package com.isa.fullstacktodoapp.controller;

import com.isa.fullstacktodoapp.model.User;
import com.isa.fullstacktodoapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @GetMapping("/changepasswd")
    public String getChangePassword() {
        return "changepasswd";
    }

    @PostMapping("/changepasswd")
    // 2 string parametre formdaki name lerle otomatik eşleştiriliyor
    public String changePassword(String currentPassword, String newPassword, RedirectAttributes redirectAttributes) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        User user = userService.findByUsername(username);

        if (user == null || !passwordEncoder.matches(currentPassword,user.getPassword()) ) {



            // If passwords don't match, add a flash message and redirect to the dashboard
            redirectAttributes.addFlashAttribute("errorMessage", "Password not updated");

            // Redirect to the dashboard
            return "redirect:/dashboard";

        }
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword);
        userService.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Password updated");
        return "redirect:/dashboard";
    }

}
