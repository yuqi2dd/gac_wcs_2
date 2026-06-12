<c:set var="fieldname" value="${field.name}"/>
<c:choose>
	<c:when test="${field.updatable == false or field.name == param['$relatedField'] or field.name == param['$relatedShowName']}">
	    <c:if test="${empty field.enumName}" >
			<c:out value="${record[fieldname]}"/>
		</c:if>
		<c:if test="${not empty field.enumName}" >
			<c:out value="${record[field.name][field.nameField]}" />
		</c:if>
	</c:when>	
	<c:when test="${empty field.enumName}">
	<c:if test="${(empty field.maxLength)||((field.maxLength >=0)&&(field.maxLength < 50))}">
		<input type="text" <c:if test="${!isDiff}">style="color:red"</c:if>  name="<c:out value="${field.name}"/>" 
		
		 <c:choose>
		  <c:when test="${field.dataType=='Date'}">
		  value="<fmt:formatDate value="${record[fieldname]}" pattern="yyyy-MM-dd" />"
		 </c:when>
		 <c:when test="${empty field.dataType||field.dataType!='DateTime'}">
		  value="<c:out value="${record[fieldname]}"/>"
		 </c:when>
		 <c:otherwise>
		  value="<fmt:formatDate value="${record[fieldname]}" pattern="yyyy-MM-dd HH:mm:ss" />"
		 </c:otherwise>
		 </c:choose>
		 
		
			showName="<c:out value='${field.showName}' />"
			<c:if test="${(empty field.dataType or field.dataType == 'string') and not column.nullable}">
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
		<textarea name="<c:out value="${field.name}"/>" 
		
		 <c:choose>
		  <c:when test="${field.dataType=='Date'}">
		  value="<fmt:formatDate value="${record[fieldname]}" pattern="yyyy-MM-dd" />"
		 </c:when>
		 <c:when test="${empty field.dataType||field.dataType!='DateTime'}">
		  value="<c:out value="${record[fieldname]}"/>"
		 </c:when>
		 <c:otherwise>
		  value="<fmt:formatDate value="${record[fieldname]}" pattern="yyyy-mm-dd HH:mm:ss" />"
		 </c:otherwise>
		 </c:choose>
		 
		
			showName="<c:out value='${field.showName}' />"
			<c:if test="${(empty field.dataType or field.dataType == 'string') and not field.nullable}">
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
		   <c:if test="${not field.nullable}">
		     require="true"
		   </c:if>
		   <c:if test="${field.nullable}">
		   	require="false"
		   </c:if>	
		   onfocus="parent.moveTo(<c:out value='${FMap[field.name]}'/>)" 	   
		><c:out value="${record[fieldname]}"/></textarea>
	</c:if>
	   
		<c:if test="${(not empty field.dataType)&&((field.dataType=='Date')||(field.dataType=='DateTime'))}">
		<input type="button" class="button" value="<fmt:message key="DateModelInput"/>" name="<c:out value="${field.name}button"/>" onclick="calendar_dt('<c:out value="${field.name}"/>','<c:out value="${field.dataType}"/>')"/>
		<fmt:message key="RightDate"/>:2006-09-09 <c:if test="${field.dataType=='DateTime'}">01:54:21</c:if>
		</c:if>
	</c:when>
	<c:otherwise>
		<select style="width:160px" name="<c:out value="${field.name}"/>" size=1 onfocus="parent.moveTo(<c:out value='${FMap[field.name]}'/>)" >
		   <c:if test="${field.nullable}">
		   	  <option value=""></option>
		   </c:if>
		   <c:set var="list" value="${field.enumDataList}"/>
		   <c:forEach items="${list}" var="codelist">
						<option value="<c:out value="${codelist['id']}"/>"
						   <c:if test="${not empty field.idField}">
						      <c:set var="_id" value="${record[fieldname][field.idField]}" />
						   </c:if>
						   <c:if test="${empty field.idField}">
						   	  <c:set var="_id" value="${record[fieldname]}" />
						   </c:if>
						   
						    <c:if test="${_id == codelist['id']}">selected</c:if>>
						<c:out value="${codelist['value']}"/></option>
			</c:forEach>
		 </select>
	</c:otherwise>
</c:choose>