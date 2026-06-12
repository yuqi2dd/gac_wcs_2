<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="TaskCategory"/>";
 
 	function submitForm(){
 		var rules = {
 				  formName:'form1',
				  taskCategoryId:{minLength: 10,maxLength:10,type:"id"},
				  taskCategoryNameCn:{minLength:1,maxLength: 30,type:"string"},
				  taskCategoryNameEn:{maxLength:40,type:"english"}
			  };
			  //alert('sss');
		validateForm(rules,"net.atos.wcs.entity.task.TaskCategory","taskCategoryId");
		
 	}
 	
</script>

<form name="form1" id="form1" action="<%=basePath %>process.jsp?objectName=TaskCategory&objectEvent=Add" method="post">

<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle" style="width:220px;"><fmt:message key="taskCategoryId"/></td>
		<td>
			<input type="text" maxlength="10"  id="taskCategoryId"  name="taskCategoryId" value=""/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="TaskType"/></td>
		<td>
			<select name="TaskType" id="TaskType">
		<c:forEach var="caseType" items="${caseTypeList}">
				<option value="<c:out value="${caseType.caseTypeId}" />"><c:out value="${caseType.caseTypeNameCn}" /></option>
		</c:forEach>
			</select>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="taskCategoryNameCn"/></td>
		<td>
			<input type="text" id="taskCategoryNameCn" name="taskCategoryNameCn" value=""/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="taskCategoryNameEn"/></td>
		<td>
			<input type="text" id="taskCategoryNameEn" maxlength="40" name="taskCategoryNameEn" value=""/>
		</td>
	  </tr>
	  
	   <tr>
		<td class="tdTitle"><fmt:message key="hangupFlag"/></td>
		<td>
			<select name="hangupFlag" id="hangupFlag">
				<option value="N">N</option>
				<option value="Y">Y</option>
			</select>
		</td>
	  </tr>
	  
	   <tr>
		<td class="tdTitle"><fmt:message key="assignMethod"/></td>
		<td>
			<select name="assignMethod" id="assignMethod">
				<option  value="USER">USER</option>
				<option  value="GROUP">GROUP</option>
			</select>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="assignStrategy"/></td>
		<td>
			<select name="assignStrategy" id="assignStrategy">
				<option value="COUNTAMOUNTBALANCE"><fmt:message key="COUNTAMOUNTBALANCE"/></option>
			</select>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="hand"/></td>
		<td>
			<select name="hand" id="hand">
				<option value="">-</option>
				<option value="1">1</option>
				<option value="2">2</option>
				<option value="3">3</option>
				<option value="4">4</option>
				<option value="5">5</option>
				<option value="6">6</option>
				<option value="7">7</option>
				<option value="8">8</option>
			</select>
		</td>
	  </tr>
	   <tr>
		<td class="tdTitle"><fmt:message key="isSysCategory"/></td>
		<td>
			<select name="isSysCategory" id="isSysCategory">
				<option value="N">N</option>
			</select>
		</td>
	  </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitForm()" class="btn colors"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='taskcategorylist.jsp?objectName=TaskCategory&objectEvent=Query'" class="btn colors"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>