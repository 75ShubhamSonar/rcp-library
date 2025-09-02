package com.Rcp.Library.autoReturn;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.Rcp.Library.Entitys.BooksEntity;
import com.Rcp.Library.Entitys.IssuedBook;
import com.Rcp.Library.Repositorys.BookRepo;
import com.Rcp.Library.Repositorys.IssuedBookRepo;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class AutoReturnTask {

    private final IssuedBookRepo issuedBookRepo;
    private final BookRepo bookRepo;

    public AutoReturnTask(IssuedBookRepo issuedBookRepo, BookRepo bookRepo) {
        this.issuedBookRepo = issuedBookRepo;
        this.bookRepo = bookRepo;
    }

    // Run every minute
    @Scheduled(fixedRate = 60000)
    public void autoReturnOverdueBooks() {
        LocalDateTime now = LocalDateTime.now();
        List<IssuedBook> overdueBooks = issuedBookRepo.findByDueDateBeforeAndReturnedFalse(now);

        for (IssuedBook ib : overdueBooks) {
            ib.setReturned(true);
            ib.setReturnDate(now);

            // Increment available copies
            BooksEntity book = ib.getBook();
            book.setAvailableCopies(book.getAvailableCopies() + 1);

            issuedBookRepo.save(ib);
            bookRepo.save(book);

            System.out.println("Auto-returned book: " + book.getTitle());
        }
    }
}

