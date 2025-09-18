package com.Rcp.Library.Controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.Rcp.Library.DTO.BookDTO;
import com.Rcp.Library.DTO.StudentDTO;
import com.Rcp.Library.Entitys.ActivityEntity;
import com.Rcp.Library.Entitys.BooksEntity;
import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Repositorys.ActivityRepo;
import com.Rcp.Library.Repositorys.BookRepo;
import com.Rcp.Library.Repositorys.IssuedBookRepo;
import com.Rcp.Library.Repositorys.RegisterRepo;
import com.Rcp.Library.Repositorys.loginRepo;
import com.Rcp.Library.Services.BookService;
import com.Rcp.Library.Services.BorrowService;

import jakarta.servlet.http.HttpSession;


@Controller
public class librarianDashboard {
	
	@Autowired
	private loginRepo loginrepo;
	
	@Autowired
    private BookService bookService;
	@Autowired
	private BookRepo bookrepo;
	
	@Autowired
	private   RegisterRepo Registerrepo;
	@Autowired
	private ActivityRepo Activityrepo;
	@Autowired 
     private BookRepo Bookrepo;
	@Autowired
	private BorrowService borrowService;
	@Autowired
	private IssuedBookRepo issuedBookRepo;
@GetMapping("librarianDashboard/index")
public  String library(Model model, HttpSession session) {
	loginEntity librarian1 = (loginEntity) session.getAttribute("student");

    if (librarian1 == null || !"librarian".equalsIgnoreCase(librarian1.getRole())) {
        return "redirect:/index.html?error=sessionExpired";
    }
	//for show a name of librarian
	String email = (String) session.getAttribute("email");
	
    if (email == null ) {
        return "redirect:/index.html";
    }
    
    loginEntity librarian = loginrepo.findByEmail(email);
    if (librarian != null) {
        model.addAttribute("librarianName", librarian.getName());
        model.addAttribute("librarianRole",librarian.getRole());
        
    }
    
    
    //overview 
    //total books available  
    long totalBooks = bookrepo.count(); // get count
    model.addAttribute("totalBooks", totalBooks);
    
    
    
    // for total books added in this month
    LocalDate now = LocalDate.now();
    int currentMonth = now.getMonthValue(); 
    int currentYear = now.getYear(); 
    List<BooksEntity> allBooks = bookrepo.findAll();
    long booksThisMonth = allBooks.stream()
            .filter(book -> book.getDate() != null)
            .filter(book -> book.getDate().getMonthValue() == currentMonth &&
                            book.getDate().getYear() == currentYear)
            .count();
    
    model.addAttribute("booksThisMonth", booksThisMonth);
    
    //for show active student 
    Long activeStudent = Registerrepo.count();
    model.addAttribute("activeStudents",activeStudent);
    
    
    // for showing a Active student in this week
   
    LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
    long studentsThisWeek = Registerrepo.countByDateAfter(sevenDaysAgo);
    model.addAttribute("studentsThisWeek", studentsThisWeek);
    
    
    
    
    //for showing  total books issued and increment,booksIssued,issuedChange,todaysIssues,todaysReturns in overview tab
    long totalIssued = borrowService.getTotalIssuedBooks();
    long issuedYesterday = borrowService.getIssuedYesterday();
    //long todaysIssues = borrowService.getTodaysIssues();
    //long todaysReturns = borrowService.getTodaysReturns();
    
    
    
    model.addAttribute("booksIssued", totalIssued);
    model.addAttribute("issuedChange", issuedYesterday);
    //model.addAttribute("todaysIssues", todaysIssues);
    //model.addAttribute("todaysReturns", todaysReturns);
    
    
    
    
    
    
    LocalDate today = LocalDate.now();

    // 🔹 Count today's issued books
    long todaysIssue = issuedBookRepo.findAll().stream()
            .filter(ib -> ib.getIssueDate() != null)
            .filter(ib -> ib.getIssueDate().toLocalDate().isEqual(today))
            .count();
    model.addAttribute("todaysIssues", todaysIssue);

    // 🔹 Count today's returns
    long todaysReturn = issuedBookRepo.findAll().stream()
            .filter(ib -> ib.getReturnDate() != null)
            .filter(ib -> ib.getReturnDate().toLocalDate().isEqual(today))
            .count();
    model.addAttribute("todaysReturns", todaysReturn);
 
    //for show new books added today
    long newBooksToday = allBooks.stream()
            .filter(book -> book.getDate() != null)
            .filter(book -> book.getDate().isEqual(now))
            .count();
    model.addAttribute("newBooksToday",newBooksToday);
    
    
    // for show RecentActivities 
    
    List<ActivityEntity> recentActivities = Activityrepo.findTop10ByOrderByTimestampDesc();
    
    model.addAttribute("recentActivities", recentActivities);
    
    
    
    //Manage books
    
    
    List<BooksEntity> books1 = bookService.searchBooks(null);
    Map<Long, String> bookImagess = new HashMap<>();
    for (BooksEntity b : books1) {
        if (b.getCoverImage() != null) {
            String base64 = Base64.getEncoder().encodeToString(b.getCoverImage());
            bookImagess.put(b.getBookId(), "data:image/jpeg;base64," + base64);
        }
    }
    model.addAttribute("books", books1);
    model.addAttribute("bookImages", bookImagess);
    
    
    
    
    
    
    
    
    
    
    BooksEntity  book= new BooksEntity();
    long availableBooks = Bookrepo.getTotalAvailableCopies();
    model.addAttribute("availableBooks", availableBooks);
    
    
    Long categoryCount=Bookrepo.getCategoryCount();
    model.addAttribute("categoryCount",categoryCount);
    
    
    
    //for showing  books in manage
    List<BooksEntity> books = Bookrepo.findAll();
    
    Map<Long, String> bookImages = new HashMap<>();
    books.forEach(bookss -> {
        if (bookss.getCoverImage() != null) {
            String base64Image = Base64.getEncoder().encodeToString(bookss.getCoverImage());
            bookImages.put(bookss.getBookId(), "data:image/jpeg;base64," + base64Image);
        }
    });

    model.addAttribute("books", books);
    model.addAttribute("bookImages", bookImages);
    model.addAttribute("librarian", librarian1);
  
    
    
    
    //for total active loans
    long activeLoans = issuedBookRepo.countByReturnedFalse();
    model.addAttribute("activeLoans", activeLoans);
    
    
    //for showing student info in student tab
    List<loginEntity> students = loginrepo.findByRole("student");

    // Convert to DTOs
    List<StudentDTO> studentDTOs = students.stream().map(student -> {
        StudentDTO dto = new StudentDTO();
        dto.setId(student.getId());
        dto.setName(student.getName());
        dto.setEmail(student.getEmail());
        dto.setJoinedDate(student.getDate());

        // counts
        dto.setTotalIssued(issuedBookRepo.countByStudentId(student.getId()));
        dto.setActiveLoans(issuedBookRepo.countByStudentIdAndReturnedFalse(student.getId()));
        dto.setOverdueCount(issuedBookRepo.countOverdue(student.getId()));

        return dto;
    }).collect(Collectors.toList());

    // Add to model
    model.addAttribute("students", studentDTOs);
    
    
    
    
    //for showing all activity count 
    long totalActivities = Activityrepo.count();
    model.addAttribute("totalActivities", totalActivities);
    
    //for showing all books returned in activity tab
    long booksReturned = borrowService.getTotalReturnedBooks();
    model.addAttribute("booksReturned", booksReturned);
    
    
	return "librarianDashboard/index";
}




@GetMapping("/books/search")
public String searchBooks(@RequestParam(value = "query", required = false) String query,
                          Model model) {
    List<BooksEntity> books;

    if (query != null && !query.trim().isEmpty()) {
        books = bookrepo.searchBooks(query.trim());
    } else {
        books = bookrepo.findAll();
    }

    model.addAttribute("books", books);
    model.addAttribute("query", query);

    return "librarianDashboard/books"; // <-- adjust template path
}














@PostMapping("/books/add")
public String addBook(@ModelAttribute("bookDTO") BookDTO bookDTO, Model model) {
    BooksEntity book = new BooksEntity();
try {
    // Set simple fields
    book.setIsbn(bookDTO.getIsbn());
    book.setTitle(bookDTO.getTitle());
    book.setAuthor(bookDTO.getAuthor());
    book.setCategory(bookDTO.getCategory());
    book.setDescription(bookDTO.getDescription());
    book.setTotalCopies(bookDTO.getTotalCopies());
    book.setDate(LocalDate.now());

  

    
        // ✅ cover image as byte[]
        // if (bookDTO.getCoverImage() != null && !bookDTO.getCoverImage().isEmpty()) {
        //     book.setCoverImage(bookDTO.getCoverImage().getBytes());
        // }

        // // ✅ pdf file as byte[]
        // if (bookDTO.getPdfFile() != null && !bookDTO.getPdfFile().isEmpty()) {
        //     book.setPdfFile(bookDTO.getPdfFile().getBytes());
        // }
        
        MultipartFile coverFile = bookDTO.getCoverImage();
            if (coverFile != null && !coverFile.isEmpty()) {
                book.setCoverImage(coverFile.getBytes());
            }
            MultipartFile pdfFile = bookDTO.getPdfFile();
            if (pdfFile != null && !pdfFile.isEmpty()) {
                book.setPdfFile(pdfFile.getBytes());
            }
             bookService.saveBooks(book);
        
    } catch (IOException e) {
        model.addAttribute("errorMessage", "Error processing file upload: " + e.getMessage());
        return "librarianDashboard/index";
    }

    // Save book
    //bookService.saveBooks(book);
    model.addAttribute("successMessage", "Book added successfully!");
    model.addAttribute("totalBooks", bookrepo.count());
    model.addAttribute("bookDTO", new BookDTO());

    // ✅ Fix here → use books.getDate(), not book.getDate()
    LocalDate now = LocalDate.now();
    int currentMonth = now.getMonthValue();
    int currentYear = now.getYear();


    long booksThisMonth = bookrepo.findAll().stream()
            .filter(b -> b.getDate() != null) // correct object
            .filter(b -> b.getDate().getMonthValue() == currentMonth &&
                         b.getDate().getYear() == currentYear)
            .count();
    model.addAttribute("booksThisMonth", booksThisMonth);

    // Activity log
    ActivityEntity activity = new ActivityEntity();
    activity.setMessage("Book '" + book.getTitle() + "' was added.");
    activity.setType("ADDED");
    activity.setTimestamp(LocalDateTime.now());
    Activityrepo.save(activity);

    // Show recent activities
    List<ActivityEntity> recentActivities = Activityrepo.findTop10ByOrderByTimestampDesc();
    model.addAttribute("recentActivities", recentActivities);

    return "redirect:/librarianDashboard/index";
}





@PostMapping("/books/delete/{id}")
public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    bookService.deleteBook(id);
    redirectAttributes.addFlashAttribute("success", "Book deleted successfully.");
    return "redirect:/librarianDashboard/index";
}



}
