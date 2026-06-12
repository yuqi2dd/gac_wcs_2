<%@ include file="/basepage/module/datalist_header.jsp" %>

<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>


<script>
 	var TABLE_NAME ="行程管理列表";
	
</script>
<script type="text/javascript">
</script>

<form id="form1" action="routeList.jsp?objectName=Track&objectEvent=QueryRoute" method="post">

<table class="dataTable table-striped table-hover">
	<tr>
		<td>计划日期（默认当天）
		<input type="text" name="createDate" id=createDate style="width:100px;" value="<c:out value='${createDate}'/>" 
			class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
		<td>
		催收员
		<select  name="userId" id="userId">
			<option  ></option>
			<c:forEach var="_row" items="${userList}" varStatus="vt">
				<option  <c:if test="${_row.user_id==userId}">selected</c:if>><c:out value='${_row.user_id}'/></option>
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
			<th>合同号</th>
			<th><fmt:message key ='cfvFee.businessPartnerName'/></th>
		    <th><fmt:message key ='cfvFee.startTime'/></th>
		    <th><fmt:message key ='cfvFee.endTime'/></th>
		    <th><fmt:message key ='cfvFee.startPoint'/></th>
		    <th><fmt:message key ='cfvFee.endPoint'/></th>
		    <th><fmt:message key ='cfvFee.mileage'/></th>
		    <th><fmt:message key ='cfvFee.parkingFee'/></th>
		    <th><fmt:message key ='cfvFee.tollFee'/></th>
		    <th><fmt:message key ='cfvFee.hotelFee'/></th>
		    <th><fmt:message key ='cfvFee.refuelingFee'/></th>
		    <th><fmt:message key ='cfvFee.otherFee'/></th>
		    <th><fmt:message key ='cfvFee.feeDemo'/></th>
		    <th>行程日期</th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<td><c:out value="${_row['user_id']}" /></td>
	 	<td><c:out value="${_row['contract_no']}" /></td>
	 	<td><c:out value="${_row['business_Partner_Nme']}" /></td>
	 	<td><c:out value="${_row['start_date']}" /></td>
	 	<td><c:out value="${_row['end_date']}" /></td>
	 	<td><c:out value="${_row['start_address']}" /></td>
	 	<td><c:out value="${_row['end_address']}" /></td>
	 	<td><c:out value="${_row['distance']}" /></td>
	 	<td><c:out value="${_row['parking_Fee']}" /></td>
	 	<td><c:out value="${_row['toll_Fee']}" /></td>
	 	<td><c:out value="${_row['hotel_Fee']}" /></td>
	 	<td><c:out value="${_row['refueling_Fee']}" /></td>
	 	<td><c:out value="${_row['other_Fee']}" /></td>
	 	<td><c:out value="${_row['fee_Demo']}" /></td>
	 	<td><c:out value="${_row['create_date']}" /></td>
	 	</tr>
	 </c:forEach>
</tbody>
</table>
</form>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
