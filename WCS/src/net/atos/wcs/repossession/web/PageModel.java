package net.atos.wcs.repossession.web;

import java.util.List;
import java.util.LinkedList;
import workbench.core.ext.hibernate.JdbcTemplateEx;

import workbench.core.db.SQL;

/**
 * 
 * 分页实现
 * 
 */
public class PageModel {
	// 当前要显示的页
	private int pageNo = 0;
	// 每页记录数
	private int pageSize = 0;
	// 总共记录数
	private int totalNum = 0;
	// 总共页数
	private int totalPage = 0;

	private JdbcTemplateEx jdbcTemplateEx;
	private SQL sql;

	public PageModel(JdbcTemplateEx jdbcTemplateEx, SQL sql) {
		this(jdbcTemplateEx, sql, 100);
	}

	public PageModel(JdbcTemplateEx jdbcTemplateEx, SQL sql, int pageSize) {
		this.pageSize = pageSize;
		this.jdbcTemplateEx = jdbcTemplateEx;
		this.sql = sql;

		SQL findTotalSql = SQL.begin().sql("select count(0) from (").sql(sql)
				.sql(")").end();
		setTotalNum(this.jdbcTemplateEx.findInt(findTotalSql));
	}

	public List fetchPage(int pageNo) {
		if (pageNo < 1) {
			pageNo = 1;
		}
		
		if(pageNo > totalPage){
			pageNo = 0;
		}
		
		this.pageNo = pageNo;
		SQL sqlFetchPage = SQL.begin().sql("select * from (select rownum num, u.* from (").sql(this.sql).sql(") u where rownum<=?) where num>=?", pageNo * pageSize, (pageNo - 1) * pageSize + 1).end();
		return this.jdbcTemplateEx.find(sqlFetchPage);
	}

	public int getPageNo() {
		return pageNo;
	}

	public void setPageNo(int pageNo) {
		this.pageNo = pageNo;
	}

	public int getPageSize() {
		return pageSize;
	}

	public int getTotalNum() {
		return totalNum;
	}

	private void setTotalNum(int totalNum) {
		this.totalNum = totalNum;
		setTotalPage((getTotalNum() % pageSize) == 0 ? (getTotalNum() / pageSize)
				: (getTotalNum() / pageSize + 1));
	}

	public int getTotalPage() {
		return totalPage;
	}

	private void setTotalPage(int totalPage) {
		this.totalPage = totalPage;
	}

	// 获取第一页
	public int getFirstPage() {
		return 1;
	}

	// 获取最后页
	public int getLastPage() {
		return totalPage;
	}

	// 获取前页
	public int getPrePage() {
		if (pageNo > 1)
			return pageNo - 1;
		return 1;
	}

	// 获取后页
	public int getBackPage() {
		if (pageNo < totalPage)
			return pageNo + 1;
		return totalPage;
	}

	// 判断'首页'及‘前页’是否可用
	public String isPreable() {
		if (pageNo == 1)
			return "disabled";
		return "";
	}

	// 判断'尾页'及‘下页’是否可用
	public String isBackable() {
		if (pageNo == totalPage)
			return "disabled";
		return "";
	}
}
