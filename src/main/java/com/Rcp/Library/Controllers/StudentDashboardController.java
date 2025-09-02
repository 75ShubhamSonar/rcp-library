/*
package com.Rcp.Library.Controllers;

import com.Rcp.Library.Entitys.BooksEntity;
import com.Rcp.Library.Entitys.IssuedBook;
import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Services.BookService;
import com.Rcp.Library.Services.BorrowService;
import com.Rcp.Library.Services.loginService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.Base64;

@Controller
public class StudentDashboardController {

    private final BookService bookService;
    private final BorrowService borrowService;
    private final loginService loginService;

    public StudentDashboardController(BookService bookService, BorrowService borrowService, loginService loginService) {
        this.bookService = bookService;
        this.borrowService = borrowService;
        this.loginService = loginService;
    }

    @GetMapping("/studentDashboard/index")
    public String studentDashboard(Model model, HttpSession session) {
        // 1) Browse tab: all (or filtered) books with cover images
        List<BooksEntity> books = bookService.searchBooks(null);
        Map<Long, String> bookImages = new HashMap<>();
        for (BooksEntity b : books) {
            if (b.getCoverImage() != null) {
                String base64 = Base64.getEncoder().encodeToString(b.getCoverImage());
              
                bookImages.put(b.getBookId(), "data:image/jpeg;base64," + base64);
            }
        }
        
        model.addAttribute("books", books);
        model.addAttribute("bookImages", bookImages);

        
        
        
        
        
     // 2) MyBooks + Profile needs the logged-in student
        String email = (String) session.getAttribute("email");
        if (email != null) {
            loginEntity student = loginService.getUserByEmail(email);
           
            model.addAttribute("student", student);
            

            // open issues
            List<IssuedBook> open = borrowService.getOpenIssuesForStudent(student.getId());

            // map to simple view models
            List<Map<String, Object>> issuedVM = new ArrayList<>();
            for (IssuedBook ib : open) {
                BooksEntity bk = ib.getBook();

                // base64 cover
                String cover = null;
                if (bk.getCoverImage() != null) {
                    cover = Base64.getEncoder().encodeToString(bk.getCoverImage());
                }

                long overdueDays = 0;
               // if (ib.getDueDate().isBefore(LocalDate.now())) {
                if (ib.getDueDate().isBefore(LocalDateTime.now())) {
                    overdueDays = ChronoUnit.DAYS.between(ib.getDueDate(), LocalDate.now());
                }

                Map<String, Object> row = new HashMap<>();
                row.put("issuedId", ib.getId());
                row.put("title", bk.getTitle());
                row.put("author", bk.getAuthor());
                row.put("isbn", bk.getIsbn());
                row.put("issueDate", ib.getIssueDate());
                row.put("dueDate", ib.getDueDate());
                row.put("overdueDays", overdueDays);
                row.put("coverImage", cover);
                // link to stream pdf
                row.put("pdfLink", "/books/pdf/" + bk.getBookId());
                issuedVM.add(row);
            }
            model.addAttribute("issuedBooks", issuedVM);

            // counters
            model.addAttribute("issuedCount", borrowService.countOpenIssues(student.getId()));
            model.addAttribute("overdueCount", borrowService.countOverdue(student.getId()));
            model.addAttribute("dueSoonCount", borrowService.countDueSoon(student.getId(), 3)); // due in next 3 days
            
            
            
            
            
            int totalIssued = borrowService.getTotalIssuedCount(student.getId());
            Long currentIssued = borrowService.countOpenIssues(student.getId());
            int booksReturned = borrowService.getReturnedCount(student.getId());

            model.addAttribute("totalIssued", totalIssued);
            model.addAttribute("currentIssued", currentIssued);
            model.addAttribute("booksReturned", booksReturned);
            
            
            
        } else {
            // not logged in — still render browse tab
            model.addAttribute("student", null);
            model.addAttribute("issuedBooks", Collections.emptyList());
            model.addAttribute("issuedCount", 0);
            model.addAttribute("overdueCount", 0);
            model.addAttribute("dueSoonCount", 0);
        }

        
       
        return "studentDashboard/index";
    }
    
    
}*/
package com.Rcp.Library.Controllers;

import com.Rcp.Library.Entitys.BooksEntity;
import com.Rcp.Library.Entitys.IssuedBook;
import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Services.BookService;
import com.Rcp.Library.Services.BorrowService;
import com.Rcp.Library.Services.loginService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Controller
public class StudentDashboardController {

    private final BookService bookService;
    private final BorrowService borrowService;
    private final loginService loginService;

    public StudentDashboardController(BookService bookService, BorrowService borrowService, loginService loginService) {
        this.bookService = bookService;
        this.borrowService = borrowService;
        this.loginService = loginService;
    }

    @GetMapping("/studentDashboard/index")
    public String studentDashboard(Model model, HttpSession session) {
    	loginEntity student1 = (loginEntity) session.getAttribute("student");
        if (student1 == null || !"student".equalsIgnoreCase(student1.getRole())) {
            return "redirect:/index.html?error=sessionExpired"; // 🚫 block if logged out
        }
    	
        // 1) Browse tab
        List<BooksEntity> books = bookService.searchBooks(null);
        Map<Long, String> bookImages = new HashMap<>();
        for (BooksEntity b : books) {
            if (b.getCoverImage() != null) {
                String base64 = Base64.getEncoder().encodeToString(b.getCoverImage());
                bookImages.put(b.getBookId(), "data:image/jpeg;base64," + base64);
            }
        }
        model.addAttribute("books", books);
        model.addAttribute("bookImages", bookImages);

        // 2) MyBooks & Profile
        String email = (String) session.getAttribute("email");
        if (email != null) {
            loginEntity student = loginService.getUserByEmail(email);
            model.addAttribute("student", student);

            List<IssuedBook> open = borrowService.getOpenIssuesForStudent(student.getId());

            List<Map<String, Object>> issuedVM = new ArrayList<>();
            LocalDateTime nearestDueDate = null; // track the earliest due date for refresh

            for (IssuedBook ib : open) {
                BooksEntity bk = ib.getBook();

                String cover = null;
                if (bk.getCoverImage() != null) {
                    cover = Base64.getEncoder().encodeToString(bk.getCoverImage());
                }

                
                long overdueDays = 0;
                // ✅ Safe check to avoid null errors
                if (ib.getDueDate() != null && ib.getDueDate().isBefore(LocalDateTime.now())) {
                    overdueDays = ChronoUnit.DAYS.between(
                        ib.getDueDate().toLocalDate(),
                        LocalDate.now()
                    );
                }

                Map<String, Object> row = new HashMap<>();
                row.put("issuedId", ib.getId());
                row.put("title", bk.getTitle());
                row.put("author", bk.getAuthor());
                row.put("isbn", bk.getIsbn());
                row.put("issueDate", ib.getIssueDate());
                row.put("dueDate", ib.getDueDate());
                row.put("overdueDays", overdueDays);
                row.put("coverImage", cover);
                row.put("pdfLink", "/books/pdf/" + bk.getBookId());
                issuedVM.add(row);

                // find earliest due date (for auto-refresh)
                if (nearestDueDate == null || ib.getDueDate().isBefore(nearestDueDate)) {
                    nearestDueDate = ib.getDueDate();
                }
            }

            model.addAttribute("issuedBooks", issuedVM);
            model.addAttribute("issuedCount", borrowService.countOpenIssues(student.getId()));
            model.addAttribute("overdueCount", borrowService.countOverdue(student.getId()));
            model.addAttribute("dueSoonCount", borrowService.countDueSoon(student.getId(), 3));

            int totalIssued = borrowService.getTotalIssuedCount(student.getId());
            Long currentIssued = borrowService.countOpenIssues(student.getId());
            int booksReturned = borrowService.getReturnedCount(student.getId());

            model.addAttribute("totalIssued", totalIssued);
            model.addAttribute("currentIssued", currentIssued);
            model.addAttribute("booksReturned", booksReturned);

            // pass the nearest due date to frontend
            if (nearestDueDate != null) {
                model.addAttribute("dueDate", nearestDueDate);
            } else {
                model.addAttribute("dueDate", null);
            }

        } else {
            model.addAttribute("student", null);
            model.addAttribute("issuedBooks", Collections.emptyList());
            model.addAttribute("issuedCount", 0);
            model.addAttribute("overdueCount", 0);
            model.addAttribute("dueSoonCount", 0);
            model.addAttribute("dueDate", null);
        }

        return "studentDashboard/index";
    }
}





