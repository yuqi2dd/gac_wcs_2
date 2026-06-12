/*
 * Created on Apr 23, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.core.ext.hibernate;

import org.hibernate.HibernateException;
import org.hibernate.Session;

/**
 * @author Ivan Yang
 *
 */
public interface HibernateRunnable {
	
	public Object doInHibernate(Session session) throws HibernateException;
	
}

