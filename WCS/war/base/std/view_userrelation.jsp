<%@include file="/base/web_engine.jsp" %>
<%@ include file="/base/Messages.jsp"%>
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
  if(confirm(message))
     window.location.replace(url);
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
</script>

<table border="0" width="100%" height="100%" cellspacing="0" cellpadding="0">
	<tr>
		<td width="1%"><img src="/workbench/base/images/common/titlesingle01.gif" width="12" height="21"></td>
		<td width="80%" valign="bottom" background="/workbench/base/images/common/titlesinglebg.gif">
			<a href="<c:out value='${$engineURL.push}&objectEvent=ViewDetail&${thisObj.dsMeta.pkField}=${pkValue}' />"><c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" /></a>
			<%@include file="relation_list.inc" %>&nbsp;	<%@include file="item_nav_bar.inc" %>
		</td>
		<td width="1%" align="right"><img src="/workbench/base/images/common/titlesingle02.gif" width="10" height="21"></td>
		<td  background="/workbench/base/images/common/tabbg.gif"><img src="/workbench/base/images/common/tabdot.gif" width="17" height="21"></td>
     	<td width="1%" align="right" background="/workbench/base/images/common/tabbg.gif"><img src="/workbench/base/images/common/tabconer.gif" width="11" height="21"></td>
	</tr>
	
	<tr height="100%" >
		<td colspan="5" align="top" valign="top">
			<table border="0" width="100%" cellspacing="0" cellpadding="0">
			<tr >
				<td colspan="4">
					<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
					<thead>
						<tr class="tableTitle1 ">
							<!--<td width="15%" align="center"><%@ include file="group_filter.inc" %></td>-->
							<c:forEach var="_hdr" items="${dsMeta.visibleListableFields}" >
								<td width="7%"><div align="center"><c:out value="${_hdr.showName}" /></div></td>
							</c:forEach>
						</tr>
					<thead>
					<tbody>
						<c:forEach var="_row" items="${thisObj.pager.pageData}">
						<tr class="tableContent">
							<c:forEach var="_hdr" items="${dsMeta.visibleListableFields}">
							<td><div align="center"><%@ include file="field_list_viewer.inc" %></div></td>
							</c:forEach>
						</tr>
						</c:forEach>
					</tbody>
					</table>
				</td>
				<td width="1%" background="/workbench/base/images/common/titledot01.gif"><img src="/workbench/base/images/common/titledot01.gif" width="11" height="4"></td>
			</tr>
		
			<tr>
			<td colspan="4">
				<table width="100%" border="0" cellspacing="0" cellpadding="0">
					<tr> 
					<td width="14" background="/workbench/base/images/common/titledot04.gif">
					   <img src="/workbench/base/images/common/titledot05.gif" width="14" height="26"></td>
					<td align="right" background="/workbench/base/images/common/titledot04.gif">
					<fmt:message key="CurrentPage"/>:
					<c:out value="${thisObj.pager.currentPage}"/>&nbsp;&nbsp;&nbsp;<fmt:message key="TotalPage"/>
					<c:out value="${thisObj.pager.pageCount}"/> <fmt:message key="GotoPage"/>
					<input id="moveToPage" type="text" class="input3" value="1" />
					<input name="Go" type="button" class="button" value="Go" 
					onclick="javascript:if(GotoPage(<c:out value="${thisObj.pager.pageCount}"/>,<c:out value="${thisObj.pager.currentPage}"/>)) window.location='<c:out value='${$engineURL.pull}&objectEvent=userPageMoveTo&userid=${pkValue}&relation=${relation.name}&dsMetaName=${dsMeta.name}&moveToPage='/>'+document.getElementById('moveToPage').value"/>
					<input name="Submit" type="button" class="button" value="<fmt:message key="PreviousPage"/>"
					onclick="if(PreviousPage(<c:out value="${thisObj.pager.pageCount}"/>,<c:out value="${thisObj.pager.currentPage}"/>)) window.location='<c:out value='${$engineURL.pull}&objectEvent=userPageMovePrev&userid=${pkValue}&relation=${relation.name}&dsMetaName=${dsMeta.name}'/>'"/>
					<input name="Submit2" type="button" class="button" value="<fmt:message key="NextPage"/>"
					onclick="if(NextPage(<c:out value="${thisObj.pager.pageCount}"/>,<c:out value="${thisObj.pager.currentPage}"/>)) window.location='<c:out value='${$engineURL.pull}&objectEvent=userPageMoveNext&userid=${pkValue}&relation=${relation.name}&dsMetaName=${dsMeta.name}'/>'"/>
		
					</td>
					<td width="16" align="right" background="/workbench/base/images/common/titledot04.gif">
					    <img src="/workbench/base/images/common/titledot03.gif" width="16" height="26"></td>
					</tr>
				</table>
			</td>
			<td width="1%"><img src="/workbench/base/images/common/titledot02.gif" width="11" height="26"></td>
			</tr>
				
	        <tr>
	         	<td colspan="5">
				<table align="right">
				<tr>
					<td width="70%"></td>
					<td width="15%">
						<input type="button" value="<fmt:message key="goBack"/>" class="button" onclick="history.go(-1)" />
					</td>
				</tr>
				</table>
				</td>
			</tr>
			</table>	
		</td>
	</tr>
</table>

