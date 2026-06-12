<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="javascript">
var TABLE_NAME = "<fmt:message key='ApproveAndDeployRulesets'/>";
function approve(key){
	document.form1.action="./approveRule.jsp?objectName=RuleSetApprove&objectEvent=ViewRuleDetail&ruleType="+key;
	form1.submit();   
}
</script>
<form name="form1" method="post" action="">
<table class="dataTable table-striped table-hover table-border" cellpadding="2" cellspacing="1" align="center">
	    <tr class="tableContentlist1">
	    <td width="15%"><div align="center"><fmt:message key='Operation'/></div></td>
	      <td width="5%"><div align="center"></div></td>
	      <td width="15%"><div align="center"><fmt:message key='name'/></div></td>
	      <td width="15%"><div align="center"><fmt:message key='version'/></div></td>
	      <td><div align="center"><fmt:message key='Description'/></div></td>
	      
	    </tr>
	 	<c:set var="seq" value="0"/>
		<c:forEach items="${rules}" var="item" >  
			<c:set var="seq" value="${seq + 1}"/>
		    <tr class="tableContent">
		    <td><div align="center"><a href="javascript:approve('<c:out value="${item.seq}" />')"><fmt:message key='Approve'/></a></div>
		      </td>
		 	  <td><div align="center"><c:out value="${seq}" /></div></td>
		      <td><div align="center"><c:out value="${item.ruleSetName}" /></div></td>
		      <td><div align="center"><c:out value="${item.curRuleSetSeq}" /></div></td>
		      <td><div align="center"><c:out value="${item.description}" /></div></td>
		      
		    </tr>
        </c:forEach>
  </table>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
