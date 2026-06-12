<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
 			var TABLE_NAME = "<fmt:message key="CMSMemo"/>";
</script>


<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th>CMS备注</th>
			<%--<th>录入人员</th>
			<th>录入时间</th>--%>
		</tr>
	</thead>
	<tbody>
	
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<td>
		<c:out value="${_row.DIARY_COMMENT_TXT}" />
		</td>
		<%--<td>
		<c:out value="${_row.INSERTED_BY}" />
		</td>
				<td>
				<fmt:formatDate value="${_row.EXECUTION_DTE}" pattern="yyyy-MM-dd"/> 
				</td>--%>
			
		</tr>
		</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
