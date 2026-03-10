package com.example.webapp.repository;

import com.example.webapp.model.ItemTrackerHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemTrackerHistoryRepository extends JpaRepository<ItemTrackerHistory, Long> {
}
