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
	@Query("SELECT COUNT(i) FROM IssuedBook i WHERE i.student.id = :studentId AND i.returned = false")
    long countOpenIssues(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(i) FROM IssuedBook i " +
           "WHERE i.student.id = :studentId AND i.returned = false AND i.dueDate < :today")
    long countOverdue(@Param("studentId") Long studentId,
                      @Param("today") LocalDateTime today);

    @Query("SELECT COUNT(i) FROM IssuedBook i " +
           "WHERE i.student.id = :studentId AND i.returned = false AND i.dueDate BETWEEN :today AND :soon")
    long countDueSoon(@Param("studentId") Long studentId,
                      @Param("today") LocalDateTime today,
                      @Param("soon") LocalDateTime soon);

    boolean existsByStudentIdAndBookBookIdAndReturnedFalse(Long studentId, Long bookId);

    int countByStudentId(Long studentId);

    int countByStudentIdAndReturnedTrue(Long studentId);

    List<IssuedBook> findByStudentIdAndReturnedFalse(Long studentId);

    @Query("SELECT COUNT(i) FROM IssuedBook i " +
           "WHERE i.student.id = :studentId AND i.returned = false AND i.dueDate < CURRENT_TIMESTAMP")
    long countOverdue(@Param("studentId") Long studentId);


    // --- Librarian dashboard queries ---

    @Query("SELECT COUNT(i) FROM IssuedBook i")
    long countIssuedBooks();

    // ✅ Portable way: between start and end of day
    @Query("SELECT COUNT(b) FROM IssuedBook b WHERE b.issueDate BETWEEN :start AND :end")
    long countIssuedToday(@Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(i) FROM IssuedBook i WHERE i.issueDate BETWEEN :start AND :end")
    long countIssuedBetween(@Param("start") LocalDateTime start,
                            @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(i) FROM IssuedBook i WHERE i.returnDate BETWEEN :start AND :end AND i.returned = true")
    long countReturnedToday(@Param("start") LocalDateTime start,
                            @Param("end") LocalDateTime end);

    long countByReturnedFalse();

    long countByReturnedTrue();


    // --- Other helpers ---

    @Query("SELECT ib FROM IssuedBook ib WHERE ib.dueDate < :now AND ib.returned = false")
    List<IssuedBook> findByDueDateBeforeAndReturnedFalse(@Param("now") LocalDateTime now);

    void deleteByBook(BooksEntity book);



}

