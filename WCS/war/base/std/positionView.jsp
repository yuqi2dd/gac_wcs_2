
<%@include file="/base/IncludeTop.jsp" %>
<script language="javascript">
function deleteItem(url,name,pkValue)
{ 
    // var value = pkValue.substring(4,pkValue.length-2);
     var message = Message.getMessage('DeleteConfirm') + name +":" + pkValue;
     
     if(confirm(message)){
     window.parent.tree1.setIsFresh(true);
            window.location = url;}
}
function refresh()
{
	var flag = window.parent.tree1.getIsFresh();
	if (flag)
	    window.parent.tree1.location.reload();
}
refresh();
</script>
<c:if test="${empty record and $engineURL.push.cardPage}">
  <c:set var="record" value="${thisObj.pager.itemData}" />
  <c:set var="pkValue" value="${record[thisObj.dsMeta.pkField]}" />
</c:if>

<%@ include file="/base/tooltips.jsp"%>

<c:set var="_org" value="${record.org.orgId}"/>
<table border="0" width="100%" cellspacing="0" cellpadding="0">
	<tr>
		<td>
			<table width="100%" border="0" cellspacing="0" cellpadding="0">
	  		  <tr>
         		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle01.gif" width="10" height="21"></td>
         		<td valign="bottom" background="/workbench/base/images/common/titlesinglebg.gif"><c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" /><%@include file="relation_list.inc" %>&nbsp;
         			<%@include file="item_nav_bar.inc" %>
         		</td>
         		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle02.gif" width="9" height="21"></td>
        		</tr>
			</table>
		</td>
		<td width="30%" background="/workbench/base/images/common/tabbg.gif"><img src="/workbench/base/images/common/tabdot.gif" width="17" height="21"></td>
     	<td width="11" align="right" background="/workbench/base/images/common/tabbg.gif"><img src="/workbench/base/images/common/tabconer.gif" width="11" height="21"></td>
      		  
	</tr>
 
<!-- --------------------实体字段名称-------------------------->
<tr><td colspan="2">
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
   <c:forEach items="${thisObj.dsMeta.visibleViewableFields}" var="field">
       <tr class="tableContent">
			<td width="20%" class="tableTitle1 "><c:out value="${field.showName}" /></td>
			<td width="80%">
				<div id="<c:out value='${field.name}' />"><%@include file="field_viewer.inc" %></div>
			</td>
		</tr>
	</c:forEach>
</table>
</td>
<td width="11" background="/workbench/base/images/common/titledot01.gif"><img src="/workbench/base/images/common/titledot01.gif" width="11" height="4"></td>
</tr>
<!-- ---------------------------------------------------- -->
<tr><td colspan="2">
	<table width="100%" border="0" cellspacing="0" cellpadding="0">
		<tr> 
          <td width="14" background="/workbench/base/images/common/titledot04.gif"><img src="/workbench/base/images/common/titledot05.gif" width="14" height="26"></td>
          <td align="right" background="/workbench/base/images/common/titledot04.gif">&nbsp;</td>
          <td width="26" align="right" background="/workbench/base/images/common/titledot04.gif"><img src="/workbench/base/images/common/titledot03.gif" width="16" height="26"></td>
        </tr>

	</table>
	</td>
<td width="11"><img src="/workbench/base/images/common/titledot02.gif" width="11" height="26"></td>
</tr>
<!-- --------------------实体字段值----------------------- --->
<tr><td colspan="2">
<table align="right">
	<tr>	<std:urlencode var="_pkValue" value="${pkValue}" />
	<c:if test="${not $engineURL.push.readOnlyPage and not empty record}">
		<td><input type="button" width="100" value="<fmt:message key="modify"/>" class="button"
		onclick="window.location='<c:out value='${$engineURL.push}&objectEvent=PreUpdate&${thisObj.dsMeta.pkField}=${_pkValue}' />'" /></td>
	</c:if>
	     <td><input type="button" width="100" value="<fmt:message key='Add'/>" class="button"
	    	onclick="window.location='<c:out value='${$engineURL.push}&objectEvent=PreAdd&noRequery=true&${thisObj.dsMeta.pkField}=${_pkValue}&org=${_org}' />'" /></td>	
	    	
	    <td><input type="button" value="<fmt:message key="goBack"/>" class="button" onclick="history.go(-1)" /></td>
	    <td><input type="button" value="<fmt:message key="Delete"/>" class="button" onclick="deleteItem('<c:out value="${$engineURL.push}&objectEvent=Remove&${thisObj.dsMeta.pkField}=${_pkValue}" />','<c:out value="${thisObj.dsMeta.showName}"/>','<c:out value="${pkValue}"/>')" /></td>
	    
	</tr>
</table>
</td></tr>
<!-- ---------------------------------------------------- -->
</table>