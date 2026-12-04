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

        String contextPath = request.getContextPath(); // بيجيب "" لو على الروت أو "/hr-system"
        String path = request.getRequestURI();
        HttpSession session = request.getSession(false);
        AppUser user = (session != null) ? (AppUser) session.getAttribute("LOGGED_USER") : null;

        boolean isLoginPage = path.endsWith("/login.html");
        boolean isAuthApi = path.contains("/api/auth/"); // السماح بكل عمليات اللوجن واللوج أوت

        // 1. اسمح لـ API تسجيل الدخول يعدي دايماً من غير ما الفلتر يعترضه
        if (isAuthApi) {
            chain.doFilter(req, res);
            return;
        }

        if (user != null) {
            String role = user.getRole();
            String homePage = contextPath + getHomePageForRole(role);

            // لو مسجل دخول وحاول يفتح صفحة اللوجن أو الرابط الرئيسي، وديه لبوابته
            if (isLoginPage || path.equals(contextPath) || path.equals(contextPath + "/")) {
                response.sendRedirect(homePage);
                return;
            }

            // حماية الصفحات حسب الدور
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
            // مش مسجل دخول
            if (isLoginPage) {
                chain.doFilter(req, res);
            } else if (path.contains("/api/")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                response.sendRedirect(contextPath + "/login.html");
            }
        }
    }

    private String getHomePageForRole(String role) {
        return switch (role) {
            case "SYSTEM_ADMIN", "HR_OFFICER", "PAYROLL_FINANCE" -> "/hr-admin.html";
            case "LINE_MANAGER" -> "/manager-portal.html";
            default -> "/employee-portal.html";
        };
    }
}