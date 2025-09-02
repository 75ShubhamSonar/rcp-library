package com.Rcp.Library.Repositorys;

import com.Rcp.Library.Entitys.BooksEntity;
import com.Rcp.Library.Entitys.IssuedBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface IssuedBookRepo extends JpaRepository<IssuedBook, Long> {

    /*List<IssuedBook> findByStudentIdAndReturnedFalse(Long studentId);

    @Query("select count(i) from IssuedBook i where i.student.id = :studentId and i.returned = false")
    long countOpenIssues(Long studentId);

    
    
    @Query("select count(i) from IssuedBook i " +
           "where i.student.id = :studentId and i.returned = false and i.dueDate < :today")
    //long countOverdue(Long studentId, LocalDate today);
    long countOverdue(@Param("studentId") Long studentId,
            @Param("today") LocalDateTime today);
    

   // @Query("select count(i) from IssuedBook i " +
       //    "where i.student.id = :studentId and i.returned = false and i.dueDate between :today and :soon")
   // long countDueSoon(Long studentId, LocalDate today, LocalDate soon);
   // long countDueSoon(Long studentId, LocalDateTime today, LocalDateTime soon);
    

    
    
    
    boolean existsByStudentIdAndBookBookIdAndReturnedFalse(Long studentId, Long bookId);
    
    
    
    int countByStudentId(Long studentId);
    int countByStudentIdAndReturnedTrue(Long studentId);
    
    
    
    
    
    
    
    //this Query for returning book automatically after time up
    
    @Query("select count(i) from IssuedBook i " +
    	       "where i.student.id = :studentId and i.returned = false and i.dueDate between :today and :soon")
    	long countDueSoon(@Param("studentId") Long studentId,
    	                  @Param("today") LocalDateTime today,
    	                  @Param("soon") LocalDateTime soon);


    @Query("SELECT ib FROM IssuedBook ib WHERE ib.dueDate < :now AND ib.returned = false")
    List<IssuedBook> findByDueDateBeforeAndReturnedFalse(LocalDateTime now);

*/
	List<IssuedBook> findByStudentIdAndReturnedFalse(Long studentId);

    @Query("select count(i) from IssuedBook i where i.student.id = :studentId and i.returned = false")
    long countOpenIssues(@Param("studentId") Long studentId);

    @Query("select count(i) from IssuedBook i " +
           "where i.student.id = :studentId and i.returned = false and i.dueDate < :today")
    long countOverdue(@Param("studentId") Long studentId,
                      @Param("today") LocalDateTime today);

    @Query("select count(i) from IssuedBook i " +
           "where i.student.id = :studentId and i.returned = false and i.dueDate between :today and :soon")
    long countDueSoon(@Param("studentId") Long studentId,
                      @Param("today") LocalDateTime today,
                      @Param("soon") LocalDateTime soon);

    boolean existsByStudentIdAndBookBookIdAndReturnedFalse(Long studentId, Long bookId);

    int countByStudentId(Long studentId);
    int countByStudentIdAndReturnedTrue(Long studentId);

    @Query("SELECT ib FROM IssuedBook ib WHERE ib.dueDate < :now AND ib.returned = false")
    List<IssuedBook> findByDueDateBeforeAndReturnedFalse(@Param("now") LocalDateTime now);
	
	
    //for total issue books in librarian dashboard
    @Query("SELECT COUNT(i) FROM IssuedBook i")
    long countIssuedBooks();
	
    @Query("SELECT COUNT(i) FROM IssuedBook i WHERE DATE(i.issueDate) = CURRENT_DATE")
    long countIssuedToday();

    @Query("SELECT COUNT(i) FROM IssuedBook i WHERE i.issueDate BETWEEN :start AND :end")
    long countIssuedBetween(@Param("start") LocalDateTime start,
                            @Param("end") LocalDateTime end);

	
	
	
	
 // Count books issued today show on librarian Dashboard 
    @Query("SELECT COUNT(b) FROM IssuedBook b WHERE b.issueDate BETWEEN :start AND :end")
    long countIssuedToday(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    //  Count books returned today show on librarian Dashboard
    @Query("SELECT COUNT(i) FROM IssuedBook i WHERE DATE(i.returnDate) = :today AND i.returned = true")
    long countReturnedToday(@Param("today") LocalDate today);
	
	
    
    
    //active loans
    long countByReturnedFalse();
    
    long countByStudentIdAndReturnedFalse(Long studentId);
    @Query("select count(i) from IssuedBook i " +
           "where i.student.id = :studentId and i.returned = false and i.dueDate < CURRENT_TIMESTAMP")
    long countOverdue(@Param("studentId") Long studentId);
    
	
    
    
    
    //activity Books Returned
    long countByReturnedTrue();
    
    
    //for deleting book parmanantly from Book db and issued db
    void deleteByBook(BooksEntity book);



}

