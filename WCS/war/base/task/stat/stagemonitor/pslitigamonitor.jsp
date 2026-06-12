<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME ="<fmt:message key='PsLitigaMonitor'/>";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key ='PSLITIName'/></th>
			<th><fmt:message key ='preoutsourcecount'/></th>
		    <th><fmt:message key ='outsourcecount'/></th>
		    <th><fmt:message key ='AsOutCount'/></th>
		    <th><fmt:message key ='PCOUTcount'/></th>
		    <th><fmt:message key ='assignCount'/></th>
		    <th><fmt:message key ='litigadatacount'/></th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${pslitiMonitorList}" varStatus="vt">
		<tr>
			<td>
			<c:out value="${_row['user_name_cn']}"/>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSLITICaseList&casetype=prelitigacount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['prelitigacount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSLITICaseList&casetype=outlitigacount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['outlitigacount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSLITICaseList&casetype=aslitigacount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['aslitigacount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSLITICaseList&casetype=pclitigacount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['pclitigacount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSLITICaseList&casetype=assignCount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['assignCount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSLITICaseList&casetype=litigadatacount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['litigadatacount']}"/></a></span>
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>