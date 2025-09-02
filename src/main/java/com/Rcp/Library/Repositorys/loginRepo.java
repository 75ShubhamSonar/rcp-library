package com.Rcp.Library.Repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.Rcp.Library.Entitys.loginEntity;
@Repository
public interface loginRepo extends JpaRepository<loginEntity,Long>{

	loginEntity findByEmail(String email);
	
	List<loginEntity> findByRole(String role);
	
	@Query("SELECT r.password FROM loginEntity r WHERE r.role = 'admin'")
    String findAdminPassword();
	
}
