package net.atos.wcs.entity.interfac.gl;

import java.text.DateFormat;
import java.util.Date;

/*public class IGLHeader {
	public IGLHeader() 
	{
		super();
		iniData();
	}
	private void iniData()
	{
		transDate需要和业务确认，文档里提到是与文件体中的事务处理日期相同，但是文件体的每条事务处理时间是不一样的
		 * 这里先用当前时间测试
		 * 
		 * 
		Date date=new Date();
		setTransDate(date);
		setFileExportDate(date);		
	}
	public  final String HEAD_CODE="01";
	public  final String INTER_FILE_CODE="90";
	private   Date transDate;	
	private   Date fileExportDate;     
	private  int lineCount=0;	
	
	public Date getTransDate() {
		return transDate;
	}
	public void setTransDate(Date transDate) {
		this.transDate = transDate;
	}
	public Date getFileExportDate() {
		return fileExportDate;
	}
	public void setFileExportDate(Date fileExportDate) {
		this.fileExportDate = fileExportDate;
	}
	public int getLineCount() {
		return lineCount;
	}
	public void setLineCount(int lineCount) {
		this.lineCount = lineCount;
	}
}*/
public class IGLHeader implements java.io.Serializable {

	// Fields

	private String id;
	private void iniData()
	{
/*		transDate需要和业务确认，文档里提到是与文件体中的事务处理日期相同，但是文件体的每条事务处理时间是不一样的
		 * 这里先用当前时间测试
		 * 
		 * */
		Date date=new Date();
		setTransDate(date);
		setFileExportDate(date);		
	}
	public  final String HEAD_CODE="01";
	public  final String INTER_FILE_CODE="90";
	private   Date transDate;	
	private   Date fileExportDate;     
	private  int lineCount=0;	

	// Constructors

	/** default constructor */
	public IGLHeader() 
	{
		super();
		iniData();
	}


	/** minimal constructor */
	public IGLHeader(Date transDate, Date fileExportDate) {
		this.transDate = transDate;
		this.fileExportDate = fileExportDate;
	}

	/** full constructor */
	public IGLHeader(Date transDate, Date fileExportDate, Integer lineCount) {
		this.transDate = transDate;
		this.fileExportDate = fileExportDate;
		this.lineCount = lineCount;
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Date getTransDate() {
		return this.transDate;
	}

	public void setTransDate(Date transDate) {
		this.transDate = transDate;
	}

	public Date getFileExportDate() {
		return this.fileExportDate;
	}

	public void setFileExportDate(Date fileExportDate) {
		this.fileExportDate = fileExportDate;
	}

	public Integer getLineCount() {
		return this.lineCount;
	}

	public void setLineCount(Integer lineCount) {
		this.lineCount = lineCount;
	}

}


