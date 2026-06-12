 <c:remove var="curValue"/>
 <c:set var="curValue" value='_'/>
<c:choose>
<c:when test="${field.dataType=='Date'}">
  <c:forTokens items="${field.name}" delims="." var="current" >
    <c:choose>
    <c:when test="${curValue== '_'}">
   	 <c:set var="curValue" value="${record[current]}"/>
    </c:when>
    <c:when test="${empty curValue}">
    </c:when>
    <c:otherwise>
   		<c:set var="curValue" value="${curValue[current]}"/>
    </c:otherwise>
    </c:choose>
   </c:forTokens>
<fmt:parseDate value="${curValue}" pattern="yyyy-MM-dd" var="testdate"/>
<fmt:formatDate value="${testdate}" pattern="yyyy-MM-dd" />
</c:when>

<c:when test="${field.dataType=='currency'}">
  <c:forTokens items="${field.name}" delims="." var="current" >
    <c:choose>
    <c:when test="${curValue== '_'}">
   	 <c:set var="curValue" value="${record[current]}"/>
    </c:when>
    <c:when test="${empty curValue}">
    </c:when>
    <c:otherwise>
   		<c:set var="curValue" value="${curValue[current]}"/>
    </c:otherwise>
    </c:choose>
   </c:forTokens>
<fmt:formatNumber value="${curValue}" pattern="#,##0.00" />
</c:when>

<c:when test="${field.dataType=='DateTime'}">
  <c:forTokens items="${field.name}" delims="." var="current" >
    <c:choose>
    <c:when test="${curValue== '_'}">
   	 <c:set var="curValue" value="${record[current]}"/>
    </c:when>
    <c:when test="${empty curValue}">
    </c:when>
    <c:otherwise>
   		<c:set var="curValue" value="${curValue[current]}"/>
    </c:otherwise>
    </c:choose>
   </c:forTokens>
<fmt:parseDate value="${curValue}" pattern="yyyy-MM-dd HH:mm:ss" var="testdate"/>
<fmt:formatDate value="${testdate}" pattern="yyyy-MM-dd HH:mm:ss" />
</c:when>
<c:when test="${not empty field.nameField}">
	<c:out value="${record[field.name][field.nameField]}" escapeXml="false"/>
</c:when>
<c:otherwise>
  <c:choose>
	   <c:when test = "${field.name=='password'}">
	      ********
	     </c:when>
	   <c:otherwise>
	<c:forTokens items="${field.name}" delims="." var="current" >
    <c:choose>
    <c:when test="${curValue== '_'}">
   	 <c:set var="curValue" value="${record[current]}"/>
    </c:when>
    <c:when test="${empty curValue}">
    </c:when>
    <c:otherwise>
   		<c:set var="curValue" value="${curValue[current]}"/>
    </c:otherwise>
    </c:choose>
   </c:forTokens>
   <c:choose>
   <c:when test="${field.maxLength==-1}">
   <pre><c:out value="${curValue}" escapeXml="false"/></pre>
   </c:when>
   <c:when test="${not empty field.enumName&&field.enumMetaType=='ResourceManual'}">

	 <c:set var="KeyWord" value="${field.enumDataMap[record[field.name]]}"/>
	 <fmt:message key="${KeyWord}"/>
	<c:set var="showDetailUrl" value="enumName=${field.enumName}&enumValue=${record[field.name]}"/>
	<!-- <c:out value="${field.enumName}"/> -->
   <script>
		
		input_HTML.aHrefObj('<c:out value="${field.enumName}"/>','<c:out value="${showDetailUrl}"/>','<c:out value="${field.name}"/>','<c:out value="${record[field.name]}"/>');
		
    </script>
   </c:when>
   <c:when test="${not empty field.enumName&&field.enumMetaType!='ResourceManual'}">
      <c:set var="showDetailUrl" value="enumName=${field.enumNameI18N}&enumValue=${curValue}"/>
   <script>
		//alert('<c:out value="${field.enumName}"/>:<c:out value="${showDetailUrl}"/>:<c:out value="${field.name}"/>');
		 input_HTML.aHrefObj('<c:out value="${field.enumNameI18N}"/>','<c:out value="${showDetailUrl}"/>','<c:out value="${field.name}"/>','<c:out value="${curValue}"/> ');
    </script>
   </c:when>
   <c:otherwise>
  	 <c:out value="${curValue}" escapeXml="false"/>
   </c:otherwise>
   </c:choose>
   </c:otherwise>
   </c:choose>
</c:otherwise>
</c:choose>