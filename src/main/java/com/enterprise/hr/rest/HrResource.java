package com.enterprise.hr.rest;

import com.enterprise.hr.entity.Department;
import com.enterprise.hr.entity.Employee;
import com.enterprise.hr.repository.HrRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Path("/hr")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HrResource {

    @Inject
    private HrRepository repository;

    @GET
    @Path("/health")
    public Response healthCheck() {
        return Response.ok(Map.of("status", "UP", "system", "Enterprise HR System v1.0")).build();
    }

    @GET
    @Path("/departments")
    public List<Department> getDepartments() {
        return repository.findAllDepartments();
    }

    @GET
    @Path("/employees")
    public List<Employee> getEmployees() {
        return repository.findAllEmployees();
    }

    @POST
    @Path("/employees")
    public Response createEmployee(Map<String, Object> payload) {
        try {
            Employee emp = new Employee();
            emp.setFullName(payload.get("fullName").toString());
            emp.setEmail(payload.get("email").toString());
            emp.setJobTitle(payload.get("jobTitle").toString());
            emp.setSalary(new BigDecimal(payload.get("salary").toString()));

            if (payload.get("deptId") != null) {
                Long deptId = Long.valueOf(payload.get("deptId").toString());
                Department dept = repository.findDepartmentById(deptId);
                emp.setDepartment(dept);
            }

            Employee saved = repository.saveEmployee(emp);
            return Response.status(Response.Status.CREATED).entity(saved).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    @DELETE
    @Path("/employees/{id}")
    public Response deleteEmployee(@PathParam("id") Long id) {
        boolean deleted = repository.deleteEmployee(id);
        if (deleted) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}