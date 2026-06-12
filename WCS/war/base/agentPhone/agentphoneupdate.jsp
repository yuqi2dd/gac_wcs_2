<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${agentPhone[thisObj.dsMeta.pkField]}" />"; 
 	var oldPhoneNo = "<c:out value="${agentPhone.phoneNo}" />";
  
   function validateFormNew(rules,className, pkField){
		if(!validateField(rules))
			return false;
		
		var currPhoneNo = $("#phoneNo").val().replace(/(^\s*)|(\s*$)/g,'');
		if(oldPhoneNo !=currPhoneNo){
	         validatePhoneNo(rules);
	    }
	    else
		    form1.submit();	
   }

   function submitform()
   {	
		var rules = {
 				formName:'form1',
 				phoneNo:{minLength: 1,maxLength:8,type:"int"}
			  };
		validateFormNew(rules,"",""); 
   }
     
   function validatePhoneNo(rules)
   {
 	    var phoneNo = $("#phoneNo");
 		var v=phoneNo.val().replace(/(^\s*)|(\s*$)/g,'');
	     var url = getContextPath() + "/base/ajaxpage.jsp?objectName=AgentPhone&objectEvent=CheckPhoneNoExists";
	     url = url +"&phoneNo=" +v;
	     url = url +"&C="+Math.random();
	    $.get(url, function(result){
			result = result.replace(/\r\n/g,'');
			if(result == "Y"){
				var tip = Tips.duplicatePK;
				showTips("phoneNo",phoneNo,tip);
				return false;
			}else{
				form1.submit();
			}
		 });
 	}
</script>

<form name="form1" action="agentphoneviews.jsp?objectName=AgentPhone&objectEvent=Update" method="post">
<input type="hidden" name="sapId" value="<c:out value='${agentPhone.sapId}' />" />
<table class="dataTable table-border">
   <tbody>
     <tr>
		<td class="tdTitle" style="width:220px;"><fmt:message key="AgentPhone.phoneNo"/></td>
		<td><input type="text" value="<c:out value="${agentPhone.phoneNo}"/>" name="phoneNo"
					id="phoneNo" maxlength="8">	
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="isValid"/></td>
		<td>
			<select style="width:160px" id="isValid" name="isValid" size=1 class="select">
			<c:forEach var="codelist" items="${YesOrNo}">
				<option <c:if test="${codelist['id']==agentPhone.isValid}">selected="selected"</c:if> value="<c:out value="${codelist['id']}" />"><c:out value="${codelist['value']}" />
				</option>
			</c:forEach>
			</select>
			</td>
	  </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitform();" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='agentPhonelists.jsp?objectName=AgentPhone&objectEvent=ViewList'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>