<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<html>
<script type="text/javascript">
	function getReturnData(){
		parent.closeDialog();
	}
</script>
<body>
<form name="form1" action="#" method="post">
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td>取消减免人</td>
			<td><c:out value="${waiveOffCancel.cancelUser}"/></td>
		</tr>
		<tr>	
			<td>取消减免原因</td>
			<td><c:out value="${waiveOffCancel.cancelReason}"/></td>
		</tr>
		<tr>	
			<td>取消减免时间</td>
			<td><c:out value="${waiveOffCancel.cancelTime}"/></td>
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
         }
      });
    </script>
</body>
</html>
