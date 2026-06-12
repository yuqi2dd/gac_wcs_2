<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<%@page contentType="text/html;charset=GBK" %>
<%
String TABLE_COLOR = "blue"; //green red blue yellow purple 

%>
<script>
var TABLE_NAME =  "<fmt:message key="commissionSettlement"/>"+"<fmt:message key="Apply"/>"
 	
</script>	
<script type="text/javascript">
function checkAll(obj,target){
	var val = obj.checked;
	var selIndex = document.getElementsByName(target);
    var sel = false;
    for(var i=0;i<selIndex.length;i++){
    	selIndex[i].checked = val;
    }
}
function viewApply(applyId){
	
	var url ="<%=basePath %>collection/agentcommission/commissionapplyinfo.jsp?objectName=AgentCommissionFee&objectEvent=ViewCommissionapply&id="+applyId;
	openWin("<fmt:message key="Apply"/>",url);
}
function openWin(name,url){
	parent.showDialog(window,1100,400,name,url);
}
function Export(id){
	var url = "<%=basePath%>base/blank.jsp?objectName=AgentCommissionFee&objectEvent=ExportApply&type=2&id="+id;
	window.open(url );
}
</script>

<form name="form1" action="commissionapprovelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryApplyCommission" method="post">
<table  class="dataTable table-striped table-hover table-border" >

	<tr>
	   <td align="right"><fmt:message key="AgentName"/>:</td>
		<td  align="left" >
		<select id="agentCode" name="agentCode">
					<option  value="" text="" >-</option>
		  <c:forEach var="p" items="${angentList}" varStatus="vt">
		  <c:out value="${p.agentCode}"/> <c:out value="${p.agentName}"/>
						<option value="<c:out value="${p.agentCode}"/>"   <c:if test="${p.agentCode ==  agentCode}">selected="selected"</c:if> /><c:out value="${p.agentName}"/></option>
		  </c:forEach>
		  </select>
   		</td>
		<td align="right"><fmt:message key="AgemtCommissionFee.settlementMonth"/>:</td>
		<td  align="left" >
		  <input type="text" name="settleDate1" id="settleDate" style="width:100px;" value="<c:out value='${settleDate1 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M',dateFmt:'yyyy-MM'})"/>
   		  <fmt:message key="To"/>
   		   <input type="text" name="settleDate2" id="settleDate" style="width:100px;" value="<c:out value='${settleDate2 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M',dateFmt:'yyyy-MM'})"/>
   		  
   		</td>
   		<td align="right"><fmt:message key="AgemtCommissionFee.applyState"/>:</td>
		<td  align="left">
		  <select id="applyState" name ="applyState">
		        <option  value="" text="" >-</option>
				<option <c:if test="${ applyState=='P'}">selected="selected"</c:if> value="P" text="´ý¸´ºË" >´ý¸´ºË</option>
				<option <c:if test="${ applyState=='C'}">selected="selected"</c:if> value="C" text="ÒÑ¸´ºË" >ÒÑ¸´ºË</option>
				<option <c:if test="${ applyState=='Y'}">selected="selected"</c:if> value="Y" text="ÒÑ¹éµµ" >ÒÑ¹éµµ</option>
				<option <c:if test="${ applyState=='N'}">selected="selected"</c:if> value="N" text="¾Ü¾ø" >¾Ü¾ø</option>
			</select>
		</td>
		<td ><input type="submit" class="btn btnSmall colors" value="<fmt:message key='Query'/>"/>
	   </td>
	</tr>
</table>
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<!-- <th style="width:1.5%" align="center"><input type="checkbox" class="noBorder" value="1" onclick="checkAll(this,'feeIdList');" /></th>
		 -->
	<th width="16%">
		<fmt:message key="AgentName" />
	</th>
    <th width="6%">
   		<fmt:message key="AgemtCommissionFee.settlementMonth" />
    </th>
    <th width="7%">
    	<fmt:message key="applyDd" />
    </th>
    <th width="8%">
    	<fmt:message key="AgemtCommissionFee.settlementCount" />
    </th>
    <th width ="6%">
      <fmt:message key="settleAmt" />
	</th>
	<th width ="6%">
	<fmt:message key="AgemtCommissionFee.applyState" />
	</th>
	 <th width ="14%">
	 <fmt:message key="ApprovalMemo" />
	</th>
	 <th width ="6%">
	 <fmt:message key="Operation" />
	</th>
	
	</thead>	
	<c:forEach var="apply" items="${thisObj.pager.pageData}" varStatus="vt" >
    <tr  >
    <!-- 
       <td align="center">
		  <input type='checkbox' name='feeIdList' title="<c:out value="${commissionFee.id}"/>" alt="<c:out value="${commissionFee.settle_state}"/>" value="<c:out value="${commissionFee.id}" />">
		</td>
		 -->
       <td>
        <c:out value="${apply.agent_name}" />
       </td>
        <td>
        <c:out value="${apply.settlement_month}" />
        </td>
        <td>
        <c:out value="${apply.apply_date}" />
       </td>
       <td>
        <c:out value="${apply.settlement_count}" />
       </td>
        <td>
        <c:out value="${apply.commission}" />
       </td>
       <td>
       	 <c:if test="${apply.apply_state eq 'P'}">´ý¸´ºË</c:if>
         <c:if test="${apply.apply_state eq 'C'}">ÒÑ¸´ºË</c:if>
         <c:if test="${apply.apply_state eq 'Y'}">ÒÑ¹éµµ</c:if>
		 <c:if test="${apply.apply_state eq 'N'}">¾Ü¾ø</c:if>
	   </td>
	  
       <td>
        <c:out value="${apply.approval_Memo}" />
       </td>
       <td>
      <a href="#" onclick="viewApply('<c:out value="${apply.id}"/>')"><fmt:message key="View" /></a>|<a href="#" onclick="Export('<c:out value="${apply.id}"/>')"><fmt:message key="export" /></a><c:if test="${apply.apply_state eq 'C'}">|<a href="<%=basePath %>collection/agentcommission/commissionapprove.jsp?objectName=AgentCommissionFee&objectEvent=ViewCommissionapply&id=<c:out value="${apply.id}"/>"><fmt:message key="Archive" /></a></c:if>
       </td>
       
      </tr>
	</c:forEach>			
</table>		
</form>			
<%@ include file="/basepage/module/datalist_footer.jsp" %>
