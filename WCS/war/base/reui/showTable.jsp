<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
"http://www.w3.org/TR/html4/loose.dtd">
<%@ page contentType="text/html;charset=GBK" %>
<%@ page pageEncoding="GBK"%>
<%@ include file="../IncludeTop.jsp" %>
<html>
<head>
<script language="javascript">

function rtn(){
	document.form1.action="./historiedRule.jsp?objectName=RuleEngine&objectEvent=ViewRuleDetail";
	form1.submit();   
}
</script>
<meta http-equiv="Content-Type" content="text/html;charset=GBK">
<link href="../css/styles/style.css" rel="stylesheet" type="text/css"> 
<link href="../css/workbench.css" rel="stylesheet" type="text/css" />
<title>查看决策表</title>
</head>
<body onSelectStart="return false;">

<STYLE type=text/css>
#floater {
 LEFT: 400px; POSITION: absolute; TOP: 120px; VISIBILITY: visible; WIDTH: 160px; Z-INDEX: 10
}
</STYLE>

<form name="form1" method="post" action="">
  <BR>
  <table width="80%" border="0" cellpadding="2" cellspacing="1" class="tableBoder" align="center">
    <tr class="tableTitle1">
      <th colspan="<c:out value="${colSize}" />" scope="col" ><div align="left"><img src="images/common/titledot.gif" width="9" height="6">查看决策表 - <c:out value="${tableNote}" /></div></th>
    </tr>
    <tr>
      <td width="5%" class="tableContentlist1"><div align="center"></div></td>
	  <c:forEach items="${condDefs}" var="item" >
	  	<td class="tableContentremark2"><div align="center" ><c:out value="${item.attribute.note}" /></div></td>
	  </c:forEach>
	  <c:forEach items="${results}" var="item" >
	    <td class="tableBoderremark2"><div align="center" ><c:out value="${item.note}" /></div></td>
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
	  	<td class="tableContentremark2" ><div align="center" ><c:out value="${condition}" escapeXml="false"/></div></td>
	  </c:forEach>
	  <c:forEach items="${rows.resultList}" var="result" >
	    <td class="tableBoderremark2"><div align="center" ><c:out value="${result}" escapeXml="false"/></div></td>
	  </c:forEach>
    </tr>
    </c:forEach>
    
  </table>
   <table width="80%" border="0" cellpadding="2" cellspacing="1" align="center">
    <tr>
      <td><div align="right">
        <input name="ruleKey" type="hidden" value="<c:out value="${ruleKey}" />">
        <input name="tableName" type="hidden" value="<c:out value="${tableName}" />">
        <input name="button2" type="button" class="button" value="返回" onClick="rtn()">
      </div></td>
    </tr>
   </table>   

  <p>
  <p>
  <p>
</form>
</body>
</html>
