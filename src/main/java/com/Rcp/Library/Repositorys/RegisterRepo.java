package com.Rcp.Library.Repositorys;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.Rcp.Library.Entitys.RegisterEntity;

public interface RegisterRepo extends JpaRepository<RegisterEntity,Long>{
	long countByDateAfter(LocalDate date);

	void getById(int i);

	
	
	/*@Query("SELECT r.Password FROM RegisterEntity r WHERE r.role = 'admin'")
    String findAdminPassword();*/
}