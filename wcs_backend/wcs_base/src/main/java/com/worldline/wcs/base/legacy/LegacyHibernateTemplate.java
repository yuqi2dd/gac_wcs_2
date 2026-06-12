package com.worldline.wcs.base.legacy;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.transaction.annotation.Transactional;

public class LegacyHibernateTemplate {

    private final SessionFactory sessionFactory;

    public LegacyHibernateTemplate(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public static LegacyHibernateTemplate getInstance() {
        return LegacyApplicationContextHolder.getBean(LegacyHibernateTemplate.class);
    }

    @Transactional
    public void save(Object entity) {
        currentSession().persist(entity);
    }

    @Transactional(readOnly = true)
    public <T> T get(Class<T> entityClass, Object id) {
        return currentSession().get(entityClass, id);
    }

    @Transactional(readOnly = true)
    public <T> List<T> findByHql(String hql, Class<T> resultClass, Object... params) {
        var query = currentSession().createQuery(hql, resultClass);
        for (int i = 0; i < params.length; i++) {
            query.setParameter(i + 1, params[i]);
        }
        return query.getResultList();
    }

    public void flush() {
        currentSession().flush();
    }

    public Session currentSession() {
        return sessionFactory.getCurrentSession();
    }
}
