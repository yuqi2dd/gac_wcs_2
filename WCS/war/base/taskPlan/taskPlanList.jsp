<%@ include file="/basepage/module/datalist_header.jsp" %>

<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>


<script>
 	var TABLE_NAME ="行程计划列表";
	
</script>
<script type="text/javascript">

</script>

<form id="form1" action="taskPlanList.jsp?objectName=Track&objectEvent=QueryPlan" method="post">

<table class="dataTable table-striped table-hover">
	<tr>
		<td>计划日期（默认当天）
		<input type="text" name="searchDateStr1" id="searchDateStr1" style="width:100px;" value="<c:out value='${searchDateStr1}'/>" 
			class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
		<td>
		催收员
		<select  name="searchUserId" id="searchUserId">
			<option ></option>
			<c:forEach var="_row" items="${userList}" varStatus="vt">
				<option <c:if test="${_row.user_id==searchUserId}">selected</c:if>><c:out value='${_row.user_id}'/></option>
			</c:forEach>
		</select>
		</td>
		<td>
		<input type="submit" class="btn btnSmall colors" value="<fmt:message key='Search'/>" />
		</td>
	</tr>
	
</table>

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th>催收员</th>
			<th>客户姓名</th>
			<th>合同号</th>
		    <th>计划地址</th>
		    <th>状态</th>
		    <th>日期</th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<td><a href="routeList.jsp?objectName=Track&objectEvent=QueryRoute&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['user_id']}" /></a></td>
	 	<td><c:out value="${_row['business_partner_nme']}" /></td>
	 	<td><c:out value="${_row['contract_no']}" /></td>
	 	<td><c:out value="${_row['plan_address']}" /></td>
	 	<td><c:out value="${_row['curr_state']}" /></td>
	 	<td><c:out value="${_row['create_time']}" /></td>
	 	</tr>
	 </c:forEach>
</tbody>
</table>
</form>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
