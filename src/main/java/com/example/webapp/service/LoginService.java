package com.example.webapp.service;

import com.example.webapp.model.Employee;
import com.example.webapp.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginService {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Validate login using Employee ID and password.
     * @param empId Employee login ID
     * @param password Employee password
     * @return Employee object if valid, otherwise null
     */
    public Employee validateLogin(String empId, String password) {
        Employee user = employeeRepository.findByEmpId(empId);

        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    /**
     * Update employee password.
     * @param empId Employee login ID
     * @param newPassword New password to set
     */
	 
	 @Transactional
     public boolean createPassword(String empId, String newPassword) {
     Employee user = employeeRepository.findByEmpId(empId);

    if (user == null) {
        return false; // user not found
    }

    user.setPassword(newPassword);
    employeeRepository.save(user);
    return true;
}

	 
    @Transactional
    public void updatePassword(String empId, String newPassword) {
        Employee user = employeeRepository.findByEmpId(empId);
        if (user != null) {
            user.setPassword(newPassword);
            employeeRepository.save(user);
        }
    }
}
