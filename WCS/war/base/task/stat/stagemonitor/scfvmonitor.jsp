<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME ="<fmt:message key='SCFVmonitor'/>";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key ='SCFVName'/></th>
			<th><fmt:message key ='checkcount'/></th>
		    <th><fmt:message key ='contractcount'/></th>
		    <th><fmt:message key ='cfvcheckcount'/></th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${scfvMonitorList}" varStatus="vt">
		<tr>
			<td>
			<c:out value="${_row['user_name_cn']}"/>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=SCFVCaseList&casetype=checkcount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['checkcount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=SCFVCaseList&casetype=contractcount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['contractcount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=SCFVCaseList&casetype=cfvcheckcount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['cfvcheckcount']}"/></a></span>
			</td>
			<td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>