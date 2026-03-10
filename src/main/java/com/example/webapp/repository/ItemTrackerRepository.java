package com.example.webapp.repository;

import com.example.webapp.model.ItemTracker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.repository.query.Param;


@Repository
public interface ItemTrackerRepository extends JpaRepository<ItemTracker, Long> {
	
	     @Query(value = "SELECT * FROM item_tracker WHERE current_target_date < CURDATE()", nativeQuery = true)

    List<ItemTracker> findDelayedItems();

}
