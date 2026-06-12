<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="javascript">
var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";

function rtn(){
	document.form1.action="./approveRules.jsp?objectName=RuleSetApprove&objectEvent=ViewRules";
	form1.submit();   
}
function viewTable(table){
	document.form1.action="./approveTable.jsp?objectName=RuleSetApprove&objectEvent=ViewTable&tableName="+table;
	form1.submit();   
}


function script(ruleType){
	window.showModalDialog("./testRuleScript.jsp?objectName=RuleSetApprove&objectEvent=ViewScript&ruleType="+ruleType);
}
function approve(){
	if(!confirm('<fmt:message key='Approve'/>?')) return;
	document.form1.action="./approveRules.jsp?objectName=RuleSetApprove&objectEvent=Approve";
	form1.submit();   
}
function reject(){
	if(!confirm('<fmt:message key='Reject'/>?')) return;
	document.form1.action="./approveRules.jsp?objectName=RuleSetApprove&objectEvent=Reject";
	form1.submit();   
}
</script>

<form name="form1" method="post" action="">
<table class="dataTable table-striped table-hover table-border">
    <tr>
      <td><div align="right">          
      	  <input name="Submit2" type="button"  class="button" value="<fmt:message key='TestScript'/>"" onClick="script('<c:out value="${ruleType}" />')">
          <input name="Submit4" type="button"  class="button" value="<fmt:message key='Approve'/>" onClick="approve()">
          <input name="Submit5" type="button"  class="button" value="<fmt:message key='Reject'/>" onClick="reject()">
          <input name="Submit6" type="button"  class="button" value="<fmt:message key='Mainmenu'/>" onClick="rtn()"> 
      </div></td>
    </tr>
  </table>
  <table class="dataTable table-striped table-hover table-border" cellpadding="2" cellspacing="1" align="center">
    <tr class="tableTitle1">
      <th colspan="2" scope="col" ><div align="left"><img src="../images/common/titledot.gif" width="9" height="6"> <fmt:message key='RulesetInfo'/></div></th>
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
      <td class="tableContentlist1"><div align="center"><fmt:message key='Status'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${status}" /></div></td>
    </tr>
    <tr>
      <td class="tableContentlist1"><div align="center"><fmt:message key='modificationInfo'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${modifyInfo}" /></div></td>
    </tr>
    <tr>
      <td class="tableContentlist1"><div align="center"><fmt:message key='ApprovalInfo'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${approveInfo}" /></div></td>
    </tr>
    <tr>
	  <td class="tableContentlist1"><div align="center"><fmt:message key='deployType'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${deployMethod}" />
	  </div></td>
    </tr>
    <tr>
	  <td class="tableContentlist1"><div align="center"><fmt:message key='deployTime'/></div></td>
      <td class="tableContent"><div align="center"><c:out value="${preDeployTime}" />
	  </div></td>
    </tr>
    </table>
    <BR>
    <table class="dataTable table-striped table-hover table-border" cellpadding="2" cellspacing="1" align="center">
    <tr class="tableTitle1">
      <th colspan="5" scope="col" ><div align="left"><img src="../images/common/titledot.gif" width="9" height="6"> <fmt:message key='Attribute'/></div></th>
    </tr>
    <tr class="tableContentlist1">
      <td width="5%"><div align="center"></div></td>
      <td width="35%"><div align="center"><fmt:message key='Entity'/></div></td>
      <td width="40%"><div align="center"><fmt:message key='Attribute'/></div></td>
      <td width="10%"><div align="center"><fmt:message key='Type'/></div></td>
      <td width="10%"><div align="center"><fmt:message key='Unit'/></div></td>
    </tr>
    <c:set var="seq" value="0"/>
	<c:forEach items="${entities}" var="item" >
		<c:forEach items="${item.attrList}" var="attr" >
   			<c:set var="seq" value="${seq + 1}"/>
		    <tr class="tableContent">
				<td><div align="center"><c:out value="${seq}" /></div></td>
				<td><div align="center"><fmt:message key="${attr.entity.note}" /></div></td>
				<td><div align="center"><fmt:message key="${attr.note}"/></div></td>
				<td><div align="center"><fmt:message key="${attr.paramType.note}" /></div></td>
				<td><div align="center"><fmt:message key="${attr.unit}"/></div></td>
			</tr>
		</c:forEach>
	</c:forEach>
  </table>
  <BR>
  <table class="dataTable table-striped table-hover table-border" cellpadding="2" cellspacing="1" align="center">
	    <tr class="tableTitle1">
	      <th colspan="6" scope="col" ><div align="left"><img src="../images/common/titledot.gif" width="9" height="6"> <fmt:message key='ConditionColumn'/></div></th>
	    </tr>
	    <tr class="tableContentlist1">
	      <td width="5%"><div align="center"></div>
	        <div align="center"></div></td>
	      <td width="35%"><div align="center"><fmt:message key='Name'/></div></td>
	      <td width="50%"><div align="center"><fmt:message key='Script'/></div></td>
	      <td width="10%"><div align="center"><fmt:message key='Unit'/></div></td>
	    </tr>
	 <c:set var="seq" value="0"/>
	 <c:forEach items="${results}" var="item" >
	 	<c:set var="seq" value="${seq + 1}"/>
	    <tr class="tableContent">
	      <td><div align="center"><c:out value="${item.seq}" /></div></td>
	      <td><div align="center"><fmt:message key="${item.note}" /></div></td>
	      <td><div align="center"><c:out value="${item.script}" /></div></td>
	      <td><div align="center"><fmt:message key="${item.unit}" /></div></td>
	    </tr>
    </c:forEach>
  </table>
  <BR>
  <table class="dataTable table-striped table-hover table-border" cellpadding="2" cellspacing="1" align="center">
    <tr class="tableTitle1">
      <th colspan="4" scope="col" ><div align="left"><img src="../images/common/titledot.gif" width="9" height="6"> <fmt:message key='decisionTable'/></div></th>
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
	      <td><div align="center"><c:out value="${item.status}" /></div></td>
	      <td>
     			<div align="center"><a href="javascript:viewTable('<c:out value="${item.key}" />')"><fmt:message key='View'/></a></div>
	      </td>
	    </tr>
    </c:forEach>
  </table>
  
  
  <!-- input name="ruleKey" type="hidden" value="<c:out value="${ruleKey}" />" -->
  <input name="ruleType" type="hidden" value="<c:out value="${ruleType}" />">
  <p>&nbsp;</p>
  <p>&nbsp;</p>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
