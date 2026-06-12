<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="changePhone"/>";
</script>

<form name="form1" action="personalinfo.jsp?objectName=User&objectEvent=SavePhoneNum" method="post">

<table class="dataTable table-border">
   <tbody>

      <tr>
		<td class="tdTitle" width="10%"><fmt:message key="UserID"/></td>
		<td>
			<c:out value="${user.userId}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="phoneNum"/></td>
		<td>
			<input type="text" id="phoneNum" name="phoneNum"/>
		</td>
	</tr>
	
   </tbody>
</table>
<div class="form-actions">
  <button type="button" class="btn <%=TABLE_COLOR%>" onclick="savePhone()"><fmt:message key="Save"/></button>
   </div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>


<script>
function savePhone()
{   
	var phone = document.getElementById("phoneNum").value;
	var reg = new RegExp("^[0-9]*$");
	if(!reg.test(phone)){
		alert("<fmt:message key="MustIsDigit"/>!");
	}else if(phone.length != 11){
		alert("<fmt:message key="show11Num"/>!");
	}else{
		form1.submit();
	}
}
   
</script>

