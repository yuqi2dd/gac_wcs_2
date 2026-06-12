<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME ="<fmt:message key='infoRepairMonitor'/>";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key ='infoRepairPerson'/></th>
			<th><fmt:message key ='categoryCount'/></th>
		    <th><fmt:message key ='monthRepairCount'/></th>
		    <th><fmt:message key ='monthRepairSucc'/></th>
		    <th><fmt:message key ='dayRepairCount'/></th>
		    <th><fmt:message key ='dayPhoneCount'/></th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${infoRepairMonitor}" varStatus="vt">
		<tr>
			<td>
			<c:out value="${_row['user_name_cn']}"/>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=InfoRepairCase&casetype=assesscountsql&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['casecount']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=InfoRepairCase&casetype=monthRepair&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['monthRepair']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=InfoRepairCase&casetype=monthRepairSucc&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['succRepair']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=InfoRepairCase&casetype=dayRepairCount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['dayRepair']}"/></a></span>
			</td>
			<td>
	    	<span style="font-weight:bold;color:red;"><a href="caselistview.jsp?objectName=TaskMonitor&objectEvent=InfoRepairCase&casetype=dayPhoneCount&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['dayPhone']}"/></a></span>
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>