package com.restaurant.BTL_JAVA.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.restaurant.BTL_JAVA.entity.User;
import com.restaurant.BTL_JAVA.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("loggedUser") != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {
        String input = username.trim();
        User user = userRepository.findByUsername(input).orElse(null);

        if (user != null && user.getPassword().equals(password)) {
            session.setAttribute("loggedUser", user.getFullName());
            session.setAttribute("loggedUsername", user.getUsername());
            return "redirect:/";
        }

        model.addAttribute("error", "Tên đăng nhập hoặc mật khẩu không chính xác!");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute("loggedUser") != null) {
            return "redirect:/";
        }
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String fullName,
                             @RequestParam String username,
                             @RequestParam String email,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             Model model) {
        String cleanUser = username.trim();
        String cleanEmail = email.trim().toLowerCase();
        String cleanName = fullName.trim();

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp!");
            return "register";
        }
        if (password.length() < 6) {
            model.addAttribute("error", "Mật khẩu phải có ít nhất 6 ký tự!");
            return "register";
        }
        if (userRepository.existsByUsername(cleanUser)) {
            model.addAttribute("error", "Tên đăng nhập '" + cleanUser + "' đã tồn tại!");
            return "register";
        }
        if (userRepository.existsByEmail(cleanEmail)) {
            model.addAttribute("error", "Email này đã được sử dụng!");
            return "register";
        }

        User newUser = new User();
        newUser.setFullName(cleanName);
        newUser.setUsername(cleanUser);
        newUser.setEmail(cleanEmail);
        newUser.setPassword(password);
        userRepository.save(newUser);

        return "redirect:/login?registered=true";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/welcome";
    }

    @GetMapping("/welcome")
    public String welcomePage(HttpSession session) {
        if (session.getAttribute("loggedUser") != null) {
            return "redirect:/";
        }
        return "welcome";
    }
}