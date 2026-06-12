<%@ include file="/basepage/module/datalist_header.jsp"%>
<script language="javascript">
function rtn(){
	document.form1.action="./approveRule.jsp?objectName=RuleSetApprove&objectEvent=ViewRuleDetail";
	form1.submit();   
}
</script>

<form name="form1" method="post" action="">
  <BR>
  <table class="dataTable table-striped table-hover table-border" width="100%" border="0" cellpadding="2" cellspacing="1" align="center">
    <tr class="tableTitle1">
      <th colspan="<c:out value="${colSize+1}" />" scope="col" ><div align="left"><img src="../images/common/titledot.gif" width="9" height="6"><fmt:message key='decisionTable'/> - <c:out value="${tableNote}" />&nbsp;(<fmt:message key='ruleeditcolors'/>)</div></th>
    </tr>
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
	  	<td class="<c:if test="${rows.row.statusCode==null}">tableContentremark2</c:if>
	  	<c:if test="${rows.row.statusCode=='modify'}">ruleTableEdit</c:if>
	  	<c:if test="${rows.row.statusCode=='create'}">ruleTableAdd</c:if>
	  	<c:if test="${rows.row.statusCode=='newAndUpdate'}">ruleTableAddEdit</c:if>
	  	<c:if test="${rows.row.statusCode=='delete'}">ruleTableDelete</c:if>
	  	<c:if test="${condition.invalidVal}">tableFieldErr</c:if>" <c:if test="${not empty condition.title}">title="<c:out value="${condition.title}" escapeXml="false"/>"</c:if>><div align="center" >
	  		<c:out value="${condition.value}" escapeXml="false"/>
	  		</div></td>
	  </c:forEach>
	  <c:forEach items="${rows.resultList}" var="result" >
	    <td class="<c:if test="${rows.row.statusCode==null}">tableBoderremark2</c:if>
	  	<c:if test="${rows.row.statusCode=='modify'}">ruleTableEdit</c:if>
	  	<c:if test="${rows.row.statusCode=='create'}">ruleTableAdd</c:if>
	  	<c:if test="${rows.row.statusCode=='newAndUpdate'}">ruleTableAddEdit</c:if>
	  	<c:if test="${rows.row.statusCode=='delete'}">ruleTableDelete</c:if>
	    <c:if test="${result.invalidVal}">tableFieldErr</c:if>" <c:if test="${not empty result.title}">title="<c:out value="${result.title}" escapeXml="false"/>"</c:if>><div align="center" >
	    	<c:out value="${result.value}" escapeXml="false"/>
	    </div></td>
	  </c:forEach>
    </tr>
    </c:forEach>
    
  </table>
   <table class="dataTable table-striped table-hover table-border" width="100%" border="0" cellpadding="2" cellspacing="1" align="center">
    <tr>
      <td><div align="right">
        <input name="ruleType" type="hidden" value="<c:out value="${ruleType}" />">
        <input name="tableName" type="hidden" value="<c:out value="${tableName}" />">
        <input name="button2" type="button" class="button" value="<fmt:message key='Back'/>" onClick="rtn()">
      </div></td>
    </tr>
   </table>
   
  
 
  <p>
  <p>
  <p>
</form>
