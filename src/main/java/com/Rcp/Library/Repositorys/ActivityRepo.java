package com.Rcp.Library.Repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Rcp.Library.Entitys.ActivityEntity;

public interface ActivityRepo extends JpaRepository<ActivityEntity, Long> {
    
    List<ActivityEntity> findTop10ByOrderByTimestampDesc();
}
