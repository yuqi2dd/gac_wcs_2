package workbench.functions.workflow;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.core.ext.hibernate.HibernateTemplateEx;


public class WFIDGenerator{
	
	public final static int DEFAULT_CACHE_SIZE = 2000;
	
	private static LinkedList cacheList = new LinkedList();
	private static final String seqName="seq_os_wfentry";
//	private static final String SQL = "values nextval for seq_os_wfentry";
//	this.sql = "values nextval for " +  seqName;//for DB2
	private static final String SQL= "select " + seqName + ".nextval from dual";//for Oracle

	static final Logger logger = Logger.getLogger(WFIDGenerator.class);
	public static long generate() throws HibernateException {
		synchronized (cacheList) {
			if(cacheList == null || cacheList.size() == 0){
				init();
			}
			return ((Long) cacheList.removeFirst()).longValue();
		}
	}
	
	private static void init(){
		
		if(cacheList.size() > 0) return;
		
		try {
			HibernateTemplateEx.getInstance().executeWithSession(new HibernateCallback(){
				public Object doInHibernate(Session session) throws HibernateException, SQLException {
					
					Statement stm = null;
					ResultSet rs = null;
					
					try {

						cacheList.clear();
						
						Connection conn = session.connection();
						stm = conn.createStatement();
						rs = stm.executeQuery(SQL);
						rs.next();
						
						long id = (new Long(rs.getString(1))).longValue();
						
//						System.out.println("Generate Ids...WFENTRY..." + id);
						
						for(int i = 0;i < DEFAULT_CACHE_SIZE;i++){
							cacheList.addLast(new Long(id++));
						}

//						System.out.println("Generate Ids...done!");
					} catch (Exception e) {
						e.printStackTrace();
						throw new HibernateException(e);
					} finally {
						if(rs != null) rs.close();
						if(stm != null) stm.close();
					}
					return null;
				}
			});
		} catch (Exception e) {
			logger.fatal("Generate seq_os_wfentry Ids faild! " , e);
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}
	
	public static void toBeDel(String[] args) {
		long l = (new Long("1")).longValue();
		System.out.println(l++);
		System.out.println(l);
		
	}
	
}
