<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script>
 	var TABLE_NAME = "并行操作记录";
 	function goPage(caseId,contractNo)
	{
		var url = "<%=basePath%>collection/agent/cs/caseview.jsp?objectName=Case&objectEvent=CaseView";
	    window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
	}
</script>
<form name="form1" id="form1" action="parallelRecords.jsp?objectName=TaskManager&objectEvent=ParallelRecords" method="post">
<table class="dataTable table-striped table-hover table-border" >
	<td>合同号<input type="text" name="contractNo" id="contractNo" value="<c:out value="${contractNo}"/>" maxlength="10" onblur="validInput_CharAndNum(this)"/></td>
	<td>&nbsp;&nbsp;<input type="submit"  value="<fmt:message key="Search"/>"></td>
</table>
</form>
<table class="dataTable table-striped table-hover table-border" >
	<thead class="flip-content">
		<th>#</th>
		<th>合同号</th>
		<th>原任务所在阶段</th>
		<th>并行目标阶段</th>
		<th>目标任务队列</th>
		<th>目标岗位</th>
		<th>目标用户</th>
		<th>并行发起人</th>
		<th>并行发起时间</th>
		<th>备注</th>
	</thead>
	<tbody>
		<c:forEach var='_row' items="${thisObj.pager.pageData}" varStatus="vt">
			<tr>
				<td><a href="javascript:goPage('<c:out value="${_row.CASE_ID}" />','<c:out value="${_row.CONTRACT_NO}" />')"><fmt:message key="View" /></a></td>
				<td><c:out value="${_row.CONTRACT_NO}"/></td>
				<td><div align="center"  title="<c:out value="${_row.OLD_CASETYPE }"/>" style="width:200px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" ><c:out value="${_row.OLD_CASETYPE}"/></div></td>
				<td><c:out value="${_row.NEW_CASETYPE}"/></td>
				<td><c:out value="${_row.NEW_CATEGORY_ID}"/></td>
				<td><c:out value="${_row.NEW_POSITION_ID}"/></td>
				<td><c:out value="${_row.NEW_USER_ID}"/></td>
				<td><c:out value="${_row.PARALLEL_USER}"/></td>
				<td><fmt:formatDate value="${_row.PARALLEL_TIME}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
				<td><div title="<c:out value="${_row.MEMO}"/>" style="width:300px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" ><c:out value="${_row.MEMO}"/></div></td>
			</tr>
		</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

