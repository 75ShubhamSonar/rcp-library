package com.Rcp.Library.Controllers;

import com.Rcp.Library.DTO.loginRequest;
import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Repositorys.loginRepo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;
import java.util.Map;

@Controller
public class loginController {

    @Autowired
    private loginRepo loginRepo;

    @PostMapping("/login")
    public Object login(@RequestBody loginRequest request,
                        HttpServletRequest httpRequest,
                        HttpSession session) {

        loginEntity user = loginRepo.findByEmail(request.getEmail());

        if (user != null && user.getPassword().equals(request.getPassword())) {
            String role = request.getRole();

            if (!user.getRole().equalsIgnoreCase(role)) {
                return handleResponse(httpRequest, "invalid_role", null);
            }
            session.setAttribute("student", user);
            session.setAttribute("email", user.getEmail());

            if ("student".equalsIgnoreCase(role)) {
                return handleResponse(httpRequest, null, "/studentDashboard/index");
            } else if ("librarian".equalsIgnoreCase(role)) {
                return handleResponse(httpRequest, null, "/librarianDashboard/index");
            }
        }

        return handleResponse(httpRequest, "invalid_credentials", null);
    }

    private Object handleResponse(HttpServletRequest request, String error, String redirectPath) {
        boolean isAjax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));

        if (isAjax) {
            Map<String, Object> body = new HashMap<>();
            if (error != null) {
                body.put("status", "error");
                body.put("message", error);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
            } else {
                body.put("status", "success");
                body.put("redirect", redirectPath);
                return ResponseEntity.ok(body);
            }
        } else {
            if (error != null) {
                return "redirect:/index.html?error=" + error;
            } else {
                return "redirect:" + redirectPath;
            }
        }
    }
    
    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/index.html";
    }

}


