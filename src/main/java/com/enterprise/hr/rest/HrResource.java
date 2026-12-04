package com.enterprise.hr.rest;

import com.enterprise.hr.entity.ApprovalRequest;
import com.enterprise.hr.entity.AuditLog;
import com.enterprise.hr.entity.Department;
import com.enterprise.hr.entity.Employee;
import com.enterprise.hr.repository.HrRepository;
import com.enterprise.hr.service.ApprovalService;
import com.enterprise.hr.service.AuditService;
import com.enterprise.hr.service.LeaveService;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Path("/hr")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HrResource {

    @Inject
    private HrRepository repository;

    @Inject
    private AuditService auditService;

    @Inject
    private ApprovalService approvalService;

    private static final Set<String> SALARY_AUTHORIZED_ROLES = Set.of("PAYROLL_FINANCE", "HR_OFFICER", "SYSTEM_ADMIN");

    @GET
    @Path("/health")
    public Response healthCheck() {
        return Response.ok(Map.of("status", "UP", "system", "Enterprise HR System - Phase 1 Complete")).build();
    }

    @GET
    @Path("/departments")
    public List<Department> getDepartments() {
        return repository.findAllDepartments();
    }

    @GET
    @Path("/employees")
    public List<Employee> getEmployees(@HeaderParam("X-User-Role") String role,
                                       @HeaderParam("X-Username") String username) {
        List<Employee> employees = repository.findAllEmployees();
        boolean canViewSalary = role != null && SALARY_AUTHORIZED_ROLES.contains(role);

        if (canViewSalary) {
            auditService.log("EMPLOYEE", 0L, "VIEW_SENSITIVE", username, "Viewed employee list including salaries");
        } else {
            // إخفاء المرتبات والحسابات البنكية عن الأدوار غير المصرح لها
            for (Employee e : employees) {
                e.setSalary(null);
                e.setBankAccount(null);
            }
        }
        return employees;
    }

    @POST
    @Path("/employees")
    public Response createEmployee(@HeaderParam("X-User-Role") String role,
                                   @HeaderParam("X-Username") String username,
                                   Map<String, Object> payload) {
        if (!"HR_OFFICER".equals(role) && !"SYSTEM_ADMIN".equals(role)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "Only HR Officers or System Admins can create employee records"))
                    .build();
        }
        try {
            Employee emp = new Employee();
            emp.setFullName(payload.get("fullName").toString());
            emp.setEmail(payload.get("email").toString());
            emp.setJobTitle(payload.get("jobTitle").toString());
            emp.setSalary(new BigDecimal(payload.get("salary").toString()));
            if (payload.get("bankAccount") != null) emp.setBankAccount(payload.get("bankAccount").toString());
            if (payload.get("nationalId") != null) emp.setNationalId(payload.get("nationalId").toString());

            if (payload.get("deptId") != null) {
                Long deptId = Long.valueOf(payload.get("deptId").toString());
                emp.setDepartment(repository.findDepartmentById(deptId));
            }

            Employee saved = repository.saveEmployee(emp);
            auditService.log("EMPLOYEE", saved.getId(), "CREATE", username, "Created employee: " + saved.getFullName());
            return Response.status(Response.Status.CREATED).entity(saved).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @DELETE
    @Path("/employees/{id}")
    public Response deleteEmployee(@PathParam("id") Long id,
                                   @HeaderParam("X-User-Role") String role,
                                   @HeaderParam("X-Username") String username) {
        if (!"SYSTEM_ADMIN".equals(role) && !"HR_OFFICER".equals(role)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        boolean deleted = repository.deleteEmployee(id);
        if (deleted) {
            auditService.log("EMPLOYEE", id, "DELETE", username, "Deleted employee ID " + id);
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    // --- Endpoints الخاصة بمحرك الموافقات وسجل المراقبة ---

    @GET
    @Path("/audit-logs")
    public Response getAuditLogs(@HeaderParam("X-User-Role") String role) {
        if (!"SYSTEM_ADMIN".equals(role) && !"HR_OFFICER".equals(role)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        List<AuditLog> logs = auditService.getRecentLogs();
        return Response.ok(logs).build();
    }
    

    @GET
    @Path("/approvals/pending/{empId}")
    public List<ApprovalRequest> getPendingApprovals(@PathParam("empId") Long empId) {
        return approvalService.getPendingForApprover(empId);
    }

    
    @GET
    @Path("/employees/{id}")
    public Response getEmployeeById(@PathParam("id") Long id,
                                    @HeaderParam("X-Username") String username) {
        Employee emp = repository.findEmployeeById(id); // تأكد من وجود findEmployeeById في HrRepository
        if (emp == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        auditService.log("EMPLOYEE", id, "VIEW_PROFILE", username, "Viewed personal profile");
        return Response.ok(emp).build();
    }
    @Inject
    private LeaveService leaveService;

    @POST
    @Path("/approvals/{requestId}/decide")
    public Response decideApproval(@PathParam("requestId") Long requestId, Map<String, Object> body) {
        try {
            Long actingEmpId = Long.valueOf(body.get("actingEmpId").toString());
            String decision = body.get("decision").toString(); // APPROVED, REJECTED, RETURNED
            String comment = body.getOrDefault("comment", "").toString();

            ApprovalRequest updated = approvalService.decide(requestId, actingEmpId, decision, comment);

            // لو الطلب إجازة، حدث حالة الإجازة واخصم الرصيد عند الموافقة
            if ("LEAVE".equals(updated.getRequestType()) && ("APPROVED".equals(decision) || "REJECTED".equals(decision))) {
                leaveService.finalizeLeaveDecision(updated.getReferenceId(), decision);
            }

            return Response.ok(updated).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }
}
