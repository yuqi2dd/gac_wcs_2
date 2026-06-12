<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<title>Workbench Collection System Home</title>
<%@ include file="/basepage/header.jsp"%>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
	jQuery(function() {
		$("#categoryList").hover(function() {
			$(this).addClass("selected");
			$(this).children("a:eq(0)").addClass("h2-tit");
			$(this).children("ul").show();
		}, function() {
			$(this).removeClass("selected");
			$(this).children(".tit").removeClass("h2-tit");
			$(this).children("ul").hide();
		})
	})
	
	function getReturnData(rDiag){
	    var approvedPrincipal=$("#approvedPrincipal").val();
	    var approvedInterest=$("#approvedInterest").val();
	    var approvedODI=$("#approvedODI").val();
	    var approvedCharge=$("#approvedCharge").val();
	    var approvedDate=$("#approvedDate").val();
	    var remark=$("#remark").val();
	    var exp = /^([1-9][\d]{0,7}|0)(\.[\d]{1,2})?$/;
	    var writeOffReason = $("#writeOffReason").val();
	    
	    if (approvedPrincipal.length==0){
	      	alert("<fmt:message key="Principal_not_null" />");
	      	return false;
	    }else{
	    	if(!exp.test(approvedPrincipal)){
	    	    alert("<fmt:message key="Principal_Incorrect_format" />");
	    	    return false;
	    	}
	    }
	    if (approvedInterest.length==0){
	      	alert("<fmt:message key="Interest_not_null" />");
	      	return false;
	    }else{
	    	if(!exp.test(approvedInterest)){
	    	    alert("<fmt:message key="Interest_Incorrect_format" />");
	    	    return false;
	    	}
	    }
	    if (approvedODI.length==0){
	      	alert("<fmt:message key="Penalty_not_null" />");
	      	return false;
	    }else{
	    	if(!exp.test(approvedODI)){
	    	    alert("<fmt:message key="Penalty_Incorrect_format" />");
	    	    return false;
	    	}
	    }
	    if (approvedCharge.length==0){
	      	alert("<fmt:message key="Charge_not_null" />");
	      	return false;
	    }else{
	    	if(!exp.test(approvedCharge)){
	    	    alert("<fmt:message key="Charge_Incorrect_format" />");
	    	    return false;
	    	}
	    }
	    if (approvedDate.length==0){
	      	alert("<fmt:message key="checkdate_not_null" />");
	      	return false;
	    }
	    
	    if (writeOffReason.length==0){
	      	alert("<fmt:message key="writeOffReason_not_null" />");
	      	return false;
	    }
		form1.submit();
		if(rDiag){
		  rDiag.type="SUBMIT";
		}
		
	}
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
	<div class="page-content" style="padding:0px;">
		<!-- BEGIN portlet -->
		<div class="portlet colors">
			<!-- BEGIN Category Title-->

			<!-- END Category Title-->
			<div class="portlet-row">
				<!-- TASK LIST BEGIN -->

				<form id="form1" name="form1" method="post" action="SMEwriteoffinitiate.jsp?objectName=SMEWriteOff&objectEvent=Add">
				<input type="hidden" name="taskid" value="<c:out value ="${param.taskid}"/>">
				<input type="hidden" id="caseid" name="caseid" value="<c:out value ="${param.caseid}"/>">
				<input type="hidden" id="contractNo" name="contractNo" value="<c:out value ="${param.contractNo}"/>">
					<table width="516" border="0">
						<tr>
							<td height="28"><fmt:message key="Principal" /></td>
							<td><input type="text" name="approvedPrincipal" id="approvedPrincipal" value="<c:out value="${caseSum.residuePrincipalAmt}"/>"/>
							</td>
						</tr>
						<tr>
							<td height="28"><fmt:message key="Interest" /></td>
							<td><input type="text" name="approvedInterest" id="approvedInterest" value="<c:out value="${caseSum.residueInterestAmt}"/>"/>
							</td>
						</tr>
						<tr>
							<td height="28"><fmt:message key="etPenaltyET"/></td>
							<td><input type="text" name="approvedODI" id="approvedODI" value="<c:out value="${caseSum.odPenaltyAmt}"/>"/>
							</td>
						</tr>
						<tr>
							<td height="28"><fmt:message key="Charge" /></td>
							<td><input type="text" name="approvedCharge" id="approvedCharge" value="<c:out value="${caseSum.odChargeAmt}"/>"/>
							</td>
						</tr>
						<tr>
							<td height="28"><fmt:message key="CaseSumNew.writeOffReason" /></td>
							<td><textarea name="writeOffReason" id="writeOffReason" cols="50" rows="3"><c:out value="${caseSum.writeOffReason}"/></textarea>
							</td>
						</tr>
						<tr>
							<td height="28"><fmt:message key="approvedDate" /></td>
							<td><input id="approvedDate" name="approvedDate" readonly="readonly" value="<c:out value="${bizDateStr}"/>" onfocus="WdatePicker({dateFmt:'yyyyMMdd'})" class="Wdate" type="text" />
							</td>
						</tr>
						<tr>
							<td height="28"><fmt:message key="ncaWriteoffFlag"/></td>
							<td><select name="ncaWriteoffFlag">
								<option value="N" selected="selected"><fmt:message key="No"/></option>
								<option value="Y"><fmt:message key="Yes"/></option>
							</select>
							</td>
						</tr>
						<tr>
							<td height="106"><fmt:message key="writeapply_Remark" /></td>
							<td><textarea name="remark" id="remark" cols="50"
									rows="5"></textarea></td>
						</tr>
					</table>

				</form>
				<!-- Pager bat END -->
				<!-- END PAGE -->
			</div>
		</div>
		<script>
	      jQuery(document).ready(function() {    
	         var t = "<c:out value="${type}"/>";
	         if(t=="save"){
	         	var page = "SMEwriteoffList.jsp?objectName=SMEWriteOff&objectEvent=Query";
	        	parent.closeDialogRefresh(page);
	         }else if(t=="fail"){
	        	 alert("<fmt:message key="Data_Lock_Exception" />");
	        	 parent.closeDialog();
	         }
	      });
	    </script>
		<!-- END CONTAINER -->
	</div>
</body>
<!-- END BODY -->
</html>