<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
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
function refreshUserCategory(obj){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=TaskMonitor&objectEvent=QueryCategoryUser";
	var url = u + "&positionId=" +obj.value + "&r="+Math.random();
	$.get(url, function(result){
		result = result.replace(/\r\n/g,'');
		var catStr = result.substring(4,result.indexOf("UID="));
		var catArr = catStr.split(",");
		//var selUser = document.getElementById("selUser");
		$("#selTaskCategory").empty();
		for(var i=0;i<catArr.length;i++){
			if(catArr[i] == "")
				$("#selTaskCategory").append("<option value=''> </option>");
			else{
				var c = catArr[i].split(":");
				$("#selTaskCategory").append("<option value='"+c[0]+"'>" + c[1] + "</option>");
			}
		}
		var userStr = result.substring(result.indexOf("UID=")+4);
		var userArr = userStr.split(",");
		$("#selUser").empty();
		for(var i=0;i<userArr.length;i++){
			$("#selUser").append("<option value='"+userArr[i]+"'>" + userArr[i] + "</option>");
		}
		//$("#selUser").html(html);
	 });
}

function query(){
	//var selPosition=$("#selPosition").val();
	//if(selPosition==""){
   //	alert('<fmt:message key="Position"/><fmt:message key="NotNull"/>')	
   //		return false;
   //	}
	
	var reg1 = /^[0-9]*$/ ;
	var odDay1=$("#overdueDD1").val().replace(reg1,"%");
	var odDay2=$("#overdueDD2").val().replace(reg1,"%");
	if(odDay1!="%"||odDay2!="%"){
		//alert('<fmt:message key="overdueDD"/><fmt:message key="NotNull"/>')
		alert("逾期天数输入格式错误");
		return false;
	}
	
	var reg2= /^(\d+(\.\d{1,2})?){0,1}$/ ;
	var odAmt1=$("#overdueAmt1").val().replace(reg2,"%");
	var odAmt2=$("#overdueAmt2").val().replace(reg2,"%");
	if(odAmt1!="%"||odAmt2!="%"){
		//alert('<fmt:message key="CaseSumNew.residueTotalAmt"/><fmt:message key="NotNull"/>')
		alert("逾期金额输入格式错误");
		return false;
	}
	
	form1.submit();	
}

function disable1Input(obj){ 
 	if(obj.value=="between"){
 		$("#overdueDD2").attr("disabled",false);
	}else
 		$("#overdueDD2").attr("disabled","disabled");
}

function disable1Input2(obj){ 
 	if(obj.value=="between"){
 		$("#overdueAmt2").attr("disabled",false);
	}else
 		$("#overdueAmt2").attr("disabled","disabled");
}
 $( 
  function() {
   refreshUserCategory("");
  }
 );	
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div class="page-content" style="margin-top:0px;">
	<form name="form1" id="form1" action="<%=basePath %>base/task/stat/taskmonitordetail.jsp?objectName=TaskMonitor&objectEvent=TaskMonitor" target="entityWin" method="post">
	<div style="border-bottom:solid 1px #ccc;">
		<div class="portlet colors">
		  	<!-- BEGIN Category Title-->
			<div class="portlet-title">
		         <div class="caption"><span id="table_title"><fmt:message key="TaskMonitor"/></span></div>
		    </div>
		    <!-- END Category Title-->
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<tbody>
						<tr>
							<td width="25%">
								<fmt:message key="Position"/>
								<select name="selPosition" id="selPosition" onchange="refreshUserCategory(this)">
									<option value="">--</option>
								<c:forEach var="p" items="${positions}">
									<option value="<c:out value="${p.positionId}"/>"><c:out value="${p.positionNameI18N}"/></option>
								</c:forEach>
								</select>
							</td>
							<td width="25%">
								<fmt:message key="User1"/>
								<select name="selUser" id="selUser"></select>
							</td>
							<td width="25%">
								<fmt:message key="TaskCategory"/>
								<select name="selTaskCategory" id="selTaskCategory"></select>
							</td>
							<td width="25%"><!-- 催收评分 -->
								<label for="scoreCard1"><fmt:message key="CaseSumNew.scoreCard"/></label>
								<input type="text" name="scoreCard1" id="scoreCard1" style="width:50px;" value="0"/>
								-
								<input type="text" name="scoreCard2" id="scoreCard2" style="width:50px;" value="1000"/>
							</td>
						</tr>
						<tr>
							<td>
								<fmt:message key="overdueDD" />
								<select name="overdueDDOpe" id="overdueDDOpe" onchange="disable1Input(this)">
									<option value="1">>=</option>
									<option value="2"><=</option>
									<option value="0">=</option>
									<option value="between"><fmt:message key="between"/></option>
								</select>
								<input type="text" style="width:80px;" name="overdueDD1" id="overdueDD1" value=""/>
								<input type="text" style="width:80px;" name="overdueDD2" id="overdueDD2" value=""/  disabled="disabled">
							</td>
							<td>
								<fmt:message key="CaseSumNew.residueTotalAmt" />
								<select name="overdueAmtOpe" id="overdueAmtOpe" onchange="disable1Input2(this)">
									<option value="1">>=</option>
									<option value="2"><=</option>
									<option value="0">=</option>
									<option value="between"><fmt:message key="between"/></option>
								</select>
								<input type="text" style="width:80px;" name="overdueAmt1" id="overdueAmt1" value=""/>
								<input type="text" style="width:80px;" name="overdueAmt2" id="overdueAmt2" value=""/  disabled="disabled">
							</td>
							<td><!-- 联合贷标识 -->
								<label for="jlFlag"><fmt:message key="jlFlag"/></label>
								<select id="jlFlag" name="jlFlag">
									<option value="" <c:if test="${jlFlag=='' }">selected</c:if>></option>
									<option value="Y" <c:if test="${jlFlag=='Y' }">selected</c:if>>Y</option>
									<option value="N" <c:if test="${jlFlag=='N' }">selected</c:if>>N</option>
								</select>
							</td>
							<td></td>
						</tr>
						<tr>
							<td>
								<fmt:message key="CityRegion" />
								<select name="regionOpe">
									<option value="=">=</option>
								</select>
								<select name="region" id="region">
									<option value="">--</option>
									<c:forEach var="reg" items="${regionList }">
										<option value="<c:out value="${reg.regionCode}"/>"><c:out value="${reg.regionName}"/></option>
									</c:forEach>
								</select>
							</td>
							<td>
								<fmt:message key="stateCde" />
								<select name="stateOpe">
									<option value="=">=</option>
								</select>
								<select name="state" id="state" onchange="selectProv(this)">
									<option value="">--</option>
								<c:forEach var="stat" items="${stateList }">
									<option value="<c:out value="${stat['CODE'] }"/>"><c:out value="${stat['NAME'] }"/></option>
								</c:forEach>
								</select>
							</td>
							<td>
								<fmt:message key="cityName" />
								<select name="cityOpe">
									<option value="=">=</option>
								</select>
								<select name="city" id="city">
								</select>
							</td>
							<td>
								<!-- 一级排序 -->
								<fmt:message key="firstOrderField" />
								<select name="firstOrderField">
									<option value="" <c:if test="${firstOrder==''}">selected</c:if>></option>
									<option value="cc.risk_level" <c:if test="${firstOrder=='cc.risk_level'}">selected</c:if>><fmt:message key="riskCode"/></option>
									<option value="task.create_time" <c:if test="${firstOrder=='task.create_time'}">selected</c:if>><fmt:message key="Task.createTime"/></option>
								</select>
								<select name="firstSort">
									<option value="DESC" <c:if test="${firstSort=='DESC'}">selected</c:if>><fmt:message key="DESC"/></option>
									<option value="ASC" <c:if test="${firstSort=='ASC'}">selected</c:if>><fmt:message key="ASC"/></option>
								</select>
							</td>
						</tr>
						<tr>
							<td colspan="4"><input type="button" onclick="query()" class="btn colors" value="<fmt:message key='Query'/>"/></td>
						</tr>
					</tbody>
				</table>
			</div>
			</div>
		
		
	</div>
	</form>
	<div style="">
		<iframe id="entityWin" name="entityWin" FRAMEBORDER=0 SCROLLING=AUTO width="100%" SRC=""></iframe>
		<script>
 var iframe = document.getElementById("entityWin")
    var _reSetIframe = function(){
        try {
        var curHeight = $(window).height();
        /*alert(curHeight);
			var bHeight = iframe.contentWindow.document.body.scrollHeight;
			//alert(bHeight);
			var dHeight = iframe.contentWindow.document.documentElement.scrollHeight;
			//alert("a"+dHeight);
			var height = Math.max(bHeight, dHeight);*/
			$("#entityWin").height(curHeight - 180);
			//iframe.height =  curHeight;
			//alert(height);
        }
        catch(ex) {
        	//alert(ex);
            iframe.height = 1000;
        }
        
    }
    
    window.setInterval("_reSetIframe()", 300);

  	</script>
	</div>
</div>

</body>
<!-- END BODY -->
</html>