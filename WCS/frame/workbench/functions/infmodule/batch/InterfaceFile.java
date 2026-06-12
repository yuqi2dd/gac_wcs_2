package workbench.functions.infmodule.batch;

import java.io.File;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.core.java.util.GenericBean;

public class InterfaceFile {

	private String id;// 文件名称=文件类型+"_"+发送时间

	private String fileType;// 文件类型

	private String outPutFileName;// 生成的文件名称

	private Timestamp createDateTime;// 创建时间

	private String filePath;// 文件存放路径(不包括文件名)

	private Timestamp sendDateTime;// 发送时间

	private String status = "N";// Y:has not been sent;N:has been sent;C:Cancel;

	// private String fileRootPath;

	private String recordLength;

	private List fieldList;//name

	private Map fieldMap;

	private byte[] data;

	// private FileInputStream is;
	//	
	// private FileOutputStream os;
	//	
	private long fileLength = 0;

	public InterfaceFile() {

	}

	private SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");

	// public FileInputStream getIs() {
	//	
	// try{
	// is=new FileInputStream(new File(filePath+File.pathSeparator+id));
	// }catch(IOException e)
	// {
	// e.printStackTrace();
	// throw Exceptions.source(e);
	// }
	// return is;
	// }
	// public FileOutputStream getOs() {
	//		
	// try{
	// os=new FileOutputStream(new File(filePath+File.pathSeparator+id));
	// }catch(IOException e)
	// {
	//		  
	// e.printStackTrace();
	// throw Exceptions.source(e);
	// }
	// return os;
	// }
	// public void setIs(FileInputStream is) {
	// this.is = is;
	// }
	public InterfaceFile(String fileType, String filepath) {
		this.id = filepath + fileType;
		this.fileType = fileType;
		this.filePath = filepath;
		fieldList = new ArrayList();
		fieldMap = new HashMap();

	}
	public InterfaceFile(InterfaceFile fi) {
		
		this.id = fi.getId();
		this.fileType = fi.getFileType();
		this.filePath = fi.getFilePath();
		fieldList =fi.getFieldList();
		fieldMap = new HashMap(fi.getFieldMap());
		recordLength=fi.getRecordLength();
		outPutFileName=fi.getOutPutFileName();
	}

	public InterfaceFile(String id, String file_type, String filepath) {
		this.id = id;
		this.fileType = file_type;
		this.filePath = filepath;
		fieldList = new ArrayList();
		fieldMap = new HashMap();

	}

	public InterfaceFile(String id) {
		this.id = id;
		// this.filePath=filename;
		fieldList = new ArrayList();
		fieldMap = new HashMap();

	}

	

	public List getFieldList() {
		return fieldList;
	}

	public void setFieldList(List fieldList) {
		this.fieldList = fieldList;
	}

	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	//
	// public String getFileRootPath() {
	// return fileRootPath;
	// }
	//
	// public void setFileRootPath(String fileRootPath) {
	// this.fileRootPath = fileRootPath;
	// }
	//     
	public Map getFieldMap() {
		return fieldMap;
	}

	public void setFieldMap(Map fieldMap) {
		this.fieldMap = fieldMap;
	}

	public Field getFieldByName(String fieldname) {
		return (Field) fieldMap.get(fieldname);
	}

	public void addField(String name, String type, String desc,
			String altername, String length,String defaultValue) {
		Field field = new Field(name, type, desc, altername, length);
	
	    field.setDefaultValue(defaultValue);
		
		fieldList.add(name);
		fieldMap.put(name, field);

	}
	public void addField(String fieldName,Field field) {
		if(field!=null&&fieldName!=null){
			fieldList.add(fieldName);
			fieldMap.put(fieldName, field);
		}
		
	}

	public byte[] getData() {
		return data;
	}

	public void setData(byte[] data) {
		this.data = data;
	}

	public Timestamp getCreateDateTime() {
		return createDateTime;
	}

	public void setCreateDateTime(Timestamp createDateTime) {
		this.createDateTime = createDateTime;
	}

	public Date getCreateDate() {
		return new Date(this.createDateTime.getTime());
	}

	public long getFileLength() {
		if (fileLength == 0) {
			File file = this.getFile();
			if (file != null)
				fileLength = file.length();
		}
		return fileLength;
	}

	public void setFileLength(long length) {
		this.fileLength = length;
	}

	public File getFile() {

		File file = new File(this.getFilePath(), this.getId());
		return file;
	}

	public File getEbcdFile() {
		File file = new File(this.getFilePath() + "\\ebcd", this
				.getOutPutFileName());
		return file;
	}

	public String getOutPutFileName() {
		return outPutFileName;
	}

	public void setOutPutFileName(String outPutFileName) {
		this.outPutFileName = outPutFileName;
	}

	public File getOutputFile() {
		File file = new File(this.getFilePath(), this.outPutFileName);
		return file;
	}

	public Timestamp getSendDateTime() {
		return sendDateTime;
	}

	public void setSendDateTime(Timestamp sendDateTime) {
		this.sendDateTime = sendDateTime;
	}

	public Date getSendDate() {
		Date send = new Date(this.sendDateTime.getTime());
		return send;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String stas) {
		this.status = stas;
	}

	public InterfaceFile getInstance(String fileId) {
		// InterfaceFile newItf=new InterfaceFile(fileId);
		GenericBean obj = new GenericBean(this);
		// obj.copyPropertiesTo(newItf);
		return (InterfaceFile) obj.cloneInstance(false);
		// return newItf;
	}

	public String getSendFileId() {
		return this.fileType + "_" + format.format(getSendDate()) + "_"
				+ this.status;
	}

	public String getRecordLength() {
		return recordLength;
	}

	public void setRecordLength(String recordLength) {
		this.recordLength = recordLength;
	}

}
