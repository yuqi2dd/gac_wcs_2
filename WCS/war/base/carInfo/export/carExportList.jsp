<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<script>
function exportCarList(flag){
	var checkedList = $(":input[checked='checked']");
	
	if(flag == '0' || flag == 0){//导出选中
		if(checkedList.length == 0){
			alert("<fmt:message key='Please_select_one_case'/>");
		}else{
			//alert('LENGTH:' + checkedList.length);
			document.getElementById("form1").submit();
		}
	}else{//导出全部
		document.getElementById("form1").submit();
	}
}

function selectAll() {
	var checklist = document.getElementsByName("carExportCB");
	
	if (document.getElementById("checkAll").checked) {
		for (var i = 0; i < checklist.length; i++) {
			checklist[i].checked = 1;
		}
	} else {
		for (var j = 0; j < checklist.length; j++) {
			checklist[j].checked = 0;
		}
	}
}
</script>

<body>
<div class="page-content" style="padding:0px;">
  <!-- BEGIN int waive off list.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key='repossessionList'/></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
    <form name="form1" id="form1" action="<%=basePath%>base/blank.jsp?objectName=CarInfo&objectEvent=ExportCarList" method="post">
	    <table class="dataTable table-striped table-hover table-border" border="0">
	       <tr> 
	          <td>
	          	车辆信息导出：
				<input type="button" value="导出选中" onclick="exportCarList(0);">
				<input type="button" value="导出全部" onclick="exportCarList(1);">
	          </td>
	       </tr>
	    </table>        
               
		<table class="dataTable table-striped table-hover table-border">
			<thead>
				<tr>
				    <th><input type="checkbox" name="checkAll" id="checkAll" value='全选' onclick="selectAll();"></th>
					<th><fmt:message key="CaseSum.contractNo"/></th>
					<th><fmt:message key="CityRegion"/></th>
					<th><fmt:message key="CaseSum.stateNme"/></th>
					<th><fmt:message key="CaseSum.cityNme"/></th>
					<th><fmt:message key="CaseSumNew.bpMain.businessPartnerNme"/></th>
					<th><fmt:message key="CaseSumNew.overdueDD"/></th>
					<th><fmt:message key="residueTotalAmt"/></th>
					<th><fmt:message key="carSealSatus"/></th>
					<th><fmt:message key="stopStation"/></th>
					<th><fmt:message key="CaseSumNew.assetModelDsc"/></th>
					<th><fmt:message key="Contract.vehicleInformation.vehicleRegistrationNbr"/></th>
					<th><fmt:message key="CustomerTransferExpect"/></th>
					<th><fmt:message key="isBuyback"/></th>
					<th><fmt:message key="handler"/></th>
				</tr>
			</thead>
			<tbody>
				<c:forEach items="${repossList}" var="repossList">
					<tr>
						<td>
							<input type="checkbox" name="carExportCB" id="carExportCB" value='<c:out value="${repossList.CONTRACT_NO}"/>'>
						</td> 
	
						<td align="center"><c:out value="${repossList.CONTRACT_NO}"/></td>
						<td align="center"><c:out value="${repossList.REGION_NAME}"/></td>
						<td align="center"><c:out value="${repossList.STATE_NME}"/></td>
						<td align="center"><c:out value="${repossList.CITY_NME}"/></td>
						<td align="center"><c:out value="${repossList.BUSINESS_PARTNER_NME}"/></td>
						<td align="center"><c:out value="${repossList.OVERDUE_DD}"/></td>
						<td align="center"><c:out value="${repossList.RESIDUAL_TOTAL_AMT}"/></td>
						<td align="center"><c:out value="${repossList.IS_SEAL}"/></td>
						<td align="center"><c:out value="${repossList.PARKING_LOCATION}"/></td>
						<td align="center"><c:out value="${repossList.CAR_STYLE}"/></td>
						<td align="center"><c:out value="${repossList.VEHICLE_REG_NBR}"/></td>
						<td align="center"><c:out value="${repossList.HANDOVER_WISH}"/></td>
						<td align="center"><c:out value="${repossList.IS_BUYBACK}"/></td>
						<td align="center"><c:out value="${repossList.user_id}"/></td>
					</tr>
				</c:forEach>
		</tbody>
		</table>
	</form>
	</div>
	   <!-- END CONTAINER -->

   </div>
   
   <!-- END PAGE -->
</div>

   	<!-- Pager bat BEGIN -->
     <div class="portlet-row page-bar">
         <%@ include file="../../repossession/pagination.jsp" %>
    </div> 
	<!-- Pager bat END -->

</body>
<!-- END BODY -->
</html>