package com.enterprise.hr.service;

import com.enterprise.hr.entity.AuditLog;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class AuditService {

    @PersistenceContext(unitName = "HrPU")
    private EntityManager em;

    public void log(String entityName, Long entityId, String actionType, String performedBy, String details) {
        AuditLog log = new AuditLog();
        log.setEntityName(entityName);
        log.setEntityId(entityId != null ? entityId : 0L);
        log.setActionType(actionType);
        log.setPerformedBy(performedBy != null ? performedBy : "SYSTEM");
        log.setDetails(details);
        em.persist(log);
    }

    public List<AuditLog> getRecentLogs() {
        return em.createQuery("SELECT a FROM AuditLog a ORDER BY a.actionDate DESC", AuditLog.class)
                 .setMaxResults(50)
                 .getResultList();
    }
}