package com.Rcp.Library.Repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.Rcp.Library.Entitys.BooksEntity;

public interface BookRepo extends JpaRepository<BooksEntity, Long> {
	
	
	@Query("SELECT b FROM BooksEntity b WHERE b.availableCopies > 0")
    List<BooksEntity> findAllActiveBooks();

	
	
	
	
	//for get and sum all books copy availeble
	@Query("SELECT COALESCE(SUM(b.totalCopies), 0) FROM BooksEntity b")
    long getTotalAvailableCopies();
	
	
	/*@Query("SELECT COALESCE(SUM(b.id),0) FROM issued_books b")
	   long getTotalIssuedCopies();*/
	
	
	//for countiong  the category of books in db
	 @Query("SELECT COALESCE(COUNT(DISTINCT b.category), 0) FROM BooksEntity b")
	    long getCategoryCount();
	 
	//for seaching a books from db
	 @Query("SELECT b FROM BooksEntity b " +
	           "WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
	           "OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
	           "OR CAST(b.isbn AS string) LIKE CONCAT('%', :keyword, '%')")
	    List<BooksEntity> searchBooks(@Param("keyword") String keyword);

	
	 
	 
}
