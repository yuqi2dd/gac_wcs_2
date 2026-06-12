<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<title>Workbench Collection System Home</title>
<%@ include file="/basepage/header.jsp"%>
<script language="JavaScript"
	src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
	function openTaskTrace(){
		document.getElementById("taskTrace").style.display = "";
		document.getElementById("taskTraceClose").style.display = "";
		document.getElementById("taskTraceOpen").style.display = "none";
	}
	function openCollHistory(){
		document.getElementById("collHistory").style.display = "";
		document.getElementById("collHistoryClose").style.display = "";
		document.getElementById("collHistoryOpen").style.display = "none";
	}
	function openActionCode() {
		document.getElementById("actionCodelist").style.display = "";
		document.getElementById("actionCodeClose").style.display = "";
		document.getElementById("actionCodeOpen").style.display = "none";
	}
	function closeTaskTrace() {
		document.getElementById("taskTrace").style.display = "none";
		document.getElementById("taskTraceClose").style.display = "none";
		document.getElementById("taskTraceOpen").style.display = "";
	}
	function closeCollHistory() {
		document.getElementById("collHistory").style.display = "none";
		document.getElementById("collHistoryClose").style.display = "none";
		document.getElementById("collHistoryOpen").style.display = "";
	}
	function closeActionCode() {
		document.getElementById("actionCodelist").style.display = "none";
		document.getElementById("actionCodeClose").style.display = "none";
		document.getElementById("actionCodeOpen").style.display = "";
	}
	
	function getReturnData(){
		 var rules = {
			  formName:'form1',
			  userid:{minLength:0,maxLength:10,type:"string"},
			  actionCode:{minLength:0,maxLength:10,type:"string"},
			 memo:{minLength:0,maxLength:50,type:"string"}
		  }; 
		validateForm(rules,"","") 
	}
	
 function strlen(str) {  
  var len = 0;
    for (var i=0; i<str.length; i++) { 
     var c = str.charCodeAt(i); 
    //单字节加1 
     if ((c >= 0x0001 && c <= 0x007e) || (0xff60<=c && c<=0xff9f)) { 
       len++; 
     } 
     else { 
      len+=2; 
     } 
    } 
    return len;
 
}

	function saveMemo(flag){
	
	  if(flag=='save') {
	     var v =$("#memoContent").val();
			 if(strlen(v)>600){
		 	 	alert('只能输入300位字符或600位英文字符');
		 	 	return;
		 	 }
 	     
 	     var memoContent =$("#memoContent").val();
 	         memoContent= encodeURI(memoContent);   
 	         memoContent = encodeURI(memoContent);
	 	
	 	 var url = "<%=basePath%>base/ajaxpage.jsp?objectName=Case&objectEvent=SavMemo";
	 	     url = url +"&caseId="+$("#caseId").attr("value")+"&memoContent="+memoContent+"&flag="+flag+"&r="+Math.random();
	     $.get(url, function(result){
				result = result.replace(/\r\n/g,'');
				if(result == "Y"){
				    $("#memoHas").val('Y');
					alert("<fmt:message key="success"/>");
				}else{
					alert("<fmt:message key="failure"/>");
				}
			 });  
		}
	  
		if(flag=='del') {
		     if($("#memoHas").val()=='N'){
		          showTips("memoContent", $("#memoContent"), "Have no Memo !");
		           return;
		     }
		   
		     
		     var url = "<%=basePath%>base/ajaxpage.jsp?objectName=Case&objectEvent=SavMemo";
			var url = url + "&caseId=" + $("#caseId").attr("value")
					+ "&memoContent=" + $("#memoContent").attr("value")
					+ "&flag=" + flag + "&r=" + Math.random();
			url = encodeURI(url);
			$.get(url, function(result) {
				result = result.replace(/\r\n/g, '');
				if (result == "Y") {
					$("#memoHas").val('N');
					$("#memoContent").val('');
					alert("<fmt:message key="success"/>");
				} else {
					alert("<fmt:message key="failure"/>");
				}
			});
		}

	}

	
</script>

</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>

	<style type="text/css">
.AutoNewline {
	Word-break: break-all; /*必须*/
	width: 950px; /*这里是设置多宽就进行换行 */
}
</style>
	<div
		style="position:fixed; top:0; left: 0;width: 98%; height: 90px;background-color:#EFEFEF; ">

		<!-- BEGIN Category Title-->
		<div class="portlet-title" style="display:none">
			<div class="caption">
				<i class="fa-home"></i><span><fmt:message key="collectionImf" />
				</span>
			</div>
			<div>
				<span></span>
			</div>
		</div>

		<input type="hidden" id="caseId" name="caseId"
			value="<c:out value="${param.caseId}"/>" />
		<c:set var="hasMemo" value="N" />
		<c:if test="${not empty lastMemo}">
			<c:set var="hasMemo" value="Y" />
		</c:if>
		<input type="hidden" id="memoHas" name="memoHas"
			value="<c:out value="${hasMemo}"/>" />
		<table class="dataTable table-striped  table-border">
			<thead>
				<tr style="display:none">
					<th align="center"></th>
					<th align="center"><fmt:message key="Operation" /></th>
				</tr>
			</thead>
			<tbody>
				<tr>
					<td with="40%">
					<textarea name="memoContent" id="memoContent" rows="5" cols="80" style="height: 85px"><c:out value="${lastMemo.memoContent}" /></textarea>
					<b>
					<fmt:message key="MemoContent" />
					<c:if
								test="${Power=='Y'}">
				     &nbsp;&nbsp;<c:out value="${lastMemo.userId}" />
							</c:if> &nbsp;&nbsp;<fmt:formatDate value="${lastMemo.createTime}"
								pattern="yyyy/MM/dd HH:mm" /> </b>
					</td>
					<td with="50%" align="left"><input type="button"
						class="btn btnSmall colors" value="<fmt:message key='Save'/>"
						onclick="saveMemo('save')" /> <input type="button"
						class="btn btnSmall colors" value="<fmt:message key='delete'/>"
						onclick="saveMemo('del')" / style="display:none"></td>
				</tr>
			</tbody>
		</table>

	</div>

	<div style="padding-top:95px; left: 0;width: 100%;">
		<div class="page-content">

			<c:if test="${Power=='Y'}">
				<div class="portlet colors">
					<!-- BEGIN Category Title-->
					<div class="portlet-title">
						<div class="caption">
							<i class="fa-home"></i><span><fmt:message key="TaskTrace" /></span>
							<span  id="taskTraceOpen" style="float:right;"><a href="#" onclick="openTaskTrace()" ><fmt:message key="openList"/></a></span>
							<span id="taskTraceClose" style="display:none;float:right;"><a href="#" onclick="closeTaskTrace()" ><fmt:message key="closeList"/></a></span>
						</div>
					</div>
					
					<!-- END Category Title-->
					<div class="portlet-row" style="display:none" id='taskTrace'>
						<table class="dataTable table-striped table-hover table-border">
							<thead>
								<tr>
									<th>#</th>
									<th><fmt:message key="UserID" /></th>
									<th><fmt:message key="actualHandler" /></th>
									<th><fmt:message key="entrustmentUser" /></th>
									<th><fmt:message key="TaskTypeID" /></th>
									<th><fmt:message key="CategoryName" /></th>
									<th><fmt:message key="Position" /></th>
									<th><fmt:message key="TaskType" /></th>
									<th><fmt:message key="createTime" /></th>
									<th><fmt:message key="Closedtime" /></th>
								</tr>
							</thead>

							<tbody>
								<c:forEach var="task" items="${taskList}" varStatus="vt">
									<tr>
										<td>#</td>
										<td><c:out value="${task.USER_ID}" /></td>
										<td><c:out value="${task.HANDLER}" /></td>
										<td><c:if
												test="${task.IS_ENTRUSTMENT=='Y' && task.VALID=='Y'}">
												<c:out value="${task.NEWUSER_ID}" />
											</c:if> <c:if
												test="${task.follow_up_ps!=null || task.follow_up_ps!='' }">
												<c:out value="${task.follow_up_ps }" />
											</c:if>
										</td>
										<td><c:out value="${task.TASK_CATEGORY_ID}" /></td>
										<td><c:out value="${task.TASK_CATEGORY_NAME}" /></td>
										<td><c:out value="${task.POSITION_NAME}" /></td>
										<td><c:if test="${task.create_type=='S'}">
												<fmt:message key="System" />
											</c:if> <c:if test="${task.create_type=='M'}">
												<fmt:message key="ManualAssign" />
											</c:if>
										</td>
										<td><fmt:formatDate value="${task.CREATE_TIME}"
												pattern="yyyy-MM-dd HH:mm:ss" /></td>
										<td><fmt:formatDate value="${task.CLOSED_TIME}"
												pattern="yyyy-MM-dd HH:mm:ss" /></td>
									</tr>
								</c:forEach>
							</tbody>
						</table>
					</div>
				</div>
			</c:if>




			<!-- 外包诉讼重分配历史 -->
			<c:if test="${isOut=='Y'}">
				<div class="portlet colors" style="display:none">
					<!-- BEGIN Category Title-->
					<div class="portlet-title">
						<div class="caption">
							<i class="fa-home"></i><span><fmt:message
									key="reassignHis" /> </span>
						</div>
					</div>
					<!-- END Category Title-->
					<div class="portlet-row">
						<table class="dataTable table-striped table-hover table-border">
							<thead>
								<tr>
									<th><fmt:message key="TaskTypeID" /></th>
									<th><fmt:message key="CategoryName" /></th>
									<th><fmt:message key="TaskType" /></th>
									<th><fmt:message key="createTime" /></th>
									<th><fmt:message key="reassign.overdueDay" />
									</th>
									<th><fmt:message key="FOLLOW_NAME" /></th>
									<th><fmt:message key="assigner" /></th>
									<th><fmt:message key="reassignOrCancelTime" /></th>
									<th><fmt:message key="operateType" /></th>
								</tr>
							</thead>

							<tbody>
								<c:forEach var="outList" items="${outList}" varStatus="vt">
									<tr>
										<td><c:out value="${outList.TASK_CATEGORY_ID}" /></td>
										<td><c:out value="${outList.TASK_CATEGORY_NAME}" /></td>
										<td><c:if test="${outList.create_type=='S'}">
												<fmt:message key="System" />
											</c:if> <c:if test="${outList.create_type=='M'}">
												<fmt:message key="ManualAssign" />
											</c:if></td>
										<td><fmt:formatDate value="${outList.create_time}"
												pattern="yyyy-MM-dd HH:mm:ss" /></td>
										<td><c:out value="${outList.overdue_dd}" /></td>
										<td><c:out value="${outList.REASIGN_TO}" /></td>
										<td><c:out value="${outList.REASIGN_BY}" /></td>
										<td><fmt:formatDate value="${outList.reasign_time}"
												pattern="yyyy-MM-dd HH:mm:ss" /></td>
										<td><c:if test="${outList.operation_type=='R'}">
												<fmt:message key="Reassign" />
											</c:if> <c:if test="${outList.operation_type=='C'}">
												<fmt:message key="Cancel" />
											</c:if>
										</td>
									</tr>
								</c:forEach>
							</tbody>
						</table>
					</div>
				</div>
			</c:if>





			<div class="portlet colors">
				<!-- BEGIN Category Title-->
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span><fmt:message key="ActionCode" />
						<span id="actionCodeOpen" style="float:right;"><a href="#" onclick="openActionCode()" ><fmt:message key="openList"/></a></span> 
						<span id="actionCodeClose" style="display:none;float:right;"><a href="#" onclick="closeActionCode()" ><fmt:message key="closeList"/></a></span> 
					</div>
				</div>
				
				<!-- END Category Title-->
				<div class="portlet-row" style="display:none" id="actionCodelist">
					<table class="dataTable table-striped table-hover table-border">
						<thead>
							<tr>
								<th>#</th>
								<th><fmt:message key="UserID" /></th>
								<th><fmt:message key="ActionCode" /></th>
								<th><fmt:message key="actionCodeComment" /></th>
								<th><fmt:message key="entryDate" /></th>
							</tr>
						</thead>
						<tbody>
							<c:forEach var="syCollectionList" items="${syCollectionList}"
								varStatus="vt">
								<tr>
									<td>#</td>
									<td><c:out value="${syCollectionList.collectionUser}" />
									</td>
									<td><c:out value="${syCollectionList.collectionCodeName}" />
									</td>
									<td><c:out
											value="${syCollectionList.collectionCodeComment}" /></td>
									<td><fmt:formatDate value="${syCollectionList.commitDate}"
											pattern="yyyy-MM-dd HH:mm:ss" /></td>
								</tr>
							</c:forEach>
						</tbody>
					</table>
				</div>
			</div>
			
            <div class="portlet colors">
				<!-- BEGIN Category Title-->
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span>催收历史</span>
						<span id="collHistoryOpen"  style="display:none;float:right;"><a href="#" onclick="openCollHistory()" ><fmt:message key="openList"/></a></span> 
						<span id="collHistoryClose" style="float:right;"><a href="#" onclick="closeCollHistory()" ><fmt:message key="closeList"/></a></span> 
					</div>
				</div>
				<!-- END Category Title-->
				<div class="portlet-row"   id="collHistory">
					<table class="dataTable table-striped table-hover table-border">
						<thead>
							<tr>
								<th colspan="12">
									<form id="form1"
										actionn="viewcollectHS.jsp?objectName=Case&objectEvent=ViewCollectHS"
										method="post">
										<label for="userid">用户ID</label> <input type="text"
											name="userid" id="userid" style="width:100px;"
											value="<c:out value='${userid}'/>" /> <label
											for="actionCode">催收代码</label> <input type="text"
											name="actionCode" id="actionCode" style="width:100px;"
											value="<c:out value='${actionCode}'/>" /> <label for="memo">备注</label>
										<input type="text" name="memo" id="memo" style="width:100px;"
											value="<c:out value='${memo}'/>" /> <label
											for="collectionDate">催收日期</label> <input type="text"
											name="collectionDate1" id="collectionDate1"
											value="<c:out value='${collectionDate1}'/>" class="Wdate"
											onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d+180}'})" />
										-<input type="text" name="collectionDate2"
											id="collectionDate2"
											value="<c:out value='${collectionDate2}'/>" class="Wdate"
											onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d+180}'})" />
										<input type="button" class="btn btnSmall colors"
											value="<fmt:message key='Query'/>" onclick="getReturnData()" />
									</form>
								</th>
							</tr>
							<tr>
								<th>#</th>
								<th><fmt:message key="CollectionDate" /></th>
								<th><fmt:message key="ContactType" /></th>
								<th><fmt:message key="contactPerson" /></th>
								<th><fmt:message key="CollectionCode" /></th>
								<th><fmt:message key="CollectionResult" /></th>
								<th><fmt:message key="CollectionComment" /></th>
								<th><fmt:message key="NotifyTime" /></th>
								<th><fmt:message key="CommitAmount" /></th>
								<th><fmt:message key="CommitDate" /></th>
								<th><fmt:message key="contractNo" /></th>
								<c:if test="${Power=='Y'}">
									<th><fmt:message key="UserID" /></th>
								</c:if>
							</tr>
						</thead>
						<tbody>
							<c:forEach var="coll" items="${collectionList}" varStatus="vt">
								<tr>
									<td>#</td>
									<td><fmt:formatDate value="${coll['create_Datetime']}"
											pattern="yyyy-MM-dd HH:mm:ss" /></td>
									<td><c:out value="${coll['contact_Type']}" /></td>
									<td><c:out value="${linkManMap[coll['contact_Person']]}" />
									</td>
									<td><c:out value="${coll['collection_Code_Name']}" /></td>
									<td><c:if test="${!empty coll['collection_Result']}">
											<fmt:message key="${coll['collection_Result']}" />
										</c:if></td>
									<td><c:out value="${coll['collection_Code_Comment']}" />
									</td>
									<td><fmt:formatDate value="${coll['notify_Time']}"
											pattern="yyyy-MM-dd HH:mm:ss" /></td>
									<td><c:out value="${coll['commit_Amount']}" /></td>
									<td><fmt:formatDate value="${coll['commit_Date']}"
											pattern="yyyy-MM-dd HH:mm:ss" /></td>
									<td><c:out value="${coll['contract_No']}" /></td>
									<c:if test="${Power=='Y'}">
										<td><c:out value="${coll['collection_User']}" /></td>
									</c:if>
								</tr>
								<tr>
									<td colspan="3"><fmt:message key="memo" /></td>
									<td colspan="8"><c:out
											value="${coll['collection_Comment']}" /></td>
								</tr>
							</c:forEach>
						</tbody>
					</table>
				</div>
			</div>


		</div>
		<div style="height:160px;"></div>
	</div>
</body>
<!-- END BODY -->
</html>