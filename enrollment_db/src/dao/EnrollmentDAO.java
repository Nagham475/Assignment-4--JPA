package dao;

import config.JPAUtil;
import models.Enrollment;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class EnrollmentDAO {

    public boolean isDuplicate(String studentId, String courseId) {
        EntityManager em = JPAUtil.getEMF().createEntityManager();
        try {
            TypedQuery<Long> q = em.createQuery(
                "SELECT COUNT(e) FROM Enrollment e " +
                "WHERE e.studentId = :sid AND e.courseId = :cid", Long.class);
            q.setParameter("sid", studentId);
            q.setParameter("cid", courseId);
            return q.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public boolean addEnrollment(Enrollment e) {
        EntityManager em = JPAUtil.getEMF().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(e);
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            ex.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public boolean updateEnrollment(Enrollment e) {
        EntityManager em = JPAUtil.getEMF().createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(e);
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            ex.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public boolean deleteEnrollment(int enrollmentId) {
        EntityManager em = JPAUtil.getEMF().createEntityManager();
        try {
            em.getTransaction().begin();
            Enrollment e = em.find(Enrollment.class, enrollmentId);
            if (e != null) em.remove(e);
            em.getTransaction().commit();
            return true;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            ex.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public List<Enrollment> getAllEnrollments() {
        EntityManager em = JPAUtil.getEMF().createEntityManager();
        try {
            return em.createQuery(
                "SELECT e FROM Enrollment e ORDER BY e.enrollmentId",
                Enrollment.class).getResultList();
        } finally {
            em.close();
        }
    }
}