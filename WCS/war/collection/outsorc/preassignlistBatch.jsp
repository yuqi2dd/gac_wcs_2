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
	    $("#btnSubmit").attr("disabled","true");
	    
	    var selectedRegions = $('input[name="regionCde"]:checked').val();
       if(selectedRegions==undefined  || selectedRegions==null){
          alert("请选择要派的案件区域！");
          $("#btnSubmit").removeAttr("disabled");
          return false;
       }
       
 		var rules = {
 				  formName:'form1',
				  dueDate:{minLength: 10,maxLength:10,type:"id"}
			  };
		if(!validateField(rules)){
		  $("#btnSubmit").removeAttr("disabled");
		}
		else{
		  $("#form1").submit();
		}
 	}
	</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
  <form name="form1" id="form1" action="preassignresultBatch.jsp?objectName=OutsourceAssign&objectEvent=PreAssign"  method="post">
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
				<td><c:out value="${cas['AMOUNT'] }"/></td>
			</tr>
		</c:forEach>
	</tbody>
	</table>
	<c:if test="${not empty caseList}">
	<div class="form-actions">
		<fmt:message key="outsourceRebackDate"/>
		<input type="text" name="dueDate" id="dueDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d',maxDate:'%y-%M-#{%d+180}'})" class="Wdate"/>
	    <button type="button" onclick="submitForm()" class="btn blue" id="btnSubmit" <c:if test="${preAssignedCount==caseList[0]['COUNT']}"> disabled="disabled" </c:if>><fmt:message key="Assign"/></button>
	    <c:if test="${preAssignedCount>0 }">
	    <span style="font-weight:bold;color:red;"><a href="preassignresultBatch.jsp?objectName=OutsourceAssign&objectEvent=ViewAssignResultBatch"><fmt:message key="preAssignedCount"/>:<c:out value="${preAssignedCount}"/></a></span>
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
