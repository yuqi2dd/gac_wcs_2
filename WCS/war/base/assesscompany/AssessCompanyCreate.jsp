<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
function getReturnData(){
var mobile = $("input[name='mobile']").val();
var phone = $("input[name='phone']").val();
var email = $("input[name='email']").val();
   var re=/[^\x00-\xff]/g;
 if(re.test(mobile)==true){
 alert("<fmt:message key="phoneNo"/><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
  if(re.test(phone)==true){
 alert("<fmt:message key="cacPhone"/><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
   if(re.test(email)==true){
 alert("<fmt:message key="EmailAddress"/><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
	var rules = {
 				  formName:'form1',
				  company:{minLength:1,maxLength:15,type:"string"},
				  contact:{minLength:1,maxLength:10,type:"string"},
				  mobile:{minLength:1,maxLength:11,type:"string"},
				  phone:{minLength:0,maxLength:15,type:"string"},
				  assessner:{minLength:0,maxLength:10,type:"string"},
				  email:{minLength:0,maxLength:30,type:"string"},
				  area:{minLength:0,maxLength:10,type:"string"},
				  address:{minLength:0,maxLength:50,type:"string"},
				  acaDesc:{minLength:0,maxLength:250,type:"string"}
				  
				 
			  };
		validateForm(rules);
	
}
	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
	 		
</script>

<form id="form1" name="form1" action="view.jsp?objectName=AssessCompany&objectEvent=Add" method="post">

<table class="dataTable table-striped table-hover table-border">
   <tbody>
   <c:set var="fi" value="${thisObj.dsMeta.visibleAddableFields}"></c:set>
		<c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field" step="2" varStatus="s">
		
		 <c:if test="${s.last }">
		 <tr>
			<td><c:out value="${field.showName}" /></td>
			<td colspan="3">
				<span class="text-muted">
					<%@ include file="/base/std/field_inputor.inc" %>
				</span>
			</td>
		</tr>
		 </c:if>
		 
		 <c:if test="${!s.last }">
		<tr>
		 	<td><c:out value="${field.showName}" /></td>
			<td>
				<span class="text-muted">
				<%@ include file="/base/std/field_inputor.inc" %>
				</span>
			</td>
			<c:set var="field" value="${fi[s.index + 1]}"></c:set>
			<td><c:out value="${field.showName}" /></td>
			<td>
				<span class="text-muted">
				<%@ include file="/base/std/field_inputor.inc" %>
				</span>
			</td>
		 </c:if>
	 </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="getReturnData()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='list.jsp?objectName=AssessCompany&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>