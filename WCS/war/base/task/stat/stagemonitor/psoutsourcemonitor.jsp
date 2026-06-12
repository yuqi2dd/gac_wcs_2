<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME ="<fmt:message key='PsOutsourceMonitor'/>";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key ='PSOUTName'/></th>
			<th><fmt:message key ='preoutsourcecount'/></th>
		    <th><fmt:message key ='outsourcecount'/></th>
		    <th><fmt:message key ='AsOutCount'/></th>
		    <th><fmt:message key ='PCOUTcount'/></th>
		    <th><fmt:message key ='assignCount'/></th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${psoutMonitorList}" varStatus="vt">
		<tr>
			<td>
			<c:out value="${_row['user_name_cn']}"/>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSOUTCaseList&casetype=preoutsourcecount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['preoutsourcecount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSOUTCaseList&casetype=outsourcecount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['outsourcecount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSOUTCaseList&casetype=AsOutCount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['AsOutCount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSOUTCaseList&casetype=PCOUTcount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['PCOUTcount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSOUTCaseList&casetype=assignCount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['assignCount']}"/></a></span>
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>