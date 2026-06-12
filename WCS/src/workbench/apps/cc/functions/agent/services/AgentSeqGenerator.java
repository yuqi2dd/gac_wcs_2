package workbench.apps.cc.functions.agent.services;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import workbench.apps.cc.entity.constants.CommonConstantsService;

import org.hibernate.Session;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.StringUtils;

public class AgentSeqGenerator {
	
	private static Map hand3Map = new HashMap(5);
	static {
		hand3Map.clear();
		hand3Map.put("0", CommonConstantsService.getInstance().value("0"));
		hand3Map.put("1", CommonConstantsService.getInstance().value("1"));
		hand3Map.put("2", CommonConstantsService.getInstance().value("2"));
		hand3Map.put("3", CommonConstantsService.getInstance().value("3"));
		hand3Map.put("4", CommonConstantsService.getInstance().value("4"));
		hand3Map.put("5", CommonConstantsService.getInstance().value("5"));
	}
	/**
	 * 验证手别是否正确
	 * @param hand
	 * @return
	 */
	public static boolean volidateHand3(String hand){
		Object o = hand3Map.get(hand);
		if(o == null)
			return false;
		else
			return true;
	}
	public synchronized static String getCaseId(Session session) throws SQLException{
		
		Statement stm = null;
		ResultSet rs = null;
		String str = null;
		Connection conn = session.connection();
		
		try {
			stm = conn.createStatement();
			rs = stm.executeQuery("values nextval for AGT_CASE_ID_SEQUENCE");
			rs.next();
			str = rs.getString(1);
		} finally {
			if(stm != null) stm.close();
			if(rs != null) rs.close();
		}

		while(true){
			if(str.length() >= 5) break;
			str = "0" + str;
		}

		return str;
	}
	/**
	 * 
	 * @param bankId 分行号(4)
	 * @param agentCode  公司号(10)--取最后3位
	 * @param batchnumber  委外批次号(4)
	 * @param hand3  手别(1)
	 * @param fluenceId 流水号(自然增长)
	 * @return null if the error occurs, or throw SQLExceptions
	 * @throws SQLException
	 */
	////public static String produceAgentSeq(String bankId,String agentCode,String batchnumber,String fluenceId){
	public static String produceAgentSeq(String bankId,String agentCode,String batchnumber,String hand3,String fluenceId){
		//HibernateTemplateEx.getInstance().getCurrentSession();

		hand3=(String)hand3Map.get(hand3);
		
		String validateStr=validate(bankId,agentCode,batchnumber,hand3,fluenceId);
		if(validateStr!=null){
			throw Exceptions.code("pm.agentSeqErr").param(validateStr);
		}	
		
		//String flunenceId=getCaseId(HibernateTemplateEx.getInstance().getCurrentSession());
		agentCode=agentCode.substring(7,10);//公司号(3位)
	    while(batchnumber.length()<4){
	    	batchnumber="0"+batchnumber;//委外批次号(4位)
	    }
	    
	    /*
	    while(fluenceId.length()<4){
	    	fluenceId="0"+fluenceId;//流水号(4位)
	    }
	    */
	    
	    return bankId+"-"+agentCode+"-"+batchnumber+"-"+hand3+formatNumber(5, fluenceId);//分行号(4)+公司号(3)+委外批次号(4)+手别+流水号
		
		
	}
	/**
	 * 
	 * @param bankId 分行号(4)
	 * @param agentCode  公司号(10)--取最后3位
	 * @param batchnumber  委外批次号(10)--取4位
	 * @param hand3  手别(1)
	 * @param fluenceId 流水号(自然增长)
	 * @return 
	 * @throws SQLException
	 */
	////public static String validate(String bankId,String agentCode,String batchId,String fluenceId){
	public static String validate(String bankId,String agentCode,String batchnumber,String hand3,String fluenceId){
		String errorCode="";		

		if(bankId==null||bankId.length()!=4){
			errorCode="bankId:"+bankId;
		}
		if(agentCode==null||agentCode.length()!=10){
			errorCode=errorCode+";agnetCode:"+agentCode;
		}
		if(batchnumber==null||batchnumber.length()>4){
			errorCode=errorCode+";batchnumber:"+batchnumber;
		}
		if(hand3==null||hand3.length()>1){
			errorCode=errorCode+";hand3:"+hand3;
		}
		
		if(fluenceId==null||fluenceId.length()>5){
			errorCode=errorCode+";fluenceId:"+fluenceId;
		}
		/*
		if(fluenceId==null){
			errorCode=errorCode+";fluenceId:"+fluenceId;
		}
		*/
		if(errorCode.compareTo("")!=0){
			return errorCode;
		}else
		  return null;
	}
	
	/**
	 * 返回指定位数数值字符串 前补0 如指定长度<字符串长度 直接返回原字符串
	 * @param length
	 * @param arg
	 * @return
	 */
	public static final String formatNumber(int length, String arg) {
		if (arg == null || arg.length() == 0) {
			return StringUtils.getZeroStr(length);
		}
		int len = length - arg.length();
		if (len <= 0)
			return arg;
		else
			return StringUtils.getZeroStr(length - arg.length()) + arg;
	}
}
