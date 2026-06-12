<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<fmt:message key='eidtTableCondition'/>";
</script>
<script language="javascript">
function add(){
	document.form1.action="./editTableCondition.jsp?objectName=RuleSetEdit&objectEvent=AddConditionDef";
	form1.submit();   
}
function remove(key){
	if(confirm('<fmt:message key='delete'/>?')){
		document.form1.action="./editTableCondition.jsp?objectName=RuleSetEdit&objectEvent=RemoveConditionDef&conditionKey="+key;
		form1.submit();
	}
}
function up(key){
	document.form1.action="./editTableCondition.jsp?objectName=RuleSetEdit&objectEvent=ConditionDefUp&conditionKey="+key;
	form1.submit();   
}
function down(key){
	document.form1.action="./editTableCondition.jsp?objectName=RuleSetEdit&objectEvent=ConditionDefDown&conditionKey="+key;
	form1.submit();   
}
function rtn(){
	document.form1.action="./editRule.jsp?objectName=RuleSetEdit&objectEvent=ViewRuleDetail";
	form1.submit();   
}
function editTable(){
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=ViewTable";
	form1.submit();   
}
</script>

<form name="form1" method="post" action="">
  <table class="dataTable table-striped table-hover table-border">
 	<thead>
	<tr class="tableContentlist1">
	<th ><div align="center"><fmt:message key='Operation'/></div></td>
	    <th><div align="center"><fmt:message key='Attribute'/></div></td>
	    <th ><div align="center"><fmt:message key='Type'/></div></td>
	    <th><div align="center"><fmt:message key='Unit'/></div></td>
	</tr>
	</thead>
    <c:set var="seq" value="0"/>
    <c:forEach items="${condDefs}" var="item" >
		<c:set var="seq" value="${seq + 1}"/>
		<tr class="tableContent">
				    <td><div align="center"><a href="javascript:remove('<c:out value="${item.key}" />')"><fmt:message key='delete'/></a> | <a href="javascript:up('<c:out value="${item.key}" />')"><fmt:message key='Up'/></a> | <a href="javascript:down('<c:out value="${item.key}" />')"><fmt:message key='Down'/></a></div></td>
		    <td><p align="center"><fmt:message key="${item.attribute.entity.note}" />-<fmt:message key="${item.attribute.note}" /></p></td>
		    <td><p align="center"><fmt:message key="${item.attribute.paramType.note}" /></p></td>
		    <td><p align="center"><fmt:message key="${item.attribute.unit}" /></p></td>
		</tr>
	</c:forEach>
  </table>
  <table class="dataTable table-striped table-hover table-border">
    <tr>
      <td><div align="right">
	    <select name="attrName">
		<c:forEach items="${entities}" var="item" >
			<c:forEach items="${item.attrList}" var="attr" >
		        <OPTION value="<c:out value="${attr.attr}" />"><fmt:message key="${item.note}" />-<fmt:message key="${attr.note}" /></OPTION>
		    </c:forEach>
		</c:forEach>
	     </select>
        <input name="tableName" type="hidden" value="<c:out value="${tableName}" />">
        <a class="btn blue" onClick="add()"><fmt:message key='Add'/></a>
        <a class="btn blue" onClick="rtn()"><fmt:message key='Back'/></a>
        <a class="btn blue" onClick="editTable()"><fmt:message key='Edit'/></a>
      </div></td>
    </tr>
  </table>
  <input name="ruleType" type="hidden" value="<c:out value="${ruleType}" />">
</form>
</body>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
