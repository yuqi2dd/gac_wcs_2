<%@ page contentType="text/html;charset=GBK" %>
<%@ include file="/base/IncludeTop.jsp" %>
<script language="JavaScript" src="/workbench/base/js/win.js"></script>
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
function goToSearch(pageUrl){
	window.location=pageUrl;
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
function GotoPage(totalpase,curpage){
   var cp=document.getElementById('moveToPage').value;
   var cmp=/^[-\+]?\d+(\.\d+)?$/;
   if(!cmp.test(cp))
   {
    alert(Message.getMessage("pageNumError")) ;
    return false;
    }
   if(totalpase<cp||cp<=0)
      {
       alert(Message.getMessage("pageNumError")) ;
       return false;
      }
    else if(curpage==cp)
    {
      return false;
    }
  return true;
}

function viewTask(entityId){
	var goto_page = "/workbench/collection/cases/perspective.jsp?objectName=Task&objectEvent=GetCaseFromList&taskId="+entityId+"&entryPoint=leader";
	window.location.href=goto_page+"&";
}
function viewCase(entityId){
	var goto_page= "/workbench/collection/cases/perspectiveForSearch.jsp?style=open&caseId="+entityId;
if(goto_page.indexOf("style=open&")!=-1){
   //js.win.dialog(goto_page+entityId+"&",null,fts,null);
   window.open(goto_page,null,"resizable=yes,location=no,height=600,width=800,status=yes,fullscreen=true,toolbar=no,menubar=no,scrollbars=yes");
   //window.open(goto_page+entityId,null,"resizable=yes,location=no,height=600,width=800,status=yes,fullscreen=true,toolbar=no,menubar=no,scrollbars=yes");
}else if(goto_page!='')
  {
    //window.location.href=goto_page+entityId+"&";
     window.location.href=goto_page+"&";
   }else{
     alert(Message.getMessage('NoDetailInfo'));
   }
}
function ExportResult(){
		var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
		var url=formURLForExport();
		var newW=window.open(url,"",windowFeatures);
		newW.focus();
	}
	function formURLForExport(){
		var url="/workbench/base/blank.jsp?objectName=Query&objectEvent=Export&ExportType=xls";
		return url;
	}
</script>

<form id="form1" method="post">
       <table width="100%">
  		 <tr>
            <td width="10%"><INPUT type="button" name="commit" value="<fmt:message key="Export"/>" onclick="ExportResult()" class="button"></td>
   			<td width="25%"><font color="red"><fmt:message key="BatchExpTips"/></font></td>
          </tr>
      </table> 
<table border="0" width="160%" cellspacing="0" cellpadding="0">
	<tr>
		<td>
			<table width="100%" border="0" cellspacing="0" cellpadding="0">
	  		  <tr>
         		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle01.gif" width="10" height="21"></td>
         		<td valign="bottom" background="/workbench/base/images/common/titlesinglebg.gif"><fmt:message key="${queryType}" />:<c:out value="${thisObj.pager.totalCount}" /></td>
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
    <tbody>
        <tr class="tableTitle">
     <!-- 任务处理连接title -->
     <td><fmt:message key="doTask"/></td>
     <!-- 查看案件title -->
     <td><fmt:message key="view"/></td>
     <c:forEach var="_hr" items="${resultFields}" varStatus="rowLine">
	  <c:if test="${rowLine.index>=1}">
	  <td align="center">
	   <fmt:message key="${_hr}"/>
	  </td>
	  </c:if>
	</c:forEach></tr>
    <c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr class="tableContent">
	     <td>
	     
	     <a href="javascript:viewTask('<c:out value="${_row[0]}"/>')"><fmt:message key="doTask"/> </a><!-- 处理任务 -->
	     </td>
	     <td>
	     <a href="javascript:viewCase('<c:out value="${_row[1]}"/>')"><fmt:message key="view"/> </a><!-- 查看案件 -->
	     </td>
		  <c:forEach var="_col" items="${_row}" varStatus="rowLine">
		  <c:if test="${rowLine.index>=1}">
		  <td align="right">	  
		  			<c:choose>
						<c:when test="${rowLine.index==8 or rowLine.index==17}">	
						<fmt:formatNumber value="${_col}" pattern="#,#00.00"/>
					    </c:when>
					    <c:when test="${(rowLine.index==18 or rowLine.index==19)and _col==null}">	
					              <c:out value="0"/>
					    </c:when>
						<c:otherwise>
						   <c:out value="${_col}"/>
						</c:otherwise>
					</c:choose>				
		  </td>
		  </c:if>
		  </c:forEach>			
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
<%@ include file="/base/std/pager_bar.inc" %><input type="button" value="<fmt:message key='goBack'/>" class="button" onclick="goToSearch('<c:out value="${perspective.perspectivePage}"/>');" />
</td>
<td width="16" align="right" background="/workbench/base/images/common/titledot04.gif">
    <img src="/workbench/base/images/common/titledot03.gif" width="16" height="26"></td>
</tr>
</table>
  </td>
  <td width="11"><img src="/workbench/base/images/common/titledot02.gif" width="11" height="26"></td>
</tr>

</table>
</form>