package com.enterprise.hr.repository;

import com.enterprise.hr.entity.AppUser;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Stateless
public class AuthRepository {

    @PersistenceContext(unitName = "HrPU")
    private EntityManager em;

    public AppUser findByUsernameAndPassword(String username, String password) {
        try {
            return em.createQuery(
                "SELECT u FROM AppUser u WHERE u.username = :user AND u.password = :pass", AppUser.class)
                .setParameter("user", username)
                .setParameter("pass", password)
                .getSingleResult();
        } catch (NoResultException e) {
            return null; // لو مفيش يوزر بالبيانات دي يرجع null
        }
    }
}