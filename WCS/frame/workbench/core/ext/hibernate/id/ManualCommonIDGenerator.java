package workbench.core.ext.hibernate.id;


import java.math.BigInteger;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.LinkedList;


import org.hibernate.HibernateException;
import org.hibernate.MappingException;
import org.hibernate.Session;
import org.hibernate.type.IntegerType;
import org.hibernate.type.StringType;
import org.hibernate.type.Type;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.core.ext.hibernate.HibernateTemplateEx;



public class ManualCommonIDGenerator {
	
	public final static int DEFAULT_CACHE_SIZE = 10000;
	
	private Type type;
	private String seqName = null;
	private LinkedList cacheList = new LinkedList();
	private String sql = null;
	
	public String getSeqName() {
		return seqName;
	}
	public void setSeqName(String seqName) {
		this.seqName = seqName;
	}
	public Type getType() {
		return type;
	}
	public void setType(Type type) {
		this.type = type;
	}
	public Object generate() throws HibernateException {
		synchronized (cacheList) {
			if(cacheList == null || cacheList.size() == 0){
				init();
			}
			return  cacheList.removeFirst();
		}
	}
    public ManualCommonIDGenerator(Type type,String seqName){
    	configure(type,seqName);
    }
    public ManualCommonIDGenerator(){
    	configure(type,seqName);
    }
	public void configure(Type type, String seqName) throws MappingException {
		this.type = type;
		this.seqName = seqName;
//		this.sql = "values nextval for " +  seqName;//for DB2
		this.sql = "select " + seqName + ".nextval from dual";//for Oracle
	}
	
	private void init(){
		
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
						
						System.out.println("Generate Ids..." + seqName + "..." + id);
						
						for(int i = 0;i < DEFAULT_CACHE_SIZE;i++){
							if(type instanceof StringType)
								cacheList.addLast(id.toString());
							else if(type instanceof IntegerType)
								cacheList.addLast(new Integer(id.toString()));
							id = id.add(BigInteger.ONE);
						}

						System.out.println("Generate Ids...done!");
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
			e.printStackTrace();
		}
	}
	
}
