<c:set var="fieldname" value="${field.name}"/>
<c:choose>
	<c:when test="${field.updatable == false or field.name == param['$relatedField'] or field.name == param['$relatedShowName']}">
	    <c:if test="${empty field.enumName}" >
			<c:out value="${record[fieldname]}" escapeXml="false"/>
		</c:if>
		<c:if test="${not empty field.enumName}" >
			<c:out value="${record[field.name][field.nameField]}" escapeXml="false"/>
		</c:if>
	</c:when>	
	<c:when test="${empty field.enumName}">
	<c:if test="${(empty field.maxLength)||((field.maxLength >=0)&&(field.maxLength < 70))}">
	   <c:choose>
	     <c:when test = "${field.name=='password'}">
	        <input type="password" 
	     </c:when>
	     <c:otherwise>
	        <input type="text" 
		 </c:otherwise>
	   </c:choose>
		 
		 id="<c:out value="${field.name}"/>" name="<c:out value="${field.name}"/>" 	
		  	
		 <c:choose>
		  <c:when test="${field.dataType=='Date'}">
		  value="<fmt:formatDate value="${record[fieldname]}" pattern="yyyy-MM-dd"/>" class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>'})"
		 </c:when>
		 <c:when test="${empty field.dataType||field.dataType!='DateTime'}">
		  value="<c:out value="${record[fieldname]}" escapeXml="false"/>"
		 </c:when>
		 <c:otherwise>
		  value="<fmt:formatDate value="${record[fieldname]}" pattern="yyyy-MM-dd HH:mm:ss" />" class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"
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
		     <c:when test="${field.dataType=='Range'}">
		      dataType="Range"
		      max="<c:out value='${field.maxRange}'/>"
		      min="<c:out value='${field.minRange}'/>"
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
		/>
	</c:if>
	
		<c:if test="${field.maxLength >= 70}">
		<textarea name="<c:out value="${field.name}"/>" id="<c:out value="${field.name}"/>" 
		
		 <c:choose>
		  <c:when test="${field.dataType=='Date'}">
		  value="<fmt:formatDate value="${record[fieldname]}" pattern="yyyy-MM-dd" />" class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>'})"
		 </c:when>
		 <c:when test="${empty field.dataType||field.dataType!='DateTime'}">
		  value="<c:out value="${record[fieldname]}" escapeXml="false"/>"
		 </c:when>
		 <c:otherwise>
		  value="<fmt:formatDate value="${record[fieldname]}" pattern="yyyy-mm-dd HH:mm:ss" />" class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"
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

		   	maxLength="<c:out value='${field.maxLength}'/>"  
		   	<c:if test="${field.maxLength >= 200}">
		      	cols="40"
		      	rows="5" 
		   	</c:if>
		   <c:if test="${not field.nullable}">
		     require="true"
		   </c:if>
		   <c:if test="${field.nullable}">
		   	require="false"
		   </c:if>		   
		><c:out value="${record[fieldname]}" escapeXml="false"/></textarea>
	</c:if>
	   
		<c:if test="${(not empty field.dataType)&&((field.dataType=='Date')||(field.dataType=='DateTime'))}">
		<!--  
		<input type="button" class="button" value="<fmt:message key="DateModelInput"/>" name="<c:out value="${field.name}button"/>" onclick="calendar_dt('<c:out value="${field.name}"/>','<c:out value="${field.dataType}"/>')"/>
		<input type="button" class="button" value="<fmt:message key="DateModelInput"/>" name="<c:out value="${field.name}button"/>" onclick="new WdatePicker(this)"/>
		-->		
		<fmt:message key="RightDate"/>:2006-09-09 <c:if test="${field.dataType=='DateTime'}">01:54:21</c:if>
		</c:if>
	</c:when>
    <c:when test="${field.enumMetaType=='ResourceManual'}">
	     <select style="width:160px" id="<c:out value="${field.name}"/>" name="<c:out value="${field.name}"/>" size=1>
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
						<fmt:message key="${codelist['value']}"/></option>
			</c:forEach>
		 </select>
   </c:when>
	<c:otherwise>
		<select style="width:160px" id="<c:out value="${field.name}"/>" name="<c:out value="${field.name}"/>" size=1>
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