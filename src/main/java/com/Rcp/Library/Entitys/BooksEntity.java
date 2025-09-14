package com.Rcp.Library.Entitys;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Basic;
import jakarta.persistence.FetchType;
import jakarta.persistence.Table;

@Entity
@Table(name="Books")
public class BooksEntity {
     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long  bookId;
	private Long isbn;
	private String title;
    private String author;
    private String category;
    private Long totalCopies;
    private Long  availableCopies;
    private String description;
    private LocalDate date;
    
    
    
    
    
    @Column(nullable = false)
    private boolean deleted = false;
  
    @Lob
	@Basic(fetch= FetchType.LAZY)
    @Column(name = "cover_image", columnDefinition = "BYTEA")
    private byte[] coverImage;

    @Lob
	@Basic(fetch=FetchType.LAZY)
    @Column(name = "pdf_file", columnDefinition="BYTEA")
    private byte[] pdfFile;

    
    
    
    
    
    
	public byte[] getCoverImage() {
		return coverImage;
	}
	public void setCoverImage(byte[] coverImage) {
		this.coverImage = coverImage;
	}
	public byte[] getPdfFile() {
		return pdfFile;
	}
	public void setPdfFile(byte[] pdfFile) {
		this.pdfFile = pdfFile;
	}
	
	
	
	
	
	public Long getBookId() {
		return bookId;
	}
	public void setBookId(Long bookId) {
		bookId = bookId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getAuthor() {
		return author;
	}
	public void setAuthor(String author) {
		this.author = author;
	}
	public Long getIsbn() {
		return isbn;
	}
	public void setIsbn(Long isbn) {
		this.isbn = isbn;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public Long getTotalCopies() {
		return totalCopies;
	}
	public void setTotalCopies(Long totalCopies) {
		this.totalCopies = totalCopies;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public LocalDate getDate() {
		return date;
	}
	public void setDate(LocalDate date) {
		this.date = date;
	}
	public Long getAvailableCopies() {
		return availableCopies;
	}
	public void setAvailableCopies(Long availableCopies) {
		this.availableCopies = availableCopies;
	}
	public boolean isDeleted() {
		return deleted;
	}
	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}
	public boolean isEmpty() {
		// TODO Auto-generated method stub
		return false;
	}

	
	
    
}














	
    
    

