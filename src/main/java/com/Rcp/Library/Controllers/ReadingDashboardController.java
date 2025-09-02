package com.Rcp.Library.Controllers;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;





import java.io.ByteArrayInputStream;
import java.io.IOException;

import java.security.Principal;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.Rcp.Library.Entitys.BooksEntity;
import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Repositorys.BookRepo;
import com.Rcp.Library.Repositorys.loginRepo;
import com.Rcp.Library.Services.BookService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ReadingDashboardController {

    @Autowired
    private BookRepo bookRepo;

    @Autowired
    private loginRepo loginRepo;

    /**
     * Opens the reading dashboard
     */
    @GetMapping("/books/pdf/{id}")
    public String readBook(@PathVariable Long id,
                           @RequestParam(defaultValue = "1") int page,
                           Model model,
                           HttpSession session) throws IOException {

        // 1. Load book
        BooksEntity book = bookRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        byte[] pdfBytes = book.getPdfFile();
        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new RuntimeException("No PDF file found for this book");
        }

        // 2. Count total pages using PDFBox
        int totalPages;
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes))) {
            totalPages = document.getNumberOfPages();
        }

        // 3. Current user
        loginEntity user = (loginEntity) session.getAttribute("student");
        if (user == null) {
            return "redirect:/login?error=sessionExpired"; // 🚫 if no session
        }

        // 4. Progress calculation (example: % = page / totalPages * 100)
        int progress = (int) ((page / (double) totalPages) * 100);

        // 5. Example: static session time (you can track session later)
        String sessionTime = "29:45";

        // 6. Add to model
        model.addAttribute("book", book);
        System.out.print("this is book id"+ book.getBookId());
        System.out.print("this is book title"+book.getTitle());
        model.addAttribute("user", user);
        System.out.print("this is user email"+ user.getEmail());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("progress", progress);
        model.addAttribute("sessionTime", sessionTime);

        return "ReadingDashboard/index"; // Thymeleaf template
    }

    /**
     * Streams the actual PDF file (for PDF.js rendering)
     */
    @GetMapping("/books/pdf/stream/{id}")
    @ResponseBody
    public ResponseEntity<byte[]> streamPdf(@PathVariable Long id) {
        BooksEntity book = bookRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        byte[] pdfBytes = book.getPdfFile();
        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new RuntimeException("No PDF file found for this book");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}

