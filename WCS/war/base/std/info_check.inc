		
<c:set var="tables" value="${layout.tables}" />

<c:forEach items="${tables}" var="table">
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder"
	align="center">	
	<c:if test="${table.title != null}">
	<tr class="tableTitle1 "><td colspan="<c:out value="${table.totalColspan}"/>">
		<img src="/workbench/images/common/titledot.gif" width="9" height="6" hspace="10" align="absmiddle">
		<c:out value="${table.title}"/>
	</td></tr>	
	</c:if>
	<c:forEach items="${table.rows}" var="row">
	<tr class="tableContent">
	  <c:forEach items="${row.columns}" var="column">
	  <c:set var="field" value="${column.fieldName}" />
	  	<c:choose>
			<c:when test="${column.nameCell}">
			<td colspan="<c:out value="${column.colspan}" />">
<%
infoTypeId = (pageContext.getAttribute("field")).toString();
String infoTypeName = apsCase.getInfoCheck(infoTypeId).getInfoTypeName();
%>
			<div align="center"><%out.print(infoTypeName);%></div>
			</td>
		</c:when>
		<c:otherwise>
		<td colspan="<c:out value="${column.colspan}" />">
			<div align="center">
<%
String isTrue = apsCase.getInfoTrue(apsCase.getInfoCheck(infoTypeId));
if(isTrue == null||isTrue.equals("U")){
    %>
      	<input type="radio" name="<%=infoTypeId%>"  value="Y" /><fmt:message key="actual"/>
      	<input type="radio" name="<%=infoTypeId%>" value="N" /><fmt:message key="illusive"/>  
      	<input type="radio" name="<%=infoTypeId%>" value="U" checked="checked"/><fmt:message key="unknown"/>
     <%
     }
     else
     {
       if(isTrue.equals("Y")){
       %>
      	<input type="radio" name="<%=infoTypeId%>" value="Y" checked="checked" /><fmt:message key="actual"/>
      	<input type="radio" name="<%=infoTypeId%>" value="N" /><fmt:message key="illusive"/>  
      	<input type="radio" name="<%=infoTypeId%>" value="U" /><fmt:message key="unknown"/>
      <%
       }
      else
      {
      %>
      	<input type="radio" name="<%=infoTypeId%>" value="Y" /><fmt:message key="actual"/>
      	<input type="radio" name="<%=infoTypeId%>" value="N" checked="checked" /><fmt:message key="illusive"/>  
      	<input type="radio" name="<%=infoTypeId%>" value="U" /><fmt:message key="unknown"/>
      <%
      }
     }
      %>

			</div>
		</td>
		</c:otherwise>
		</c:choose>
	  </c:forEach>
	</tr>
	</c:forEach>
</table>
</c:forEach>