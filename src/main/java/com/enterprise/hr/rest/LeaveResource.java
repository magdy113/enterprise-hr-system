package com.enterprise.hr.rest;

import com.enterprise.hr.entity.LeaveBalance;
import com.enterprise.hr.entity.LeaveRequest;
import com.enterprise.hr.service.LeaveService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Path("/leaves")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LeaveResource {

    @Inject
    private LeaveService leaveService;

    @GET
    @Path("/balance/{empId}")
    public LeaveBalance getBalance(@PathParam("empId") Long empId) {
        return leaveService.getBalance(empId);
    }

    @GET
    @Path("/employee/{empId}")
    public List<LeaveRequest> getMyLeaves(@PathParam("empId") Long empId) {
        return leaveService.getEmployeeLeaves(empId);
    }

    @POST
    @Path("/request")
    public Response requestLeave(Map<String, Object> payload) {
        try {
            Long empId = Long.valueOf(payload.get("empId").toString());
            String leaveType = payload.get("leaveType").toString();
            LocalDate startDate = LocalDate.parse(payload.get("startDate").toString());
            LocalDate endDate = LocalDate.parse(payload.get("endDate").toString());
            String reason = payload.getOrDefault("reason", "").toString();

            LeaveRequest created = leaveService.submitLeave(empId, leaveType, startDate, endDate, reason);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }
}