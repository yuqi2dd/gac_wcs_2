<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
function updatePosition(caseId){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=LitigaCaseAssign&objectEvent=UpdatePosition";
	var positionId = $("#s"+caseId).val();
	var positionName = $("#s"+caseId +" option:selected").attr("text");
	var url = u + "&caseId=" +caseId+"&positionId=" + positionId + "&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	  if(result.indexOf("OK")>-1){
	  	$("#p"+caseId).text(positionName);
	  }else{
	  	alert("Failed");
	  }
	 });
}

function updateDueDate(caseId){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=LitigaCaseAssign&objectEvent=UpdateDueDate";
	var dueDate = $("#n"+caseId).val();
	var url = u + "&caseId=" +caseId+"&dueDate=" + dueDate + "&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	  if(result.indexOf("OK")>-1){
	  	$("#t"+caseId).text(dueDate);
	  }else{
	  	alert("<fmt:message key ='dueDateNullError'/>");
	  }
	 });
}

function canclePreAssign(){
	var sel = document.getElementsByName("chkCaseId");
	var check = false;
	for(var i=0;i<sel.length;i++){
		if(sel[i].checked){
			check = true;
			break;
		}
	}
	if(!check){
		alert("<fmt:message key="PlsSelectedOne"/>!");
		return;
	}
	if(window.confirm("Cancle?"))
		form1.submit();
}
function selectAll(obj){
	var sel = document.getElementsByName("chkCaseId");
	for(var i=0;i<sel.length;i++){
		sel[i].checked = obj.checked;
	}
}

function assign(type){
	if(type=="PART"){
	    var selectedCases = $('input[name="chkCaseId"]:checked').length;
		if (selectedCases == 0){
    	  alert("<fmt:message key="PlsSelectedOne"/>!");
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
       		$.post("<%=basePath%>base/ajaxpage.jsp?objectName=LitigaCaseAssign&objectEvent=CheckAssign&type="+ type+"&caseIds="+arr, function(result){
	  			
	  			result = result.replace(/\r\n/g, '');
				if (result =='Y') {
					form1.action ="assignresult.jsp?objectName=LitigaCaseAssign&objectEvent=Assign&type="+ type;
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
      
    }else 
    {
	    if(confirm("<fmt:message key="Assign"/>?")){
			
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
       		$.post("<%=basePath%>base/ajaxpage.jsp?objectName=LitigaCaseAssign&objectEvent=CheckAssign&type="+ type+"&caseIds="+arr, function(result){
	  			
	  			result = result.replace(/\r\n/g, '');
				if (result =='Y') {
					form1.action ="assignresult.jsp?objectName=LitigaCaseAssign&objectEvent=Assign&type="+ type;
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
 	
	   var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView";
   	url = url + "&caseId="+caseId +"&contractNo="+contractNo;
    parent.showDialog(window,1100,600,"caseInfo",url);
 }

function updateAllPosition(){
	var sel = $('input[name="chkCaseId"]:checked');
	if (sel.length == 0){
		alert("<fmt:message key="PlsSelectedOne"/>!");
		return false;
	}
	var arr = [];
	var index = 0;
	for(var i=0;i<sel.length;i++)
	{
		if(sel[i].checked)
		{
			arr[index++] = sel[i].value;
		}
	}
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=LitigaCaseAssign&objectEvent=UpdateAllPosition";
	var positionId = $("#allPosition").val();
	var positionName = $("#allPosition option:selected").attr("text");
	var url = u + "&positionId=" + positionId + "&r="+Math.random()+"&caseIds="+arr;
	$.get(url, function(result){
		result = result.replace(/\r\n/g, '');
		if (result =='OK') {
			for(var i=0; i<arr.length; i++){
				$("#p"+arr[i]).text(positionName);
			}
			// form1.action ="preassignresult.jsp?objectName=LitigaCaseAssign&objectEvent=ViewAssignResult";
			// form1.submit();
		}else {
			alert(result);
			return;
		}
	});
}
</script>
<form name="form1" action="preassignresult.jsp?objectName=LitigaCaseAssign&objectEvent=CancleAssign"  method="post">
<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th><input type="checkbox" name="chkTriger" onclick="selectAll(this)" value="Y"/></th>
				<th nowrap><fmt:message key="customName" /></th>
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="taskCategoryId" /></th>
				<th nowrap><fmt:message key="overdueDD" /></th>
				<th nowrap><fmt:message key="repossStatus"/></th>
				<th><fmt:message key="outLaw"/></th>
				<th><fmt:message key="preOutLaw"/></th>
				<th nowrap><fmt:message key="ABSFlag"/></th>
				<th><fmt:message key="dueDate" /></th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
			<tr>
				<td><input type="checkbox" name="chkCaseId" value="<c:out value="${_row[0].caseId}"/>" absflag="<c:out value="${_row[5]}" default="N"/>"/></td>
				<td><c:out value="${_row[2]}"/></td>
				<td><a  href="javascript:viewCaseInfo('<c:out value="${_row[0].caseId}"/>', '<c:out value="${_row[0].contractNo}"/>')"><c:out value="${_row[0].contractNo}"/></a></td>
				<td nowrap><c:out value="${categoryMap[_row[0].taskCategoryId].taskCategoryNameCn}"/></td>
				<td><c:out value="${_row[4]}"/></td>
				<td><c:out value="${_row[3]}"/></td> 
				<td><span id="p<c:out value="${_row[0].caseId}"/>"><c:out value="${_row[1]}"/></span>
					<select id="s<c:out value="${_row[0].caseId}"/>">
					<c:forEach var="p" items="${positionList}" varStatus="vt">
						<option value="<c:out value="${p.positionId}"/>" text="<c:out value="${p.positionName}"/>"><c:out value="${p.positionName}"/></option>
					</c:forEach>
					</select>
					<input type="button" value="<fmt:message key="OK"/>" onclick="updatePosition('<c:out value="${_row[0].caseId}"/>')"/>
				</td>
				<td nowrap>
					<c:out value="${allPositionMap[_row[6]]}"/>
				</td>
				<c:choose>
					<c:when test="${_row[5]!= null && _row[5]== 'Y'}">
					    <td class="tdRed">
					</c:when>
					<c:otherwise>
						<td>
					</c:otherwise>
				</c:choose>
				  <c:out value="${_row[5]}"/></td>
				<td nowrap><span id="t<c:out value="${_row[0].caseId}"/>"><fmt:formatDate value="${_row[0].dueDate}" pattern="yyyy-MM-dd" /></span><input type="text" id="n<c:out value="${_row[0].caseId}"/>" name="dueDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d'})" class="Wdate"/>
					<input type="button" value="<fmt:message key="OK"/>" onclick="updateDueDate('<c:out value="${_row[0].caseId}"/>')"/>
				</td>
			</tr>
		</c:forEach>
		<!--add allPositionId setting   -->
		<tr>
			<td colspan="10"><fmt:message key="batchSetPosition"/>:
				<select id="allPosition">
					<c:forEach var="p" items="${positionList}" varStatus="vt">
						<option value="<c:out value="${p.positionId}"/>" text="<c:out value="${p.positionName}"/>"><c:out value="${p.positionName}"/></option>
					</c:forEach>
				</select>
				<input type="button" value="<fmt:message key="OK"/>" onclick="updateAllPosition()"/>
			</td>
		</tr>
	</tbody>
	</table>
	<!--add abscase list   -->
    <div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"> <fmt:message key="absCaseList"/></span></div>
    </div>
    <table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th></th>
				<th><fmt:message key="customName" /></th>
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="taskCategoryId" /></th>
				<th><fmt:message key="overdueDD" /></th>
				<th><fmt:message key="repossStatus"/></th>
				<th><fmt:message key="outLaw"/></th>
				<th><fmt:message key="preOutLaw"/></th>
				<th><fmt:message key="ABSFlag"/></th>
				<th><fmt:message key="dueDate" /></th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		    <c:if test="${_row[5]!= null && _row[5]== 'Y'}">
			<tr>
				<td></td>
				<td><c:out value="${_row[2]}"/></td>
				<td><a  href="javascript:viewCaseInfo('<c:out value="${_row[0].caseId}"/>', '<c:out value="${_row[0].contractNo}"/>')"><c:out value="${_row[0].contractNo}"/></a></td>
				<td><c:out value="${categoryMap[_row[0].taskCategoryId].taskCategoryNameCn}"/></td>
				<td><c:out value="${_row[4]}"/></td>
				<td><c:out value="${_row[3]}"/></td> 
				<td><c:out value="${_row[1]}"/></td>
				<td nowrap>
					<c:out value="${allPositionMap[_row[6]]}"/>
				</td>
			    <td><c:out value="${_row[5]}"/></td> 				
				<td><fmt:formatDate value="${_row[0].dueDate}" pattern="yyyy-MM-dd" /></td>
			</tr>
			</c:if>
		</c:forEach>
	</tbody>
	</table>
	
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
	<div class="form-actions">
	    <button type="button" class="btn blue" onclick="assign('ALL')"><fmt:message key="AssignALL"/></button>
	    <button type="button" class="btn blue" onclick="assign('PART')"><fmt:message key="AssignSelected"/></button>
	    <button type="button" class="btn blue" onclick="canclePreAssign()"><fmt:message key="CalcleAssign"/></button>                              
	</div>
</form>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
