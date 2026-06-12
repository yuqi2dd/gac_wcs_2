<%@ include file="/basepage/module/datalist_header.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<script>
	var TABLE_NAME = "重分配外包/诉讼案件处理";
	var form1 = $("#ss");
	function goPage(rownum,taskId,caseId,categoryId,contractNo,contractId)
	{
		var url = "<%=basePath%>base/task/taskview.jsp?objectName=TaskManager&objectEvent=QueryTask"
	    window.location = url + "&taskId="+taskId +"&caseId="+caseId 
	    	+ "&categoryId="+categoryId +"&contractNo="+contractNo+"&contractId="+contractId+"&rownum="+rownum;
	}
	</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<form action="" id="ss"></form>
 <table class="dataTable table-striped table-hover table-border" >
 <thead>
			<tr>
			<th style="width: 120px;">#</th>
		    <th style="width: 325px;"><fmt:message key="CaseSum.contractNo"/></th>
			<th style="width: 325px;"><fmt:message key="GacBpMain.businessPartnerNme"/></th>
			<th style="width: 325px;"><fmt:message key="CaseSumNew.overdueDD"/></th>
		    <th style="width: 325px;"><fmt:message key="CaseSum.totalOdAmt"/></th>
		    <th style="width: 325px;"><fmt:message key="CategoryName"/></th>
		    <th style="width: 325px;"><fmt:message key="stateCde"/></th>
		    <th style="width: 325px;"><fmt:message key="CaseSum.cityNme"/></th>
		    <th style="width: 325px;"><fmt:message key="CityRegion"/></th>
		    <th style="width: 325px;">催收员/代理商</th>
			</tr>
			
				<tbody>
	   <c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		 <tr>
			 <td>
		      <a href="javascript:goPage('<c:out value="${_row.rownum}" />','<c:out value="${_row.task_Id}" />','<c:out value="${_row.case_Id}" />','<c:out value="${_row.task_Category_Id}" />','<c:out value="${_row.contract_no}" />','<c:out value="${_row.contract_Id}" />')">
						处理
					</a>
		      
		     </td>
		
		      <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.contract_No}" />
			  </td>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.business_Partner_Nme}" />
			  </td>
		      <td style="word-break:break-all;word-wrap:break-word;">
			    <c:out value="${_row.overdue_DD}" />
			  </td>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.total_Od_Amt}" />
			  </td>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.task_Category_Name}" />
			  </td>
		      <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.state_Nme}" />
			  </td>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.city_Nme}" />
			  </td>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.region_name}" />
			  </td>
		      <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.user_name_cn}" />
			  </td>		    
		      
		</tr>
		</c:forEach>	
   </tbody>
 </thead>

 </table>
 
<%@ include file="/basepage/module/datalist_footer.jsp" %>
</body>
<!-- END BODY -->
</html>
    
