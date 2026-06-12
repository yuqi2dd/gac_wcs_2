<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
	var arr = new Array();
	var intTabIndex =0;
	<c:forEach var="city" items="${cityList}">
	arr[intTabIndex++]= new Array("<c:out value="${city['STATECDE']}"/>","<c:out value="${city['CODE']}"/>","<c:out value="${city['NAME']}"/>");
	</c:forEach>
	function selectProv(obj){
		if(obj.value == "")
			return;
		$("#city").empty();
		$("#city").append("<option value=''>--</option>");
		var flag = false;
		for(var i=0;i<arr.length;i++){
			if(arr[i][0] == obj.value){
				flag = true;
				$("#city").append("<option value='"+arr[i][1]+"'>" + arr[i][2] + "</option>");
			}
			if(flag && arr[i][0] != obj.value)
				break;
		}

	}

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
function updatePosition(caseId){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=OutsourceAssign&objectEvent=UpdatePosition";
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

function updatePositionBatch() {
	var sel = document.getElementsByName("chkCaseId");
	var check = false;
	for(var i=0;i<sel.length;i++){
		if(sel[i].checked){
			check = true;
			break;
		}
	}
	if(!check)
		return;

	if(window.confirm("确认批量修改岗位ID吗?")){
		form1.action ="preassignresultBatch.jsp?objectName=OutsourceAssign&objectEvent=UpdatePositionBatch";
		form1.submit();
	}
}

function updateDueDate(caseId){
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

function updateDueDateBatch(){
	var sel = document.getElementsByName("chkCaseId");
	var check = false;
	for(var i=0;i<sel.length;i++){
		if(sel[i].checked){
			check = true;
			break;
		}
	}
	if(!check)
		return;

	if(window.confirm("确认批量修改退案日期吗?")){
		form1.action ="preassignresultBatch.jsp?objectName=OutsourceAssign&objectEvent=UpdateDueDateBatch";
		form1.submit();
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

function updatePlacTypeBatch(){
	var sel = document.getElementsByName("chkCaseId");
	var check = false;
	for(var i=0;i<sel.length;i++){
		if(sel[i].checked){
			check = true;
			break;
		}
	}
	if(!check)
		return;

	if(window.confirm("确认批量修改外包类型吗?")){
		form1.action ="preassignresultBatch.jsp?objectName=OutsourceAssign&objectEvent=UpdatePlacTypeBatch";
		form1.submit();
	}
}

function selectAll(obj){
	var sel = document.getElementsByName("chkCaseId");
	for(var i=0;i<sel.length;i++){
		sel[i].checked = obj.checked;
	}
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
	if(!check)
		return;
	if(window.confirm("Cancle?"))
		form1.submit();
}
function assign(type){
    $("#btnAssignAll").attr("disabled", "true");
    $("#btnAssignPart").attr("disabled", "true");
    
    if(type=="PART"){
       var selectedCases = $('input[name="chkCaseId"]:checked').val();
       if(selectedCases==undefined  || selectedCases==null){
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
       		$.post("<%=basePath%>base/ajaxpage.jsp?objectName=OutsourceAssign&objectEvent=CheckAssign&type="+ type+"&caseIds="+arr, function(result){
	  			
	  			result = result.replace(/\r\n/g, '');
				if (result =='Y') {
					form1.action ="assignresult.jsp?objectName=OutsourceAssign&objectEvent=Assign&from=batch&type="+ type;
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
       		$.post("<%=basePath%>base/ajaxpage.jsp?objectName=OutsourceAssign&objectEvent=CheckAssign&type="+ type+"&caseIds="+arr, function(result){
	  			
	  			result = result.replace(/\r\n/g, '');
				if (result =='Y') {
					form1.action ="assignresult.jsp?objectName=OutsourceAssign&objectEvent=Assign&from=batch&type="+ type;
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


	function getReturnData(){
		form1.action ="preassignresultBatch.jsp?objectName=OutsourceAssign&objectEvent=ViewAssignResultBatch";
		var rules = {
			formName:'form1',
			regionCde:{minLength:0,maxLength:10,type:"string"},
			state:{minLength:0,maxLength:10,type:"string"},
			overdueDD1:{minLength:0,maxLength:10,type:"int"},
			overdueDD2:{minLength:0,maxLength: 10,type:"int"}
		};
		validateForm(rules,"","");
	}
</script>

<div class="portlet-row">
	<form name="form1" id="form1" action="preassignresult.jsp?objectName=OutsourceAssign&objectEvent=CancleAssign"  method="post">
	<%--<form name="form2" id="form2" action="preassignresultBatch.jsp?objectName=OutsourceAssign&objectEvent=ViewAssignResultBatch" method="post">--%>
		<div class="queryarea" style="font-size:12px">
			<table class="dataTable table-striped table-hover table-border" >
				<tr>
					<td><!-- 区域 -->
						<fmt:message key="CityRegion" />
						<select name="regionCde" id="regionCde">
							<option value="">--</option>
							<c:forEach var="reg" items="${regionList }">
								<option value="<c:out value="${reg.regionCode}"/>" <c:if test="${regionCde==reg.regionCode }">selected</c:if>><c:out value="${reg.regionName}"/></option>
							</c:forEach>
						</select>
					</td>
					<td><!-- 省份 -->
						<fmt:message key="stateCde" />
						<select name="state" id="state" onchange="selectProv(this)">
							<option value="">--</option>
							<c:forEach var="stat" items="${stateList }">
								<option value="<c:out value="${stat['CODE'] }"/>"><c:out value="${stat['NAME'] }"/></option>
							</c:forEach>
						</select>
					</td>
					<td><!-- 城市 -->
						<fmt:message key="cityName" />
						<select name="city" id="city">
						</select>
					</td>
					<td><!-- 手别 -->
						<fmt:message key="lastHand"/>
						<select name="lastHand" id="lastHand">
							<option value=""><c:out value="--"/></option>
							<option value="1" <c:if test="${lastHand=='1' }">selected</c:if>><c:out value="1"/></option>
							<option value="2" <c:if test="${lastHand=='2' }">selected</c:if>><c:out value="2"/></option>
							<option value="3" <c:if test="${lastHand=='3' }">selected</c:if>><c:out value="3"/></option>
							<option value="4" <c:if test="${lastHand=='4' }">selected</c:if>><c:out value="4"/></option>
							<option value="5" <c:if test="${lastHand=='5' }">selected</c:if>><c:out value="5"/></option>
						</select>
					</td>
					<td><!-- 外包类型 -->
						<fmt:message key="placType"/>
						<select name="placType" id="placType">
							<option value=""><c:out value="--"/></option>
							<c:forEach var="plac" items="${placTypeList}" varStatus="vt">
								<option value="<c:out value="${plac.id}"/>" <c:if test="${placType==plac.id}">selected</c:if>><c:out value="${plac.value}"/></option>
							</c:forEach>
						</select>
					</td>
					<td><!-- 逾期天数 -->
						<fmt:message key="CaseSumNew.overdueDD"/>
						<input type="text" name="overdueDD1" id="overdueDD1" style="width:50px;" value="<c:out value='${overdueDD1}'/>"/>
						-
						<input type="text" name="overdueDD2" id="overdueDD2" style="width:50px;" value="<c:out value='${overdueDD2}'/>"/>
					</td>
					<td><!-- 外包金额 -->
						<fmt:message key="placAmount"/>
						<input type="text" name="placAmount1" id="placAmount1" style="width:50px;" value="<c:out value='${placAmount1 }'/>"/>
						-
						<input type="text" name="placAmount2" id="placAmount2" style="width:50px;" value="<c:out value='${placAmount2 }'/>"/>
					</td>
				</tr>
				<tr>
					<td><!-- 欺诈标识 -->
						<fmt:message key="fraudCode"/>
						<select name="fraudCode" id="fraudCode">
							<option value=""><c:out value="--"/></option>
							<option value="0" <c:if test="${fraudCode=='0' }">selected</c:if>><c:out value="是"/></option>
							<option value="1" <c:if test="${fraudCode=='1' }">selected</c:if>><c:out value="否"/></option>
						</select>
					</td>
					<td><!-- 核销标识 -->
						<fmt:message key="CaseSumNew.writeOffFlag"/>
						<select name="writeOffFlag" id="writeOffFlag">
							<option value=""><c:out value="--"/></option>
							<option value="0" <c:if test="${writeOffFlag=='0' }">selected</c:if>><c:out value="已核销"/></option>
							<option value="1" <c:if test="${writeOffFlag=='1' }">selected</c:if>><c:out value="未核销"/></option>
						</select>
					</td>
					<td><!-- VPS标识 -->
						<fmt:message key="VPSFlag"/>
						<select name="vpsFlag" id="vpsFlag">
							<option value=""><c:out value="--"/></option>
							<option value="F" <c:if test="${vpsFlag=='F' }">selected</c:if>><c:out value="F"/></option>
							<option value="T" <c:if test="${vpsFlag=='T' }">selected</c:if>><c:out value="T"/></option>
						</select>
					</td>
					<td><!-- ABS标识 -->
						<fmt:message key="ABSFlag"/>
						<select name="absFlag" id="absFlag">
							<option value=""><c:out value="--"/></option>
							<option value="N" <c:if test="${absFlag=='N' }">selected</c:if>><c:out value="N"/></option>
							<option value="Y" <c:if test="${absFlag=='Y' }">selected</c:if>><c:out value="Y"/></option>
						</select>
					</td>
					<td><!-- 收车标识 -->
						<fmt:message key="RepossessionFlag"/>
						<select name="repossStatus" id="absFlag">
							<option value=""><c:out value="--"/></option>
							<option value="N" <c:if test="${repossStatus=='N' }">selected</c:if>><c:out value="未收车"/></option>
							<option value="Y" <c:if test="${repossStatus=='Y' }">selected</c:if>><c:out value="已收车"/></option>
							<option value="P" <c:if test="${repossStatus=='P' }">selected</c:if>><c:out value="已放车"/></option>
						</select>
					</td>
					<td><!-- 免抵押标识 -->
						<fmt:message key="mortageFlag"/>
						<select name="mortageFlag" id="mortageFlag">
							<option value=""><c:out value="--"/></option>
							<option value="N" <c:if test="${mortageFlag=='N' }">selected</c:if>><c:out value="N"/></option>
							<option value="Y" <c:if test="${mortageFlag=='Y' }">selected</c:if>><c:out value="Y"/></option>
						</select>
					</td>
					<td><!-- 风险标识 -->
						<fmt:message key="riskCode"/>
						<select name="riskLevel" id="riskLevel">
							<option value=""><c:out value="--"/></option>
							<option value="1" <c:if test="${riskLevel=='1' }">selected</c:if>><c:out value="1"/></option>
							<option value="2" <c:if test="${riskLevel=='2' }">selected</c:if>><c:out value="2"/></option>
							<option value="3" <c:if test="${riskLevel=='3' }">selected</c:if>><c:out value="3"/></option>
							<option value="4" <c:if test="${riskLevel=='4' }">selected</c:if>><c:out value="4"/></option>
							<option value="5" <c:if test="${riskLevel=='5' }">selected</c:if>><c:out value="5"/></option>
							<option value="L" <c:if test="${riskLevel=='L' }">selected</c:if>><c:out value="L"/></option>
							<option value="H" <c:if test="${riskLevel=='H' }">selected</c:if>><c:out value="H"/></option>
						</select>
					</td>
				</tr>
				<tr>
					<td colspan="7">
						<input type="button" class="btn btnSmall colors" value="<fmt:message key='Query'/>" onclick="getReturnData()"/>
					</td>
				</tr>
			</table>
		</div>
	<%--</form>--%>
</div>


<input type="hidden" id="ajaxResult"/>
<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th><input type="checkbox" name="chkTriger" onclick="selectAll(this)" value="Y"/></th>
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="CaseSum.stateNme" /></th>
				<th><fmt:message key="customName" /></th>
				<th><fmt:message key="taskCategoryId" /></th>
				<th><fmt:message key="overdueDD" /></th>
				<th><fmt:message key="placType" /></th>
				<th><fmt:message key="placAmount" /></th>
				<th><fmt:message key="PositionId" /></th>
				<th><fmt:message key="ABSFlag"/></th>
				<th><fmt:message key="dueDate" /></th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
			<tr>
				<td><input type="checkbox" name="chkCaseId" value="<c:out value="${_row[0].caseId}"/>" absflag="<c:out value="${_row[5]}" default="N"/>"
						<c:if test="${not empty selectedCaseIds}">
							<c:forEach items="${selectedCaseIds}" var="selectedId">
								<c:if test="${selectedId eq _row[0].caseId}">checked</c:if>
							</c:forEach>
						</c:if>
				/></td>
				<td><a  href="javascript:viewCaseInfo('<c:out value="${_row[0].caseId}"/>', '<c:out value="${_row[0].contractNo}"/>')"><c:out value="${_row[0].contractNo}"/></a></td>
				<td><c:out value="${_row[2]}"/></td>
				<td><c:out value="${_row[3]}"/></td>
				<td><c:out value="${categoryMap[_row[0].taskCategoryId].taskCategoryNameCn}"/></td>
				<td><c:out value="${_row[4]}"/></td>
				<td><span id="placName<c:out value="${_row[0].caseId}"/>"><c:out value="${placTypeMap[_row[0].placType]}"/></span>
				<br/>
				<select id="placType<c:out value="${_row[0].caseId}"/>">
				<c:forEach var="plac" items="${placTypeList}" varStatus="vt">
						<option value="<c:out value="${plac.id}"/>" text="<c:out value="${plac.value}"/>" <c:if test="${_row[0].placType==plac.id}">selected</c:if>><c:out value="${plac.value}"/></option>
				</c:forEach>
				</select>
				<input type="button" value="<fmt:message key="OK"/>" onclick="updatePlacType('<c:out value="${_row[0].caseId}"/>')"/>
				</td>
				<td><span id="placAmount<c:out value="${_row[0].caseId}"/>"><c:out value="${_row[0].placAmount}"/></span></td>
				<td><span id="p<c:out value="${_row[0].caseId}"/>"><c:out value="${_row[1]}"/></span>
					<br/>
					<select id="s<c:out value="${_row[0].caseId}"/>">
					<c:forEach var="p" items="${positionList}" varStatus="vt">
						<option value="<c:out value="${p.positionId}"/>" text="<c:out value="${p.positionName}"/>"><c:out value="${p.positionName}"/></option>
					</c:forEach>
					</select>
					<input type="button" value="<fmt:message key="OK"/>" onclick="updatePosition('<c:out value="${_row[0].caseId}"/>')"/>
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
				<td><span id="t<c:out value="${_row[0].caseId}"/>"><fmt:formatDate value="${_row[0].dueDate}" pattern="yyyy-MM-dd" /></span><input type="text" id="n<c:out value="${_row[0].caseId}"/>" name="dueDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d',maxDate:'%y-%M-#{%d+180}'})" class="Wdate"/>
					<input type="button" value="<fmt:message key="OK"/>" onclick="updateDueDate('<c:out value="${_row[0].caseId}"/>')"/>
				</td>
			</tr>
		</c:forEach>
		<tr>
			<th colspan="4">
				批量修改3要素：
			</th>
			<td colspan="3">
				外包类型
				<select name="placTypeBatch" id="placTypeBatch">
					<c:forEach var="plac" items="${placTypeList}" varStatus="vt">
						<option value="<c:out value="${plac.id}"/>" <c:if test="${placTypeBatch==plac.id}">selected</c:if>><c:out value="${plac.value}"/></option>
					</c:forEach>
				</select>
				<input type="button" value="<fmt:message key="OK"/>" onclick="updatePlacTypeBatch()"/>
			</td>
			<td colspan="2">
				岗位ID
				<select name="positionBatch" id="positionBatch">
					<c:forEach var="p" items="${positionList}" varStatus="vt">
						<option value="<c:out value="${p.positionId}"/>" <c:if test="${positionBatch==p.positionId}">selected</c:if>><c:out value="${p.positionName}"/></option>
					</c:forEach>
				</select>
				<input type="button" value="<fmt:message key="OK"/>" onclick="updatePositionBatch()"/>
			</td>
			<td colspan="2">
				退案日期
				<input type="text" id="dueDateBatch" name="dueDateBatch" value="<c:out value='${dueDateBatch}'/>" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',minDate:'%y-%M-%d',maxDate:'%y-%M-#{%d+180}'})" class="Wdate"/>
				<input type="button" value="<fmt:message key="OK"/>" onclick="updateDueDateBatch()"/>
			</td>
		</tr>
		<c:if test="${not empty repeatedContractNos}">
			<tr>
				<td colspan="11"><span style="color:red">与上次派案岗位ID重复的合同：</span>
			<c:forEach items="${repeatedContractNos}" var="repeatNo">
				<c:out value="${repeatNo}"/>、
			</c:forEach>
				</td>
			</tr>
		</c:if>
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
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="CaseSum.stateNme" /></th>
				<th><fmt:message key="customName" /></th>
				<th><fmt:message key="taskCategoryId" /></th>
				<th><fmt:message key="overdueDD" /></th>
				<th><fmt:message key="placType" /></th>
				<th><fmt:message key="placAmount" /></th>
				<th><fmt:message key="PositionId" /></th>
				<th><fmt:message key="ABSFlag"/></th>
				<th><fmt:message key="dueDate" /></th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		    <c:if test="${_row[5]!= null && _row[5]== 'Y'}">
			<tr>
				<td></td>
				<td><a  href="javascript:viewCaseInfo('<c:out value="${_row[0].caseId}"/>', '<c:out value="${_row[0].contractNo}"/>')"><c:out value="${_row[0].contractNo}"/></a></td>
				<td><c:out value="${_row[2]}"/></td>
				<td><c:out value="${_row[3]}"/></td>
				<td><c:out value="${categoryMap[_row[0].taskCategoryId].taskCategoryNameCn}"/></td>
				<td><c:out value="${_row[4]}"/></td>
				<td><c:out value="${placTypeMap[_row[0].placType]}"/></td>
				<td><c:out value="${_row[0].placAmount}"/></td>
				<td><c:out value="${_row[1]}"/></td>
                <td> <c:out value="${_row[5]}"/></td>
				<td><fmt:formatDate value="${_row[0].dueDate}" pattern="yyyy-MM-dd" /></td>
			</tr>
			</c:if>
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
