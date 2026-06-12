/*GL interface function of GSAFC
 * 
 * 
 * */
package net.atos.wcs.entity.interfac.gl;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;

public class IProcGL 
{
	private static boolean procGLStatus=true;//用于生成.OK文件
	public  final String FILED_SEPERATOR="|";
	public  final String COMPANY_CODE="101";
	public 	final String NULL_DATA="NL";
	private String filePathString;
	IGLHeader currentlHeader=new IGLHeader();
	
	public enum IpayMode{  
	    CASH( "00001" ),  
	    CHEQUE( "00002" ),  
	    DD( "00003" ),  
	    DIRECTPOSIT( "00035" );
	    String value;  
	    IpayMode( String value ) {  
	           this.value = value;  
	    }  
	}
	private String getFilePathString() {
		return filePathString;
	}
	private void setFilePathString(String filePathString) {
		this.filePathString = filePathString;
	}
	public IProcGL() 
	{
		super();
		iniPara();
	}
	private boolean checkValidBool(Object  object)
	{
/*		检测传入参数的有效性，可为空的字段直接返回*/
		boolean RtnBool = true;
		if ( object.getClass().getName().endsWith("String") ) 
		{
			RtnBool=!object.toString().isEmpty();
		}
		else if (object.getClass().getName().endsWith("Integer")) 
		{
			Integer intTemp=(Integer)object;
			RtnBool=intTemp>0?true:false;
		}
		else if(object.getClass().getName().endsWith("Double") )
		{
			Double intTemp=(Double)object;
			RtnBool=intTemp>0?true:false;
		}

		else if(object.getClass().getName().endsWith("Date") )
		{
			Date date=(Date)object;
			Calendar cal=Calendar.getInstance();
			cal.setTime(date);
			RtnBool=cal.get(Calendar.YEAR)>2000?true:false;
		}
		else if(object.getClass().getName().endsWith("IpayMode") )
		{
			IpayMode payMode=(IpayMode)object;
			if (payMode.value=="00001"||
				payMode.value=="00002"||
				payMode.value=="00003"||
				payMode.value=="00035"
				) 
			{
				RtnBool=true;
			}
			else {
				RtnBool=false;
			}
		}
		else 
		{
			System.out.println("Undefined type!: "+object.getClass().getName()+" Object="+object.toString());
			RtnBool=false;
		}
		if (!RtnBool) 
		{
			procGLStatus=false;
			System.out.println("checkValidBool failed!");
			//DO log here
		}
		return RtnBool;
	}
	

	private void iniPara() 
	{
		// setting the default values for GL event message.  90_20131215.dat
		//暂时写测试路径需要改为系统配置的路径
		setFilePathString("E:/");
	}
	private boolean increaseCounter(String fileName) 
	{
		//数据库里操作可以重写此函数
		currentlHeader.setLineCount(currentlHeader.getLineCount()+1);
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() 
		{
			public Object doInHibernate(Session session) throws HibernateException 
			{
				session.saveOrUpdate(currentlHeader);
				return null ;
			}
		});
		//增加文件头counter 计数
		//下面为txt文件里增加，测试使用，可以删除
		boolean rtnBool=true;
		File file = new File(fileName);
		String strBuff="",strNewBuff="";
		String strNewCount="",subCountString="";
		Integer intCount=0;
		
		if (!file.exists()) 
		{
			return false;
		}        
		try 
		{
			BufferedReader buffReader = new BufferedReader(new FileReader(file));
			strBuff=buffReader.readLine();
			buffReader.close();
			if (!strBuff.startsWith("01|")) 
			{
				return false;
			}
			subCountString=strBuff.substring( strBuff.lastIndexOf('|')+1, strBuff.length() );
			intCount=Integer.parseInt(subCountString)+1;
			strNewCount=intCount.toString();
			
			strNewBuff=strBuff.substring(0,strBuff.lastIndexOf('|')+1);
			strNewBuff=strNewBuff+strNewCount;
			
			strReplace(strBuff,strNewBuff,fileName);
		} 
		catch (IOException e) 
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return rtnBool;
	}
	private boolean appendString(String fileName,String dataAppend)
	{
		boolean rtnBool=false;
		try 
		{
			if (!dataAppend.isEmpty()) 
			{
				FileWriter fileWriter=new FileWriter(fileName,true);
				BufferedWriter bufferWritet=new BufferedWriter(fileWriter);
				bufferWritet.write(dataAppend+"\n");
				bufferWritet.close();
				fileWriter.close();				
			}
			rtnBool=true;
		} catch (IOException e1) 
		{
			// TODO Auto-generated catch block
			procGLStatus=false;
			e1.printStackTrace();
			return false;
		}
		return rtnBool;
	}
	private void generateStatusFile(Date date)
	{
		/*跑批时需要调用此函数生成前一天的.ok文件*/
		Date previousDate=new Date(); 
		String preFilePath="";
		String preFileStatusPath="";
		Calendar calendar=Calendar.getInstance();
		calendar.setTime(date);
		calendar.add(Calendar.DAY_OF_MONTH, -1);  //设置为前一天
		previousDate=calendar.getTime();
		
		SimpleDateFormat dateFormat=new SimpleDateFormat("yyyyMMdd");
		preFilePath=getFilePathString()+"90"+dateFormat.format(previousDate)+".dat";
		preFileStatusPath=getFilePathString()+"90"+dateFormat.format(previousDate)+".ok";
		File file=new File(preFilePath);
		File fileStatusFile=new File(preFileStatusPath);
		
		if (procGLStatus && file.exists())
		{
			try 
			{
				fileStatusFile.createNewFile();
			} 
			catch (IOException e) 
			{
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	public boolean addGLmsgBool(IGLBody iGLBody)
	{
	/*GL接口的公用方法，增加GL报文
	 * 在调用addGLmsgBool方法时，iGLBody的公有setXXX方法为必须传入的参数	
	*
	*文件输出路径需要配置读取，这里 iniPara里用的测试路径
	*前期暂时把报文进文本，后期开发应该建议采用直接把iGLBody报文体的内容先写入数据库，
	*最后跑批时候再生成.data, .ok文件，可直接使用generateHeaderString，generateBodyString，generateStatusFile函数
	*数据库结构需要定义，由于访问对象是同对象，*此接口应该在后续进一步开发时考虑多线程问题。
	*
	*
	*/
		boolean bRtn=false;	
		//当日文件不存在则创建
		Date date=new Date();
		SimpleDateFormat dateFormat=new SimpleDateFormat("yyyyMMdd");	
		String fileFullName=getFilePathString()+"90"+dateFormat.format(date)+".dat";	

		try 
		{
			File fileGL=new File(fileFullName);
			if (fileGL.createNewFile()) 
			{
			    IGLHeader lHeader=new IGLHeader(date,date);//第一个参数与业务讨论
				currentlHeader=lHeader;
				generateStatusFile(date);//前一天的status文件
				if (!appendString(fileFullName,generateHeaderString(lHeader) )) 
				{
				//写文件头失败处理
				}
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() 
				{
					public Object doInHibernate(Session session) throws HibernateException 
					{
						session.save(currentlHeader);
						return null ;
					}
				});
			}
			if (!appendString(fileFullName, generateBodyString(iGLBody))) 
			{
				// 写文件体失败处理
			} else 
			{
				if (!increaseCounter(fileFullName)) 
				{
					//Do log here
				}
			}
	
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		};		
		
		return bRtn;
	}
	public String generateHeaderString(IGLHeader lHeader)
	{
		
		lHeader.setLineCount(0);
		String strRtn="";
		strRtn+=lHeader.HEAD_CODE;
		strRtn+=FILED_SEPERATOR;
		
		strRtn+=lHeader.INTER_FILE_CODE;
		strRtn+=FILED_SEPERATOR;
		
		SimpleDateFormat dateFormat=new SimpleDateFormat("yyyy-MM-dd");
		strRtn+=dateFormat.format(lHeader.getTransDate());
		strRtn+=FILED_SEPERATOR;
		
		strRtn+=dateFormat.format(lHeader.getFileExportDate());
		strRtn+=FILED_SEPERATOR;		
		
		SimpleDateFormat TimeFormat=new SimpleDateFormat("HHmmss");		
		strRtn+=TimeFormat.format(lHeader.getFileExportDate());
		strRtn+=FILED_SEPERATOR;
		
		strRtn+=Integer.toString(lHeader.getLineCount());		
		
		return strRtn;
	
	}
	private String generateBodyString(IGLBody iGLBody) 
	{
		// TODO Auto-generated method stub
		String strRtn="";
		strRtn+=iGLBody.BODY_CODE;
		strRtn+=FILED_SEPERATOR;
		//交易日期
		SimpleDateFormat dateFormat=new SimpleDateFormat("yyyy-MM-dd");
		if (checkValidBool(iGLBody.getTransDate())) 
		{
			strRtn+=dateFormat.format(iGLBody.getTransDate());
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}		
		//序列号
		if (checkValidBool(iGLBody.getTransSequence())) 
		{
			strRtn+=Integer.toString(iGLBody.getTransSequence());
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//合同号
		if (checkValidBool(iGLBody.getContractNumString())) 
		{
			strRtn+=iGLBody.getContractNumString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//合同开始日期
		if (checkValidBool(iGLBody.getContractStartDate())) 
		{
			strRtn+=dateFormat.format(iGLBody.getContractStartDate());
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//公司代码
		strRtn+=COMPANY_CODE;
		strRtn+=FILED_SEPERATOR;
		//经销商编号
		if (checkValidBool(iGLBody.getDealerCodeString())) 
		{
			strRtn+=iGLBody.getDealerCodeString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//产品号
		if (checkValidBool(iGLBody.getProductCodeString())) 
		{
			strRtn+=iGLBody.getProductCodeString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//车类型代码
		if (checkValidBool(iGLBody.getVehicleTypeCodeString())) 
		{
			strRtn+=iGLBody.getVehicleTypeCodeString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//贷款期限
		if (checkValidBool(iGLBody.getDurationString())) 
		{
			strRtn+=iGLBody.getDurationString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//品牌
		if (checkValidBool(iGLBody.getBrandString())) 
		{
			strRtn+=iGLBody.getBrandString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//MAIN_EVENT_TYPE
		if (checkValidBool(iGLBody.getMainEventTypeString())) 
		{
			strRtn+=iGLBody.getMainEventTypeString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//SUB_EVENT_TYPE
		if (checkValidBool(iGLBody.getSubEventTypeString())) 
		{
			strRtn+=iGLBody.getSubEventTypeString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//Amount code
		if (checkValidBool(iGLBody.getAmountCodeString())) 
		{
			strRtn+=iGLBody.getAmountCodeString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//业务币种
		if (checkValidBool(iGLBody.getCurrencysString())) 
		{
			strRtn+=iGLBody.getCurrencysString();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//记账金额
		if (checkValidBool(iGLBody.getAmount())) 
		{
			strRtn+=iGLBody.getAmount();
			strRtn+=FILED_SEPERATOR;
		}
		else {
			//异常处理
		}
		//银行账户帐号
		if (iGLBody.getBankAccountNumString().isEmpty()) 
		{
			iGLBody.setBankAccountNumString(NULL_DATA);
		} 
		strRtn+=iGLBody.getBankAccountNumString();
		strRtn+=FILED_SEPERATOR;
		//付款方式
		if (iGLBody.getPayMode()==null) 
		{
			strRtn+=NULL_DATA;
		} 
		else {
			strRtn+=iGLBody.getPayMode().value;		
		}
		strRtn+=FILED_SEPERATOR;
		//合同状态
		if (iGLBody.getContractStatus().isEmpty()) 
		{
			iGLBody.setContractStatus(NULL_DATA);
		} 
		strRtn+=iGLBody.getContractStatus();
		strRtn+=FILED_SEPERATOR;
		// 五级分类
		if (checkValidBool(iGLBody.getLoanClass())) {
			strRtn += Integer.toString(iGLBody.getLoanClass());
			strRtn += FILED_SEPERATOR;
		} else {
			// 异常处理
		}
		//交易对方银行账户编号
		if (iGLBody.getOppositeBankCodeString().isEmpty()) 
		{
			iGLBody.setOppositeBankCodeString(NULL_DATA);
		} 
		strRtn+=iGLBody.getOppositeBankCodeString();
		
		return strRtn;
	}
	private void vDoLog(IGLBody iGLBody)
	{
		//记录GL信息到数据库和日志
	
	}	
	
	private  void strReplace(String oldStr,String newStr,String fileName) 
	{
		// 读数据，替换数据到LIST		
		try 
		{
			FileReader fileReader = new FileReader(fileName);
			BufferedReader bufReader = new BufferedReader(fileReader);
			List list = new ArrayList();
			String strBuf = "";
			int index=0;
			while ((strBuf = bufReader.readLine()) != null)
			{
				if (oldStr.equals(strBuf) ) 
				{
					strBuf=newStr;
				}
				list.add(strBuf);
				index++;
			}
			fileReader.close();
			//写数据回去
			FileWriter fileWriter=new FileWriter(fileName,false);
			BufferedWriter bufferWritet=new BufferedWriter(fileWriter);
			for (int i = 0; i < index; i++) 
			{
				bufferWritet.write(list.get(i).toString()+"\n");	
			}
			bufferWritet.close();
			fileWriter.close();				
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		}
	}
}
