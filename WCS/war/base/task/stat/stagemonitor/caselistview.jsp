<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

 	var TABLE_NAME = "<fmt:message key="collectionCaseQuery"/>";
 	
	function goPage(caseId,contractNo)
	{
		var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView";
	    window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
	}
	function viewCaseInfo(caseId,contractNo){
	  	var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView";
		url = url + "&caseId="+caseId +"&contractNo="+contractNo;
 		parent.parent.showDialog(window,1300,600,"案件信息",url);
	}
</script>
<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th style="width: 120px"></th>		    
				<th><fmt:message key="CaseSumNew.businessPartnerName" /></th>
				<th><fmt:message key="CaseSumNew.contractNo" /></th>
				<th><fmt:message key="CaseSumNew.overdueDD" /></th>
				<th><fmt:message key="CaseSumNew.totalOdAmt" /></th>
				<th><fmt:message key="CaseSumNew.cityNme" /></th>
				<th><fmt:message key="CaseSumNew.lastCollectionCode" /></th>
				<th><fmt:message key="CaseSumNew.ptpResult" /></th>
				<th><fmt:message key="CaseSumNew.requestStatusDsc" /></th>
				<th><fmt:message key="CaseSumNew.balloonRestructureStatus" /></th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
			<tr>
				<td><a  href="javascript:viewCaseInfo('<c:out value="${_row['case_Id']}"/>','<c:out value="${_row['contract_No']}"/>')"><fmt:message key="View" /></a></td>
				</td>
				<td><c:out value="${_row['BUSINESS_PARTNER_NME']}"/></td>
				<td><c:out value="${_row['contract_No']}"/></td>
				<td><c:out value="${_row['overdue_DD']}"/></td>
				<td><c:out value="${_row['total_Od_Amt']}"/></td>
				<td><c:out value="${_row['city_Nme']}"/></td>
				<td><c:out value="${_row['last_Collection_Code']}"/></td>
				<td><c:out value="${_row['ptp_Result']}"/></td>
				<td><c:out value="${_row['request_Status_Dsc']}"/></td>
				<td><c:out value="${_row['balloon_Restructure_Status']}"/></td>
			</tr>
		</c:forEach>
	</tbody>
	</table>
	<div class="form-actions">
	    <button type="button" class="btn blue" onclick="javascript:history.go(-1);"><fmt:message key="Back"/></button>                              
	</div>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
