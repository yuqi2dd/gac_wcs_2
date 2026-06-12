<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 
var selectValue; 	
function selectAllCheckBox(obj){
   
     if(obj.checked){
          selectValue=obj.value;
          var checkboxObjs=document.getElementsByName("chkCaseId");
	     for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=true;
	        // form1.sendData.value=form1.sendData.value+obj.id+":"+obj.value;      
	    }
     }
}
function deSelectAllCheckBox(){
		selectValue='';
       var checkboxObjs=document.getElementsByName("chkCaseId");
	   for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=false;
	    }
}

function setData(){
	
	   var checkboxObjs=document.getElementsByName("chkCaseId");
	   
	   for(var i=0;i<checkboxObjs.length;i++){
	      var obj=checkboxObjs[i];
	      if(obj.checked)
	         form1.sendData.value=form1.sendData.value+obj.value+";";      
	   }
}

function assign(buttonObj){
		setData();
    	var sendDataValue=form1.sendData.value;
           
         var selectedCases = $('input[name="chkCaseId"]:checked').val();
       if(selectedCases==undefined  || selectedCases==null){
          alert("请选择要派的案件！");
          $("#btnAssignAll").removeAttr("disabled");
          $("#btnAssignPart").removeAttr("disabled");
          return false;
       }   
        var selectedAbs = $('input[name="chkCaseId"][absflag="Y"]:checked').length;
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
			$.post("<%=basePath%>base/ajaxpage.jsp?objectName=OutsourceAssign&objectEvent=CheckAssignOutLitSelected&caseIds="+arr, function(result){
	  			
	  			result = result.replace(/\r\n/g, '');
				if (result =='Y') {
			   		form1.submit();
				}else {
					alert(result);
					return;
				}
			});
         }
       }
       else{
       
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
			$.post("<%=basePath%>base/ajaxpage.jsp?objectName=OutsourceAssign&objectEvent=CheckAssignOutLitSelected&caseIds="+arr, function(result){
	  			
	  			result = result.replace(/\r\n/g, '');
				if (result =='Y') {
			   		form1.submit();
				}else {
					alert(result);
					return;
				}
			});  
       }
       	

} 	

function updatePlacType(caseId){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=OutsourceAssign&objectEvent=UpdatePlacType";
	var placType = $("#placType"+caseId).val();
	var placTypeName = $("#placType"+caseId +" option:selected").attr("text");
	var url = u + "&caseId=" +caseId+"&placType=" + placType + "&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	  if(result.indexOf("true")>-1){
	  	$("#placName"+caseId).text(placTypeName);
	  	$("#ajaxResult").attr("value", result);
	  	var str = "("+$("#ajaxResult").attr("value")+")";
		var retJson = eval(str);
		$("#placAmount"+caseId).text(retJson.placAmount);
	  }else{
	  	alert(result);
	  }
	 });
}
 	
function updatePosition(caseId){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=OutsourceAssign&objectEvent=UpdatePositionOutLit";
	var positionId = $("#s"+caseId).val();
	var positionName = $("#s"+caseId +" option:selected").attr("text");
	var url = u + "&caseId=" +caseId+"&positionId=" + positionId + "&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	  if(result.indexOf("OK")>-1){
	  	$("#p"+caseId).text(positionName);
	  }else{
	  	alert("<fmt:message key ='dueDateNullError'/>");
	  }
	 });
}

function updateOutsourceDueDate(caseId){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=OutsourceAssign&objectEvent=UpdateDueDate";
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
function updateLitigaDueDate(caseId){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=LitigaCaseAssign&objectEvent=UpdateDueDate";
	var dueDate = $("#ln"+caseId).val();
	var url = u + "&caseId=" +caseId+"&dueDate=" + dueDate + "&r="+Math.random();
	$.get(url, function(result){
	  //alert(result+"yy");
	  if(result.indexOf("OK")>-1){
	  	$("#lt"+caseId).text(dueDate);
	  }else{
	  	alert("<fmt:message key ='dueDateNullError'/>");
	  }
	 });
}

function viewCaseInfo(caseId,contractNo){
 	
	   var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView";
	url = url + "&caseId="+caseId +"&contractNo="+contractNo;
parent.showDialog(window,1100,600,"caseInfo",url);
}
</script>
<form name="form1" id="form1" method="post" action="assignresult.jsp?objectName=OutsourceAssign&objectEvent=AssignOutLitSelected">
<input type="hidden" id="ajaxResult"/>
<table class="dataTable" >
	<tbody>
   	   <tr>
   	    <td><input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/></td>
   	    <input type="hidden" name="sendData" value="">   	    
   	    </td>
   	   </tr>
   	</tbody>
</table>
<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th><fmt:message key="selectOp"/></th>
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="customerName" /></th>
				<th><fmt:message key="CaseSum.stateNme" /></th>
				<th><fmt:message key="repossStatus" /></th>
				<th><fmt:message key="outsourcetaskCategoryId" /></th>
				<th><fmt:message key="overdueDD" /></th>
				<th><fmt:message key="placType" /></th>
				<th><fmt:message key="placAmount" /></th>
				<th><fmt:message key="PositionName" /></th>
				<th><fmt:message key="outsourceRebackDate" /></th>
				<th><fmt:message key="litigataskCategoryId"/>
				<th><fmt:message key="ABSFlag"/></th>
				<th><fmt:message key="litigaRebackDate" /></th>
				
			</tr>
		</thead>
		<tbody>
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
			<tr>
				<td>
		     <input type="checkBox" name="chkCaseId" 
			id="<c:out value='${_row[0].caseId}'/>" value="<c:out value='${_row[0].caseId}'/>"  absflag="<c:out value="${_row[8]}" default="N"/>"
			class="noBorder" />
		     </td>
		     	<td><a  href="javascript:viewCaseInfo('<c:out value="${_row[0].caseId}"/>', '<c:out value="${_row[0].contractNo}"/>')"><c:out value="${_row[0].contractNo}"/></a></td>
				<td><c:out value="${_row[4]}"/></td>
				<td><c:out value="${_row[3]}"/></td>
				<td><c:out value="${_row[6]}"/></td>
				<td><c:out value="${categoryMap[_row[5]].taskCategoryNameCn}"/></td>
				<td><c:out value="${_row[7]}"/></td>
				<%--<td><c:out value="${placTypeMap[_row[0].placType]}"/></td>
				--%><td><span id="placName<c:out value="${_row[0].caseId}"/>"><c:out value="${placTypeMap[_row[0].placType]}"/></span>
				<br/>
				<select id="placType<c:out value="${_row[0].caseId}"/>">
				<c:forEach var="plac" items="${placTypeList}" varStatus="vt">
						<option value="<c:out value="${plac.id}"/>" text="<c:out value="${plac.value}"/>" <c:if test="${_row[0].placType==plac.id}">selected</c:if>><c:out value="${plac.value}"/></option>
				</c:forEach>
				</select>
				<input type="button" value="<fmt:message key="OK"/>" onclick="updatePlacType('<c:out value="${_row[0].caseId}"/>')"/></td>
				<td><span id="placAmount<c:out value="${_row[0].caseId}"/>"><c:out value="${_row[0].placAmount}"/></span></td>
				<td><span id="p<c:out value="${_row[0].caseId}"/>"><c:out value="${_row[1]}"/></span><br/>
					<select id="s<c:out value="${_row[0].caseId}"/>">
					<c:forEach var="p" items="${litPositionList}" varStatus="vt">
						<option value="<c:out value="${p.positionId}"/>" text="<c:out value="${p.positionName}"/>"><c:out value="${p.positionName}"/></option>
					</c:forEach>
					</select>
					<input type="button" value="<fmt:message key="OK"/>" onclick="updatePosition('<c:out value="${_row[0].caseId}"/>')"/>
				</td>
				<td><span id="t<c:out value="${_row[0].caseId}"/>"><fmt:formatDate value="${_row[0].dueDate}" pattern="yyyy-MM-dd" /></span><br/>
				<input type="text" id="n<c:out value="${_row[0].caseId}"/>" name="dueDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d',maxDate:'%y-%M-#{%d+180}'})" class="Wdate"/>
					<input type="button" value="<fmt:message key="OK"/>" onclick="updateOutsourceDueDate('<c:out value="${_row[0].caseId}"/>')"/>
				</td>
				<td><c:out value="${categoryMap[_row[2].taskCategoryId].taskCategoryNameCn}"/></td>
				<c:choose>
					<c:when test="${_row[8]!= null && _row[8]== 'Y'}">
					    <td class="tdRed"><c:out value="${_row[8]}"/></td>
					</c:when>
					<c:otherwise>
						<td><c:out value="${_row[8]}"/></td>
					</c:otherwise>
				</c:choose>
				<td><span id="lt<c:out value="${_row[0].caseId}"/>"><fmt:formatDate value="${_row[2].dueDate}" pattern="yyyy-MM-dd" /></span><br/>
				<input type="text" id="ln<c:out value="${_row[0].caseId}"/>" name="dueDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d'})" class="Wdate"/>
					<input type="button" value="<fmt:message key="OK"/>" onclick="updateLitigaDueDate('<c:out value="${_row[0].caseId}"/>')"/>
				</td>
			</tr>
		</c:forEach>
	</tbody>
	</table>
	
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"> <fmt:message key="absCaseList"/></span></div>
    </div>
    <table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
			    <th><fmt:message key="selectOp"/></th>
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="customerName" /></th>
				<th><fmt:message key="CaseSum.stateNme" /></th>
				<th><fmt:message key="repossStatus" /></th>
				<th><fmt:message key="outsourcetaskCategoryId" /></th>
				<th><fmt:message key="overdueDD" /></th>
				<th><fmt:message key="placType" /></th>
				<th><fmt:message key="placAmount" /></th>
				<th><fmt:message key="PositionName" /></th>
				<th><fmt:message key="outsourceRebackDate" /></th>
				<th><fmt:message key="litigataskCategoryId"/>
				<th><fmt:message key="ABSFlag"/></th>
				<th><fmt:message key="litigaRebackDate" /></th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		 <c:if test="${_row[8]!= null && _row[8]== 'Y'}">
			<tr>
			 <td>
		     </td>
		     	<td><a  href="javascript:viewCaseInfo('<c:out value="${_row[0].caseId}"/>', '<c:out value="${_row[0].contractNo}"/>')"><c:out value="${_row[0].contractNo}"/></a></td>
				<td><c:out value="${_row[4]}"/></td>
				<td><c:out value="${_row[3]}"/></td>
				<td><c:out value="${_row[6]}"/></td>
				<td><c:out value="${categoryMap[_row[5]].taskCategoryNameCn}"/></td>
				<td><c:out value="${_row[7]}"/></td>
			   <td><c:out value="${placTypeMap[_row[0].placType]}"/></td>
				<td><c:out value="${_row[0].placAmount}"/></td>
				<td><c:out value="${_row[1]}"/></td>
				<td><fmt:formatDate value="${_row[0].dueDate}" pattern="yyyy-MM-dd" /></td>
				<td><c:out value="${categoryMap[_row[2].taskCategoryId].taskCategoryNameCn}"/></td>
			    <td><c:out value="${_row[8]}"/></td>
				<td><fmt:formatDate value="${_row[2].dueDate}" pattern="yyyy-MM-dd" />
				</td>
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
	  <!--   <button type="button" class="btn blue" onclick="window.location.href='assignresult.jsp?objectName=OutsourceAssign&objectEvent=AssignOutLit'"><fmt:message key="Assign"/></button>     -->       
		<input type="button"  value="<fmt:message key='Assign'/>" class="btn blue" onclick="assign(this)" />
</form>	
<%@ include file="/basepage/module/datalist_footer.jsp" %>
