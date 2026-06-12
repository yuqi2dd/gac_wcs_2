<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="javascript">
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	
function rtn(){
	document.form1.action="./viewRules.jsp?objectName=RuleEngine&objectEvent=ViewRules";
	document.form1.target="_self";
	form1.submit();   
}
function exportExcel(){
    document.form1.target="_blank";
	document.form1.action="<%=basePath%>base/blank.jsp?objectName=RuleSetView&objectEvent=ExportRuleDetail";
	form1.submit();   
}
function viewTable(table){
    document.form1.target="_self";
	document.form1.action="./viewTable.jsp?objectName=RuleSetView&objectEvent=ViewTable&tableName="+table;
	form1.submit();   
}
</script>

<form name="form1" method="post" action="" target="_self">
<table class="dataTable table-striped table-hover table-border">
    <tr>
      <td><div align="right">
      		<a class="btn blue" href="javascript:exportExcel()"><fmt:message key='export'/></a>
      		<a class="btn blue" href="javascript:rtn()"><fmt:message key='Mainmenu'/></a><%--
      	  <input name="Submit3" type="button"  class="button" value="<fmt:message key='export'/>" onClick="exportExcel()"> 
          <input name="Submit2" type="button"  class="button" value="<fmt:message key='Mainmenu'/>" onClick="rtn()"> 
      --%></div></td>
    </tr>
  </table>
  
  <table class="dataTable table-striped table-hover table-border">
    <tr class="tableTitle1">
      <th colspan="2" scope="col" ><div align="left"> <fmt:message key='RulesetInfo'/></div></th>
    </tr>
    <tr>
      <td width="40%" class="tableContentlist1"><div align="center"><fmt:message key='name'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${note}" /></div></td>
    </tr>
    <tr>
      <td class="tableContentlist1"><div align="center"><fmt:message key='description'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${description}" /></div></td>
    </tr>
    <tr>
	  <td class="tableContentlist1"><div align="center"><fmt:message key='version'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${curRuleSetSeq}" />
      </div></td>
    </tr>
    <tr>
	  <td class="tableContentlist1"><div align="center"><fmt:message key='deployType'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${deployMethod}" />
	  </div></td>
    </tr>
    <tr>
	  <td class="tableContentlist1"><div align="center"><fmt:message key='deployTime'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${deployTime}" />
	  </div></td>
    </tr>
    <tr>
      <td class="tableContentlist1"><div align="center"><fmt:message key='modificationInfo'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${modifyInfo}" /></div></td>
    </tr>
    <tr>
      <td class="tableContentlist1"><div align="center"><fmt:message key='ApprovalInfo'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${approveInfo}" /></div></td>
    </tr>
    </table>
  <BR>
  <table class="dataTable table-striped table-hover table-border">
    <tr class="tableTitle1">
      <th colspan="4" scope="col" ><div align="left"><fmt:message key='decisionTable'/></div></th>
    </tr>
    <tr class="tableContentlist1">
      <td width="5%"><div align="center"></div></td>
      <td width="35%"><div align="center"><fmt:message key='name'/></div></td>
      <td><div align="center"><fmt:message key='Status'/></div></td>
      <td width="20%"><div align="center"><fmt:message key='Operation'/></div></td>
    </tr>
	<c:set var="seq" value="0"/>
    <c:forEach items="${tables}" var="item" >
	 	<c:set var="seq" value="${seq + 1}"/>
	    <tr class="tableContent">
	      <td><div align="center"><c:out value="${item.seq}" /></div></td>
	      <td><div align="center"><c:out value="${item.name}" /></div></td>
	      <td><div align="center"><fmt:message key="${item.status}" /></div></td>
	      <td><div align="center"><a href="javascript:viewTable('<c:out value="${item.key}" />')"><fmt:message key='View'/></a></div></td>
	    </tr>
    </c:forEach>
  </table>
  <input name="ruleKey" type="hidden" value="<c:out value="${ruleKey}" />">
  <input name="ruleType" type="hidden" value="<c:out value="${ruleType}" />">
  <p>&nbsp;</p>
  <p>&nbsp;</p>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>