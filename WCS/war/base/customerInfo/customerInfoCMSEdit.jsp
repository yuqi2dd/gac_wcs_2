<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
	<head>
		<title>Workbench Collection System Home</title>
		<%@ include file="/basepage/header.jsp"%>
		<link rel="StyleSheet" href="<%=basePath%>ui/scripts/ctree/tree.css"
			type="text/css" />
		<script type="text/javascript"
			src="<%=basePath%>ui/scripts/ctree/cTree.js"></script>
		<script language="javascript">


 var params1 = "&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&yy="+Math.random();
var params = "&phoneSeq=<c:out value='${phone.phoneSeq}'/>&bpId=<c:out value='${phone.bpId}'/>&phoneTypeCde=<c:out value='${phone.phoneTypeCde}'/>&bpRoleCde=<c:out value='${phone.bpRoleCde}'/>&contractId=<c:out value='${contractId}'/>&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>";
function getReturnData(rDiag){
	var isValid=$('#isValid').val();
	var isValidDsc=$("#isValid").find("option:selected").text();	
	var url="";
		params=params+"&isValid="+isValid;
		url=form1.action+params;
	url=encodeURI(url); 
	url=encodeURI(url); 
	form1.action=url;
	form1.submit();
	parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoView"+params1);
	
}


</script>
	</head>

	<body>
		<form name="form1"
			action="<%=basePath%>base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoCMSEditSave"
			method="post">
			<input type="hidden" name="caseId" value="<c:out value="${caseId}"/>" />
			<input type="hidden" name="taskId" value="<c:out value="${taskId}"/>" />
			<input type="hidden" name="currStage"
				value="<c:out value="${caseType.caseTypeNameCn}"/>" />
			<!-- BEGIN Category Title-->
			<div class="portlet-row">

				<table class="dataTable table-striped table-hover table-border">
					<tbody>
						<tr>
							<td>
								<fmt:message key="Role" />
							</td>
							<td>
								<c:out value="${phone.bpRole}" />
							</td>
						</tr>
						<tr id="bpNameDiv">
							<td>
								<fmt:message key="name" />
							</td>
							<td>
								<c:out value="${phone.bpName}" />
							</td>
						</tr>
						<tr>
							<td>
								<fmt:message key="phoneType" />
							</td>
							<td>
								<c:out value="${phone.phoneType}" />
							</td>
						</tr>
						<%--<tr>
							<td>
								<fmt:message key="countryNo" />
							</td>
							<td>
								<c:out value="${phone.countryCode}" />
							</td>
						</tr>--%>
						<tr>
							<td>
								<fmt:message key="areaNo" />
							</td>
							<td>
								<c:out value="${phone.areaCode}" />
							</td>
						</tr>
						<tr>
							<td>
								<fmt:message key="telphoneNo" />
							</td>
							<td>
								<c:out value="${phone.phoneNo}" />
							</td>
						</tr>
						<tr>
							<td>
								<fmt:message key="isValid" />
							</td>
							<td>
								<select id="isValid" name="isValid" size="1">
									<option value=""></option>
									<c:forEach items="${validList}" var="list">
										<c:if test="${list['selected']!=''}">
											<option selected="true"
												value="<c:out value="${list['id']}"/>">
												<c:out value="${list['value']}" />
											</option>
										</c:if>
										<c:if test="${list['selected']!='selected'}">
											<option value="<c:out value="${list['id']}"/>">
												<c:out value="${list['value']}" />
											</option>
										</c:if>
									</c:forEach>
								</select>
							</td>
						</tr>

					</tbody>
					<tr>
						<td style="align: right;" colspan="2">
							<a class="btn blue"
								href="customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoView&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&yy="+Math.random()><fmt:message
									key="returnBackPre" />
							</a>
						</td>
					</tr>
				</table>

			</div>
		</form>
		<script>
      jQuery(document).ready(function() {    
  
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         }
      });
    </script>
	</body>
</html>
