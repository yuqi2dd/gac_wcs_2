<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="javascript">
var TABLE_NAME = "<fmt:message key='decisionTable'/> - <c:out value="${tableNote}" />";

function rtn(){
	document.form1.action="./viewRule.jsp?objectName=RuleSetView&objectEvent=ViewRuleDetail";
	form1.submit();   
}
</script>


<form name="form1" method="post" action="">
  <BR>
  <table class="dataTable table-striped table-hover table-border">
    <tr>
      <td width="5%" class="tableContentlist1"><div align="center"></div></td>
	  <c:forEach items="${condDefs}" var="item" >
	  	<td class="tableContentremark2"><div align="center" ><fmt:message key="${item.attribute.note}" /></div></td>
	  </c:forEach>
	  <c:forEach items="${results}" var="item" >
	    <td class="tableBoderremark2"><div align="center" ><fmt:message key="${item.note}" /></div></td>
	  </c:forEach>	  
    </tr>
    <c:forEach items="${rows}" var="rows" >
    
    <tr>
      <td
      	<c:choose>
			<c:when test="${editRow != null && editRow.row.key == rows.row.key}">
				bgcolor='#FFFFFF'
			</c:when>
			<c:otherwise>
				class="tableContentlist1"
			</c:otherwise>
		</c:choose>
      width="5%"><div align="center"><c:out value="${rows.row.seq}" /></div></td>
	  <c:forEach items="${rows.conditionList}" var="condition" >
	  	<td class="<c:if test="${!condition.invalidVal}">tableContentremark2</c:if><c:if test="${condition.invalidVal}">tableFieldErr</c:if>" <c:if test="${not empty condition.title}">title="<c:out value="${condition.title}" escapeXml="false"/>"</c:if>><div align="center" >
	  		<c:out value="${condition.value}" escapeXml="false"/>
	  		</div></td>
	  </c:forEach>
	  <c:forEach items="${rows.resultList}" var="result" >
	    <td class="<c:if test="${!result.invalidVal}">tableBoderremark2</c:if><c:if test="${result.invalidVal}">tableFieldErr</c:if>" <c:if test="${not empty result.title}">title="<c:out value="${result.title}" escapeXml="false"/>"</c:if>><div align="center" >
	    	<c:out value="${result.value}" escapeXml="false"/>
	    </div></td>
	  </c:forEach>
    </tr>
    </c:forEach>
    
  </table>
   <table class="dataTable table-striped table-hover table-border">
    <tr>
      <td><div align="right">
        <input name="ruleType" type="hidden" value="<c:out value="${ruleType}" />">
        <input name="tableName" type="hidden" value="<c:out value="${tableName}" />">
        <a class="btn blue" href="javascript:rtn()"><fmt:message key='Back'/></a>
        <%--<input name="button2" type="button" class="button" value="<fmt:message key='Back'/>" onClick="rtn()">
      --%></div></td>
    </tr>
   </table>
  <p>
  <p>
  <p>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
