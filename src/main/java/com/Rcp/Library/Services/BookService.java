package com.Rcp.Library.Services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Rcp.Library.Entitys.ActivityEntity;
import com.Rcp.Library.Entitys.BooksEntity;
import com.Rcp.Library.Repositorys.ActivityRepo;
import com.Rcp.Library.Repositorys.BookRepo;
import com.Rcp.Library.Repositorys.IssuedBookRepo;

import jakarta.transaction.Transactional;

@Service
public class BookService {

    @Autowired
    private BookRepo bookRepo;
    
    @Autowired
    private IssuedBookRepo issuedBookRepo;
    @Autowired
    private ActivityRepo activityRepo;

    // public void saveBook(BooksEntity book) {
    // 	book.setAvailableCopies(book.getTotalCopies());
    //     bookRepo.save(book);
    // }
    public void saveBooks(BooksEntity book) {
             bookRepo.save(book);

    }
    
    
    
    public List<BooksEntity> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return bookRepo.findAll(); // return all books if search is empty
        }
        return bookRepo.searchBooks(keyword);
    }
    
    
    
    @Transactional
    public void deleteBook(Long id) {
        // 1. Find book
        BooksEntity book = bookRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        // 2. Delete issued records first
        issuedBookRepo.deleteByBook(book);

        // 3. Log activity
        ActivityEntity activity = new ActivityEntity();
        activity.setType("DELETED");
        activity.setMessage("Book '" + book.getTitle() + "' was deleted");
        activity.setTimestamp(LocalDateTime.now());
        activityRepo.save(activity);

        // 4. Delete book itself
        bookRepo.delete(book);
    }
    
    
    
    
    
    //for book reader
    
    public BooksEntity getBook(Long id) {
        return bookRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
    }
    
}
