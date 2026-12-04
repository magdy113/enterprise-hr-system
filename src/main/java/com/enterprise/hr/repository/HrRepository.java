package com.enterprise.hr.repository;

import com.enterprise.hr.entity.Department;
import com.enterprise.hr.entity.Employee;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class HrRepository {

    @PersistenceContext(unitName = "HrPU")
    private EntityManager em;

    public List<Department> findAllDepartments() {
        return em.createQuery("SELECT d FROM Department d ORDER BY d.id", Department.class).getResultList();
    }
 public Department findDepartmentById(Long id) {
        return em.find(Department.class, id);
    }
    public Employee findEmployeeById(Long id) {
        return em.find(Employee.class, id);
    }

    public List<Employee> findAllEmployees() {
        return em.createQuery("SELECT e FROM Employee e ORDER BY e.id DESC", Employee.class).getResultList();
    }

    public Employee saveEmployee(Employee emp) {
        em.persist(emp);
        return emp;
    }

    public boolean deleteEmployee(Long id) {
        Employee emp = em.find(Employee.class, id);
        if (emp != null) {
            em.remove(emp);
            return true;
        }
        return false;
    }
}