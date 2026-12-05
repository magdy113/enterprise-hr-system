package com.enterprise.hr.rest;

import com.enterprise.hr.entity.PayrollRun;
import com.enterprise.hr.entity.Payslip;
import com.enterprise.hr.service.PayrollService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Path("/payroll")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PayrollResource {

    @Inject
    private PayrollService payrollService;

    private static final Set<String> PAYROLL_ROLES = Set.of("PAYROLL_FINANCE", "HR_OFFICER", "SYSTEM_ADMIN");

    @GET
    @Path("/runs")
    public Response getRuns(@HeaderParam("X-User-Role") String role) {
        if (role == null || !PAYROLL_ROLES.contains(role)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        return Response.ok(payrollService.getAllRuns()).build();
    }

    @GET
    @Path("/runs/{runId}/payslips")
    public Response getRunPayslips(@PathParam("runId") Long runId, @HeaderParam("X-User-Role") String role) {
        if (role == null || !PAYROLL_ROLES.contains(role)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        return Response.ok(payrollService.getPayslipsByRun(runId)).build();
    }

    @POST
    @Path("/generate")
    public Response generate(@HeaderParam("X-User-Role") String role,
                             @HeaderParam("X-Username") String username,
                             Map<String, String> body) {
        if (role == null || !PAYROLL_ROLES.contains(role)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        try {
            String payPeriod = body.get("payPeriod"); // مثال: "2026-12"
            PayrollRun run = payrollService.generatePayrollRun(payPeriod, username);
            return Response.status(Response.Status.CREATED).entity(run).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @POST
    @Path("/runs/{runId}/status")
    public Response updateStatus(@PathParam("runId") Long runId,
                                 @HeaderParam("X-User-Role") String role,
                                 @HeaderParam("X-Username") String username,
                                 Map<String, String> body) {
        String nextStatus = body.get("status"); // HR_REVIEWED, APPROVED, PAID
        // فصل المهام: الاعتماد المالي والدفع حصري لـ PAYROLL_FINANCE أو SYSTEM_ADMIN
        if (("APPROVED".equals(nextStatus) || "PAID".equals(nextStatus))
                && !"PAYROLL_FINANCE".equals(role) && !"SYSTEM_ADMIN".equals(role)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "Only Finance/Payroll can approve and release salaries."))
                    .build();
        }
        try {
            PayrollRun updated = payrollService.advanceWorkflow(runId, nextStatus, username);
            return Response.ok(updated).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/employee/{empId}/payslips")
    public List<Payslip> getEmployeePayslips(@PathParam("empId") Long empId) {
        return payrollService.getPublishedPayslipsForEmployee(empId);
    }
}