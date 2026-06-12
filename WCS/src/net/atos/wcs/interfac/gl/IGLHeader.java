package net.atos.wcs.interfac.gl;

import java.text.DateFormat;
import java.util.Date;

public class IGLHeader {
	public IGLHeader() 
	{
		super();
		iniData();
	}
	private void iniData()
	{
		/*transDate需要和业务确认，文档里提到是与文件体中的事务处理日期相同，但是文件体的每条事务处理时间是不一样的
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
}
