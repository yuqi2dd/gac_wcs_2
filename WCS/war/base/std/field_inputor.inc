
<c:choose>
	<c:when test="${empty field.enumName}">
		<c:if test="${param['$relatedField'] != field.name}" >
			<c:if test="${(empty field.maxLength)||((field.maxLength >=0)&&(field.maxLength <= 50))}">
				<input 
				<c:choose>
					<c:when test="${not empty field.dataType && field.dataType == 'SafeString'}"> type="password" </c:when>
					<c:otherwise> type="text" </c:otherwise> 
				</c:choose> 
				id="<c:out value="${field.name}"/>" name="<c:out value="${field.name}"/>" value="" showName="<c:out value='${field.showName}' />"
				<c:if test="${(empty field.dataType or field.dataType=='string') and not field.nullable}">
			   		dataType="Require"
				</c:if>
				<c:if test="${not empty field.dataType}">
		     		<c:choose>
		     			<c:when test="${field.dataType=='DateTime'}">
		     				dataType="DateTime"
		     				format="ymd hms"
		     				class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"
		     			</c:when>
		     			<c:when test="${field.dataType=='Date'}">
		     				dataType="Date" class="Wdate" type="text"  onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>'})"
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
		   		<c:if test="${field.minLength > 0}">
		      		minLength="<c:out value="${field.minLength}" />"
		   		</c:if>
		   		<c:if test="${not field.nullable}">
		     		require="true"
		   		</c:if>
		   		<c:if test="${field.nullable}">
		   			require="false"
		   		</c:if>	   
				/>
			</c:if>
			<c:if test="${field.maxLength >	50}">
				<textarea id="<c:out value='${field.name}' />" name="<c:out value="${field.name}"/>" value="<c:out value="${record[fieldname]}"/>"
					showName="<c:out value='${field.showName}' />"
				<c:if test="${(empty field.dataType or field.dataType=='string') and not field.nullable}">
			   		dataType="Require"
				</c:if>
				<c:if test="${not empty field.dataType}">
		     		<c:choose>
		     			<c:when test="${field.dataType=='DateTime'}">
		     				dataType="DateTime"
		     				format="ymd hms"
		     				class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"
		     			</c:when>
		     			<c:when test="${field.dataType=='Date'}">
		     				class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>'})"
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
				></textarea>
			</c:if>
		</c:if>
		<c:if test="${(not empty field.dataType)&&((field.dataType=='Date')||(field.dataType=='DateTime'))}">
		<!--  
		<input type="button" class="buttonSiz" value="<fmt:message key="DateModelInput"/>" name="<c:out value="${field.name}button"/>" onclick="calendar_dt('<c:out value="${field.name}"/>','<c:out value="${field.dataType}"/>')"/>
		-->
		</c:if>
		<c:if test="${param['$relatedField'] == field.name}" >
			<input type="hidden" id="<c:out value='${field.name}' />" name="<c:out value='${field.name}' />" value="<c:out value="${param['$relatedFieldValue']}"/>" />
			<c:out value="${param['$relatedFieldValue']}" />
		</c:if>
	</c:when>
	<c:when test="${param['$relatedField'] == field.name}" >
		<input type="hidden" name="<c:out value='${field.name}' />" value="<c:out value="${param['$relatedFieldValue']}"/>" />
  		<c:out value="${field.enumDataMap[param['$relatedFieldValue']]}" />
	</c:when> 
	<c:when test="${field.enumMetaType=='ResourceManual'}">
		<select style="width:160px" id="<c:out value="${field.name}"/>" name="<c:out value="${field.name}"/>" size=1 class="select">
   		<c:if test="${field.nullable}">
   	  		<option value=""></option>
   		</c:if>
   		<c:set var="list" value="${field.enumDataList}"/>
   		<c:forEach items="${list}" var="codelist">
			<option value="<c:out value="${codelist['id']}"/>">
			<fmt:message key="${codelist['value']}" /></option>
		</c:forEach>
 		</select>
	</c:when>
	<c:otherwise>
		<select style="width:160px" id="<c:out value="${field.name}"/>" name="<c:out value="${field.name}"/>" size=1 class="select">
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