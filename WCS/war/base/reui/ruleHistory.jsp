<%
	String TABLE_COLOR = "blue"; //green red blue yellow purple
%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<script>
	var TABLE_NAME = "<fmt:message key='History'/>"+"-"+"<c:out value="${ruleSetName}" />";
</script>
<script language="javascript">
function view(key){
	document.form1.action="./viewRule.jsp?objectName=RuleSetView&objectEvent=ViewRuleDetail&ruleKey="+key;
	form1.submit();   
}
function edit(key){
	document.form1.action="./editRule.jsp?objectName=RuleSetEdit&objectEvent=ViewHisRuleDetail&ruleKey="+key;
	form1.submit();   
}
function rtn(){
	document.form1.action="./editRules.jsp?objectName=RuleEngine&objectEvent=ViewRules";
	form1.submit();   
}
</script>
<form name="form1" method="post" action="">
  <table class="dataTable table-striped table-hover">
    <tr>
      <td><div align="right">
      <a href="javascript:rtn()"><fmt:message key='Mainmenu'/></a>
      </div></td>
    </tr>
  </table>
  <table class="dataTable table-striped table-hover">
	    <tr class="tableContentlist1">
	    	<td width="15%"><div align="center"><fmt:message key='Operation'/></div></td>
	      <td width="5%"><div align="center"></div></td>
	      <td width="15%"><div align="center"><fmt:message key='version'/></div></td>
	      <td><div align="center"><fmt:message key='deployType'/></div></td>
	      <td><div align="center"><fmt:message key='deployTime'/></div></td>
	      
	    </tr>
	 	<c:set var="seq" value="0"/>
		<c:forEach items="${rules}" var="item" >  
			<c:set var="seq" value="${seq + 1}"/>
		    <tr class="tableContent">
		    	<td><div align="center"><a href="javascript:edit('<c:out value="${item.seq}" />')"><fmt:message key='Edit'/></a></div>
		 	  <td><div align="center"><c:out value="${seq}" /></div></td>
		 	  <td><div align="center">
		 	  <c:if test="${item.seq == version}"><strong></c:if>
		 	  <c:out value="${item.seq}" />
		 	  <c:if test="${item.seq == version}"></strong></c:if>
		 	  </div></td>
		      <td><div align="center"><c:out value="${item.deployMethod}" /></div></td>
		      <td><div align="center"><c:out value="${item.deployTime}" /></div></td>
		      
		      </td>
		    </tr>
        </c:forEach>
  </table>
  <input name="ruleType" type="hidden" value="<c:out value="${ruleType}" />">
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>
