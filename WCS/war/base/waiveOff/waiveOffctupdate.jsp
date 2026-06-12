<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
 <script>
 	function submitForm(){
 		var rules = {
 				  formName:'form1',
 				  maxWaiveAmt:{minLength: 0,maxLength:10,type:"money"}
			  };
		if(!validateField(rules)){
			 return false;
		}
 		form1.submit();
 	}
</script>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<form name="form1" action="waiveOffCTlist.jsp?objectName=CtWaiveOff&objectEvent=Update" method="post">
<input type="hidden" name="<c:out value='${thisObj.dsMeta.pkField}' />"
   value="<c:out value='${pkValue}' />" />
<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleUpdatableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted">
			<%@ include file="/base/std/field_updator.inc" %>
			</span>
		</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitForm()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='waiveOffCTlist.jsp?objectName=CtWaiveOff&objectEvent=ListCtInfo'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>