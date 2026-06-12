<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<script>
 	var TABLE_NAME = "核销期间筛选";
</script>
<BR>
<form id="form1" name="form1" method="post" action='SMEAccountexport.jsp?objectName=SMEWriteOff&objectEvent=ExportAccount'>
	<table class="dataTable table-striped table-hover table-border">
		<tr>
		<td>核销起始日期</td>
		<td> <input type="text" name="writeOffStartDate" id="writeOffStartDate" value="" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d}'})">
		</td></tr>
		<tr>
		<td>核销结束日期</td>
		<td><input type="text" name="writeOffEndDate" id="writeOffEndDate" value="" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d}'})">
		</td></tr>
</table>
</form>


<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>


<script>
function getReturnData(rDiag){
		
		form1.submit();
		parent.closeDialog();
		if(rDiag){
		  rDiag.type="SUBMIT";
		}
	}
jQuery(document).ready(function() {    
   var t = "<c:out value="${type}"/>";
   if(t=="save"){
   	var page = "accountexportlist.jsp?objectName=SMEWriteOff&objectEvent=PreExportAccount";
  	parent.closeDialogRefresh(page);
   }else if(t=="fail"){
  	 alert("核销台帐导出失败！");
  	 parent.closeDialog();
   }
});
</script>