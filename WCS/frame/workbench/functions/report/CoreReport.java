package workbench.functions.report;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import workbench.core.java.util.WorkbenchConfig;
import workbench.functions.common.web.servlet.WorkbenchContextLoaderServlet;

/**
 * 报表
 * 
 */
public class CoreReport {
	// 名称
	private String name;

	// 元信息
	private Map meta;

	// 表头
	private Map header;

	// 明细列表 - List <ReportDetail>
	private List details;

	// 主明细 - 明细列表中的第一个
	private ReportDetail primaryDetail;

	// 报表模版的绝对路径
	private String rptTemplatePath;

	// 报表输出路径
	private String rptOutputPath;

	/**
	 * 创建报表对象
	 * 
	 * @param name
	 *            报表名称
	 */
	public CoreReport(String name) {
		this.name = name;
		this.meta = new HashMap();
		this.header = new HashMap();
		this.details = new ArrayList();
		this.primaryDetail = null;
		this.rptTemplatePath = null;
	}

	/**
	 * 创建报表对象
	 * 
	 * @param name
	 *            报表名称
	 */
	public CoreReport(HttpServletRequest request, String name) {
		this.name = name;
		this.meta = new HashMap();
		this.header = new HashMap();
		this.details = new ArrayList();
		this.primaryDetail = null;
		this.rptTemplatePath = getAbsoluteReportTemplatePathOfReport(request,
				name);
	}

	/**
	 * 获取报表名称
	 * 
	 * @return 报表名称
	 */
	public String getName() {
		return this.name;
	}

	/**
	 * 获取报表头的MAP
	 * 
	 * @return 报表头的MAP
	 */
	public Map getHeaderMap() {
		return this.header;
	}

	/**
	 * 获取报表头的某一元素
	 * 
	 * @param key
	 *            表头元素的名称
	 * 
	 * @return 表头元素的值
	 */
	public Object getHeader(String key) {
		return this.header.get(key);
	}

	/**
	 * 添加表头元素
	 * 
	 * @param key
	 *            表头元素的名称
	 * @param value
	 *            表头元素的值
	 */
	public void addHeader(String key, Object value) {
		this.header.put(key, value);
	}

	/**
	 * 获取元信息的MAP
	 * 
	 * @return 元信息的MAP
	 */
	public Map getMetaMap() {
		return this.meta;
	}

	/**
	 * 获取元信息的某一元素
	 * 
	 * @param key
	 *            元信息名称
	 * 
	 * @return 元信息值
	 */
	public Object getMeta(String key) {
		return this.meta.get(key);
	}

	/**
	 * 添加元信息元素
	 * 
	 * @param key
	 *            元信息名称
	 * @param value
	 *            元信息值
	 */
	public void addMeta(String key, Object value) {
		this.meta.put(key, value);
	}

	/**
	 * 获取报表主明细
	 * 
	 * @return 主明细
	 */
	public ReportDetail getPrimaryDetail() {
		return this.primaryDetail;
	}

	/**
	 * 获取报表明细列表
	 * 
	 * @return 明细列表
	 */
	public List getMultiDetails() {
		return this.details;
	}

	/**
	 * 没有明细？
	 * 
	 * @return 是/否
	 */
	public boolean hasNoDetail() {
		return (this.details.size() == 0);
	}

	/**
	 * 只有单个明细？
	 * 
	 * @return 是/否
	 */
	public boolean hasSingleDetail() {
		return (this.details.size() == 1);
	}

	/**
	 * 有多个明细？
	 * 
	 * @return 是/否
	 */
	public boolean hasMultiDetails() {
		return (this.details.size() > 1);
	}

	/**
	 * 添加报表明细
	 * 
	 * @param detail
	 *            报表明细
	 */
	public void addDetail(ReportDetail detail) {
		if (this.primaryDetail == null) {
			this.primaryDetail = detail;
		}

		this.details.add(detail);
	}

	/**
	 * 获取报表模版的绝对路径
	 * 
	 * @param String
	 *            strPath
	 */
	public String getAbsoluteReportTemplatePathOfReport(
			HttpServletRequest request, String templateFileName) {
		// String
		// realPath=request.getRealPath("/reportTemplates/"+templateFileName);
		String strPath = null;
		String realPath = WorkbenchConfig.getResourcePath("/reportTemplates/");

			int i = realPath.indexOf("\\");
			strPath = realPath;
			while (i != -1) {
				if (realPath != null) {
					strPath += realPath.substring(0, i) + "/";
					realPath = realPath.substring(i + 1, realPath.length());
					i = realPath.indexOf("\\");
				}
			}
		
		if (strPath != null)
			rptOutputPath = strPath.substring(0, strPath
					.indexOf("reportTemplates"))
					+ "/reportPdfFiles/";
		else
			strPath = request.getRealPath("/reportTemplates/"
					+ templateFileName);
		return strPath;
	}

	/**
	 * @return Returns the rptTemplate.
	 */
	public String getRptTemplatePath() {
		return rptTemplatePath;
	}

	/**
	 * @param rptTemplate
	 *            The rptTemplate to set.
	 */
	public void setRptTemplatePath(String rptTemplate) {
		this.rptTemplatePath = rptTemplate;
	}

	/**
	 * @return Returns the rptOutputPath.
	 */
	public String getRptOutputPath() {
		return rptOutputPath;
	}

	/**
	 * @param rptOutputPath
	 *            The rptOutputPath to set.
	 */
	public void setRptOutputPath(String rptOutputPath) {
		this.rptOutputPath = rptOutputPath;
	}
}
