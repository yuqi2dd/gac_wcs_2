<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="../js/datePicker/WdatePicker.js"></script>
<script language="Javascript">
	var TABLE_NAME = "<fmt:message key='loginControl'/>";	
</script>
<div style="height:150px; width:100%;float:left;">
<form name="form1" action="<%=basePath%>base/quartz/loginControl.jsp?objectName=LoginControl&objectEvent=SetLoginControlState" method="post">
<table class="dataTable table-striped table-hover">
<tr>
<td align="right" width="50%" >
   	    <fmt:message key="loginControlStatus" />
</td>
<td width="50%" >
<select id="flag" name="flag" size="1" style="width:50%;" >
<c:forEach items="${loginControlStatusList}" var="loginControlStatus">
   	    		<option value="<c:out value="${loginControlStatus.id}"/>" <c:if test="${loginControlStatus.id == flag}">selected="true"</c:if>><c:out
						value="${loginControlStatus.value}" /></option>
				</c:forEach>
</select>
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
