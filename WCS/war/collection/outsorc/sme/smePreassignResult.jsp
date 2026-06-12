<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
function updatePosition(caseId){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=SMEOutsourceAssign&objectEvent=UpdatePosition";
	var positionId = $("#s"+caseId).val();
	var positionName = $("#s"+caseId +" option:selected").attr("text");
	var url = u + "&caseId=" +caseId+"&positionId=" + positionId + "&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	  if(result.indexOf("OK")>-1){
	  	$("#p"+caseId).text(positionName);
	  }else{
	  	alert(result);
	  }
	 });
}

function updateDueDate(contractNo){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=SMEOutsourceAssign&objectEvent=UpdateDueDate";
	var dueDate = $("#n"+contractNo).val();
	var url = u + "&contractNo=" +contractNo+"&dueDate=" + dueDate + "&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	  if(result.indexOf("OK")>-1){
	  	$("#t"+contractNo).text(dueDate);
	  }else{
	  	alert("<fmt:message key ='dueDateNullError'/>");
	  }
	 });
}

function updatePlacType(contractNo){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=SMEOutsourceAssign&objectEvent=UpdatePlacType";
	var placType = $("#placType"+contractNo).val();
	var placTypeName = $("#placType"+contractNo +" option:selected").attr("text");
	var url = u + "&contractNo=" +contractNo+"&placType=" + placType + "&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	  
	  if(result.indexOf("true")>-1){
	  	$("#placName"+contractNo).text(placTypeName);
	  	$("#ajaxResult").attr("value", result);
	  	var str = "("+$("#ajaxResult").attr("value")+")";
		var retJson = eval(str);
		$("#placAmount"+contractNo).text(retJson.placAmount);
	  }else{
	  	alert(result);
	  }
	 });
}

function selectAll(obj){
	var sel = document.getElementsByName("chkCaseId");
	for(var i=0;i<sel.length;i++){
		sel[i].checked = obj.checked;
	}
	var sel = document.getElementsByName("chkContractNo");
	for(var i=0;i<sel.length;i++){
		sel[i].checked = obj.checked;
	}
}
function selectBp(obj,bpId){
	var sel = document.getElementsByName("chkContractNo");
	for(var i=0;i<sel.length;i++){
		var o = sel[i];
		var p = o.getAttribute("bpid");
		if(p==bpId)
			sel[i].checked = obj.checked;
	}
}
function canclePreAssign(){
	var sel = document.getElementsByName("chkContractNo");
	var check = false;
	for(var i=0;i<sel.length;i++){
		if(sel[i].checked){
			check = true;
			break;
		}
	}
	if(!check)
		return;
	if(window.confirm("Cancle?"))
		form1.submit();
}
function assign(type){
    $("#btnAssignAll").attr("disabled", "true");
    $("#btnAssignPart").attr("disabled", "true");
    
    if(type=="PART"){
       var selectedContractNo = $('input[name="chkContractNo"]:checked').val();
       if(selectedContractNo==undefined  || selectedContractNo==null){
          alert("请选择要派的案件！");
          $("#btnAssignAll").removeAttr("disabled");
          $("#btnAssignPart").removeAttr("disabled");
          return false;
       }
    }
    
    var selectedAbs=0;
    if(type=="PART"){
        var selectedAbs = $('input[name="chkCaseId"][absflag="Y"]:checked').length;
    }else{
         var selectedAbs = $('input[name="chkCaseId"][absflag="Y"]').length;
  
    }
    
    if(selectedAbs!=0)
    {
       if(confirm("<fmt:message key="AbsCaseAssign"/>"))
       {	
       		var sel = document.getElementsByName("chkCaseId");
			
			var arr = [];
			var index = 0;
			for(var i=0;i<sel.length;i++)
			{
			     if(sel[i].checked)
			     {    
			        arr[index++] = sel[i].value;
			     }
			}
       		$.post("<%=basePath%>base/ajaxpage.jsp?objectName=SMEOutsourceAssign&objectEvent=CheckAssignOutLitSelected&type="+ type+"&caseIds="+arr, function(result){
	  			
	  			result = result.replace(/\r\n/g, '');
				if (result =='Y') {
					form1.action ="smeAssignResult.jsp?objectName=SMEOutsourceAssign&objectEvent=Assign&type="+ type;
			   		form1.submit();
				}else {
					alert(result);
					return;
				}
			});
           
       }
       else{
           $("#btnAssignAll").removeAttr("disabled");
           $("#btnAssignPart").removeAttr("disabled");
       }
      
    }else{
	    if(confirm("<fmt:message key="Assign"/>?")){
			var sel = document.getElementsByName("chkContractNo");
			
			var arr = [];
			var index = 0;
			for(var i=0;i<sel.length;i++)
			{
			     if(sel[i].checked)
			     {    
			        arr[index++] = sel[i].value;
			     }
			}
       		$.post("<%=basePath%>base/ajaxpage.jsp?objectName=SMEOutsourceAssign&objectEvent=CheckAssign&type="+ type+"&contractNos="+arr, function(result){
	  			
	  			result = result.replace(/\r\n/g, '');
				if (result =='Y') {
					form1.action ="smeAssignResult.jsp?objectName=SMEOutsourceAssign&objectEvent=Assign&type="+ type;
			   		form1.submit();
				}else {
					alert(result);
					return;
				}
			});
	    }
		else{
		   $("#btnAssignAll").removeAttr("disabled");
	       $("#btnAssignPart").removeAttr("disabled");
		}
	}
	
}

function viewCaseInfo(caseId,contractNo){
	var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView&isOutAssign=Y";
	url = url + "&caseId="+caseId +"&contractNo="+contractNo;
    parent.showDialog(window,1100,600,"caseInfo",url);
}
</script>
<form name="form1" action="smePreassignResult.jsp?objectName=SMEOutsourceAssign&objectEvent=CancleAssign"  method="post">
<input type="hidden" id="ajaxResult"/>
<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th><input type="checkbox" name="chkTriger" onclick="selectAll(this)" value="Y"/></th>
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="overdueDD" /></th>
				<th><fmt:message key="placType" /></th>
				<th><fmt:message key="placAmount" /></th>
				<th><fmt:message key="dueDate" /></th>
			</tr>
		</thead>
		<tbody>
		<c:set var="currBusinessPartnerId"  value="0"/>
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		    <c:if test="${currBusinessPartnerId != _row[0].caseId}">
		      <c:set var="currBusinessPartnerId"  value="${_row[0].caseId}"/>
		      <tr >
		      <td><input type="checkbox" name="chkCaseId" value="<c:out value="${_row[0].caseId}"/>" onclick="selectBp(this,'<c:out value="${_row[0].caseId}"/>')"  /></td>
		      <td colspan="5">
		        <fmt:message key="customName" />:<c:out value="${_row[3]}"/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
		        <fmt:message key="CaseSum.stateNme" />:<c:out value="${_row[2]}"/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
		        <fmt:message key="taskCategoryId" />:<c:out value="${categoryMap[_row[0].taskCategoryId].taskCategoryNameCn}"/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
				<fmt:message key="PositionId" />:<span id="p<c:out value="${_row[0].caseId}"/>"><c:out value="${_row[1]}"/></span>
				<c:if test="${_row[0].assignFlag eq 0 }" >
				<select id="s<c:out value="${_row[0].caseId}"/>">
					<c:forEach var="p" items="${positionList}" varStatus="vt">
						<option value="<c:out value="${p.positionId}"/>" text="<c:out value="${p.positionName}"/>"><c:out value="${p.positionName}"/></option>
					</c:forEach>
				</select>
				<input type="button" value="<fmt:message key="OK"/>" onclick="updatePosition('<c:out value="${_row[0].caseId}"/>')"/>
				</c:if>
		      </td>
		      </tr>
		    </c:if>
			<tr>
				<td><input type="checkbox" name="chkContractNo" value="<c:out value="${_row[0].contractNo}"/>"  bpid="<c:out value="${_row[0].caseId}"/>"/></td>
				<td><a  href="javascript:viewCaseInfo('<c:out value="${_row[0].caseId}"/>', '<c:out value="${_row[0].contractNo}"/>')"><c:out value="${_row[0].contractNo}"/></a></td>
				<td><c:out value="${_row[4]}"/></td>
				<td><span id="placName<c:out value="${_row[0].contractNo}"/>"><c:out value="${placTypeMap[_row[0].placType]}"/></span>
				<select id="placType<c:out value="${_row[0].contractNo}"/>">
				<c:forEach var="plac" items="${placTypeList}" varStatus="vt">
						<option value="<c:out value="${plac.id}"/>" text="<c:out value="${plac.value}"/>" <c:if test="${_row[0].placType==plac.id}">selected</c:if>><c:out value="${plac.value}"/></option>
				</c:forEach>
				</select>
				<input type="button" value="<fmt:message key="OK"/>" onclick="updatePlacType('<c:out value="${_row[0].contractNo}"/>')"/>
				</td>
				<td><span id="placAmount<c:out value="${_row[0].contractNo}"/>"><c:out value="${_row[0].placAmount}"/></span></td>
				
				<td><span id="t<c:out value="${_row[0].contractNo}"/>"><fmt:formatDate value="${_row[0].dueDate}" pattern="yyyy-MM-dd" /></span><input type="text" id="n<c:out value="${_row[0].contractNo}"/>" name="dueDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d',maxDate:'%y-%M-#{%d+180}'})" class="Wdate"/>
					<input type="button" value="<fmt:message key="OK"/>" onclick="updateDueDate('<c:out value="${_row[0].contractNo}"/>')"/>
				</td>
			</tr>
		</c:forEach>
	</tbody>
	</table>
	
	<div class="form-actions">
	    <button type="button" class="btn blue" onclick="assign('ALL')" id="btnAssignAll"><fmt:message key="AssignALL"/></button>
	    <button type="button" class="btn blue" onclick="assign('PART')" id="btnAssignPart"><fmt:message key="AssignSelected"/></button>
	    <button type="button" class="btn blue" onclick="canclePreAssign()"><fmt:message key="CalcleAssign"/></button>                              
	</div>

<%@ include file="/basepage/module/datalist_footer.jsp" %>
<c:if test="${not empty errorList }">
	<br/>
	<fmt:message key="errorAssignList"/>
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th><fmt:message key="errorType" /></th>
				<th><fmt:message key="errorReason" /></th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="err" items="${errorList}" varStatus="vt">
			<tr>
				<td><fmt:message key="${err.errorCode}"/></td>
				<td><c:out value="${err.errorData}"/></td>
			</tr>
		</c:forEach>
	</tbody>
	</table>
</c:if>
</form>
