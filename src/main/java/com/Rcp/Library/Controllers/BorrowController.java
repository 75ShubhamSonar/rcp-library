package com.Rcp.Library.Controllers;

import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Services.BorrowService;
import com.Rcp.Library.Services.loginService;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BorrowController {
    @Autowired
    private final BorrowService borrowService;
    @Autowired
    private final loginService loginService;

    public BorrowController(BorrowService borrowService, loginService loginService) {
        this.borrowService = borrowService;
        this.loginService = loginService;
    }

    private loginEntity currentStudent(HttpSession session) {
        String email = (String) session.getAttribute("email");
        if (email == null) throw new IllegalStateException("Not logged in");
        loginEntity student = loginService.getUserByEmail(email);
        if (student == null) throw new IllegalStateException("User not found");
        return student;
    }

    @PostMapping("/books/issue/{bookId}")
    public String issue(@PathVariable Long bookId, HttpSession session,Model model,RedirectAttributes redirectAttributes) {
        loginEntity student = currentStudent(session);
        borrowService.issueBook(bookId, student,redirectAttributes);
        System.out.println("Book ID: " + bookId);
        System.out.println("Student email: " + session.getAttribute("email"));

        // Redirect to refresh availableCopies instantly
        return "redirect:/studentDashboard/index";
    }


    @PostMapping("/books/return/{issuedId}")
    public String returnBook(@PathVariable Long issuedId, HttpSession session,RedirectAttributes redirectAttributes) {
        currentStudent(session); // just to ensure logged in
        borrowService.returnBook(issuedId,redirectAttributes);
        return "redirect:/studentDashboard/index";
    }

    @PostMapping("/books/renew/{issuedId}")
    public String renew(@PathVariable Long issuedId, HttpSession session,RedirectAttributes redirectAttributes) {
        currentStudent(session);
        borrowService.renewBook(issuedId,redirectAttributes);
        return "redirect:/studentDashboard/index";
    }
}
