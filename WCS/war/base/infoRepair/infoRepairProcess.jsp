<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
<script>
    $(function() {
		   init();
		});
	function init() {
	 	 //第一次加载页面的时候，查询所有的省份
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=CustomerInfo&objectEvent=LoadProvince";
		url = url + "&r="+Math.random();
		$.get(url, function(data){
			var data = eval("(" + data + ")");
	  		var stateName = $("#stateName");
	 	 	stateName.empty();
	 		stateName.append("<option value=0>请选择</option>");
	  		for ( var i = 0; i < data.length; i++) {
	   			stateName.append("<option value=" + data[i].stateCde + " id="+  data[i].py+">"+ data[i].stateNme + "</option>");
	 		 }
		 });     
	 
	 }
	 //当选中一个省份后，查询对应的市区名称
	 function sel1(){
	  	var stateName = $("#stateName");
	  	if(stateName.val() != "0"){
	   		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=CustomerInfo&objectEvent=LoadCity";
			url = url+"&stateCde="+stateName.val()+"&r="+Math.random();
			$.get(url, function(data){
				var data = eval("(" + data + ")");
	  			var cityName = $("#cityName");
	 	 		cityName.empty();
	 	 		cityName.append("<option value=0>请选择</option>");
	  			for ( var i = 0; i < data.length; i++) {
	   				cityName.append("<option value=" + data[i].cityCde + "  id="+  data[i].py+">"+ data[i].cityNme + "</option>");
	 		 	}
			});  
	  }else{
	  	 //当用户没有选择省份的时候，就将市区下拉列表框中原有的“请选择”字样删除。
	  	 $("#cityName").empty();
	  }
	 
	 }
	 function sel2(){
		 var stateName = $("#stateName");
		 var cityName =$("#cityName");
		 if(stateName.val() != "0"&&cityName.val() != "0"){
		   		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=InfoRepairPro&objectEvent=LoadTown";
				url = url+"&stateCde='"+stateName.val()+"'&cityCode='"+cityName.val()+"'&r="+Math.random();
				$.get(url, function(data){
					var data = eval("(" + data + ")");
					var townName = $("#townName");
		  			townName.empty();
		  			townName.append("<option value=0>请选择</option>");
		  			for ( var i = 0; i < data.length; i++) {
		  				townName.append("<option value=" + data[i].townCode + " >"+ data[i].townName + "</option>");
		 		 	}
				});  
		  }else{
		  	 //当用户没有选择省份的时候，就将市区下拉列表框中原有的“请选择”字样删除。
		  	 $("#cityName").empty();
		  }
	 }
	 /**
	 <td><c:out value="${adminArea['state_nme']}"/></td>
				<td><c:out value="${adminArea['city_nme']}"/></td>
				<td><c:out value="${adminArea['town_area']}"/></td>
				<td><c:out value="${adminArea['village_street']}"/></td>
				<td><c:out value="${adminArea['data']}"/></td>
	 */
	 function searchArea(){
		 var stateName = $("#stateName");
		 var cityName =$("#cityName");
		 if(stateName.val() == "0"){
			 alert("<fmt:message key='CaseSumNew.stateNme'/>"+"<fmt:message key='NotNull'/>")
			 return;
		 }
		 if(cityName.val() == "0"){
			 alert("<fmt:message key='CityNameNUll'/>");
			 return;
		 }
		 var areaBody = $("#areaBody");
		 var townName = $("#townName").val();
		 var villageStreet =$("#villageStreet").val();
		 townName =encodeURI(encodeURI(townName));
		 villageStreet =encodeURI(encodeURI(villageStreet));
		 var url = "<%=basePath%>base/ajaxpage.jsp?objectName=InfoRepairPro&objectEvent=SearchArea";
		 url = url+"&stateCde="+stateName.val()+"&cityCode="+cityName.val()+"&townName="+townName +"&villageStreet="+villageStreet+"&r="+Math.random();

		 areaBody.empty();
		 $.post(url, function(data){
				var data = eval("(" + data + ")");
	  			var cityName = $("#cityName");
	  			areaBody.empty();
	  			var s= "";
	 	 		for ( var i = 0; i < data.length; i++) {
	 	 			s=s+"<tr>";
	 	 			s=s+"<td>"+data[i].stateName+"</td>";
					s=s+"<td>"+data[i].cityName+"</td>";
		 			s=s+"<td>"+data[i].townArea+"</td>";
		 			s=s+"<td>"+data[i].villageStreet+"</td>";
		 			s=s+"<td>"+data[i].data+"</td>";
		 			s=s+"</tr>";
	 	 		}
	 	 		areaBody.append(s);
	 	 		
		  });  
		 
	 }
//添加按钮
	function addPhone(caseId){
		parent.showDialog(window,600,400,"添加电话栏信息",
		"<%=basePath%>base/infoRepair/infoRepairPhoneNew.jsp?objectName=InfoRepairPro&objectEvent=PreAddPhone&caseId="+caseId);
	}
	function addAddress(caseId){
		parent.showDialog(window,600,400,"添加地址栏栏信息",
		"<%=basePath%>base/infoRepair/infoRepairAddressNew.jsp?objectName=InfoRepairPro&objectEvent=PreAddAddress&caseId="+caseId);
	}
	function addOutsoc(caseId){
		parent.showDialog(window,600,400,"添加外包公司栏信息",
		"<%=basePath%>base/infoRepair/infoRepairOutsocNew.jsp?objectName=InfoRepairPro&objectEvent=PreAddOutsoc&caseId="+caseId);
	}

//使用反馈按钮
	function feedBack(caseId,feedbackId,feedbackType){
		var params="&caseId="+caseId+"&feedbackId="+feedbackId+"&feedbackType="+feedbackType;
		parent.showDialog(window,900,400,"使用反馈",
		"<%=basePath%>base/infoRepair/infoRepairFeedback.jsp?objectName=InfoRepairPro&objectEvent=PreFeedback"+params);
	}

//窗口“确认”后 ，页面刷新
	function handleReturnData(rtv){
		if(rtv=="Refresh"){
		//window.location.href = window.location.href+"&rand="+Math.random();
		//alert(window.location.href);
		var url = "<%=basePath%>base/infoRepair/infoRepairProcess.jsp?objectName=InfoRepairPro&objectEvent=Query&caseId=<c:out value="${caseSum.caseId}"/>"+"&rand="+Math.random();
		window.location = url;
		}
	}

//展开、收缩
	function openphoneList(){
		document.getElementById("phoneList").style.display = "";
		document.getElementById("phoneListClose").style.display = "";
		document.getElementById("phoneListOpen").style.display = "none";
	}
	function openaddressList(){
		document.getElementById("addressList").style.display = "";
		document.getElementById("addressListClose").style.display = "";
		document.getElementById("addressListOpen").style.display = "none";
	}
	function openoutsocList() {
		document.getElementById("outsocList").style.display = "";
		document.getElementById("outsocListClose").style.display = "";
		document.getElementById("outsocListOpen").style.display = "none";
	}
	function closephoneList() {
		document.getElementById("phoneList").style.display = "none";
		document.getElementById("phoneListClose").style.display = "none";
		document.getElementById("phoneListOpen").style.display = "";
	}
	function closeaddressList() {
		document.getElementById("addressList").style.display = "none";
		document.getElementById("addressListClose").style.display = "none";
		document.getElementById("addressListOpen").style.display = "";
	}
	function closeoutsocList() {
		document.getElementById("outsocList").style.display = "none";
		document.getElementById("outsocListClose").style.display = "none";
		document.getElementById("outsocListOpen").style.display = "";
	}
	//编辑电话栏
	function editPhone(id){
		parent.showDialog(window,600,400,"编辑电话栏信息",
		"<%=basePath%>base/infoRepair/infoRepairPhoneEdit.jsp?objectName=InfoRepairPro&objectEvent=PreEditPhone&id="+id);
	}
	//编辑地址栏信息
	function editAddress(id){
		parent.showDialog(window,600,400,"编辑地址栏信息",
		"<%=basePath%>base/infoRepair/infoRepairAddressEdit.jsp?objectName=InfoRepairPro&objectEvent=PreEditAddress&id="+id);
	}
	//编辑外包栏信息
	function editOutsoc(id){
		parent.showDialog(window,600,400,"编辑地址栏信息",
		"<%=basePath%>base/infoRepair/infoRepairOutsocEdit.jsp?objectName=InfoRepairPro&objectEvent=PreEditOutsoc&id="+id);
	}
</script>		
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>

<style type="text/css"> 
.AutoNewline 
{ 
  Word-break: break-all;/*必须*/ 
  width :950px;/*这里是设置多宽就进行换行 */ 
} 
</style> 
<div class="page-content">
<!-- 贷款信息 -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span>贷款信息</span></div>
    </div>

	<table class="dataTable table-striped table-hover table-border">
		<tr>
			<td width="5%" class="tdTitle">姓名</td>
			<td width="8%"><c:out value="${caseSum.bpMain.businessPartnerNme}"/></td>
			<td width="8%" class="tdTitle">合同号</td>
			<td width="15%"><c:out value="${caseSum.contractNo}"/></td>
			<td width="8%" class="tdTitle">身份证</td>
			<td width="20%"><c:out value="${caseSum.bpMain.businessPartnerNbr}"/></td>
			<td width="8%" class="tdTitle">申请编号</td>
			<td width="15%"><c:out value="${caseSum.contract.proposalNbr}"/></td>
			<td width="5%" class="tdTitle">城市</td>
			<td width="8%"><c:out value="${caseSum.cityNme}"/></td>
		</tr>
		<%--<tr>
			<td width="10%" class="tdTitle">申请时间</td>
			<td width="15%"><c:out value="${caseSum.contract.proposalCreationDte}"/></td>
		</tr>--%>
	</table>
</div>		
	
<!-- 车辆信息 -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span>车辆信息 </span></div>
    </div>
	<form name="form1" id="form1"  action="infoRepairProcess.jsp?objectName=InfoRepairPro&objectEvent=AddCarRemark" method="post" >
	<input type="hidden"  name="caseId" id="caseId" value="<c:out value="${caseSum.caseId}"/>"/>
	<input type="hidden"  name="contractNo" id="contractNo" value="<c:out value="${caseSum.contractNo}"/>"/>
	<table class="dataTable table-striped table-hover table-border">
		<tr>
			<td width="8%" class="tdTitle">车牌号</td>
			<td width="15%"><c:out value="${caseSum.vehicleRegNbr}"/></td>
			<td width="5%" class="tdTitle">颜色</td>
			<td width="10%"><c:out value="${carColour}"/></td>
			<td width="5%" class="tdTitle">车架号</td>
			<td width="15%"><c:out value="${caseSum.vinNbr}"/></td>
			<td width="8%" class="tdTitle">发动机</td>
			<td width="10%"><c:out value="${engineNbr}"/></td>
			<td width="5%" class="tdTitle">车型</td>
			<td width="19%"><c:out value="${caseSum.assetModelDsc}"/></td>
		</tr>
		<tr>
			<td width="5%" class="tdTitle" >备注</td>
			<td colspan='8'><textarea rows="3" cols="80" id="carRemark" name="carRemark" ><c:out value="${carRemark.remark}"/></textarea></td>
			<td colspan='1'><input type="submit" value=" 保存 "/>
		</tr>
	</table>
	</form>
</div>
<!-- 电话栏 -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span>电话栏</span>
         <span style=""><a href="javascript:addPhone('<c:out value="${caseSum.caseId}"/>')">添加</a></span>
         <span id="phoneListOpen" style="float:right;"><a href="#" onclick="openphoneList()" ><fmt:message key="openList"/></a></span> 
         <span id="phoneListClose" style="display:none;float:right;"><a href="#" onclick="closephoneList()" ><fmt:message key="closeList"/></a></span>
         </div>
    </div>
	<div class="portlet-row" style="display:none" id='phoneList'>
		<table class="dataTable table-striped table-hover table-border">
			<thead>
				<tr>
					<th width="5%">角色</th>
					<th width="5%">名称</th>
					<th width="5%">电话类型</th>
					<th width="20%">电话号码</th>
					<th width="5%">信息来源</th>
					<th width="5%">是否有效</th>
					<th width="40%">备注</th>
					<th width="10%">操作用户/时间</th>
					<th width="5%">操作</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach  var="phone" items="${phoneList}" varStatus="vs">
					<tr>
					<td>
						<c:if test="${phone['role']=='A'}">主申</c:if>
						<c:if test="${phone['role']=='B'}">共申</c:if>
						<c:if test="${phone['role']=='C'}">担保人</c:if>
						<c:if test="${phone['role']=='R'}">其他</c:if>
					</td>
					<td><c:out value="${phone['bussiness_name']}"/></td>
					<td><c:out value="${phone['phone_type']}"/></td>
					<td><c:out value="${phone['phone_nbr']}"/></td>
					<td><c:out value="${phone['source']}"/></td>
					<td>
						<c:if test="${phone['is_valid']=='Y'}">有效</c:if>
						<c:if test="${phone['is_valid']=='N'}">无效</c:if>
						<c:if test="${phone['is_valid']=='F'}">不确定</c:if>
					</td>
					<td><c:out value="${phone['remark']}"/></td>
					<td><c:out value="${phone['update_User']}"/>      <c:out value="${phone['update_time']}"/></td>
					<td><a href="javascript:feedBack('<c:out value="${caseSum.caseId}"/>','<c:out value="${phone['id']}"/>','P')">使用反馈</a>
					|<a href="javascript:editPhone('<c:out value="${phone['id']}"/>')">编辑</a></td>
					</tr>
				</c:forEach>
			</tbody>
		</table>
	</div>
</div>
<!-- 地址栏 -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span>地址栏</span>
         <span style=""><a href="javascript:addAddress('<c:out value="${caseSum.caseId}"/>')">添加</a></span>
         <span id="addressListOpen" style="float:right;"><a href="#" onclick="openaddressList()" ><fmt:message key="openList"/></a></span> 
         <span id="addressListClose" style="display:none;float:right;"><a href="#" onclick="closeaddressList()" ><fmt:message key="closeList"/></a></span>
         </div>
    </div>
    <div class="portlet-row" style="display:none" id='addressList'>
		<table class="dataTable table-striped table-hover table-border">
			<thead>
				<tr>
					<th width="5%">角色</th>
					<th width="5%">名称</th>
					<th width="5%">地址类型</th>
					<th width="20%">联系地址</th>
					<th width="5%">信息来源</th>
					<th width="5%">是否有效</th>
					<th width="40%">备注</th>
					<th width="10%">操作用户/时间</th>
					<th width="5%">操作</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach  var="address" items="${addressList}" varStatus="vs">
					<tr>
					<td>
						<c:if test="${address['role']=='A'}">主申</c:if>
						<c:if test="${address['role']=='B'}">共申</c:if>
						<c:if test="${address['role']=='C'}">担保人</c:if>
						<c:if test="${address['role']=='R'}">其他</c:if>
					</td>
					<td><c:out value="${address['bussiness_name']}"/></td>
					<td><c:out value="${address['address_type']}"/></td>
					<td><c:out value="${address['address_detail']}"/></td>
					<td><c:out value="${address['source']}"/></td>
					<td>
						<c:if test="${address['is_valid']=='Y'}">有效</c:if>
						<c:if test="${address['is_valid']=='N'}">无效</c:if>
						<c:if test="${address['is_valid']=='F'}">不确定</c:if>
					</td>
					<td><c:out value="${address['remark']}"/></td>
					<td><c:out value="${address['update_User']}"/>    <c:out value="${address['update_time']}"/></td>
					<td><a href="javascript:feedBack('<c:out value="${caseSum.caseId}"/>','<c:out value="${address['id']}"/>','A')">使用反馈</a>
					|<a href="javascript:editAddress('<c:out value="${address['id']}"/>')">编辑</a></td>
					</tr>
				</c:forEach>
			</tbody>
		</table>
	</div>	
</div>
<!-- 外包信息 -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span>外包栏</span>
         <span style=""><a href="javascript:addOutsoc('<c:out value="${caseSum.caseId}"/>')">添加</a></span>
         <span id="outsocListOpen" style="float:right;"><a href="#" onclick="openoutsocList()" ><fmt:message key="openList"/></a></span> 
         <span id="outsocListClose" style="display:none;float:right;"><a href="#" onclick="closeoutsocList()" ><fmt:message key="closeList"/></a></span>
         </div>
    </div>
    <div class="portlet-row" style="display:none" id='outsocList'>
		<table class="dataTable table-striped table-hover table-border">
			<thead>
				<tr>
					<th width="10%">外包公司</th>
					<th width="55%">备注</th>
					<th width="10%">是否有效</th>
					<th width="20%">操作用户/时间</th>
					<th width="5%">操作</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach  var="outsoc" items="${outsocList}" varStatus="vs">
					<tr>
					<td><c:out value="${outsoc['outsoc_name']}"/></td>
					<td><c:out value="${outsoc['remark']}"/></td>
					<td>
						<c:if test="${outsoc['is_valid']=='OSTP-Y'}">修复电话有效</c:if>
						<c:if test="${outsoc['is_valid']=='OSTP-N'}">修复电话无效</c:if>
						<c:if test="${outsoc['is_valid']=='OSTP-F'}">修复电话不确定</c:if>
						<c:if test="${outsoc['is_valid']=='OSTA-Y'}">修复地址有效</c:if>
						<c:if test="${outsoc['is_valid']=='OSTA-N'}">修复地址无效</c:if>
						<c:if test="${outsoc['is_valid']=='OSTA-F'}">修复地址不确定</c:if>
					</td>
					<td><c:out value="${outsoc['update_User']}"/>    <c:out value="${outsoc['update_time']}"/></td>
					<td><a href="javascript:feedBack('<c:out value="${caseSum.caseId}"/>','<c:out value="${outsoc['id']}"/>','O')">使用反馈</a>
					|<a href="javascript:editOutsoc('<c:out value="${outsoc['id']}"/>')">编辑</a></td>
					</tr>
				</c:forEach>
			</tbody>
		</table>
	</div>
</div>		
<!-- 行政区域 -->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span>行政区域</span></div>
    </div>
    <table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
		  	<td><fmt:message key="CaseSumNew.stateNme"/></td>
		    <td>
		    	<select id="stateName" name="stateCde" onchange="sel1()" style="width: 70px">
		    	</select><font color="red">*</font>
		    </td>
 			<td><fmt:message key="CaseSumNew.cityNme"/></td>
			<td>
			<select id="cityName" name="cityCde" onchange="sel2()" style="width: 70px">
			</select><font color="red">*</font>
 			</td>
			<td><fmt:message key='townArea'/></td>
			<td>
			<select id="townName" name="townName" onchange="sel3()" style="width: 70px">
 			</select>
			</td>
			<td ><fmt:message key='villageStreet'/></td>
			<td>
			<input type="text"  name="villageStreet" id="villageStreet" />
			<input type="button" onclick="searchArea()" value="<fmt:message key="Search"/>">
			</td>
	    </tr>
	</tbody>
	</table>
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th width="8%">省份</th>
				<th width="8%">城市</th>
				<th width="10%">区/镇</th>
				<th width="50%">村委/街道</th>
				<th width="20%">电话</th>
			</tr>
		</thead>
		<tbody id="areaBody">
			<c:forEach  var="adminArea" items="${adminAreaList}" varStatus="vs">
				<tr>
				<td><c:out value="${adminArea['state_nme']}"/></td>
				<td><c:out value="${adminArea['city_nme']}"/></td>
				<td><c:out value="${adminArea['town_area']}"/></td>
				<td><c:out value="${adminArea['village_street']}"/></td>
				<td><c:out value="${adminArea['data']}"/></td>
				</tr>
			</c:forEach>
		</tbody>
	</table>
</div>		
</form>
<!-- 社保、公积金-->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span>社保、公积金</span></div>
    </div>
    <table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th width="10%">类型</th>
				<th width="5%">省份</th>
				<th width="5%">城市</th>
				<th width="80%">网页</th>
			</tr>
		</thead>
		<tbody>
			<c:forEach  var="security" items="${securityList}" varStatus="vs">
				<tr>
				
				<td>
				<c:if test="${security['data_type']=='AA'}"><fmt:message key='administrativeArea'/></c:if>
				<c:if test="${security['data_type']=='SS'}"><fmt:message key='socialSecurity'/></c:if>
				<c:if test="${security['data_type']=='AF'}"><fmt:message key='accumulationFund'/></c:if>
				</td>
				<td><c:out value="${security['state_nme']}"/></td>
				<td><c:out value="${security['city_nme']}"/></td>
				<td><c:out value="${security['data']}"/></td>
				</tr>
			</c:forEach>
		</tbody>
	</table>
</div>

<!-- 信息修复状态-->
<div class="portlet colors">
	<div class="portlet-title">
         <div class="caption"><span>信息修复状态</span></div>
    </div>
	<form name="form1" id="form1"  action="infoRepairProcess.jsp?objectName=InfoRepairPro&objectEvent=AddStatus" method="post" >
	<input type="hidden"  name="caseId" id="caseId" value="<c:out value="${caseSum.caseId}"/>"/>
	<input type="hidden"  name="contractNo" id="contractNo" value="<c:out value="${caseSum.contractNo}"/>"/>	
	<input type="hidden"  name="taskId" id="taskId" value="<c:out value="${taskId}"/>"/>	
	<table class="dataTable table-striped table-hover table-border" >
		<tr>
			<td width="5%">
				<select id='status' name='status'>
					<option >--请选择--</option>
					<option value="A" <c:if test="${status.status=='A'}">selected</c:if>>一次修复成功</option>
					<option value="B" <c:if test="${status.status=='B'}">selected</c:if>>一次修复失败</option>
					<option value="C" <c:if test="${status.status=='C'}">selected</c:if>>二次修复成功</option>
					<option value="D" <c:if test="${status.status=='D'}">selected</c:if>>二次修复失败</option>
					<option value="E" <c:if test="${status.status=='E'}">selected</c:if>>外包修复</option>
				</select>
			</td>
			<td><input type='submit' value=' 保存  '/></td>
		</tr>
	</table>
	</from>
</div>
</div>
	<br>
	<br>
	<br>
	<br>
	<br>
	<br>
	<br>
	<br>
	<br>
	
</body>
</html>