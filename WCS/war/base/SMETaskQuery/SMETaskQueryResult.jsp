<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple
	String PAGE_TITLE = "Model";
%>
<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<!-- 引入水印功能 -->
<%@include file="/basepage/module/watermark.jsp"%>
<!-- 引入脱敏，但无小眼睛组件 -->
<%@include file="/basepage/module/desensitization_no_eye.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="taskQuery"/>";
 	
 	function ExportResult(){
		var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
		var url=formURLForExport();
		var newW=window.open(url,"",windowFeatures);
		newW.focus();
	}
	function formURLForExport(){
		var url="<%=request.getContextPath()%>/base/blank.jsp?objectName=SMETaskQuery&objectEvent=Export&queryType=CollectionCase";
		return url;
	}
	
   function exportCustomerInfo(){
	      var number =0;
	      var docType ;
	      var sendData='';
	      var checkboxObjs=document.getElementsByName("_check_box_");
          for(var i=0;i<checkboxObjs.length;i++){
               var obj=checkboxObjs[i];
               if(obj.checked){
                   docType = obj.value;
                   number = number +1;
                   sendData =sendData+obj.value+";";    
               }           
       }
       
       if(number ==0){
    	   alert("请选择需要导出的客户信息！");
           return;
       }
       if(number ==1)
       {
          sendData =docType;
          var url = "<%=request.getContextPath()%>/base/blank.jsp?objectName=CustInfoExport&objectEvent=ExportSMEDoc&contractNo=";
		  window.open(url + sendData); 
       }
       else{
          var url = "<%=request.getContextPath()%>/base/blank.jsp?objectName=CustInfoExport&objectEvent=SMECustExportDoc&contractNo=";
		  window.open(url + sendData); 	
       }
        
    }

 	function selectAllCheckBox(obj) {

		if (obj.checked) {
			var checkboxObjs = document.getElementsByName("_check_box_");
			for ( var i = 0; i < checkboxObjs.length; i++) {
				checkboxObjs[i].checked = true;
				// form1.sendData.value=form1.sendData.value+obj.id+":"+obj.value;      
			}
		}
	}

	function deSelectAllCheckBox() {
		var checkboxObjs = document.getElementsByName("_check_box_");
		for ( var i = 0; i < checkboxObjs.length; i++) {
			checkboxObjs[i].checked = false;
		}
	}
	
	function parallelTask(){
	  var taskArry= $("input[type=checkbox][name=_check_box_]");
	  var selectedItems = 0;
	  var taskIds = ""; // 选中的task id
	  
	  for(var i=0;i<taskArry.length;i++){   
	      if(taskArry[i].checked==true){
	        selectedItems = selectedItems + 1;
	        var taskId = taskArry[i].id;
	        taskId = taskId.replace("task_", "");
	        taskIds = taskIds + taskId + "_"; 
	      }
      }
      
      if(selectedItems<1){
	     alert("请选择任务!");
	     return;
      }
      
      var params = "";
      // 选中的记录
      params = params + '&taskIds=' + taskIds;
	  parent.parent.showDialog(window,480,300,"并行任务","<%=basePath%>base/SMETaskQuery/SMEBatchParallel.jsp?objectName=TaskManager&objectEvent=SMEPreBatchParallel"+params);
	}
</script>

<table class="dataTable"  width="100%">
	<tbody>
   	   <tr>
   	    <td>
   	      <input type="radio" class="noBorder"  name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	      <input type="radio" class="noBorder"  name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/>
   	    </td>
   	    
   	    <td align="right" colspan="2">
   	      <input type="button" id="btnParallel" value="批量并行催收" class="Button" onclick="parallelTask()"/>
   	    </td>
   	   </tr>   
	<tr>
		<td width="10%"><INPUT type="button" name="commit" value="<fmt:message key="exportCaseTask"/>" onclick="ExportResult()" class="button"></td>
		<td width="25%"><font color="red"><fmt:message key="BatchExpTips4CaseTask"/></font></td>
	    <td width="30%"><input type="hidden" id="exportCustomerInfo" value="<fmt:message key="ExportCustomerInfo" />" class="Button" onclick="exportCustomerInfo()"/></td>
	</tr>
   	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
<table class="dataTable table-striped table-hover table-border" style="text-align:center;">
	<thead>
		<tr >
		    <th style="width: 45px">		    
		    </th>
	    <c:set var="_fields" value="${resultFields}" />
		<c:forEach var="_hdr" items="${resultFields}" varStatus="rowLine" begin="1">
			<c:choose>
				<c:when test="${rowLine.index==18}"><th><fmt:message key="parallelFlag"/></th></c:when>
				<c:otherwise><th><fmt:message key="${_hdr}"/></th></c:otherwise>
			</c:choose>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td width='40px'>
			<std:urlencode var="_pkValue" value="${_row['TASK_ID']}" />
			<std:urlencode var="_contractNo" value="${_row['contract_No']}" />
			
			<a href="<%=basePath%>base/task/taskview.jsp?objectName=TaskManager&objectEvent=TaskSearch&taskId=<c:out value="${_pkValue}"/>">
				<fmt:message key="doTask" /></a>
			<input type="checkBox" name="_check_box_"  d="<c:out value='${_contractNo}'/>" value="<c:out value='${_contractNo}'/>" id='task_<c:out value="${_pkValue}" />' />
			</td>
			<c:forEach var="_hdr" items="${_row}" varStatus="rowLine" begin="2">		
		 		<c:if test="${rowLine.index>=0}">
					<td>
						<div title="<c:out value="${_hdr.value}"/>" 
								<c:if test="${rowLine.index==9||rowLine.index==12||rowLine.index==13||rowLine.index==14||rowLine.index==15||rowLine.index==17}"> 
									style="white-space:nowrap;width:60px;overflow:hidden;text-overflow:ellipsis;"
								</c:if>
								<c:if test="${rowLine.index==1}"> 
									style="white-space:nowrap;width:40px;overflow:hidden;text-overflow:ellipsis;"
								</c:if>
								<c:if test="${rowLine.index==19&&_hdr.value=='Y'}">
		  							style="background-color:red;width:100%;height:100%;align:center;padding:20px 0;"
		  						</c:if> 
								>
								<c:if test="${rowLine.index==12&&not empty _hdr.value}">
		 							 <fmt:message key="${_hdr.value}"/>
		  						</c:if>
		   						<c:if test="${rowLine.index!=12||empty _hdr.value}">
									<c:choose>
										<c:when test="${_hdr.key == 'BUSINESS_PARTNER_NME'}">
											<!--脱敏字段-->
											<span class="desensitized-field"
												  data-field-type="name"
												  data-enable-toggle="false">
											   <c:out value="${_hdr.value}"/>
											</span>
										</c:when>
										<c:otherwise>
											<c:out value="${_hdr.value}"/>
										</c:otherwise>
									</c:choose>
		  						</c:if> 
		  						
			  			</div>
		  			</td>
		  	</c:if>
			</c:forEach>
		</tr>
	</c:forEach>
	
</tbody>
<tr >
 <td colspan="24" >
  <a class="btn blue" href="SMETaskQuery.jsp?objectName=SMETaskQuery&objectEvent=View&queryType=SMETask"><fmt:message key="returnTaskQuery"/></a>
 </td>
</tr>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>