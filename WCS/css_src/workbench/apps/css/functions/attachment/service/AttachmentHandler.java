package workbench.apps.css.functions.attachment.service;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import jcifs.smb.NtlmPasswordAuthentication;
import jcifs.smb.SmbFile;
import net.atos.wcs.CommonUtils;
import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.cases.CaseSumNew;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.SystemUtils;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.css.entities.generated.Attachment;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.services.BeanLoader;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.utils.PropertiesFileUtil;
import workbench.utils.StringUtils;

public class AttachmentHandler extends EntityDao implements CCaseConstants {
	/**
	 * 
	 */
	private static final long serialVersionUID = 3780230785568507819L;

	static AttachmentHandler _instance = new AttachmentHandler();

	private Properties p =null;
	public static AttachmentHandler getInstance() {
		if (CommonUtils.isWebApp()) {
			if (BeanLoader.containsBean(AttachmentHandler.class)){
				return (AttachmentHandler) BeanLoader.getBean(AttachmentHandler.class);
			}else {
				_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
				_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
				return _instance;
			}
		}else {
    		_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
    		_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
			return _instance;
		}
	}
	
	public List<Attachment> getAttachmentList(String caseId) {
		String text =
			"from Attachment a where a.caseId=? order by a.uploadTime desc";
		ArrayList param = new ArrayList();
		param.add(caseId);
		SQL hql = new SQL(text,param);
		
		return HibernateTemplateEx.getInstance().findByHQL(hql);
	}
	
	public SQL getAttachmentSQL(String caseId){
		SQL sql = SQL.begin().sql("select a.* ,b.value as ATMT_TYPE_NAME from CM_ATTACHMENT a left join (select typ_id as id, typ_name as value from ct_atmt_type where isvalid='Y') b on a.atmt_type = b.id where a.case_id = ? order by a.upload_time desc ",caseId).end();
		return sql;
	}
	public String getAttachmentPath(String caseId,String attType, String positionId) throws IOException {
		String basePath = WorkbenchConfig.getWCSATMTPath();
		
//		String contractNbr = this.getContractNbr(caseId);
		
//		Position position = 
//			(Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
//		String bizGroup = position.getPhase();
		
		
//		String path = basePath + SystemUtils.FILE_SEPARATOR + contractNbr + SystemUtils.FILE_SEPARATOR + bizGroup;
		Calendar cal = Calendar.getInstance();
	    String day = String.valueOf(cal.get(Calendar.DATE));
	    String month = String.valueOf(cal.get(Calendar.MONTH) + 1);
	    String year = String.valueOf(cal.get(Calendar.YEAR));
	    String path = basePath + SystemUtils.FILE_SEPARATOR +attType+ year + SystemUtils.FILE_SEPARATOR + month +SystemUtils.FILE_SEPARATOR + day;
		File directory = new File(path);
		FileUtils.forceMkdir(directory);
		
		return path;
	}
	
	public String getAttachmentPath(String attType) throws IOException {
		String basePath = WorkbenchConfig.getWCSATMTPath();
		Calendar cal = Calendar.getInstance();
	    String day = String.valueOf(cal.get(Calendar.DATE));
	    String month = String.valueOf(cal.get(Calendar.MONTH) + 1);
	    String year = String.valueOf(cal.get(Calendar.YEAR));
	    String path = basePath + "/" +attType+"/" + year + "/" + month +"/" + day;
		File directory = new File(path);
		FileUtils.forceMkdir(directory);
		
		return path;
	}
	
	public String getAttachmentName(String caseId, String type, String positionId) {
		String contractNbr = this.getContractNbr(caseId);
//		Position position = 
//			(Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
//		String bizGroup = position.getPhase();
		
//		return contractNbr+"_"+typ+"_"+bizGroup;
		return contractNbr;
	}
	
	
	private String getContractNbr(String caseId) {
		CaseSumNew cs = 
			(CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		return cs.getContractNo();
	}

	/**
	 * 外包信息修复用户不能下载其他人附件
	 * @param p
	 * @return
	 */
	public String isDownload(String p) {

		String isDownload  = "T";
		
		SQL hql  = SQL.begin().sql(" from AgentInfomation i where i.positionId = ? ",p).end();
		Object i = HibernateTemplateEx.getInstance().findOneByHql(hql);
		if(i!=null){
			AgentInfomation a = (AgentInfomation) i;
			String type = a.getAgentType();
			SQL paramSql = SQL.begin().sql("select  ssp.param_value from sm_system_param ssp where ssp.param_name ='ATTACH_AGENT_TYPE' ").end();
			List paramList = JdbcTemplateEx.getInstance().find(paramSql);
			if(paramList!=null&&!paramList.isEmpty()){
				Map m = (Map) paramList.get(0);
				if(m.get("param_value")!=null){
					String s = (String) m.get("param_value");
					if(s.contains(type)){
						isDownload = "F";
					}
				}
			}
		}
		return isDownload;
	}
	
	/*
	 * 判断是否外包用户
	 * 电信外包和外包岗位
	 */
	public boolean isOutSr(String userId,String p){
		User u = (User) HibernateTemplateEx.getInstance().get(User.class,userId);
		if(u==null||"1".equals(u.getUserType())){
			return true;
		}
		Position position = (Position) HibernateTemplateEx.getInstance().get(Position.class, p);
		if(position==null||"Y".equals(position.getIsOutsource())){
			return true;
		}
		return false;
	}
	
	public String getPdf(String location,String fileNmae) throws IOException{
		InputStream io =null;
		if(!location.startsWith("\\")){
			File atmtFile = new File(location, fileNmae);
			if(atmtFile.exists()){
				io = new FileInputStream(atmtFile);
				return AttachmentHandler.getInstance().getPDFBinary(io);
			}else{
				return "notExsits";
			}
		}else{
			String remoteUrl ="smb:"+location.replace("\\", "/").trim()+"/"+fileNmae.trim();
			SmbFile file = getPOBCFile(remoteUrl);
			if(file.exists()){
				io = file.getInputStream();
				//io = new BufferedInputStream(new SmbFileInputStream(file));
				return AttachmentHandler.getInstance().getPDFBinary(io);
			}else{
				return "notExsits";
			}
		}
	}
	public SmbFile getPOBCFile(String remoteUrl) throws IOException{
		if(p==null){
			p= PropertiesFileUtil.loadProperties("Interface.properties", 5);
		}
		NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(StringUtils.isNullOrEmpty( p.getProperty("POBC_USER_DOMAIN"))?null: p.getProperty("POBC_USER_DOMAIN"), p.getProperty("POBC_USER_NAME"),p.getProperty("POBC_USER_PASSWORD"));
		SmbFile remoteFile = new SmbFile(remoteUrl,auth);
		return remoteFile;
	}
	
	public String getPDFBinary(InputStream fin) {  
        BufferedInputStream bin =null;  
        ByteArrayOutputStream baos = null;  
        BufferedOutputStream bout =null;  
        try {  
            //建立读取文件的文件输出流  
           // fin = file.getInputStream();  
            //在文件输出流上安装节点流（更大效率读取）  
            bin = new BufferedInputStream(fin);  
            // 创建一个新的 byte 数组输出流，它具有指定大小的缓冲区容量  
            baos = new ByteArrayOutputStream();  
            //创建一个新的缓冲输出流，以将数据写入指定的底层输出流  
            bout = new BufferedOutputStream(baos);  
            byte[] buffer = new byte[1024];  
            int len = bin.read(buffer);  
            while(len != -1){  
                bout.write(buffer, 0, len);  
                len = bin.read(buffer);  
            }  
            //刷新此输出流并强制写出所有缓冲的输出字节，必须这行代码，否则有可能有问题  
            bout.flush();  
            byte[] bytes = baos.toByteArray();  
            return  Base64.encodeBase64String(bytes).replaceAll("[\\s*\t\n\r]", "");
              
        } catch (FileNotFoundException e) {  
            logger.error("文件不存在", e); 
        } catch (IOException e) {  
        	  logger.error("IO异常", e);  
        }finally{  
            try {
            	if( bout!=null){
            		 bout.close(); 
            	}
            	if(baos!=null){
            		 baos.close();  
            	}
            	if(bin!=null){
            		bin.close();  
            	}
            	if(fin!=null){
            		fin.close();  
            	}
            } catch (IOException e) {  
               logger.error("文件关闭失败", e); 
            }  
        }  
        return null;  
    }  
}
