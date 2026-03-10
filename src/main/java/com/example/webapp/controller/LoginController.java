package com.example.webapp.controller;

import com.example.webapp.model.Employee;                // NEW
import com.example.webapp.service.LoginService;          // NEW

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;    // NEW
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {
	


    @Autowired
    private LoginService loginService;   // NEW — employee DB login service

    @GetMapping("/")
    public String redirectToLogin() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage(HttpSession session, Model model) {

        // ORIGINAL CODE — unchanged
        if (session.getAttribute("loggedIn") != null &&
                (Boolean) session.getAttribute("loggedIn")) {
            return "redirect:/upload";
        }

        return "login";
    }


   @PostMapping("/login")
public String handleLogin(
        @RequestParam String username,
        @RequestParam String password,
        HttpSession session,
        RedirectAttributes redirectAttributes) {
 System.out.println("LOGIN CONTROLLER CALLED");  
    // DATABASE LOGIN: Employee ID + Password
    Employee emp = loginService.validateLogin(username, password);

    if (emp != null) {
        // Set session attributes for logged-in user
        session.setAttribute("loggedIn", true);
        session.setAttribute("username", username);

        // Store employee details for top-right display
        session.setAttribute("loggedUser", emp);
        session.setAttribute("empName", emp.getName());
        session.setAttribute("empDesignation", emp.getDesignation());
        session.setAttribute("userRole", emp.getRole());
        // Redirect to upload page after successful login
		System.out.println("EMP NAME = " + emp.getName());

        return "redirect:/upload";
    }

    // If login failed
    redirectAttributes.addFlashAttribute("error", "Invalid username or password.");
    return "redirect:/login";
}


    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
	
	// SHOW CREATE PASSWORD PAGE
    @GetMapping("/create-password")
    public String showCreatePasswordPage() {
    return "create-password";
}

// HANDLE CREATE PASSWORD FORM
    @PostMapping("/create-password")
    public String handleCreatePassword(
        @RequestParam String empId,
        @RequestParam String newPassword,
        RedirectAttributes redirectAttributes) {

    boolean success = loginService.createPassword(empId, newPassword);

    if (!success) {
        redirectAttributes.addFlashAttribute("error", "Invalid Employee ID.");
        return "redirect:/create-password";
    }

    redirectAttributes.addFlashAttribute("success", "Password created successfully! Please login.");
    return "redirect:/login";
}


    // ======================================================
    // NEW — Change Password Feature
    // ======================================================
    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Employee emp = (Employee) session.getAttribute("loggedUser");
        if (emp == null) {
            return "redirect:/login";
        }

        if (!emp.getPassword().equals(oldPassword)) {
            redirectAttributes.addFlashAttribute("pwdError", "Old password incorrect");
            return "redirect:/upload";
        }

        loginService.updatePassword(emp.getEmpId(), newPassword);
        redirectAttributes.addFlashAttribute("pwdSuccess", "Password updated successfully!");

        return "redirect:/upload";
    }
}
