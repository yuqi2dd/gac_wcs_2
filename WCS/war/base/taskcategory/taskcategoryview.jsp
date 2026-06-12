<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME ="<fmt:message key="TaskCategory"/>";
</script>

<table class="dataTable table-border">
   <tbody>
      <tr>
		<td style="width:160px;" class="tdTitle"><fmt:message key="taskCategoryId"/></td>
		<td>
			<c:out value="${taskCategory.taskCategoryId}"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="TaskType"/></td>
		<td>
			<c:out value="${caseType.caseTypeNameCn}"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="taskCategoryNameCn"/></td>
		<td>
			<c:out value="${taskCategory.taskCategoryNameCn}"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="taskCategoryNameEn"/></td>
		<td>
			<c:out value="${taskCategory.taskCategoryNameEn}"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="hangupFlag"/></td>
		<td>
			<c:out value="${taskCategory.hangupFlag}"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="assignMethod"/></td>
		<td>
			<c:out value="${taskCategory.assignMethod}"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="assignStrategy"/></td>
		<td>
			<c:choose>
			<c:when test="${taskCategory.assignStrategy=='COUNTAMOUNTBALANCE'}">
			 	<fmt:message key="COUNTAMOUNTBALANCE"/>
			</c:when>
			<c:otherwise>
				<c:out value="${taskCategory.assignStrategy}"/>
			</c:otherwise>
			</c:choose>
				
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="hand"/></td>
		<td>
			<c:out value="${taskCategory.hand}"/>
		</td>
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
   <button type="submit" onclick="window.location.href='taskcategoryupdate.jsp?objectName=TaskCategory&objectEvent=PreUpdate&taskCategoryId=<c:out value="${taskCategory.taskCategoryId}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Edit"/></button>
   <button type="button" onclick="window.location.href='taskcategorylist.jsp?objectName=TaskCategory&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>