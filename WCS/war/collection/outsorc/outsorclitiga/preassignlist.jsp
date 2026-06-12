<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
	<script type="text/javascript">
		function assign(){
			var outsourceDueDate = $("#outsourceDueDate").val();
			if(outsourceDueDate == ''){
				alert('<fmt:message key='outsourceRebackDate'/><fmt:message key='NotNull'/>');
				return;
			}
			var litigaDueDate = $("#litigaDueDate").val();
			if(litigaDueDate == ''){
				alert('<fmt:message key='litigaRebackDate'/><fmt:message key='NotNull'/>');
				return;
			}
			form1.submit();
		}
	</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
  <form name="form1" action="preassignresult.jsp?objectName=OutsourceAssign&objectEvent=PreAssignOutLit"  method="post">
  <div class="page-content" >
  
  <!-- BEGIN portlet Customer contact info.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key="preAssignList" /></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th style="width:100px;">#</th>
				<th><fmt:message key="cityRegionCode" /></th>
				<th><fmt:message key="count" /></th>
				<th><fmt:message key="amount" /></th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="cas" items="${caseList}" varStatus="vt">
			<tr>
				<td><input type="checkbox" name="regionCde" value="<c:out value="${cas['REGION'] }"/>"/></td>
				<td><c:out value="${cas['REGION'] }"/></td>
				<td><c:out value="${cas['COUNT'] }"/></td>
				<td><a href="viewOutLitigaCases.jsp?objectName=OutsourceAssign&objectEvent=ViewPreAssignCases&regionCde=<c:out value="${cas['REGION'] }"/>"><c:out value="${cas['AMOUNT'] }"/></a></td>
			</tr>
		</c:forEach>
	</tbody>
	</table>
	<c:if test="${not empty caseList}">
	<div class="form-actions">
		<fmt:message key="outsourceRebackDate"/><input type="text" name="outsourceDueDate" id="outsourceDueDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d',maxDate:'%y-%M-#{%d+180}'})" class="Wdate"/>
		<fmt:message key="litigaRebackDate"/><input type="text" name="litigaDueDate" id="litigaDueDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d'})" class="Wdate"/>
	    <button type="button" onclick="assign()" class="btn blue" <c:if test="${preAssignedCount==caseList[0]['COUNT']}"> disabled="disabled" </c:if>><fmt:message key="Assign"/></button>
	    <c:if test="${preAssignedCount>0 }">
	    <span style="font-weight:bold;color:red;"><a href="preassignresult.jsp?objectName=OutsourceAssign&objectEvent=ViewAssignResultOutLit"><fmt:message key="preAssignedCount"/>:<c:out value="${preAssignedCount}"/></a></span>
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
