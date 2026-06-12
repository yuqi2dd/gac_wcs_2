<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME ="<fmt:message key='pswriteoffmonitor'/>";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key ='pswriteName'/></th>
			<th><fmt:message key ='writeoffcount'/></th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${pswriteMonitorList}" varStatus="vt">
		<tr>
			<td>
			<c:out value="${_row['user_name_cn']}"/>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSwriteCaseList&casetype=writeoffcount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['writeoffcount']}"/></a></span>
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>