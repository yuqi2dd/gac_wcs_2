<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME ="<fmt:message key='PSRemarketMonitor'/>";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key ='remarketName'/></th>
			<th><fmt:message key ='assesscount'/></th>
		    <th><fmt:message key ='buypricecount'/></th>
		    <th><fmt:message key ='carputcount'/></th>
		    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${psremarkMonitorList}" varStatus="vt">
		<tr>
			<td>
			<c:out value="${_row['user_name_cn']}"/>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSremarkCaseList&casetype=assesscount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['assesscount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSremarkCaseList&casetype=buypricecount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['buypricecount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=PSremarkCaseList&casetype=carputcount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['carputcount']}"/></a></span>
			</td>
			<td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>