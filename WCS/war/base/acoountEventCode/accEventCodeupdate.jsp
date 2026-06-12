<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript"
	src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

 	var TABLE_NAME = "<fmt:message key="AccountEventCode" />"; 

   function submitform()
   {	
	  var rules = {
	    formName:'form1',
		mainEventType:{minLength: 1,maxLength:10,type:"int"},
		subEventType:{minLength: 1,maxLength:10,type:"int"},
		amountCode:{minLength: 1,maxLength:10,type:"int"},
		mainEventDec:{maxLength:50,type:"string"},
		subEventDec:{maxLength:50,type:"string"},
		amountDec:{maxLength:50,type:"string"}
       };
		validateForm(rules,"",""); 
   }
     
</script>

<form id="form1" name="form1" action="accEventCodeviews.jsp?objectName=AccountEventCode&objectEvent=Update" method="post">
<input type="hidden" name="eventKey" value="<c:out value='${accEventCode.eventKey}' />" />
<table class="dataTable table-border">
   <tbody>
     <tr>
		<td class="tdTitle" style="width:220px;"><fmt:message key="eventKey"/></td>
		<td><c:out value="${accEventCode.eventKey}"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="mainEventType"/></td>
		<td>
			<input type="text" value="<c:out value="${accEventCode.mainEventType}"/>" name="mainEventType"
					id="mainEventType" maxlength="10">	
	    </td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="mainEventDec"/></td>
		<td>
			<input type="text" value="<c:out value="${accEventCode.mainEventDec}"/>" name="mainEventDec"
					id="mainEventDec" maxlength="50">	
	    </td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="subEventType"/></td>
		<td>
			<input type="text" value="<c:out value="${accEventCode.subEventType}"/>" name="subEventType"
					id="subEventType" maxlength="10">	
	    </td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="subEventDec"/></td>
		<td>
			<input type="text" value="<c:out value="${accEventCode.subEventDec}"/>" name="subEventDec"
					id="subEventDec" maxlength="50">	
	    </td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="amountCode"/></td>
		<td>
			<input type="text" value="<c:out value="${accEventCode.amountCode}"/>" name="amountCode"
					id="amountCode" maxlength="10">	
	    </td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="amountDec"/></td>
		<td>
			<input type="text" value="<c:out value="${accEventCode.amountDec}"/>" name="amountDec"
					id="amountDec" maxlength="50">	
	    </td>
	  </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitform();" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=ViewList'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>