<%@ page contentType="text/html;charset=GBK" %>
<%@ page pageEncoding="GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
"http://www.w3.org/TR/html4/loose.dtd">
<%@ include file="../IncludeTop.jsp" %>
<html>
<head>
<meta http-equiv="Content-Type" content="text/html;charset=GBK">
<link href="../css/styles/style.css" rel="stylesheet" type="text/css"> 
<link href="../css/workbench.css" rel="stylesheet" type="text/css" />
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
<title></title>
</head>
<body>
<form name="form1" method="post" action="">
  <table width="90%" border="0" cellpadding="2" cellspacing="1" class="tableBoder" align="center">
	    <tr class="tableTitle1">
	      <th colspan="1" scope="col" ><div align="left"><img src="../images/common/titledot.gif" width="9" height="6"> <fmt:message key='Result'/></div></th>
	    </tr>
	    <tr class="tableContentlist1">
	      <td width="15%"><div align="left"><c:out value="${result}"/></div></td>
	    </tr>
	    <tr class="tableTitle1">
	      <th colspan="5" scope="col" ><div align="left"><img src="../images/common/titledot.gif" width="9" height="6"> <fmt:message key='Script'/></div></th>
	    </tr>
	    <tr class="tableContentlist1">
	      <td width="15%"><div align="left"><c:out value="${content}" escapeXml="false"/></div></td>
	    </tr>
  </table>
  
</form>
</body>
</html>
