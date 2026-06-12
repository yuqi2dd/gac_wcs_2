<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<fmt:message key="OutsouceLitigaAssignList" />";
 	
 	function transferInternal(){
 		var chk = document.getElementsByName("taskId");
 		var selUser = $("#selUser").val();
 		var selFlag = false;
 		for(var i=0;i<chk.length;i++){
 			if(chk[i].checked){
 				selFlag = true;
 				break;
 			}
 		}
 		if(selUser=="--" || selUser==""){
 			alert("<fmt:message key="pleaseSeltUser"/>");
 		}else{
 			if(selFlag)
 	 			form1.submit();
 		}
 	}
</script>
<form name="form1" action="viewpreassigncases.jsp?objectName=LitigaCaseAssign&objectEvent=TransferInternal&regionCde=<c:out value="${regionCde}"/>"  method="post">

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key="CaseSumNew.bpMain.businessPartnerNme" /></th>
			<th><fmt:message key="CaseSumNew.overdueDD" /></th>
			<th><fmt:message key="CaseSumNew.totalOdAmt" /></th>
			<th><fmt:message key="contractNo" /></th>
			<th><fmt:message key="cityName" /></th>
			<th><fmt:message key="CaseSumNew.repossStatus" /></th>
			<th><fmt:message key="signJurisdictionFlag" /></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="cas" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td><c:out value="${cas[1].bpMain.businessPartnerNme }"/></td>
			<td><c:out value="${cas[1].overdueDD}"/></td>
			<td><c:out value="${cas[1].totalOdAmt}"/></td>
			<td><c:out value="${cas[1].contractNo}"/></td>
			<td><c:out value="${cas[1].cityNme}"/></td>
			<td><c:out value="${cas[1].repossStatus}"/></td>
			<td><c:out value="${cas[1].signJurisdictionFlag}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
</form>
<script type="text/javascript">
$(document).ready(refreshUser());
</script>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
