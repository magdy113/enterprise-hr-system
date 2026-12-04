package com.enterprise.hr.config;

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
        boolean isLoggedIn = (session != null && session.getAttribute("LOGGED_USER") != null);

        // المسارات المسموحة بدون تسجيل دخول (صفحة اللوجن و API تسجيل الدخول)
        boolean isLoginPage = path.endsWith("/login.html");
        boolean isAuthApi = path.contains("/api/auth/login");

        if (isLoggedIn) {
            // لو عامل لوجن وحاول يفتح صفحة اللوجن أو الروت، يروح للداشبورد
            if (isLoginPage || path.equals("/")) {
                response.sendRedirect("/dashboard.html");
                return;
            }
            // لو طالب أي صفحة أو API تاني، يعدي عادي والسيشن تتجدد 20 دقيقة
            chain.doFilter(req, res);
        } else {
            // لو مش عامل لوجن أو الـ 20 دقيقة خلصت
            if (isLoginPage || isAuthApi) {
                chain.doFilter(req, res);
            } else if (path.startsWith("/api/")) {
                // لو طلب API من غير سيشن يرجع 401
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                // أي رابط تاني في المتصفح يوديه على login.html فوراً
                response.sendRedirect("/login.html");
            }
        }
    }
}