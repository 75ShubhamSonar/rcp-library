package com.Rcp.Library.auth;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {"/studentDashboard/*", "/librarianDashboard/*"}) 
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        // 🚫 If no session or no user
        if (session == null || session.getAttribute("student") == null) {
            res.sendRedirect(req.getContextPath() + "/index.html?error=sessionExpired");
            return;
        }

        // 🚫 Prevent browser caching (stops back button after logout)
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0, private");
        res.setHeader("Vary", "*");
        chain.doFilter(request, response);
    }
}
