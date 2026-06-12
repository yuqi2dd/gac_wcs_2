<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="TaskCategory"/>";
 	function submitForm(){
 		var rules = {
 				  formName:'form1',
				  taskCategoryNameCn:{minLength:1,maxLength: 30,type:"string"},
				  taskCategoryNameEn:{maxLength:40,type:"english"}
			  };
		validateForm(rules,"","");
		
 	}
</script>

<form name="form1" id="form1" action="taskcategoryview.jsp?objectName=TaskCategory&objectEvent=Update" method="post">
<input type="hidden" name="taskCategoryId" value="<c:out value="${taskCategory.taskCategoryId}"/>"/>
<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle" style="width:220px;"><fmt:message key="taskCategoryId"/></td>
		<td>
			<c:out value="${taskCategory.taskCategoryId}"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="TaskType"/></td>
		<td><c:choose>
		<c:when test="${taskCategory.isSysCategory!='Y'}">
			<select name="caseTypeId">
			<c:forEach var="caseType" items="${caseTypeList}">
				<option <c:if test="${caseType.caseTypeId==taskCategory.caseTypeId}">selected="selected"</c:if> value="<c:out value="${caseType.caseTypeId}" />"><c:out value="${caseType.caseTypeNameCn}" /></option>
			</c:forEach>
			</select>
		</c:when>
		<c:otherwise><c:out value="${caseType.caseTypeNameCn}"/></c:otherwise>
		</c:choose></td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="taskCategoryNameCn"/></td>
		<td>
			<input type="text" id="taskCategoryNameCn" name="taskCategoryNameCn" value="<c:out value="${taskCategory.taskCategoryNameCn}"/>"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="taskCategoryNameEn"/></td>
		<td>
			<input type="text" id="taskCategoryNameEn" name="taskCategoryNameEn" maxlength="40" value="<c:out value="${taskCategory.taskCategoryNameEn}"/>"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="hangupFlag"/></td>
		<td><c:choose>
		<c:when test="${taskCategory.isSysCategory!='Y'}">
			<select name="hangupFlag">
				<option <c:if test="${'Y'==taskCategory.hangupFlag}">selected="selected"</c:if> value="Y">Y</option>
				<option <c:if test="${'N'==taskCategory.hangupFlag}">selected="selected"</c:if> value="N">N</option>
			</select>
		</c:when>
		<c:otherwise><c:out value="${taskCategory.hangupFlag}"/></c:otherwise>
		</c:choose></td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="assignMethod"/></td>
		<td><c:out value="${taskCategory.assignMethod}"/></td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="assignStrategy"/></td>
		<td><c:choose>
		<c:when test="${taskCategory.isSysCategory!='Y'}">
			<select name="assignStrategy">
				<option <c:if test="${'COUNTAMOUNTBALANCE'==taskCategory.assignStrategy}">selected="selected"</c:if> value="COUNTAMOUNTBALANCE"><fmt:message key="COUNTAMOUNTBALANCE"/></option>
			</select>
		</c:when>
		<c:otherwise>
		<c:choose>
			<c:when test="${taskCategory.assignStrategy=='COUNTAMOUNTBALANCE'}">
			 	<fmt:message key="COUNTAMOUNTBALANCE"/>
			</c:when>
			<c:otherwise>
				<c:out value="${taskCategory.assignStrategy}"/>
			</c:otherwise>
			</c:choose>
		</c:otherwise>
		</c:choose></td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="hand"/></td>
		<td><c:choose>
		<c:when test="${taskCategory.isSysCategory!='Y'}">
			<select name="hand" id="hand">
				<option <c:if test="${taskCategory.hand==''}">selected="selected"</c:if> value="">-</option>
				<option <c:if test="${taskCategory.hand=='1'}">selected="selected"</c:if> value="1">1</option>
				<option <c:if test="${taskCategory.hand=='2'}">selected="selected"</c:if> value="2">2</option>
				<option <c:if test="${taskCategory.hand=='3'}">selected="selected"</c:if> value="3">3</option>
				<option <c:if test="${taskCategory.hand=='4'}">selected="selected"</c:if> value="4">4</option>
				<option <c:if test="${taskCategory.hand=='5'}">selected="selected"</c:if> value="5">5</option>
				<option <c:if test="${taskCategory.hand=='6'}">selected="selected"</c:if> value="6">6</option>
				<option <c:if test="${taskCategory.hand=='7'}">selected="selected"</c:if> value="7">7</option>
				<option <c:if test="${taskCategory.hand=='8'}">selected="selected"</c:if> value="8">8</option>
			</select>
		</c:when>
		<c:otherwise><c:out value="${taskCategory.hand}"/></c:otherwise>
		</c:choose></td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="isSysCategory"/></td>
		<td>
			<c:out value="${taskCategory.isSysCategory}"/>
		</td>
	  </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitForm()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='taskcategorylist.jsp?objectName=TaskCategory&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>