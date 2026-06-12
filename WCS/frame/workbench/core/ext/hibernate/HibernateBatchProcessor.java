package workbench.core.ext.hibernate;

import java.util.Iterator;

import org.hibernate.Session;

import workbench.exceptions.Debug;

public class HibernateBatchProcessor {
	Session session;
	int batchSize;
	Iterator it;
	boolean autoFlush = true;
	
	public HibernateBatchProcessor(Session session, Iterator it, int batchSize){
		Debug.check(batchSize > 0);
		this.session = session;
		this.it = it;
		this.batchSize = batchSize;
	}
	
	public void setAutoFlush(boolean autoFlush){
		this.autoFlush = autoFlush;
	}
	
	public Object execute(IEntityProcessor proc){
		int cnt = 0;
		boolean bContinue = true;
		while(it.hasNext() && bContinue){
			cnt ++;
			Object entity = it.next();
			bContinue = proc.process(entity,session);
			if(cnt % batchSize == 0){
				if(autoFlush)
					session.flush();
				session.clear();
			}
		}
		return proc.getResult();
	}
}
