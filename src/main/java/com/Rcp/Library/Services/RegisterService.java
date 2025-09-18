package com.Rcp.Library.Services;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Rcp.Library.Entitys.RegisterEntity;
import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Repositorys.RegisterRepo;
import com.Rcp.Library.Repositorys.loginRepo;


@Service
public class RegisterService {

    @Autowired
    private RegisterRepo Registerrepo;

  @Autowired
  private loginRepo loginrepo;

    public String registerUser(RegisterEntity registerEntity) {
        // Confirm password match
        if (!registerEntity.getPassword().equals(registerEntity.getConfirmPassword())) {
            return "Password and Confirm Password do not match.";
        }
        
       
              //set date in Register Dastabase
             
        // Role logic
        if ("librarian".equalsIgnoreCase(registerEntity.getRole())) {
        	
        	 //String adminPassword = loginrepo.findAdminPassword();
        	   String adminPassword="rcplibrary@12345";
            if (! adminPassword.equals(registerEntity.getAdminPassword())) {
                return "Invalid Admin Password for librarian registration.";
            }

            
            // Save login
            loginEntity login = new loginEntity();
            login.setEmail(registerEntity.getEmail());
            login.setPassword(registerEntity.getPassword());
            login.setName(registerEntity.getName());
            login.setRole("librarian");
            loginrepo.save(login);
        }

        if ("student".equalsIgnoreCase(registerEntity.getRole())) {
            // Save full registration data
        	registerEntity.setDate(LocalDate.now());
        	
        	Registerrepo.save(registerEntity);

            // Save login
            loginEntity login = new loginEntity();
            login.setEmail(registerEntity.getEmail());
            login.setPassword(registerEntity.getPassword());
            login.setRole("student");
            login.setName(registerEntity.getName());
            login.setDate(LocalDate.now());
            loginrepo.save(login);
        }

        return "Success";
    }
}
