package  workbench.functions.content.services;


import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlparser.Node;
import org.htmlparser.NodeFilter;
import org.htmlparser.Parser;
import org.htmlparser.filters.NodeClassFilter;
import org.htmlparser.filters.OrFilter;
import org.htmlparser.nodes.TextNode;
import org.htmlparser.tags.AppletTag;
import org.htmlparser.tags.ImageTag;
import org.htmlparser.tags.LinkTag;
import org.htmlparser.util.NodeList;
import org.htmlparser.util.ParserException;

import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;

public class SMSService {
	protected Log logger = LogFactory.getLog(SMSService.class);
    private File gatewayIntegrationDirectory;
    private String fileNameFormat;
    
    public SMSService() {
        super();
    }
    public static SMSService getInstance(){
    	if(BeanLoader.containsBean(SMSService.class))
    		return (SMSService)BeanLoader.getBean(SMSService.class);
    		return new SMSService();
    }
    public String getFileNameFormat() {
        return fileNameFormat;
    }


    public void setFileNameFormat(String fileNameFormat) {
        this.fileNameFormat = fileNameFormat;
    }


    public void setGatewayIntegrationPath(String gatewayIntegrationPath) {
        gatewayIntegrationDirectory = new File(gatewayIntegrationPath);
        if (!gatewayIntegrationDirectory.exists())
        {
            //gatewayIntegrationDirectory.mkdirs();
        }
    }

    public void send(String phoneNumber, String subject, String content) 
    {
    	if(phoneNumber==null||"".equals(phoneNumber)){
    		logger.error("phone Number is null");
    		return ;
    	}
    	if(subject==null||"".equals(subject)){
    		logger.error("subject is null");
    		return ;
    	}
    	if(content==null||"".equals(content)){
    		logger.error("content is null");
    		return ;
    	}
    	
        try
        {
            if (fileNameFormat == null || fileNameFormat.equals(""))
            {
                fileNameFormat = "%number%-%subject%.txt";//%number
                
            }
            
            
            String fileName = fileNameFormat.replaceAll("%number%", phoneNumber).replaceAll("%subject%", subject);
            File file = new File(gatewayIntegrationDirectory, fileName);
            logger.info("--=== Auto Collection SMS ===--" + file.getAbsolutePath());
            PrintWriter fileWriter = new PrintWriter(new FileWriter(file));
            content = format(content);
            fileWriter.print(content);
            fileWriter.flush();
            fileWriter.close();
        }
        catch (Exception exception)
        {
            throw Exceptions.code(exception.getMessage());
        	//throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }
    
    /** 得到普通文本和链接的内容.
	 * 
	 * 使用了过滤条件.
	 */
	private static String format(String content) throws ParserException {
		Parser myParser;
		NodeList nodeList = null;
		StringBuffer sb = new StringBuffer();
		myParser = Parser.createParser(content, "GBK");
		NodeFilter textFilter = new NodeClassFilter(TextNode.class);
		NodeFilter linkFilter = new NodeClassFilter(LinkTag.class);
		// 暂时不处理 meta
		// NodeFilter metaFilter = new NodeClassFilter(MetaTag.class);
		OrFilter lastFilter = new OrFilter();
		lastFilter.setPredicates(new NodeFilter[] { textFilter, linkFilter });
		nodeList = myParser.parse(lastFilter);
		Node[] nodes = nodeList.toNodeArray();
		for (int i = 0; i < nodes.length; i++) {
			Node anode = (Node) nodes[i];
			String line = "";
			if (anode instanceof TextNode) {
				TextNode textnode = (TextNode) anode;
				// line = textnode.toPlainTextString().trim();
				line = textnode.getText();
			} else if (anode instanceof LinkTag) {
				LinkTag linknode = (LinkTag) anode;
				line = linknode.getLink();
				// @todo 过滤jsp标签:可以自己实现这个函数
				// line = StringFunc.replace(line, "<%.*%>", "");
			} else if (anode instanceof AppletTag) {
				AppletTag appletnode = (AppletTag) anode;
				line = appletnode.getAppletClass() + " "
						+ appletnode.getArchive();
			} else if (anode instanceof ImageTag) {
				ImageTag imagenode = (ImageTag) anode;
				line = imagenode.getImageURL();
			}
			if (isTrimEmpty(line))
				continue;
			sb.append(line);
//			System.out.println(line);
		}
		return sb.toString();
	}
	/**
	 * 去掉左右空格后字符串是否为空
	 * 
	 * @param astr
	 *            String
	 * @return boolean
	 */
	private static boolean isTrimEmpty(String astr) {
		if ((null == astr) || (astr.length() == 0)) {
			return true;
		}
		if (isBlank(astr.trim())) {
			return true;
		}
		return false;
	}

	/**
	 * 字符串是否为空:null或者长度为0.
	 * 
	 * @param astr
	 *            源字符串.
	 * @return boolean
	 */
	private static boolean isBlank(String astr) {
		if ((null == astr) || (astr.length() == 0)) {
			return true;
		} else {
			return false;
		}
	}
}
