<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
 <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "编辑终端用户关系";
 		
function submitform(){
	var rules = {
			  formName:'form1',
			  userId:{minLength: 1,maxLength:20,type:"id"},
			  positionId:{minLength: 10,maxLength:10,type:"id"},
			  terminalId:{minLength:1,maxLength:100,type:"string"},
			
	  };
	validateForm(rules);  
	
}
</script>

<form name="form1" id="form1" action="terminaluserlist.jsp?objectName=TerminalUserManager&objectEvent=Update" method="post">
<input type="hidden" id="id" name="id" value="<c:out value="${terminalUser.id}" />" />

<table class="dataTable table-border">
   <tbody>
   	<tr>
		<td><fmt:message key ='terminalUser.userId'/></td><td><input type="text"  id="userId" name="userId" value="<c:out value="${terminalUser.userId}" />"/></td>
			
	</tr>
	<tr>
		<td><fmt:message key ='terminalUser.terminalId'/></td><td><input type="text"  id="terminalId" name="terminalId" value="<c:out value="${terminalUser.terminalId}" />" size = "60"/></td>
		    
	</tr>
		<tr>
		<td><fmt:message key ='terminalUser.positionId'/></td><td><input type="text"  id="positionId" name="positionId" value="<c:out value="${terminalUser.positionId}" />"/></td>
			
	</tr>
	<tr>
		<td><fmt:message key ='terminalUser.isValid'/></td>
	    <td>
	    <input type="radio" name="isValid" value="Y" <c:if test="${terminalUser.isValid == 'Y'}"> checked="checked"</c:if>/>有效
	    <input type="radio" name="isValid" value="N" <c:if test="${terminalUser.isValid == 'N'}"> checked="checked"</c:if>/>无效
	    </td>
	</tr>
	<tr>
		<td><fmt:message key ='terminalUser.isMonitor'/></td>
	    <td>
	    <input type="radio" name="isMonitor" value="Y" <c:if test="${terminalUser.isMonitor == 'Y'}"> checked="checked"</c:if>/>监控
	    <input type="radio" name="isMonitor" value="N" <c:if test="${terminalUser.isMonitor == 'N'}"> checked="checked"</c:if>/>不监控
	    </td>
	</tr>
	<tr>
		<td><fmt:message key ='terminalUser.isLeader'/></td>
	    <td>
	    <input type="radio" name="isLeader" value="Y" <c:if test="${terminalUser.isLeader == 'Y'}"> checked="checked"</c:if>/>主管
	    <input type="radio" name="isLeader" value="N" <c:if test="${terminalUser.isLeader == 'N'}"> checked="checked"</c:if>/>非主管
	    </td>
	</tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitform();" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='terminaluserlist.jsp?objectName=TerminalUserManager&objectEvent=QueryList'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>