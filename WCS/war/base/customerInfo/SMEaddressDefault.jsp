<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<link rel="StyleSheet" href="<%=basePath%>ui/scripts/ctree/tree.css" type="text/css" />
  <script type="text/javascript" src="<%=basePath%>ui/scripts/ctree/cTree.js"></script>
<script language="javascript">
var params1 = "&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&contractId=<c:out value="${contractId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&yy="+Math.random();
var params = "&contractId=<c:out value='${contractId}'/>&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>";
function getReturnData(rDiag){
	var addressdefault=$('input[name="addressdefault"]:checked').val();
	var url="";
	if(addressdefault!=null&&addressdefault!=""){
		params=params+"&addressdefault="+addressdefault;
		url=form1.action+params;
	url=encodeURI(url); 
	url=encodeURI(url); 
	form1.action=url;
	form1.submit();
	rDiag.type="SUBMIT";
	parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/SMEcustomerInfoAlter.jsp?objectName=SMECustomerInfo&objectEvent=CustomerInfoView"+params1);
	}else{		
		alert("<fmt:message key="alertInsertMsg"/>");
		rDiag.type="SUBMIT";
	}
}

</script>
</head>
  
<body>
<form name="form1"  method="post" action="<%=basePath%>base/customerInfo/SMEcustomerInfoAlter.jsp?objectName=SMECustomerInfo&objectEvent=MailingDefaultSetSave">
		<input type="hidden" name="caseId" id="caseId" value="<c:out value="${caseId}"/>">
			<table class="dataTable table-striped table-hover table-border">
				


			<tr>
				<td class="tableTitle1 " align="right"  style="width:20%"><fmt:message key="name"/> : </td>
				<td class="tableContent" align="left"><c:out value="${borName}"/></td>
			</tr>
			 <br> 
			<tr class="tableContent">
				<td align="right" class="tabletitle1 ">
							<fmt:message key="defaultAddress"/> :
				</td>
				<td align="left">
				<c:forEach items="${addressList}" var="row">
					<input type="radio" name="addressdefault" value="<c:out value="${row.ADDRESS_DETAIL}"/>"/>
					<c:out value="${row.ADDRESS_DETAIL}"/>(<c:out value="${row.MSG_SOURCE}"/>)
				</c:forEach>
 				<c:forEach items="${addressWcs}" var="row1">
					<input type="radio" name="addressdefault" value="<c:out value="${row1.ADDRESS_DETAIL}"/>"/>
					<c:out value="${row1.ADDRESS_DETAIL}"/>(WCS)
				</c:forEach> 
				</td>
			</tr>

<tr>
		<td style="align: right;" colspan="2">
				<a class="btn blue"
								href="SMEcustomerInfoAlter.jsp?objectName=SMECustomerInfo&objectEvent=CustomerInfoView&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&contractId=<c:out value="${contractId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&yy="+Math.random()><fmt:message
									key="returnBackPre" />
				</a>
		</td>
	</tr>
			
			</table>
</body>
</html>
