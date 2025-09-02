package com.Rcp.Library.Services;

import com.Rcp.Library.Entitys.ActivityEntity;
import com.Rcp.Library.Entitys.BooksEntity;
import com.Rcp.Library.Entitys.IssuedBook;
import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Repositorys.ActivityRepo;
import com.Rcp.Library.Repositorys.BookRepo;
import com.Rcp.Library.Repositorys.IssuedBookRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class BorrowService {

    private final BookRepo bookRepo;
    private final IssuedBookRepo issuedBookRepo;
    
    private  ActivityRepo activityRepo;

    public BorrowService(BookRepo bookRepo, IssuedBookRepo issuedBookRepo,ActivityRepo activityRepo) {
        this.bookRepo = bookRepo;
        this.issuedBookRepo = issuedBookRepo;
        this.activityRepo = activityRepo;
    }

    @Transactional
    public String issueBook(Long bookId, loginEntity student,RedirectAttributes redirectAttributes) {
        BooksEntity book = bookRepo.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException(" Book not found "));
    	

        if (book.getAvailableCopies() <= 0) {
        	
        	redirectAttributes.addFlashAttribute("errorMessage", "❌ No copies available for this book.");
             return "studentDashboard/index"; 
        }

        // prevent duplicate open issue of same book by same student
        if (issuedBookRepo.existsByStudentIdAndBookBookIdAndReturnedFalse(student.getId(), bookId)) {
        	redirectAttributes.addFlashAttribute("errorMessage", "⚠️ You already have this book issued!");
        	return "studentDashboard/index";
        }

        IssuedBook ib = new IssuedBook();
        ib.setStudent(student);
        ib.setBook(book);
        //ib.setIssueDate(LocalDate.now());
       // ib.setDueDate(LocalDate.now().plusDays(7)); // 7-day rule
        LocalDateTime now = LocalDateTime.now();
        ib.setIssueDate(now);
        ib.setDueDate(now.plusHours(1)); // Book is due in 1 hour
       // ib.setDueDate(now.plusMinutes(3));
        
        
        
        ib.setReturned(false);
        ib.setRenewCount(0);

        // decrement available
        book.setAvailableCopies(book.getAvailableCopies() - 1);

        issuedBookRepo.save(ib);
        bookRepo.save(book);
        redirectAttributes.addFlashAttribute("successMessage", "Book issued successfully");

        
        
        //for showing activity in overview
        ActivityEntity activity = new ActivityEntity();
        activity.setType("ISSUED");
        activity.setMessage("Book '" + book.getTitle() + "' issued to " + student.getName());
        activity.setTimestamp(LocalDateTime.now());
        activityRepo.save(activity);
        return "";
    }

    @Transactional
    public void returnBook(Long issuedId,RedirectAttributes redirectAttributes) {
        IssuedBook ib = issuedBookRepo.findById(issuedId)
                .orElseThrow(() -> new IllegalArgumentException("Issued record not found"));

        if (ib.isReturned()) return;

        ib.setReturned(true);
       // ib.setReturnDate(LocalDate.now());
        ib.setReturnDate(LocalDateTime.now());
        

        // increment available
        BooksEntity book = ib.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        issuedBookRepo.save(ib);
        bookRepo.save(book);
        redirectAttributes.addFlashAttribute("successMessage", "Book returned successfully");
        
        
        
        
        //for showing return  activity in overview
        ActivityEntity activity = new ActivityEntity();
        activity.setType("RETURNED");
        activity.setMessage("Book '" + ib.getBook().getTitle() + "' returned by " + ib.getStudent().getName());
        activity.setTimestamp(LocalDateTime.now());
        activityRepo.save(activity);

    }

    @Transactional
    public void renewBook(Long issuedId,RedirectAttributes redirectAttributes) {
        IssuedBook ib = issuedBookRepo.findById(issuedId)
                .orElseThrow(() -> new IllegalArgumentException("Issued record not found"));

        if (ib.isReturned()) {
        
        	redirectAttributes.addFlashAttribute("errorMessage", "Already returned");
        }

        // business rule: allow only 1 renewal (change if you want)
        if (ib.getRenewCount() >= 1) {
          
        	
        	redirectAttributes.addFlashAttribute("errorMessage", "Renewal limit reached");
        }

        ib.setDueDate(ib.getDueDate().plusDays(7)); // extend by 7
        ib.setRenewCount(ib.getRenewCount() + 1);
        issuedBookRepo.save(ib);
        redirectAttributes.addFlashAttribute("successMessage", "Book Renewed for 7 days ");
    }

    public List<IssuedBook> getOpenIssuesForStudent(Long studentId) {
        return issuedBookRepo.findByStudentIdAndReturnedFalse(studentId);
    }

    public long countOpenIssues(Long studentId) {
        return issuedBookRepo.countOpenIssues(studentId);
    }

    public long countOverdue(Long studentId) {
        return issuedBookRepo.countOverdue(studentId, LocalDateTime.now());
    }

    public long countDueSoon(Long studentId, int hours) {
        LocalDateTime now = LocalDateTime.now();
        return issuedBookRepo.countDueSoon(studentId, now, now.plusHours(hours));
    }

    
    
    
    
    public int getTotalIssuedCount(Long studentId) {
        return issuedBookRepo.countByStudentId(studentId);
    }

    public int getReturnedCount(Long studentId) {
        return issuedBookRepo.countByStudentIdAndReturnedTrue(studentId);
    }

    
    //for get total issued books (libarian dashboard)
    public long getTotalIssuedBooks() {
        return issuedBookRepo.countIssuedBooks();
        
    }
    
    
    //for showing books issued rate increase and dicrease
    public long getIssuedToday() {
    LocalDate today = LocalDate.now();
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = today.atTime(LocalTime.MAX);
    return issuedBookRepo.countIssuedToday(start, end);
}

    public long getIssuedYesterday() {
    	LocalDate yesterday = LocalDate.now().minusDays(1);

        LocalDateTime start = yesterday.atStartOfDay();        // 2025-08-15 00:00:00
        LocalDateTime end = yesterday.atTime(23, 59, 59);      // 2025-08-15 23:59:59

        return issuedBookRepo.countIssuedBetween(start, end);
    }

  //Count Issued today show on librarian Dashboard
    public long getTodaysIssues() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(LocalTime.MAX);
        return issuedBookRepo.countIssuedToday(start, end);
    }

    //Count returns today show on librarian Dashboard
    public long getTodaysReturns() {
        return issuedBookRepo.countReturnedToday(LocalDate.now());
    }
    
    //for showing all books return in Activity
    
    public long getTotalReturnedBooks() {
        return issuedBookRepo.countByReturnedTrue();
    }

    
    
   
}
