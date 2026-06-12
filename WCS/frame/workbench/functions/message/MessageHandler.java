package workbench.functions.message;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.entities.constants.CaseConstants;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.OperationExecutionException;

public class MessageHandler extends EntityDao {

	public List findForUserList(final User user) {
		SQL sql = SQL.begin().sql(
				"from MessageReceiver msgReceiver where msgReceiver.receiver.userId=?",user.getUserId())
				.sql(" order by id desc")
				.end();

		return this.getHibernateTemplateEx().findByHQL(sql);
	}

	public List findUnexpiredSystemByUser(String userId) {
		SQL sql = SQL
				.begin()
				.sql(
						"from Message message where message.sender='SYSTEM' and message.expired = 'N'and message.consumer = ?",
						userId).sql(
						" order by message.msgRead, message.createTime desc")
				.end();

		return this.getHibernateTemplateEx().findByHQL(sql);
	}

	public List findAllUnread() {
		// String ql = "from Message message where message.read = '"
		// + Message.READ_NO + "' order by message.createTime desc";
		SQL sql = SQL.begin().sql(
				"from MessageReceiver messageReceiver where messageReceiver.msgRead = ?",
				CaseConstants.READ_NO).end();
		return this.getHibernateTemplateEx().findByHQL(sql);
	}

	public List findUnexpiredAll() {
		return null;
	}

	public Collection findForUser(User user) {
		return findForUserList(user);
		/**
		List list = findForUserList(user);
		Map result = new HashMap();
		for (Iterator it = list.iterator(); it.hasNext();) {
			Message m = (Message) it.next();
			result.put(m.getContentId(), m);
		}
		return result.values();
		
		*/
	}

	public void updateExpiredMessages() {

	}

	public List findUnreadSystemByUser(String userId)
			throws OperationExecutionException {
		SQL sql = SQL
				.begin()
				.sql(
						"from Message message where message.sender='SYSTEM' and message.msgRead = 'N' and message.consumer = ?",
						userId).sql(" order by message.createTime desc").end();
		return this.getHibernateTemplateEx().findByHQL(sql);
	}

	public List findNewNotice(int days) {
		Timestamp start = new Timestamp(System.currentTimeMillis() - days * 24L
				* 3600 * 1000L);

		SQL sql = SQL.begin().sql(
				"from Notice notice where notice.createTime>? ", start).sql(
				" order by notice.createTime desc").end();
		return this.getHibernateTemplateEx().findByHQL(sql);
	}
	


}
