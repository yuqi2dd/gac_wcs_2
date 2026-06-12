<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="../js/datePicker/WdatePicker.js"></script>
<script language="Javascript">
	var TABLE_NAME = "<fmt:message key='BusinessDateModify'/>";	
</script>
<div style="height:150px; width:100%;float:left;">
<form name="form1" action="<%=basePath%>base/cutover/cutoverswitch.jsp?objectName=CutOverSwitch&objectEvent=CutOverUpdate" method="post">
<table class="dataTable table-striped table-hover">
<tr>
<td align="right" width="50%" >
   	    <fmt:message key='currDate'/>&nbsp
</td>
<td width="50%" >
<input type="text" name="currDate" id="currDate" value="<c:out value="${cutOver.currDate}"/>" readonly/>
</td>
</tr>
<tr>
<td align="right" width="50%" >
   	    <fmt:message key='nextDate'/>&nbsp
</td>
<td width="50%" >
<input type="text" name="nextDate" id="nextDate" onclick="WdatePicker()" value="<c:out value="${cutOver.nextDate}"/>" />
</td>
</tr>
<tr>
<td></td>
<td><input type="submit" class="Button" value="<fmt:message key='OK'/>"/></td>
</tr>
</table>
</form>
</div>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>