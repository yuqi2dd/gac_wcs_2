package workbench.apps.css.functions.attachment.web;

import com.oreilly.servlet.MultipartRequest;
import net.lingala.zip4j.core.ZipFile;
import net.sf.sevenzipjbinding.*;
import net.sf.sevenzipjbinding.impl.RandomAccessFileInStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.SystemUtils;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import workbench.apps.css.entities.generated.Attachment;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.service.TransferToPdf;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.ListPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.entities.constants.ParamConstants;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

import java.io.*;
import java.net.URLDecoder;
import java.util.*;
/**
 * 
 * @author Lu Zhifeng
 *
 */
public class AttachmentWebAction extends DaoWebAction {
	private static final String PATH = "temporary_files";
	private static final String PATH_ATTACHMENT = "visit_attachment";
	private static final String[] FILE_TYPE ={".zip",".pdf",".jpg",".png",".rar",".docx",".doc",".jpeg",
			".msg",".mp3",".gif",".xls",".xlsx",".tif",".heic",".wav",".wps"};
	public static final int PAGE_SIZE = 20;

	//点击确认进行关闭附件管理

	public Object actConfirmClose(){

		this.setTransientVar("type", "saved");
		return success();
	}
	public Object actPageMovePrev(){
		checkIsDownload();
		return super.actPageMovePrev();
	}
	public Object actPageMoveNext(){
		checkIsDownload();
		return super.actPageMoveNext();
	}
	public Object actPageMoveTo(){
		checkIsDownload();
		return super.actPageMoveTo();
	}
	/**
	 * 除配置的岗位不能下载附件外电信外包的用户也不能下载附件
	 * 判断是否为电信外包用户通过用户id为pc开头的用户
	 */
	private void checkIsDownload(){
		String p = this.getPositionId();
		String userId =this.getUserId();
		String isDownload  = "T";
		isDownload = AttachmentHandler.getInstance().isDownload(p);

		if("T".equals(isDownload)){
			if(AttachmentHandler.getInstance().isOutSr(userId,p)){//判断是否电信用户或者其他外包用户
				setTransientVar("pcUserOrOutSr", "pcUserOrOutSr");
			}
		}
		setTransientVar("isDownload", isDownload);
	}

	/**
	 * 配置为只看权限的外包公司类型，该外包公司关联岗位下的用户只能查看，不能下载
	 */
	private void checkIsOnlyView(){
		String agentTypeCodes = SysParamHandler.getInstance().getParamValue(ParamConstants.SYS_PARAM_AGENT_ONLY_VIEW);
		SQL sql = new SqlBuilder()
				.sql("SELECT * FROM BD_AGENT_INFOMATION WHERE POSITION_ID =? AND AGENT_TYPE IN ('"+ agentTypeCodes.replaceAll(",","','") +"')", this.getPositionId())
				.end();
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		if (list == null || list.size() == 0){
			setTransientVar("isOnlyView", "F");
		}else{
			setTransientVar("isOnlyView", "T");
		}

	}

	/*
	 * 查询催收附件列表
	 */
	public Object actAttachment(){
		String caseIdStr = request("caseId").stringValue();
		String caseId = StringUtils.isNotEmpty(caseIdStr) ? caseIdStr.trim() : null;
		List<Attachment> attachmentList = AttachmentHandler.getInstance().getAttachmentList(caseId);
		Attachment tempAttach = null;
		String fileName = null;
		for(int i=0; i<attachmentList.size(); i++){
			tempAttach = attachmentList.get(i);
			fileName = tempAttach.getFileName();
			if(fileName!=null){
				tempAttach.setFileType(fileName.substring(fileName.indexOf(".")+1).toLowerCase().trim());
			}
		}
		IPageViewer viewer = new ListPageViewer(attachmentList);
		Pager pager = new Pager(viewer, PAGE_SIZE);
		thisObj.put(PAGER_NAME, pager);
		checkIsDownload();
		checkIsOnlyView();
		setTransientVar("caseId", caseId);
		return finish();
	}

	public Object actPreUpload(){

		List atmttyplist = EnumLoader.getInstance().loadByName("List", "atmttyplist").getData();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();

		setTransientVar("atmttyplist", atmttyplist);
		setTransientVar("caseId", caseId);
		setTransientVar("contractNo", contractNo);
		return finish();
	}

	public Object actUpload() throws IOException{
		String atmtType = request("atmtType").stringValue();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String realName = request("realName").stringValue();
		String curUserId = this.getUserId();
		//临时
		String curPositionId = this.getPositionId();

		String path =
			AttachmentHandler.getInstance().getAttachmentPath("case");
		String fileNameBody =
			AttachmentHandler.getInstance().getAttachmentName(caseId, atmtType, curPositionId);

		File atmtFile = null;
		try {
			atmtFile = this.saveUploadFile(path, "file1", fileNameBody);
		} catch (DuplicateFileException e) {
			getRequest().setAttribute("error", "Y");
			throw Exceptions.code("duplicated_upload_file_name");
		}
		String filename = atmtFile.getName();
		if(filename != null){
			boolean allowed = false;
			for (String type : FILE_TYPE) {
				if(filename.toLowerCase().endsWith(type)){
					allowed = true;
					break;
				}
			}
			if(!allowed){
				atmtFile.delete();
				getRequest().setAttribute("error", "Y");
				throw Exceptions.code("upload_file_not_allow");
			}
		}

		Attachment atmt = new Attachment();
		atmt.setAtmtType(atmtType);
		atmt.setUploadTime(DateUtils.getSysCalendar().getTime());
		atmt.setUploadPosition(curPositionId);
		atmt.setUploadUserId(curUserId);
		atmt.setRealName( URLDecoder.decode(realName, "utf-8") );
		atmt.setFileLocation(path);
		atmt.setFileName(atmtFile.getName());
		atmt.setCaseId(caseId);
		atmt.setContractNo(contractNo);
		HibernateTemplateEx.getInstance().save(atmt);
		return actAttachment();
	}

	public Object actDownload() throws IOException {
		String atmtId = request("atmtId").stringValue();
		Attachment a =
			(Attachment)HibernateTemplateEx.getInstance().get(Attachment.class, atmtId);

		File atmtFile = new File(a.getFileLocation(), a.getFileName());

		boolean isInline = false; // 是否允许直接在浏览器内打开(如果浏览器能够预览此文件内容,
		if (atmtFile.exists() && atmtFile.canRead()) {
			String mimetype = null;
			mimetype = "application/octet-stream;charset=ISO8859-1";
			getResponse().setContentType(mimetype);
			String ua = getRequest().getHeader("User-Agent"); // 获取终端类型
			if (ua == null)
				ua = "User-Agent: Mozilla/4.0 (compatible; MSIE 6.0;)";
			String downFileName = new String(atmtFile.getName().getBytes(),
					"ISO8859-1");
			String inlineType = isInline ? "inline" : "attachment"; // 是否内联附件
			getResponse().setHeader("Content-Disposition",
					inlineType + ";filename=" + downFileName);
			getResponse().setContentLength((int) atmtFile.length()); // 设置下载内容大小
			byte[] buffer = new byte[40960]; // 缓冲区
			BufferedOutputStream output = null;
			BufferedInputStream input = null;
			try {
				output = new BufferedOutputStream(getResponse()
						.getOutputStream());
				input = new BufferedInputStream(new FileInputStream(atmtFile));

				int n = (-1);
				while ((n = input.read(buffer, 0, 40960)) > -1) {
					output.write(buffer, 0, n);
				}
				getResponse().flushBuffer();
			} catch (Exception e) {
				logger.error("Download log file error",e);
			} // 用户可能取消了下载
			finally {
				if (input != null)
					input.close();
				if (output != null)
					output.close();
			}

		}
		return success();
	}

	public Object actDelete() throws IOException {
		String atmtId = request("atmtId").stringValue();
		Attachment a =
			(Attachment)HibernateTemplateEx.getInstance().get(Attachment.class, atmtId);
		a.getFileName();
		File aFile = new File(a.getFileLocation(), a.getFileName());
		org.apache.commons.io.FileUtils.deleteQuietly(aFile);
		HibernateTemplateEx.getInstance().delete(a);
		String caseIdStr = request("caseId").stringValue();
		String caseId = StringUtils.isNotEmpty(caseIdStr) ? caseIdStr.trim() : null;

		List attachmentList = AttachmentHandler.getInstance().getAttachmentList(caseId);
		IPageViewer viewer = new ListPageViewer(attachmentList);
		Pager pager = new Pager(viewer, PAGE_SIZE);
		thisObj.put(PAGER_NAME, pager);
		setTransientVar("caseId", caseId);
		return this.actAttachment();
	}

	public File saveUploadFile(String path, String inputName, String fileNameBody) throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		MultipartRequest multi = new MultipartRequest(getRequest(), path,
				maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));
		File file = multi.getFile(inputName);
		return file;
	}

	public Object actViewPdf() throws Exception{
		String atmtId = request("atmtId").stringValue();
		Attachment a =  (Attachment)HibernateTemplateEx.getInstance().get(Attachment.class, atmtId);
		if(/*!a.getAtmtType().equals("0021")||*/!a.getFileName().trim().toLowerCase().endsWith(".pdf")){//不用限定atmtType为0021的才能浏览
			setTransientVar("ajaxString", "notPdf");
			return success();
		}
		try{
			setTransientVar("ajaxString", AttachmentHandler.getInstance().getPdf(a.getFileLocation(), a.getFileName()));
		}catch(Exception e){
			logger.error("异常："+e.getMessage(),e);
			setTransientVar("ajaxString", "exception");
		}
		return success();
	}

	public Object actTransferToPdf(){
		String atmtId = request("atmtId").stringValue();
		Attachment a =  (Attachment)HibernateTemplateEx.getInstance().get(Attachment.class, atmtId);
		String fileName=a.getFileName().trim().toLowerCase();
		String time="_"+System.currentTimeMillis();
		if(fileName.endsWith(".pdf")){
			return finish();
		}else if(fileName.endsWith(".doc")||fileName.endsWith(".docx")||fileName.endsWith(".txt")){
			String originalFilePath=a.getFileLocation()+"\\"+a.getFileName().trim();
			String pdfFilePath=originalFilePath.substring(0,originalFilePath.lastIndexOf("."))+time+".pdf";
				try {
					TransferToPdf.transferToPdf(originalFilePath, pdfFilePath);//转换pdf格式
				} catch (Exception e) {
					// TODO Auto-generated catch block
					logger.error("异常："+e.getMessage(),e);
					throw Exceptions.code("global.err_fail");
				}
			//修改数据库记录
			a.setFileName(a.getFileName().trim().substring(0,a.getFileName().trim().lastIndexOf("."))+time+".pdf");
			a.setRealName(a.getRealName().substring(0,a.getRealName().lastIndexOf("."))+".pdf");
			HibernateTemplateEx.getInstance().saveOrUpdate(a);
		}else{
			//只能查看pdf、doc、docx、txt文件
			throw Exceptions.code("only.pdf.doc.docx.txt");
		}
		return finish();

	}

	public Object actShowImsAttachFrame() throws Exception {
		String atmtId = request("atmtId").stringValue();
		String fileType = request("fileType").stringValue();
		String basePath = WorkbenchConfig.getWCSATMTPath();
		Calendar cal = Calendar.getInstance();
		String month = String.valueOf(cal.get(Calendar.MONTH));
		String year = String.valueOf(cal.get(Calendar.YEAR));
		String path = basePath + "/imsZipFile/" + year + "/" + month;
		if(StringUtils.isNotBlank(fileType)){//只读权限外包人员查看压缩包内容
			path = basePath + "/rarZipFile/" + year + "/" + month;
		}
		this.deleteImsDir(path);//每次查看压缩文件类型的附件，会先把上一个月解压出来的缓存文件清空
		this.setTransientVar("atmtId", atmtId);
		this.setTransientVar("fileType", fileType);
		return finish();
	}

	//影像系统下载的附件
	public Object actShowImsAttachTree() throws Exception{
		String atmtId = request("atmtId").stringValue();
		Attachment attachment =  (Attachment)HibernateTemplateEx.getInstance().get(Attachment.class, atmtId);
		ZipFile zipFile = new ZipFile(attachment.getFileLocation() + SystemUtils.FILE_SEPARATOR + attachment.getFileName());
		String filePath = AttachmentHandler.getInstance().getAttachmentPath("imsZipFile") + "/" + attachment.getFileName().substring(0,attachment.getFileName().indexOf("."));
		zipFile.extractAll(filePath);

		Map<String, Map<String, List<Map<String, String>>>> rootMap = new HashMap<String, Map<String, List<Map<String, String>>>>();
		SAXReader reader = new SAXReader();
		Document document = reader.read(new File(filePath+SystemUtils.FILE_SEPARATOR+"busi.xml"));
		Element rootElt = document.getRootElement(); // 获取根节点
		Element pagesElt = rootElt.element("PAGES");
		Iterator pageIter = pagesElt.elementIterator("PAGE");
		while (pageIter.hasNext()){
			Element pageElt = (Element)pageIter.next();
			String fileType = pageElt.attributeValue("PAGE_URL").toLowerCase().substring(pageElt.attributeValue("PAGE_URL").indexOf(".")+1);
			if("doc".equals(fileType)||"docx".equals(fileType)||"xls".equals(fileType)||"xlsx".equals(fileType)||"ppt".equals(fileType)||"pptx".equals(fileType)||"txt".equals(fileType)){
				continue;
			}
			fileType = fileType.equals("pdf") ? "pdf" : "jpg";
			Map fileContentMap = new HashMap();
			fileContentMap.put("url", pageElt.attributeValue("PAGE_URL"));
			fileContentMap.put("name", pageElt.attributeValue("PAGE_NAME"));
			Map<String, List<Map<String, String>>> docTypeMap = new HashMap<String, List<Map<String, String>>>();
			if(rootMap.keySet().contains(pageElt.attributeValue("DOC_NAME"))){
				docTypeMap = rootMap.get(pageElt.attributeValue("DOC_NAME"));
			}else{
				rootMap.put(pageElt.attributeValue("DOC_NAME"), docTypeMap);
			}
			List<Map<String, String>> fileList = new ArrayList<Map<String, String>>();
			if(docTypeMap.keySet()!=null && docTypeMap.keySet().contains(fileType)){
				fileList = docTypeMap.get(fileType);
			}else{
				docTypeMap.put(fileType, fileList);
			}
			fileList.add(fileContentMap);
		}
		getHttpSession().setAttribute("imsRootMap", rootMap);
		getHttpSession().setAttribute("imsFilePath", filePath);
		getHttpSession().setAttribute("fileFrom", "ims");

		return finish();
	}

	//本地上传的压缩附件
	public Object actShowRarAttachTree() throws Exception {
		String atmtId = request("atmtId").stringValue();
		String rarFileType = request("fileType").stringValue();
		Attachment attachment = (Attachment) HibernateTemplateEx.getInstance().get(Attachment.class, atmtId);
		String filePath = AttachmentHandler.getInstance().getAttachmentPath("rarZipFile") + "/" + attachment.getFileName().substring(0, attachment.getFileName().indexOf(".")) + "-" + System.currentTimeMillis();
		if("zip".equalsIgnoreCase(rarFileType)){//zip类型压缩文件的解压
			ZipFile zipFile = new ZipFile(attachment.getFileLocation() + SystemUtils.FILE_SEPARATOR + attachment.getFileName());
			zipFile.setFileNameCharset("gbk");
			zipFile.extractAll(filePath);
		}else{//rar类型压缩文件的解压
			try {
				File rarFile = new File(attachment.getFileLocation() + SystemUtils.FILE_SEPARATOR + attachment.getFileName());
				RandomAccessFile randomAccessFile = new RandomAccessFile(rarFile.getAbsolutePath(), "r");
				IInArchive archive = null;
				try{
					archive = SevenZip.openInArchive(ArchiveFormat.RAR5,  new RandomAccessFileInStream(randomAccessFile));
				}catch (Exception e){
					archive = SevenZip.openInArchive(ArchiveFormat.RAR,  new RandomAccessFileInStream(randomAccessFile));
				}
				// 解压文件路径
				File zdir = new File(filePath);
				if (!zdir.isDirectory()) {
					zdir.mkdir();
				}else{
					this.deleteImsDir(filePath);
				}

				int[] in = new int[archive.getNumberOfItems()];
				for(int i=0;i<in.length;i++){
					in[i] = i;
				}
				archive.extract(in, false, new ExtractCallback(archive, zdir.getAbsolutePath()));
				archive.close();
				randomAccessFile.close();
			} catch (FileNotFoundException e) {
				e.printStackTrace();
			} catch(SevenZipException e){
				e.printStackTrace();
			}catch (IOException e) {
				e.printStackTrace();
			}
		}

		File path = new File(filePath);
		File[] files = path.listFiles();
		//处理压缩文件解压后还有一层文件夹的情况
		if(files!=null && files.length==1){
			File tempFile = files[0];
			if(tempFile.isDirectory()){
				files = tempFile.listFiles();
//				filePath = filePath + "/" + System.currentTimeMillis();
				FileUtils.copyDirectory(tempFile,path);
			}
		}
		Map<String, Map<String, List<Map<String, String>>>> rootMap = new HashMap<String, Map<String, List<Map<String, String>>>>();


		List atmttyplist = EnumLoader.getInstance().loadByName("List", "atmttyplist").getData();
		String atmtType = "附件类型";
		for(int j=0; j<atmttyplist.size(); j++){
			if(attachment.getAtmtType().equals(((Map)atmttyplist.get(j)).get("ID"))){
				atmtType = ((Map)atmttyplist.get(j)).get("VALUE").toString();
			}
		}

		for(int i=0; i<files.length; i++){
			File file = files[i];
			if(file.isFile()){
				String fileName = file.getName();
				String fileType = fileName.substring(fileName.indexOf(".")+1).toLowerCase();
				if ("doc".equals(fileType) || "docx".equals(fileType) || "xls".equals(fileType)
						|| "xlsx".equals(fileType) || "ppt".equals(fileType) || "pptx".equals(fileType)
						|| "txt".equals(fileType) || "xml".equals(fileType)) {
					continue;
				}
				fileType = fileType.equals("pdf") ? "pdf" : "jpg";
				Map fileContentMap = new HashMap();
				//针对本地上传（非影像系统下载）的压缩文件做文件名映射处理，解决中文乱码问题
				fileContentMap.put("url", "mark-"+i);
				fileContentMap.put("name", fileName);
				Map<String, List<Map<String, String>>> docTypeMap = new HashMap<String, List<Map<String, String>>>();
				if (rootMap.keySet().contains(atmtType)) {
					docTypeMap = rootMap.get(atmtType);
				} else {
					rootMap.put(atmtType, docTypeMap);
				}
				List<Map<String, String>> fileList = new ArrayList<Map<String, String>>();
				if (docTypeMap.keySet() != null && docTypeMap.keySet().contains(fileType)) {
					fileList = docTypeMap.get(fileType);
				} else {
					docTypeMap.put(fileType, fileList);
				}
				fileList.add(fileContentMap);

			}
		}
		getHttpSession().setAttribute("imsRootMap", rootMap);
		getHttpSession().setAttribute("imsFilePath", filePath);
		getHttpSession().setAttribute("fileFrom", "local");

		return finish();
	}

	public Object actShowImsPdfPage(){

		return finish();
	}

	public Object actLoadImsPdfFile() throws Exception{
		String pdfFilePath = request("pdfFilePath").stringValue();
		String pdfFileName = request("pdfFileName").stringValue();
		//针对本地上传（非影像系统下载）的压缩文件做文件名映射处理，解决中文乱码问题
		String fileFrom = getHttpSession().getAttribute("fileFrom") == null ? "" : getHttpSession().getAttribute("fileFrom").toString();
		if("local".equals(fileFrom)){
			Map<String, Map<String, List<Map<String, String>>>> rootMap = (Map<String, Map<String, List<Map<String, String>>>>)getHttpSession().getAttribute("imsRootMap");
			List<Map<String, String>> jpgFileList = rootMap.values().iterator().next().get("pdf");
			Map<String, String> tempMap = null;
			for(int i=0; i<jpgFileList.size(); i++){
				tempMap = jpgFileList.get(i);
				if(tempMap.get("url").equals(pdfFileName)){
					pdfFileName = tempMap.get("name");
					break;
				}
			}
		}
		try{
			setTransientVar("ajaxString", AttachmentHandler.getInstance().getPdf(pdfFilePath, pdfFileName));
		}catch(Exception e){
			logger.error("异常："+e.getMessage(),e);
			setTransientVar("ajaxString", "exception");
		}
		return success();
	}

	public Object actShowImsJpgPage(){
		String docName = request("docName")==null ? "" : request("docName").stringValue();
		try {
			if(StringUtils.isNotBlank(docName)){
				docName = java.net.URLDecoder.decode(docName,"UTF-8");//需要抛异常
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		getHttpSession().setAttribute("docName", docName);
		Map<String, Map<String, List<Map<String, String>>>> rootMap = (Map<String, Map<String, List<Map<String, String>>>>)getHttpSession().getAttribute("imsRootMap");
		List<Map<String, String>> jpgFileList = rootMap.get(docName).get("jpg");
		this.setTransientVar("jpgFileList", jpgFileList);

		return finish();
	}

	public Object actLoadImsJpgFile(){
		String imsFilePath = (String)getHttpSession().getAttribute("imsFilePath");
		String fileName = request("fileName").stringValue();
		//针对本地上传（非影像系统下载）的压缩文件做文件名映射处理，解决中文乱码问题
		String fileFrom = getHttpSession().getAttribute("fileFrom").toString();
		if("local".equals(fileFrom)){
			Map<String, Map<String, List<Map<String, String>>>> rootMap = (Map<String, Map<String, List<Map<String, String>>>>)getHttpSession().getAttribute("imsRootMap");
			List<Map<String, String>> jpgFileList = rootMap.values().iterator().next().get("jpg");
			Map<String, String> tempMap = null;
			for(int i=0; i<jpgFileList.size(); i++){
				tempMap = jpgFileList.get(i);
				if(tempMap.get("url").equals(fileName)){
					fileName = tempMap.get("name");
					break;
				}
			}
		}

		try {
			String path = imsFilePath + "/" + fileName;
			File file = new File(path);
			FileInputStream fis;
			fis = new FileInputStream(file);

			long size = file.length();
			byte[] temp = new byte[(int) size];
			fis.read(temp, 0, (int) size);
			fis.close();
			byte[] data = temp;
			getResponse().setContentType("image/png");
			OutputStream out = getResponse().getOutputStream();
			out.write(data);
			out.flush();
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	private boolean deleteImsDir(String dir){
        File file = new File(dir);
        boolean delete = false;
        if (file.isDirectory()) {
            String[] children = file.list();
            if(children.length>0){
                /**递归删除目录中的子目录下*/
                for (int i=0; i<children.length; i++) {
                    boolean success = deleteImsDir(file.getPath()+"/"+children[i]);
                    if (!success) {
                        return false;
                    }
                }
            }
            delete = file.delete();
            //logger.info("删除目录"+delete);
        }else {
            delete = file.delete();
            //logger.info("删除文件"+delete);
        }
        return delete;

	}

	private static class ExtractCallback implements IArchiveExtractCallback {
		private final IInArchive inArchive;
		private final String extractPath;

		public ExtractCallback(IInArchive inArchive, String extractPath) {
			this.inArchive = inArchive;
			if (!extractPath.endsWith("/") && !extractPath.endsWith("\\")) {
				extractPath += File.separator;
			}
			this.extractPath = extractPath;
		}

		@Override
		public void setTotal(long total) {
		}

		@Override
		public void setCompleted(long complete) {
		}

		@Override
		public ISequentialOutStream getStream(int index, ExtractAskMode extractAskMode) throws SevenZipException {
			final int fIndex = index;
			return new ISequentialOutStream() {

				@Override
				public int write(byte[] data) throws SevenZipException {
					String filePath = inArchive.getStringProperty(fIndex, PropID.PATH);
					FileOutputStream fos = null;
					try {
						File path = new File(extractPath + filePath);
						if(!path.getParentFile().exists()){
							path.getParentFile().mkdirs();
						}

						if(!path.exists()){
							path.createNewFile();
						}
						fos = new FileOutputStream(path, true);
						fos.write(data);
					} catch (IOException e) {
						logger.info("IOException while extracting " + filePath);
					} finally{
						try {
							if(fos != null){
								fos.flush();
								fos.close();
							}
						} catch (IOException e) {
							logger.error("Could not close FileOutputStream", e);
						}
					}
					return data.length;
				}
			};
		}

		@Override
		public void prepareOperation(ExtractAskMode extractAskMode) {
		}

		@Override
		public void setOperationResult(ExtractOperationResult extractOperationResult) {
		}
	}
}
