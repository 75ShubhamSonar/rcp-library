/*package com.Rcp.Library.Services;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Repositorys.loginRepo;


import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
@Service
public class loginService {
	@Autowired
	public loginRepo loginrepo;
	                                                                                         //,HttpSession session
	public String login(String email, String password, String role, HttpServletResponse response,HttpSession session) {
		 
        loginEntity user = loginrepo.findByEmail(email);
       
        try {
            if (user != null && user.getPassword().equals(password)) {
                // match role too
                if (!user.getRole().equalsIgnoreCase(role)) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid role selected.");
                    
                }
                
                session.setAttribute("email", user.getEmail());
               
                if ("student".equalsIgnoreCase(role)) {
                  //  response.sendRedirect("studentDashboard/index");
                	try {
            			response.sendRedirect("studentDashboard/index");
            			}catch(IOException e) {
            				e.printStackTrace();
            			}
                } else if ("librarian".equalsIgnoreCase(role)) {
                	
                    //response.sendRedirect("librarianDashboard/index");
                    try {
            			response.sendRedirect("librarianDashboard/index");
            			}catch(IOException e) {
            				e.printStackTrace();
            			}
                } else {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown role.");
                }
                
            } else {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid email or password.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "";
    }
    
    public loginEntity getUserByEmail(String email) {
        return loginrepo.findByEmail(email);
    }

	
	
	
}

*/
package com.Rcp.Library.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Rcp.Library.Entitys.loginEntity;
import com.Rcp.Library.Repositorys.loginRepo;

@Service
public class loginService {

    @Autowired
    private loginRepo loginRepo;

    // Only returns user by email for now
    public loginEntity getUserByEmail(String email) {
        return loginRepo.findByEmail(email);
    }
}

