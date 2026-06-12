package workbench.apps.cc.functions.conversion.one;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.util.Assert;

import workbench.app.cc.entities.generated.CvTaskLog;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;

public class ConvTaskHandler {

	public static String RESET = "RESET";
	public static String FLUSH = "FLUSH";
	public static String UPDATE = "UPDATE";

	private static ConvTaskHandler _instance;

	public static ConvTaskHandler getInstance() {
		if (_instance == null) {
			_instance = new ConvTaskHandler();
		}
		return _instance;
	}

	private ConvTaskHandler() {
		this.counter = new HashMap<String, Integer>();
	}

	private HashMap<String, Integer> counter;

	private String currentCacheKey;

	public synchronized void handle(String type, String cacheKey, String msg) {
		if (RESET.equals(type))
			this.resetCounter(cacheKey, msg);
		else if (FLUSH.equals(type))
			this.flushCounter(cacheKey);
		else if (UPDATE.equals(type))
			this.addRecord(msg);
		else
			throw new RuntimeException("操作类型错误");
	}

	private void resetCounter(String cacheKey, String msg) {
		this.currentCacheKey = cacheKey;
		this.counter.clear();
	}

	private void flushCounter(String cacheKey) {
		Assert.isTrue(cacheKey.equals(this.currentCacheKey));
		List<String> keyList = new ArrayList<String>(this.counter.keySet());
		List<CvTaskLog> taskLogList = new ArrayList<CvTaskLog>();
		for (Iterator<String> iter = keyList.iterator(); iter.hasNext();) {
			String key = (String) iter.next();
			int num = this.counter.get(key).intValue();
			String message = key + (num == 1 ? "" : " 数量" + num);
			taskLogList.add(new CvTaskLog(cacheKey, message));
			this.batchSave(taskLogList, 2000);
		}
		this.batchSave(taskLogList, 1);
		this.counter.clear();
		this.currentCacheKey = null;
	}

	private void addRecord(String msg) {
		if (this.currentCacheKey == null) return;
		if (msg.length() > 160) msg = msg.substring(0, 160);
		Integer cache = this.counter.get(msg);
		int value = (cache == null ? 1 : cache.intValue() + 1);
		this.counter.put(msg, new Integer(value));
	}

	private void batchSave(final List<CvTaskLog> list, int submitSize) {
		if (list.size() < submitSize)
			return;
		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				for (Iterator<CvTaskLog> iter = list.iterator(); iter.hasNext();) {
					CvTaskLog cvTaskLog = (CvTaskLog) iter.next();
					EntityManager.getInstance().save(cvTaskLog);
				}
				return null;
			}

		};
		HibernateTemplateEx.getInstance().runInTransaction(callback);
	}

	private boolean convTaskLocked;

	public boolean isConvTaskLocked() {
		return convTaskLocked;
	}

	public synchronized void setConvTaskLocked(boolean convTaskLocked) {
		this.convTaskLocked = convTaskLocked;
	}

}
