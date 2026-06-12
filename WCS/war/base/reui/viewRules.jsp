<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key='View'/> <fmt:message key='Rulesets'/>";
 	
function view(key){
	document.form1.action="./viewRule.jsp?objectName=RuleSetView&objectEvent=ViewRuleDetail&ruleType="+key;
	form1.submit();   
}
</script>

<form name="form1" method="post" action="">
<table class="dataTable table-striped table-hover table-border">
<thead>
	    <%--<tr>
	      <th colspan="5" scope="col" ><div align="left"><img src="../images/common/titledot.gif" width="9" height="6"><fmt:message key='View'/> <fmt:message key='Rulesets'/></div></th>
	    </tr>
	    --%><tr>
	    	<th><fmt:message key='Operation'/></th>
	      <th></th>
	      <th><fmt:message key='name'/></th>
	      <th><fmt:message key='version'/></th>
	      <th><fmt:message key='Description'/></th>
	    </tr>
	    </thead>
	<tbody>
	 	<c:set var="seq" value="0"/>
		<c:forEach items="${rules}" var="item" >  
			<c:set var="seq" value="${seq + 1}"/>
		    <tr class="tableContent">
		    <td><div align="center"><a href="javascript:view('<c:out value="${item.seq}" />')"><fmt:message key='View'/></a></div>
		 	  <td><c:out value="${seq}" /></td>
		      <td><c:out value="${item.ruleSetName}" /></td>
		      <td><c:out value="${item.curRuleSetSeq}" /></td>
		      <td><c:out value="${item.description}" /></td>
		      </td>
		    </tr>
        </c:forEach>
        </tbody>
  </table>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
