package com.example.webapp.service;

import com.example.webapp.model.ItemTracker;
import com.example.webapp.repository.ItemTrackerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;


@Service
public class ItemDelayAlertService {

    @Autowired
    private ItemTrackerRepository itemTrackerRepository;

    @Autowired
    private EmailService emailService;
	
	@Value("${alert.receiver.email}")
private String recipient;


    public void sendDelayAlerts() {

        List<ItemTracker> delayedItems = itemTrackerRepository.findDelayedItems();

        for (ItemTracker item : delayedItems) {

            long delayedDays = ChronoUnit.DAYS.between(item.getCurrentTargetDate(), LocalDate.now());

            String subject = "ALERT: Item Delayed - " + item.getItemName();
            String body = "Dear Team,\n\n" +
                    "The item **" + item.getItemName() + "** owned by **" + item.getItemOwner() + "** " +
                    "is delayed by **" + delayedDays + " days**.\n\n" +
                    "Target Date: " + item.getCurrentTargetDate() + "\n" +
                    "Please take necessary action.\n\n" +
                    "Regards,\nItem Tracker System";

            //String recipient = "your-email@company.com";  // <-- এখানে আপনার কোম্পানির ইমেইল দিন

            emailService.sendEmail(recipient, subject, body);
        }
    }
}
