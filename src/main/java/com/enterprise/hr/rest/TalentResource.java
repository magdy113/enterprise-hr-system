package com.enterprise.hr.rest;

import com.enterprise.hr.entity.*;
import com.enterprise.hr.service.TalentLifecycleService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Path("/talent")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TalentResource {

    @Inject
    private TalentLifecycleService talentService;

    // Recruitment & Onboarding
    @GET @Path("/requisitions")
    public List<JobRequisition> getRequisitions() { return talentService.getAllRequisitions(); }

    @POST @Path("/requisitions")
    public Response createRequisition(Map<String, Object> body) {
        JobRequisition req = talentService.createRequisition(
                body.get("jobTitle").toString(),
                Long.valueOf(body.get("deptId").toString()),
                Long.valueOf(body.get("requesterEmpId").toString()),
                new BigDecimal(body.get("proposedSalary").toString()));
        return Response.status(Response.Status.CREATED).entity(req).build();
    }

    @GET @Path("/candidates")
    public List<Candidate> getCandidates() { return talentService.getAllCandidates(); }

    @POST @Path("/candidates")
    public Response addCandidate(Map<String, Object> body) {
        Candidate c = talentService.addCandidate(
                Long.valueOf(body.get("reqId").toString()),
                body.get("fullName").toString(),
                body.get("email").toString());
        return Response.status(Response.Status.CREATED).entity(c).build();
    }

    @POST @Path("/candidates/{candId}/hire")
    public Response hireCandidate(@PathParam("candId") Long candId, @HeaderParam("X-Username") String username) {
        try {
            return Response.ok(talentService.hireCandidate(candId, username)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }

    // Performance
    @GET @Path("/goals/employee/{empId}")
    public List<PerformanceGoal> getEmpGoals(@PathParam("empId") Long empId) { return talentService.getEmployeeGoals(empId); }

    @GET @Path("/goals/manager/{managerId}")
    public List<PerformanceGoal> getMgrGoals(@PathParam("managerId") Long managerId) { return talentService.getManagerGoals(managerId); }

    @POST @Path("/goals")
    public Response assignGoal(Map<String, Object> body) {
        PerformanceGoal g = talentService.assignGoal(
                Long.valueOf(body.get("empId").toString()),
                Long.valueOf(body.get("managerId").toString()),
                body.get("reviewCycle").toString(),
                body.get("goalTitle").toString());
        return Response.status(Response.Status.CREATED).entity(g).build();
    }

    @POST @Path("/goals/{goalId}/self-review")
    public Response selfReview(@PathParam("goalId") Long goalId, Map<String, String> body) {
        return Response.ok(talentService.submitSelfReview(goalId, body.get("selfReview"))).build();
    }

    @POST @Path("/goals/{goalId}/rate")
    public Response rateGoal(@PathParam("goalId") Long goalId, Map<String, Object> body) {
        return Response.ok(talentService.rateGoal(goalId, new BigDecimal(body.get("rating").toString()))).build();
    }

    // Offboarding
    @GET @Path("/offboarding")
    public List<OffboardingRequest> getOffboardings() { return talentService.getAllOffboardings(); }

    @POST @Path("/offboarding")
    public Response submitExit(Map<String, Object> body) {
        OffboardingRequest o = talentService.submitResignation(
                Long.valueOf(body.get("empId").toString()),
                body.get("reason").toString(),
                LocalDate.parse(body.get("lastWorkingDay").toString()));
        return Response.status(Response.Status.CREATED).entity(o).build();
    }

    @POST @Path("/offboarding/{exitId}/complete")
    public Response completeExit(@PathParam("exitId") Long exitId, @HeaderParam("X-Username") String username) {
        return Response.ok(talentService.completeOffboarding(exitId, username)).build();
    }
}