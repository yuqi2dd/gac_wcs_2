<%@ page language="java" import="java.util.*" pageEncoding="GBK"%>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<fmt:setLocale value='zh_CN'/>
<script language="javascript">
var TABLE_NAME = "核销后批量数据修正申请";

jQuery(function(){
	downRsFile();
})

	function downRsFile(){
		var url = "<%=basePath%>base/blank.jsp?objectName=FeeWaiveoff&objectEvent=ExportApplyRs";
		window.open(url);
	}
</script>
<BR>
<table class="dataTable table-striped table-hover table-border">
	<tbody>
	<c:if test="${result == 'error'}">
		<tr>
			<td colspan="4"><font color="red">申请处理逻辑出现异常，请联系管理员！</font></td>
		</tr>
	</c:if>
	<tr>
		<td width="25%">数据修正申请处理完毕！</td>
		<td width="25%">总处理数：<c:out value="${importTotalNum}" /></td>
		<td width="25%">成功数：<c:out value="${importSuccessNum}" /></td>
		<td align="25%">失败数：<c:out value="${importFailNum}" /></td>
	</tr>
	<tr align="center">
		<td colspan="4">
			<%--<a href="<%=basePath %>base/waiveOff/import/preImportWaiveOff.jsp?objectName=FeeWaiveoff&objectEvent=PreImport"><fmt:message key='Back'/></a>--%>
			<button type="button" class="btn <%=TABLE_COLOR%>" onclick="downRsFile()">下载申请结果报表</button>
		</td>
	</tr>
	</tbody>
</table>

<BR>

<c:if test="${importFailNum>0}">
	<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<tr align="center">
			<td colspan="3">失败处理明细</td>
		</tr>
		<tr>
			<td width="25%">行号</td>
			<td width="25%">合同号</td>
			<td>失败原因</td>
		</tr>
		<c:forEach var="result" items="${rsList}" varStatus="vt">
			<c:if test="${result.exception!=null}">
				<tr>
					<td><c:out value="${result.row}" /></td>
					<td><c:out value="${result.contractNo}" /></td>
					<td><c:out value="${result.exception}" /></td>
				</tr>
			</c:if>
		</c:forEach>
		</tbody>
	</table>
</c:if>
<!-- --------------------------------Operation Button------------------------------------------------ -->

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>