<%@include file="/base/IncludeTop.jsp" %>
<link href="/workbench/base/css/styles/style.css" rel="stylesheet" type="text/css">
<script>
function NextPage(totalpage,curpage){
    if(totalpage==0||curpage==-1||totalpage==curpage)
      {
        //alert("It is already the last page!");
        alert(Message.getMessage('LastPage'));
        return false;
      }
   return true;
}
function PreviousPage(totalpage,curpage){
   if(totalpage==0||curpage==-1||curpage==1)
     {
      //alert("It is already the first page!");
      alert(Message.getMessage('FirstPage'));
      return false;
      }
 
   return true;
}
function deleteRow(url,name,pkValue){
 // var value = pkValue.substring(4,pkValue.length-2);
  var message = Message.getMessage('DeleteConfirm') + name +":" + pkValue;
  if(confirm(message)){
  window.parent.tree1.setIsFresh(true);
     window.location.replace(url);}
}
function GotoPage(totalpase,curpage){
   var cp=document.getElementById('moveToPage').value;
   var cmp=/^[-\+]?\d+(\.\d+)?$/;
   if(!cmp.test(cp))
   {
    alert(Message.getMessage("pageNumError")) ;
    return false;
    }
   if(totalpase<cp||cp<1)
      {
       alert(Message.getMessage("pageNumError")) ;
       return false;
      }
    else if(curpage==cp)
    {
      return false;
    }
    else
     return true;
}
function refresh()
{
	var flag = window.parent.tree1.getIsFresh();
	if (flag)
	    window.parent.tree1.location.reload();
}
refresh();
</script>

<c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
<%@ page import="workbench.core.web.util.*" %>
<%
String relatedNameField = WebEngine.getInstance().getRelatedNameField(request);
WebUtils.removeELListField("_fields",relatedNameField,pageContext);
%>

<table border="0" width="100%" cellspacing="0" cellpadding="0">
	<tr>
		<td>
			<table width="100%" border="0" cellspacing="0" cellpadding="0">
	  		  <tr>
         		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle01.gif" width="10" height="21"></td>
         		<td valign="bottom" background="/workbench/base/images/common/titlesinglebg.gif"><c:out value="${thisObj.dsMeta.showName}" /></td>
         		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle02.gif" width="9" height="21"></td>
        		</tr>
			</table>
		</td>
		<td width="30%" background="/workbench/base/images/common/tabbg.gif"><img src="/workbench/base/images/common/tabdot.gif" width="17" height="21"></td>
     	<td width="11" align="right" background="/workbench/base/images/common/tabbg.gif"><img src="/workbench/base/images/common/tabconer.gif" width="11" height="21"></td>
      		  
	</tr>
	<tr>
		
<!-- --------------------------------Display column's Name and Content--------------------------- -->
		<td colspan="2">
		<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
		<thead>
			<tr class="tableTitle1">
			<c:forEach var="_hdr" items="${_fields}" >
				<td width="7%"><div align="center"><c:out value="${_hdr.showName}" /></div></td>
			</c:forEach>
			</tr>
		<thead>
	<tbody>

		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr class="tableContent">
		<c:if test="${_row['positionId']!=_row['parentPosition']['positionId']}">
		<c:forEach var="_hdr" items="${_fields}" >
			<td><div align="center"><%@ include file="field_list_viewer.inc" %></div></td>
		</c:forEach>
		</c:if>
		</tr>	
		</c:forEach>
	</tbody>
		</table>
	</td>
	<td width="11" background="/workbench/base/images/common/titledot01.gif"><img src="/workbench/base/images/common/titledot01.gif" width="11" height="4"></td>
	</tr>
<!-- ---------------------------------------------------------------------------------- -->
<!-- -------------------------------------Turn page Button--------------------------------------- -->
<tr><td colspan="2">
<table width="100%" border="0" cellspacing="0" cellpadding="0">
<tr> 
<td width="14" background="/workbench/base/images/common/titledot04.gif">
   <img src="/workbench/base/images/common/titledot05.gif" width="14" height="26"></td>
<td align="right" background="/workbench/base/images/common/titledot04.gif">
<%@ include file="pager_bar.inc" %>
</td>
<td width="16" align="right" background="/workbench/base/images/common/titledot04.gif">
    <img src="/workbench/base/images/common/titledot03.gif" width="16" height="26"></td>
</tr>
</table>
  </td>
  <td width="11"><img src="/workbench/base/images/common/titledot02.gif" width="11" height="26"></td>
</tr>
</table>