package com.enterprise.hr.config;

import com.enterprise.hr.entity.AppUser;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("/*")
public class AuthSessionFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI();
        HttpSession session = request.getSession(false);
        AppUser user = (session != null) ? (AppUser) session.getAttribute("LOGGED_USER") : null;

        boolean isLoginPage = path.endsWith("/login.html");
        boolean isAuthApi = path.contains("/api/auth/login");

        if (user != null) {
            String role = user.getRole();
            String homePage = getHomePageForRole(role);

            // 1. لو فتح الروت أو صفحة اللوجن وهو مسجل دخول، وديه لبوابته الخاصة
            if (isLoginPage || path.equals("/")) {
                response.sendRedirect(homePage);
                return;
            }

            // 2. منع الدخول على بوابات غير مصرح بها حسب الدور
            if (path.endsWith("/hr-admin.html") && !role.equals("SYSTEM_ADMIN") && !role.equals("HR_OFFICER") && !role.equals("PAYROLL_FINANCE")) {
                response.sendRedirect(homePage);
                return;
            }
            if (path.endsWith("/manager-portal.html") && !role.equals("LINE_MANAGER") && !role.equals("SYSTEM_ADMIN")) {
                response.sendRedirect(homePage);
                return;
            }

            chain.doFilter(req, res);
        } else {
            if (isLoginPage || isAuthApi) {
                chain.doFilter(req, res);
            } else if (path.startsWith("/api/")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                response.sendRedirect("/login.html");
            }
        }
    }

    private String getHomePageForRole(String role) {
        return switch (role) {
            case "SYSTEM_ADMIN", "HR_OFFICER", "PAYROLL_FINANCE" -> "/hr-admin.html";
            case "LINE_MANAGER" -> "/manager-portal.html";
            default -> "/employee-portal.html"; // EMPLOYEE
        };
    }
}