
<c:choose>
<c:when test="${empty field.enumName}">
<c:if test="${param['$relatedField'] != field.name}" >
<c:if test="${(empty field.maxLength)||((field.maxLength >=0)&&(field.maxLength < 50))}">
<input type="text" name="<c:out value="${field.name}"/>" value="<c:out value="${record[field.name]}"/>"
			showName="<c:out value='${field.showName}' />"
			<c:if test="${empty field.dataType and not column.nullable}">
			   dataType="Require"
			</c:if>
			<c:if test="${not empty field.dataType}">
		     <c:choose>
		     <c:when test="${field.dataType=='DateTime'}">
		     dataType="DateTime"
		     format="ymd hms"
		     </c:when>
		     <c:otherwise>
		     dataType="<c:out value='${field.dataType}'/>"
		     </c:otherwise>
		     </c:choose>
		     </c:if>  
		   <c:if test="${field.maxLength > 0}">
		      maxLength="<c:out value="${field.maxLength}" />"
		   </c:if>
		   <c:if test="${not column.nullable}">
		     require="true"
		   </c:if>
		   <c:if test="${column.nullable}">
		   	require="false"
		   </c:if>
		   
		 onfocus="parent.moveTo(<c:out value='${FMap[field.name]}'/>)"	   
/>
</c:if>
<c:if test="${field.maxLength >= 50}">
<textarea name="<c:out value="${field.name}"/>" value="<c:out value="${record[fieldname]}"/>"
			showName="<c:out value='${field.showName}' />"
			<c:if test="${(empty field.dataType or field.dataType=='string') and not column.nullable}">
			   dataType="Require"
			</c:if>
			<c:if test="${not empty field.dataType}">
		     <c:choose>
		     <c:when test="${field.dataType=='DateTime'}">
		     dataType="DateTime"
		     format="ymd hms"
		     </c:when>
		     <c:otherwise>
		     dataType="<c:out value='${field.dataType}'/>"
		     </c:otherwise>
		     </c:choose>
		     </c:if>  
		   <c:if test="${field.maxLength > 0}">
		      maxLength="<c:out value="${field.maxLength}" />"
		   </c:if>
		   <c:if test="${not column.nullable}">
		     require="true"
		   </c:if>
		   <c:if test="${column.nullable}">
		   	require="false"
		   </c:if>
		 
		 onfocus="parent.moveTo(<c:out value='${FMap[field.name]}'/>)"   
></textarea>
</c:if>
</c:if>
		<c:if test="${(not empty field.dataType)&&((field.dataType=='Date')||(field.dataType=='DateTime'))}">
		<input type="button" class="buttonSiz" value="<fmt:message key="DateModelInput"/>" name="<c:out value="${field.name}button"/>" onclick="calendar_dt('<c:out value="${field.name}"/>','<c:out value="${field.dataType}"/>')"/>
		</c:if>
<c:if test="${param['$relatedField'] == field.name}" >
<input type="hidden" name="<c:out value='${field.name}' />" value="<c:out value="${param['$relatedFieldValue']}"/>" />
	<c:out value="${param['$relatedFieldValue']}" />
</c:if>
</c:when>
<c:when test="${param['$relatedField'] == field.name}" >
<input type="hidden" name="<c:out value='${field.name}' />" value="<c:out value="${param['$relatedFieldValue']}"/>" />
  <c:out value="${field.enumDataMap[param['$relatedFieldValue']]}" />
</c:when> 
<c:otherwise>
<select style="width:160px" name="<c:out value="${field.name}"/>" size=1 class="select" onfocus="parent.moveTo(<c:out value='${FMap[field.name]}'/>)" >
   <c:if test="${field.nullable}">
   	  <option value=""></option>
   </c:if>
   <c:set var="list" value="${field.enumDataList}"/>
   <c:forEach items="${list}" var="codelist">
				<option value="<c:out value="${codelist['id']}"/>">
				<c:out value="${codelist['value']}" /></option>
	</c:forEach>
 </select>
</c:otherwise>
</c:choose>