package com.enterprise.hr.rest;

import com.enterprise.hr.entity.AttendanceLog;
import com.enterprise.hr.service.AttendanceService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/attendance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AttendanceResource {

    @Inject
    private AttendanceService attendanceService;

    @POST
    @Path("/check-in/{empId}")
    public Response checkIn(@PathParam("empId") Long empId) {
        try {
            AttendanceLog log = attendanceService.checkIn(empId);
            return Response.status(Response.Status.CREATED).entity(log).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @POST
    @Path("/check-out/{empId}")
    public Response checkOut(@PathParam("empId") Long empId) {
        try {
            AttendanceLog log = attendanceService.checkOut(empId);
            return Response.ok(log).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/employee/{empId}")
    public List<AttendanceLog> getHistory(@PathParam("empId") Long empId) {
        return attendanceService.getEmployeeAttendance(empId);
    }
}