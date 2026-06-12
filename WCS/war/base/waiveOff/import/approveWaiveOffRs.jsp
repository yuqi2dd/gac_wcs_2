<%@ page language="java" import="java.util.*" pageEncoding="GBK"%>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<fmt:setLocale value='zh_CN'/>
<script language="javascript">
var TABLE_NAME = "批量数据修正审批";

jQuery(function(){
	downRsFile();
})

function downRsFile(){
	var url = "<%=basePath%>base/blank.jsp?objectName=FeeWaiveoff&objectEvent=ExportApproveRs";
	window.open(url);
}
</script>
<BR>
<form id='form1' name='form1' action="" method="post">
	<input type="hidden" id="procInstIds" name="procInstIds" value="<c:out value="${procInstIds}"/>"/>

<table class="dataTable table-striped table-hover table-border">
	<tbody>
	<tr>
		<td width="25%">减免申请处理完毕！</td>
		<td width="25%">总处理数：<c:out value="${approveTotalNum}" /></td>
		<td width="25%">成功数：<c:out value="${approveSuccessNum}" /></td>
		<td align="25%">失败数：<c:out value="${approveFailNum}" /></td>
	</tr>
	<tr align="center">
		<td colspan="4">
			<%--<a href="<%=basePath %>base/waiveOff/import/preImportWaiveOff.jsp?objectName=FeeWaiveoff&objectEvent=PreImport"><fmt:message key='Back'/></a>--%>
			<button type="button" class="btn <%=TABLE_COLOR%>" onclick="downRsFile()">下载审批结果报表</button>
		</td>
	</tr>
	</tbody>
</table>
</form>
<!-- --------------------------------Operation Button------------------------------------------------ -->

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>