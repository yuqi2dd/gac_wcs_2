<%@ include file="/basepage/module/datalist_header.jsp" %>

<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<script>
 	var TABLE_NAME ="<fmt:message key='cfvFeeMonitorList'/>";
	
 	//费用清单导出
	function exportCfvFee(){
		var feeMoth=document.getElementById("feeMoth").value;
		if(feeMoth==""){
			alert("<fmt:message key='mustMoth'/>");
			return;
		}
		var searchUserId=document.getElementById("searchUserId").value;
		if(searchUserId==""){
			alert("<fmt:message key='selUser'/>");
			return;
		}
		
		var flag=document.getElementById("flag").value;
		
		
		var url = '<%=basePath%>base/blank.jsp?objectName=CfvFeeManager&objectEvent=ExportFeeList&isManager=Y&feeMoth='+feeMoth+'&searchUserId='+searchUserId+'&flag='+flag;
		window.open(url);
		
	}
</script>

<form id="form1" action="cfvFeeMonitorList.jsp?objectName=CfvFeeManager&objectEvent=MonitorCfvFee" method="post">
<table class="dataTable table-striped table-hover">
	<tr>
		<td><fmt:message key='cfvFee.feeDate'/>
		<input type="text" name="feeDate1" id="feeDate1" style="width:100px;" value="<c:out value='${feeDate1}'/>" 
			class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
		-
		<input type="text" name="feeDate2" id="feeDate2" style="width:100px;" value="<c:out value='${feeDate2}'/>" 
			class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
		</td>
		<td>
		<fmt:message key='cfvFee.userId'/>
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
			<th><fmt:message key ='cfvFee.feeDate'/></th>
			<th><fmt:message key ='cfvFee.userId'/></th>
			<th><fmt:message key ='cfvFee.count'/></th>
			<th><fmt:message key ='cfvFee.sumMileage'/></th>
			<th><fmt:message key ='cfvFee.sumAmt'/></th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<td><c:out value="${_row['create_date']}" /></td>
	 	<td><a href="<%=basePath%>base/taskPlan/routeList.jsp?objectName=Track&objectEvent=QueryRoute&userId=<c:out value="${_row['user_id']}"/>"><c:out value="${_row['user_id']}" /></a></td>
	 	<td><c:out value="${_row['count']}" /></td>
	 	<td><c:out value="${_row['sum_distance']}" /></td>
	 	<td><c:out value="${_row['sum_amt']}" /></td>
	 	</tr>
	 </c:forEach>
</tbody>
</table>
</form>
<fmt:message key='cfvFee.feeDate'/>
<input type="text" name="feeMoth" id="feeMoth" style="width:100px;" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M',dateFmt:'yyyy-MM',maxDate:'%y-%M'})"/>
<fmt:message key='type'/>
<select name="flag" id="flag" autofocus="autofocus">
	<option value="O" selected="selected" <c:if test="${flag=='O'}">selected</c:if>>自有车</option>
	<option value="R" <c:if test="${flag=='R'}">selected</c:if>>租车</option>
</select>
<input type="button" class="btn btnSmall colors" value="<fmt:message key='exportCfvFeeList'/>" onclick="exportCfvFee()"/>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
