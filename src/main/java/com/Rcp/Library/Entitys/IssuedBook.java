package com.Rcp.Library.Entitys;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "issued_books")
public class IssuedBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // the student (loginEntity) who borrowed the book
    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id")
    private loginEntity student;

    // the book
    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id")
    private BooksEntity book;

   // private LocalDate issueDate;
    //private LocalDate dueDate;
    //private LocalDate returnDate;
    private LocalDateTime issueDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;

    // how many times student renewed this issue (optional rule: max 1)
    private int renewCount = 0;

    // convenience flag
    private boolean returned = false;

    // getters/setters
    public Long getId() { return id; }
    public loginEntity getStudent() { return student; }
    public void setStudent(loginEntity student) { this.student = student; }
    public BooksEntity getBook() { return book; }
    public void setBook(BooksEntity book) { this.book = book; }
  //  public LocalDate getIssueDate() { return issueDate; }
  //  public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
   // public LocalDate getDueDate() { return dueDate; }
   // public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setIssueDate(LocalDateTime issueDate) {
		this.issueDate = issueDate;
	}
	public LocalDateTime getDueDate() {
		return dueDate;
	}
	public void setDueDate(LocalDateTime dueDate) {
		this.dueDate = dueDate;
	}
    
    
   // public LocalDate getReturnDate() { return returnDate; }
   // public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public LocalDateTime getReturnDate() { return returnDate; }
     public LocalDateTime getIssueDate() {
		return issueDate;
	}
	
	public void setId(Long id) {
		this.id = id;
	}
	public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }
    
    public int getRenewCount() { return renewCount; }
    public void setRenewCount(int renewCount) { this.renewCount = renewCount; }
    public boolean isReturned() { return returned; }
    public void setReturned(boolean returned) { this.returned = returned; }
}
