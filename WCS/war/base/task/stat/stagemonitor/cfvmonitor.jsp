<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME ="<fmt:message key='CFVmonitor'/>";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key ='CFVName'/></th>
			<th><fmt:message key ='categoryCount'/></th>
		    <th><fmt:message key ='CFVcontractnoCount'/></th>
		    <th><fmt:message key ='CFVaddressCount'/></th>
		    <th><fmt:message key ='PCcontractnoCount'/></th>
		    <th><fmt:message key ='otherContractCount'/></th>
		    <th><fmt:message key ='PTPcount'/></th>
		    <th><fmt:message key ='threeDaysFollow'/></th>
		    <th><fmt:message key ='tenDaysFollow'/></th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${cfvMonitorList}" varStatus="vt">
		<tr>
			<td>
			<c:out value="${_row['user_name_cn']}"/>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=CFVCaseList&casetype=CFVcategory&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['categoryCount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=CFVCaseList&casetype=CFVcontractno&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['CFVcontractnoCount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=CFVCaseList&casetype=CFVaddress&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['CFVaddresscount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=CFVCaseList&casetype=PCcontractno&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['PCcontractnocount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=CFVCaseList&casetype=otherContract&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['otherContracstcount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=CFVCaseList&casetype=ptpcase&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['ptpcount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=CFVCaseList&casetype=threeDaycase&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['threeday']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=CFVCaseList&casetype=tenDaycase&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['tenday']}"/></a></span>
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>