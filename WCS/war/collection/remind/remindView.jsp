<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script type="text/javascript">
	function getReturnData(rDiag){
		form1.submit();
		rDiag.type="SUBMIT"; 

	}
	</script>
</head>
<body>
<form name="form1" action="<%=basePath%>collection/remind/remindView.jsp?objectName=RemindInfo&objectEvent=Close" method="post">
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td><c:out value="${remindInfo.content}"/></td>
		</tr>
	</tbody>
	</table>
</div>
<input type="hidden" id="" name="" value=""/>
</form>
<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="close"){
         	parent.closeDialog();
         }
      });
    </script>
</body>
</html>