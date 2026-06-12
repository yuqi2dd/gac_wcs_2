<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
	<script>
	function submitForm(){
 		var rules = {
 				  formName:'form1',
				  dueDate:{minLength: 10,maxLength:10,type:"id"}
			  };
		validateForm(rules,"","");
 	}
	</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
  <form name="form1" id="form1" action="preassignresult.jsp?objectName=LitigaCaseAssign&objectEvent=PreAssign"  method="post">
  <div class="page-content" >
  
  <!-- BEGIN portlet Customer contact info.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key="litigaPreAssignList" /></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th style="width:100px;">#</th>
				<th><fmt:message key="cityRegionCode" /></th>
				<th><fmt:message key="count" /></th>
				<th>#</th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="cas" items="${caseList}" varStatus="vt">
			<tr>
				<td><input type="checkbox" name="regionCde" value="<c:out value="${cas['REGION'] }"/>"/></td>
				<td><c:out value="${cas['REGION'] }"/></td>
				<td><c:out value="${cas['COUNT'] }"/></td>
				<td><a href="viewpreassigncases.jsp?objectName=LitigaCaseAssign&objectEvent=ViewPreAssignCases&regionCde=<c:out value="${cas['REGION'] }"/>"><fmt:message key="TransferToInternal"/></a></td>
			</tr>
		</c:forEach>
	</tbody>
	</table>
	<c:if test="${not empty caseList}">
		<div class="form-actions">
			<fmt:message key="litigaRebackDate"/>
			<input type="text" name="dueDate" id="dueDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d'})" class="Wdate"/>
		    <button type="button" onclick="submitForm()" class="btn blue" <c:if test="${preAssignedCount==(caseList[0]['COUNT']+caseList[1]['COUNT']+caseList[2]['COUNT']+caseList[3]['COUNT']+caseList[4]['COUNT']+caseList[5]['COUNT'])}"> disabled="disabled" </c:if>><fmt:message key="Assign"/></button>
		    <c:if test="${preAssignedCount>0 }">
		    <span style="font-weight:bold;color:red;"><a href="preassignresult.jsp?objectName=LitigaCaseAssign&objectEvent=ViewAssignResult"><fmt:message key="preAssignedCount"/>:<c:out value="${preAssignedCount}"/></a></span>
		    </c:if>                              
		</div>
	</c:if>
	</div>
   </div>
   <!-- end portlet Customer contact info. -->
   
   <!-- END PAGE -->
</div>
   <!-- END CONTAINER -->
</form>
</body>
<!-- END BODY -->
</html>
