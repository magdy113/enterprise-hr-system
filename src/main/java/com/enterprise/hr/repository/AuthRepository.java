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

    public AppUser findActiveUser(String username, String password) {
        try {
            return em.createQuery(
                "SELECT u FROM AppUser u WHERE u.username = :user AND u.password = :pass AND u.isActive = 1", AppUser.class)
                .setParameter("user", username)
                .setParameter("pass", password)
                .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}