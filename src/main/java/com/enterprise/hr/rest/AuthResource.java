package com.enterprise.hr.rest;

import com.enterprise.hr.entity.AppUser;
import com.enterprise.hr.repository.AuthRepository;
import com.enterprise.hr.service.AuditService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    private AuthRepository authRepository;

    @Inject
    private AuditService auditService;

    @POST
    @Path("/login")
    public Response login(Map<String, String> credentials, @Context HttpServletRequest request) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        if (username == null || password == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", "Username and password are required"))
                    .build();
        }

        AppUser user = authRepository.findActiveUser(username, password);

        if (user != null) {
            // إنشاء جلسة حقيقية على السيرفر مدتها 20 دقيقة (1200 ثانية)
            HttpSession session = request.getSession(true);
            session.setMaxInactiveInterval(20 * 60);
            session.setAttribute("LOGGED_USER", user);

            auditService.log("APP_USER", user.getId(), "LOGIN_SUCCESS", user.getUsername(), "Session started (20 mins)");
            return Response.ok(Map.of(
                "status", "SUCCESS",
                "username", user.getUsername(),
                "fullName", user.getFullName(),
                "role", user.getRole(),
                "empId", user.getEmpId() != null ? user.getEmpId() : 0
            )).build();
        } else {
            auditService.log("APP_USER", 0L, "LOGIN_FAILED", username, "Failed login attempt");
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("message", "Invalid credentials or account disabled"))
                    .build();
        }
    }

    @POST
    @Path("/logout")
    public Response logout(@Context HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Response.ok(Map.of("status", "LOGGED_OUT")).build();
    }
}