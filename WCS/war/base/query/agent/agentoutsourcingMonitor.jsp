<%@ page contentType="text/html;charset=GBK" %>
<%@ include file="/base/IncludeTop.jsp" %>
<script language="JavaScript" src="../../../base/js/datePicker/WdatePicker.js"></script>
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

function viewQueue(agentName,agentId){
	var goto_page = "/workbench/base/query/agent/outsourcingMonitor.jsp?objectName=OutsourcingMonitorQuery&objectEvent=DoQueryAgent&agentId="+agentId;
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
	
function submitform()
{
	//alert("submit");
	form1.submit();
}

function checkAll(obj,target){
	var val = obj.checked;
	var selIndex = document.getElementsByName(target);
    var sel = false;
    for(var i=0;i<selIndex.length;i++){
    	selIndex[i].checked = val;
    }
}

</script>

<form id="form1" method="post" action="">
<table border="0" width="100%" cellspacing="0" cellpadding="0">
	<tr>
		<td>
			<table width="100%" border="0" cellspacing="0" cellpadding="0">
	  		  <tr>
         		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle01.gif" width="10" height="21"></td>
         		<td valign="bottom" background="/workbench/base/images/common/titlesinglebg.gif"><fmt:message key="AgentMonitor" /></td>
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
    		<td rowspan="2"><fmt:message key="agent.agentName"/></td><td rowspan="2"><fmt:message key="placCount"/></td><td rowspan="2"><fmt:message key="placAmt"/></td><!-- 跨两行的TD -->
    		<td colspan="4" align="center"><fmt:message key="chargeOffReceive"/></td><td colspan="4" align="center"><fmt:message key="nonChargeOffReceive"/></td><td align="center" colspan="2"><fmt:message key="ReveiveSummary"/></td><td rowspan="2"><fmt:message key="RepoVehicleNum"/></td><!-- 上方title -->
    	</tr>
    	<tr>
    		<td><fmt:message key="payoutAcctNum"/></td><td><fmt:message key="payoutAcctAmt"/></td><td><fmt:message key="notPayoutAcctNum"/></td><td><fmt:message key="notPayoutAcctAmt"/></td><!-- 核销还款信息 -->
    		<td><fmt:message key="payoutAcctNum"/></td><td><fmt:message key="payoutAcctAmt"/></td><td><fmt:message key="notPayoutAcctNum"/></td><td><fmt:message key="notPayoutAcctAmt"/></td><!-- 非核销还款信息 -->
    		<td><fmt:message key="acctNum"/></td><td><fmt:message key="amt"/></td><!-- 还款汇总信息 -->
    		<!-- 下方title -->
    	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
    	
    		<tr class="tableContent">
    		 	<%--<td align="right"><a href="javascript:viewQueue('<c:out value="${_row['BATCHNUMBER'] }"/>','<c:out value="${_row['AGENT_ID'] }"/>')"><c:out value="${_row['BATCHNUMBER'] }"/></a></td>
    		 	--%>
    		 	<td align="right">
    		 	<a href="javascript:viewQueue('<c:out value="${_row['AGENT_NAME'] }"/>','<c:out value="${_row['AGENT_ID'] }"/>')">
    		 	<c:out value="${_row['AGENT_NAME'] }"/>
    		 	</a>
    		 	</td>
    		 	<td align="right"><c:out value="${_row['CASE_COUNT']}"/></td>
    		 	<td align="right"><fmt:formatNumber value="${_row['PLAC_AMT'] }" pattern="#,#00.00"/></td>
    		 	
    		 	<!-- 核销还款信息 -->
    		 	<td align="right"><c:out value="${_row['WF_PO_RECEIVE_NUM'] }"/></td>
    		 	<td align="right"><fmt:formatNumber value="${_row['WF_PO_RECEIVE_AMT']}" pattern="#,#00.00"/></td>
    		 	<td align="right"><c:out value="${_row['WF_NPO_RECEIVE_NUM'] }"/></td>
    		 		 	<td align="right"><fmt:formatNumber value="${_row['WF_NPO_RECEIVE_AMT']}" pattern="#,#00.00"/></td>
    		 	<!-- 非核销还款信息 -->
    		 	<td align="right"><c:out value="${_row['GC_PO_RECEIVE_NUM'] }"/></td>
    		 	<td align="right"><fmt:formatNumber value="${_row['GC_PO_RECEIVE_AMT']}" pattern="#,#00.00"/></td>
    		 	<td align="right"><c:out value="${_row['GC_NPO_RECEIVE_NUM'] }"/></td>
    		 		<td align="right"><fmt:formatNumber value="${_row['GC_NPO_RECEIVE_AMT']}" pattern="#,#00.00"/></td>
    		 	<!-- 还款汇总信息 -->
    		 	<td align="right"><c:out value="${_row['SUM_RECEIVPT_NUM'] }"/></td>
    		 	<td align="right"><fmt:formatNumber value="${_row['SUM_RECEIVPT_AMT']}" pattern="#,#00.00"/></td>
    		 	<!-- 收车数量 -->
    		 	<td align="right"><c:out value="${_row['VEHICLE_REPO_NUM'] }"/></td>
    		</tr>
    		
    	</c:forEach>
    	</tr>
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
<%@ include file="/base/std/pager_bar.inc" %>
<!-- 
<input type="button" value="<fmt:message key='goBack'/>" class="button" onclick="goToSearch('<c:out value="${perspective.perspectivePage}"/>');" />
 -->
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