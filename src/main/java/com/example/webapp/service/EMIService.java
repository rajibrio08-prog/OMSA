package com.example.webapp.service;

import com.example.webapp.model.EMI;
import com.example.webapp.repository.EMIRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class EMIService {

    @Autowired
    private EMIRepository emiRepository;

    public List<EMI> listAll() {
        return emiRepository.findAll();
    }

    public EMI save(EMI emi) {
        return emiRepository.save(emi);
    }

    public Optional<EMI> findById(Long id) {
        return emiRepository.findById(id);
    }

    public void deleteById(Long id) {
        emiRepository.deleteById(id);
    }

    /**
     * Mark EMI as paid: set last paid date, method and status.
     * You can extend this to record payment history in a separate table.
     */
public EMI payEmi(Long id, String paymentMethod) {

    EMI emi = emiRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Not found"));

    // 1) Last EMI info update
    emi.setLastEmiPaidDate(LocalDate.now());
    emi.setLastEmiStatus("PAID");
    emi.setLastEmiPaymentMethod(paymentMethod);

    // 2) Calculate NEXT EMI DATE (current + 1 month)
    LocalDate currentDate = emi.getCurrentEmiDate();
    if (currentDate == null) {
        currentDate = LocalDate.now();  // fallback
    }

    LocalDate nextDate = currentDate.plusMonths(1);

    // 3) Validate against EMI END DATE (if set)
    LocalDate endDate = emi.getEmiEndDate();

    if (endDate != null) {

        // যদি nextDate endDate এর পর বা সমান হয় তাহলে EMI শেষ
        if (!nextDate.isBefore(endDate)) {
            emi.setCurrentEmiDate(endDate);
            emi.setCurrentStatus("COMPLETED");
            emi.setColor("GREEN");
        } else {
            emi.setCurrentEmiDate(nextDate);
            emi.setCurrentStatus("Pending");
            emi.setColor("GREEN");
        }

    } else {
        // যদি EMI end date না থাকে।
        emi.setCurrentEmiDate(nextDate);
        emi.setCurrentStatus("Pending");
        emi.setColor("GREEN");
    }

    return emiRepository.save(emi);
}


}
