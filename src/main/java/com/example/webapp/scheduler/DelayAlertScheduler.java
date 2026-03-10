package com.example.webapp.scheduler;

import com.example.webapp.service.ItemDelayAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component

public class DelayAlertScheduler {

    @Autowired
    private ItemDelayAlertService alertService;

    // Runs every day at 9 AM
    @Scheduled(cron = "0 0 9 * * *")
	//@Scheduled(cron = "0 */5 * * * *")
    public void checkDelayedItems() {
        alertService.sendDelayAlerts();
    }
}
