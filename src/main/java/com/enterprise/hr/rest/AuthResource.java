package com.enterprise.hr.rest;

import com.enterprise.hr.entity.AppUser;
import com.enterprise.hr.repository.AuthRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    private AuthRepository authRepository;

    @POST
    @Path("/login")
    public Response login(Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        if (username == null || password == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", "Username and password are required"))
                    .build();
        }

        AppUser user = authRepository.findByUsernameAndPassword(username, password);

        if (user != null) {
            // بيانات صحيحة: نرجع كود 200 مع بيانات المستخدم
            return Response.ok(Map.of(
                "status", "SUCCESS",
                "fullName", user.getFullName(),
                "role", user.getRole()
            )).build();
        } else {
            // بيانات خطأ: نرجع كود 401 Unauthorized
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("message", "Invalid username or password"))
                    .build();
        }
    }
}