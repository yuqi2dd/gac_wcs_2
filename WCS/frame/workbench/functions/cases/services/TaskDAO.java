package workbench.functions.cases.services;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.Session;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.core.ext.hibernate.EntityDao;

public class TaskDAO extends EntityDao
{
    static Log logger = LogFactory.getLog(TaskDAO.class);

  

    public List findByNamedQuery(String queryName, Object[] parameters)
    {
        long a = System.currentTimeMillis();
        List l = getHibernateTemplate().findByNamedQuery(queryName, parameters);
        logger.debug("[namedquery:" + queryName + "]Elapsed Time:"
                + (System.currentTimeMillis() - a));
        return l;
    }

    public int getMyTaskCount(final String userId, final String[] statusIds)
    {
        final String ql = "select count(*) from Task task where task.user.userID =(:userId) and task.statusID in (:statusIds) and task.hidden='N'";
        Integer count = (Integer) getHibernateTemplate().execute(
                new HibernateCallback()
                {

                    public Object doInHibernate(Session session)
                            throws HibernateException, SQLException
                    {
                        // TODO Auto-generated method stub
                        Query query = session.createQuery(ql);
                        query.setParameter("userId", userId);
                        query.setParameterList("statusIds", statusIds);
                        return query.iterate().next();
                    }
                });
        return count.intValue();
    }

    // Set the STATUS_ID field for a particular case to CLOSE if they are in
    // "active" state
    public void closeAllActiveTasks(String caseId)
    {
        // SQL sql =
        // SQL.begin().sql("update cm_task set status_id=? ",
        // CaseConstants.STATUS_ID_TASK_CLOSE)
        // .sql(", task_finished_date=? ", new
        // Timestamp(System.currentTimeMillis()))
        // .sql(" where case_id=? ", caseId)
        // .sql(" and status_id ").in(CaseConstants.ACTIVE_TASK_STATUS_LIST)
        // .end();
        // getJdbcTemplate().update(sql.getText(),sql.getParamsArray());

    }

    public List findTasksByUserAndPosition(final String userId,
            final String positionId, final boolean isPending)
    {return null;}

    public List findAllActiveTasks()
    {
        final String ql = "from Task task where task.statusID in (:statusIds)";
        return (List) getHibernateTemplate().execute(new HibernateCallback()
        {

            public Object doInHibernate(Session session)
                    throws HibernateException, SQLException
            {
                Query query = session.createQuery(ql);
                //query.setParameterList("statusIds",
                  //      CaseConstants.ACTIVE_TASK_STATUS_LIST);
                return query.list();
            }
        });
    }

    public List getTaskCounts(final String userId, final String positionId,
            final List taskTypes)
    {
        if (taskTypes == null || taskTypes.isEmpty())
        {
            return getHibernateTemplate().findByNamedQuery(
                    "findTaskCountByTaskTypeNoGroup", userId);
        }
        return (List) getHibernateTemplate().execute(new HibernateCallback()
        {

            public Object doInHibernate(Session session)
                    throws HibernateException, SQLException
            {
                Query query = session.getNamedQuery("findTaskCountByTaskType");
                query.setString("uid", userId);
                query.setString("pid", positionId);
                query.setParameterList("types", taskTypes);
                return query.list();
            }
        });
    }

    public List findOverDueActiveTasks(Timestamp timestamp)
    {
     //  SQL sql = SQL.begin().sql(" from Task task where task.statusID ").in(
              //  CaseConstants.ACTIVE_TASK_STATUS_LIST).sql(
               // " and task.dueDate <?", timestamp).end();
       // return this.findByHQL(sql.getText(), sql.getParamsArray());
        return null;

    }

}
