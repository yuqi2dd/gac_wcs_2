<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<fmt:message key="litigaPreAssignList" />";
 	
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
 			if(selFlag){
 			
 			  var selectedAbs = $('input[name="taskId"][absflag="Y"]:checked').length;
 			  if(selectedAbs!=0)
 			  {
 			     if(confirm("<fmt:message key="AbsCaseTransfer"/>"))
 			     {
 			        form1.submit();
 			     }
 			  }
 			  else
 			  {
 			    form1.submit();
 			  }
 			  
 			}
 	 			
 		}
 	}
 	
 	function refreshUser(){
 		var u = "<%=basePath%>base/ajaxpage.jsp?objectName=ReassignTask&objectEvent=QueryUser";
 		var positionId = $("#selPosition").val();
 		var url = u + "&positionId=" +positionId + "&r="+Math.random();
 		$.get(url, function(result){
 			result = result.replace(/\r\n/g,'');
 			var users = result.split(",");
 			var html = "";
 			$("#selUser").empty();
 			for(var i=0;i<users.length;i++){
 				$("#selUser").append("<option value='"+users[i]+"'>" + users[i] + "</option>");
 			}
 		 });
 	}
 	function search(){
 		document.form1.action = "<%=basePath%>collection/litiga/viewpreassigncases.jsp?objectName=LitigaCaseAssign&objectEvent=ViewPreAssignCases&regionCde=<c:out value="${regionCde}"/>"; 
 		document.form1.submit();
 	}
</script>
<form name="form1" action="viewpreassigncases.jsp?objectName=LitigaCaseAssign&objectEvent=TransferInternal&regionCde=<c:out value="${regionCde}"/>"  method="post">
<table>
	<tr>
		<td><fmt:message key="CaseSumNew.repossStatus"/></td><td>
			<select name="repossStatus" id="repossStatus">
				<c:choose>
					<c:when test="${param.repossStatus=='N'}">
						<option value=""></option>
   						<option value="N" selected="selected"><fmt:message key="NoResposs"/></option>
						<option value="Y"><fmt:message key="HasResposs"/></option>
						<option value="P"><fmt:message key="HasRespossPut"/></option>
					</c:when>
					<c:when test="${param.repossStatus=='Y'}">
						<option value=""></option>
   						<option value="N"><fmt:message key="NoResposs"/></option>
						<option value="Y" selected="selected"><fmt:message key="HasResposs"/></option>
						<option value="P"><fmt:message key="HasRespossPut"/></option>
					</c:when>
					<c:when test="${param.repossStatus=='P'}">
						<option value=""></option>
		   				<option value="N"><fmt:message key="NoResposs"/></option>
						<option value="Y"><fmt:message key="HasResposs"/></option>
						<option value="P" selected="selected"><fmt:message key="HasRespossPut"/></option>
					</c:when>
					<c:otherwise>
						<option value="" selected="selected"></option>
   						<option value="N"><fmt:message key="NoResposs"/></option>
						<option value="Y"><fmt:message key="HasResposs"/></option>
						<option value="P"><fmt:message key="HasRespossPut"/></option>
					</c:otherwise>
				</c:choose>
			</select>
		</td>
		<td><fmt:message key="signJurisdictionFlag"/></td><td>
		<select name="signJurisdictionFlag" id="signJurisdictionFlag">
			<c:choose>
				<c:when test="${param.signJurisdictionFlag=='Y'}">
    				<option value=""></option>
  					<option value="Y" selected="selected"><fmt:message key="Yes"/></option>
					<option value="N"><fmt:message key="No"/></option>
    			</c:when>
    			<c:when test="${param.signJurisdictionFlag=='N'}">
    				<option value=""></option>
  					<option value="Y"><fmt:message key="Yes"/></option>
					<option value="N" selected="selected"><fmt:message key="No"/></option>
    			</c:when>
    			<c:otherwise>
    				<option value="" selected="selected"></option>
  					<option value="Y"><fmt:message key="Yes"/></option>
					<option value="N"><fmt:message key="No"/></option>
    			</c:otherwise>
			</c:choose>
		</select>
		</td>
		<td>&nbsp;<input type="button" onclick="search()" value="<fmt:message key="Search"/>"></td>
	</tr>
</table>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th style="width:40px;text-align:center">#</th>
			<th><fmt:message key="CaseSumNew.bpMain.businessPartnerNme" /></th>
			<th><fmt:message key="contractNo" /></th>
			<th><fmt:message key="CaseSumNew.overdueDD" /></th>
			<th><fmt:message key="CaseSumNew.totalOdAmt" /></th>
			<th><fmt:message key="cityName" /></th>
			<th><fmt:message key="CaseSumNew.repossStatus" /></th>
			<th><fmt:message key="signJurisdictionFlag" /></th>
		    <th><fmt:message key="ABSFlag"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="cas" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td style="text-align:center;"><input type="checkbox" name="taskId" value="<c:out value="${cas[0] }"/>" absflag="<c:out value="${cas[1].absFlag}" default="N"/>" /></td>
			<td><c:out value="${cas[1].bpMain.businessPartnerNme }"/></td>
			<td><c:out value="${cas[1].contractNo}"/></td>
			<td><c:out value="${cas[1].overdueDD}"/></td>
			<td><c:out value="${cas[1].totalOdAmt}"/></td>
			<td><c:out value="${cas[1].cityNme}"/></td>
			<td><c:out value="${cas[1].repossStatus}"/></td>
			<td><c:out value="${cas[1].signJurisdictionFlag}"/></td>
			<c:choose>
					<c:when test="${cas[1].absFlag!= null &&cas[1].absFlag== 'Y'}">
					    <td class="tdRed">
					</c:when>
					<c:otherwise>
						<td>
					</c:otherwise>
		  </c:choose>
		  <c:out value="${cas[1].absFlag}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<!--add abscase list   -->
    <div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"> <fmt:message key="absCaseList"/></span></div>
    </div>
    <table class="dataTable table-striped table-hover table-border">
    	<thead>
		<tr>
			<th style="width:40px;text-align:center">#</th>
			<th><fmt:message key="CaseSumNew.bpMain.businessPartnerNme" /></th>
			<th><fmt:message key="contractNo" /></th>
			<th><fmt:message key="CaseSumNew.overdueDD" /></th>
			<th><fmt:message key="CaseSumNew.totalOdAmt" /></th>
			<th><fmt:message key="cityName" /></th>
			<th><fmt:message key="CaseSumNew.repossStatus" /></th>
			<th><fmt:message key="signJurisdictionFlag" /></th>
		    <th><fmt:message key="ABSFlag"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="cas" items="${thisObj.pager.pageData}" varStatus="vt">
	  <c:if test="${cas[1].absFlag!= null && cas[1].absFlag== 'Y'}">
		<tr>
			<td style="text-align:center;"></td>
			<td><c:out value="${cas[1].bpMain.businessPartnerNme }"/></td>
			<td><c:out value="${cas[1].contractNo}"/></td>
			<td><c:out value="${cas[1].overdueDD}"/></td>
			<td><c:out value="${cas[1].totalOdAmt}"/></td>
			<td><c:out value="${cas[1].cityNme}"/></td>
			<td><c:out value="${cas[1].repossStatus}"/></td>
			<td><c:out value="${cas[1].signJurisdictionFlag}"/></td>
			<td><c:out value="${cas[1].absFlag}"/></td>
		</tr>
		</c:if>
	</c:forEach>
</tbody>
</table>
<div class="form-actions">
	<select name="selPosition" id="selPosition" onchange="refreshUser()">
		<c:forEach var="p" items="${litigaPosList}" varStatus="vt">
			<option value="<c:out value="${p.position_Id}"/>" text="<c:out value="${p.position_Name}"/>"><c:out value="${p.position_Name}"/></option>
		</c:forEach>
	</select>
	<select name="selUser" id="selUser">
   	</select>
    <button type="button" onclick="transferInternal()" class="btn blue"><fmt:message key="TransferToInternal"/></button>
</div>
</form>
<script type="text/javascript">
$(document).ready(refreshUser());
</script>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
