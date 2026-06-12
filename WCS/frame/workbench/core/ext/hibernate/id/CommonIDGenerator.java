package workbench.core.ext.hibernate.id;

import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.MappingException;
import org.hibernate.Session;
import org.hibernate.dialect.Dialect;
import org.hibernate.engine.SessionImplementor;
import org.hibernate.id.Configurable;
import org.hibernate.id.IdentifierGenerator;
import org.hibernate.type.StringType;
import org.hibernate.type.IntegerType;
import org.hibernate.type.Type;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.core.ext.hibernate.HibernateTemplateEx;


public class CommonIDGenerator implements IdentifierGenerator, Configurable {
	
	public final static int DEFAULT_CACHE_SIZE = 1000;

	static final Logger logger = Logger.getLogger(CommonIDGenerator.class);
	
	private Type type;
	private String seqName = null;
	private LinkedList cacheList = new LinkedList();
	private String sql = null;
	
	public Serializable generate(SessionImplementor session, Object object) throws HibernateException {
		synchronized (cacheList) {
			if(cacheList == null || cacheList.size() == 0){
				generate();
			}
			return (Serializable) cacheList.removeFirst();
		}
	}

	public void configure(Type type, Properties params, Dialect d) throws MappingException {
		this.type = type;
		this.seqName = params.getProperty("seqName").trim();
//		this.sql = "values nextval for " +  seqName;//for DB2
		this.sql = "select " + seqName + ".nextval from dual";//for Oracle
	}
	
	private void generate(){
		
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
						rs = stm.executeQuery(sql);
						rs.next();
						
						BigInteger id = new BigInteger(rs.getString(1));
						
						
						for(int i = 0;i < DEFAULT_CACHE_SIZE;i++){
							if(type instanceof StringType)
								cacheList.addLast(id.toString());
							else if(type instanceof IntegerType)
								cacheList.addLast(new Integer(id.toString()));
							id = id.add(BigInteger.ONE);
						}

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
			logger.fatal("Generate Ids faild! " + seqName, e);
			throw new RuntimeException(e);
		}
	}
	
}
