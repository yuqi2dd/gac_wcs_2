<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<html>
<script type="text/javascript">
	function getReturnData(){
		var cancelReason = $("#cancelReason").val();
 		
 		
 		
 		var rules = {
 				  formName:'form1',
 				  cancelReason:{minLength: 0,maxLength:500,type:"string"}
			  };
		if(!validateField(rules)){
			 return false;
		}
		form1.submit();
	}
</script>
<body>
<form name="form1" action="<%=basePath%>base/waiveOff/waiveOffCancel.jsp?objectName=FeeWaiveoff&objectEvent=WaiveOffCancel" method="post">
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="procInstId" value="<c:out value="${procInstId}"/>"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td>取消减免原因</td>
			<td><textarea name="cancelReason" rows="4" cols="40" id="cancelReason"></textarea></td>
		</tr>
	</tbody>
	</table>
</div>
</form>
<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.parent.handleReturn("Refresh");
         }
      });
    </script>
</body>
</html>
