package com.Rcp.Library.DTO;

import org.springframework.web.multipart.MultipartFile;

public class BookDTO {

    private String isbn;
    private String title;
    private String author;
    private String category;
    private Long totalCopies;
    private String description;

    private MultipartFile coverImage;
    private MultipartFile pdfFile;


	
	public String getIsbn() {
		return isbn;
	}
	public void setIsbn(String isbn) {
		this.isbn = isbn;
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
	public MultipartFile getCoverImage() {
		return coverImage;
	}
	public void setCoverImage(MultipartFile coverImage) {
		this.coverImage = coverImage;
	}
	public MultipartFile getPdfFile() {
		return pdfFile;
	}
	public void setPdfFile(MultipartFile pdfFile) {
		this.pdfFile = pdfFile;
	}

    
}
