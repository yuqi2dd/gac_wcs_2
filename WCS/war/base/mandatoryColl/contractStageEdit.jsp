<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<script type="text/javascript">
	function getReturnData(){
		form1.submit();
	}
</script>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<form name="form1" action="<%=basePath%>base/mandatoryColl/contractStageEdit.jsp?objectName=MandatoryCollMana&objectEvent=EditStageTag" method="post">
<div class="page-content" style="padding:0px;width:100%;height:95%;line-height:100px;overflow:auto;overflow-x:hidden;">
  <!-- BEGIN int waive off list.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-row">
	<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td><fmt:message key="CONTRACT_NUMBER" /></td>
			<td><c:out value="${contractNo}"/></td>
			<input type="hidden" id="contractNo" name="contractNo" value="<c:out value="${contractNo}"/>"/>
		</tr>
		<tr>
			<td><fmt:message key="stageTag" /></td>
			<td>
			<c:set var="list" value="${mandatoryStage}"/>
				   <c:forEach items="${list}" var="stage">
				   		<input type="radio" name="stageTag" id="stageTag" value="<c:out value="${stage.id}"/>"/><c:out value="${stage.value}"/>
					</c:forEach>
			</td>
		</tr>
		</tbody>
	</table>
	</div>
   </div>
   <!-- end int waive off. list-->
   <!-- END PAGE -->
   <div style="height:25%">
   </div>
</div>
</form>
   <!-- END CONTAINER -->
</body>
<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
        	 
        	 parent.framMain.location.reload()
        	 parent.closeDialog();
        	//location.reload();
         	
         }
      });
    </script>
<!-- END BODY -->
</html>