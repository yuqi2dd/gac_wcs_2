<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK"%>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script>

	var CATEGORY_T = "";
	var TABLE_NAME = "任务跟进人重分配";

	function selectAllCheckBox(obj) {

		if (obj.checked) {
			var checkboxObjs = document.getElementsByName("cbTaskId");
			for ( var i = 0; i < checkboxObjs.length; i++) {
				checkboxObjs[i].checked = true;
				// form1.sendData.value=form1.sendData.value+obj.id+":"+obj.value;      
			}
		}
	}

	function deSelectAllCheckBox() {
		var checkboxObjs = document.getElementsByName("cbTaskId");
		for ( var i = 0; i < checkboxObjs.length; i++) {
			checkboxObjs[i].checked = false;
		}
	}
	
	function reassign(){
	  var taskArry= $("input[type=checkbox][name=cbTaskId]");
	  var selectedItems = 0;
	  var unSelectedItems = 0;
	  var taskIds = ""; // 选中的task id
	  
	  for(var i=0;i<taskArry.length;i++){   
	      if(taskArry[i].checked==true){
	        selectedItems = selectedItems + 1;
	        taskIds = taskIds + taskArry[i].value + "_"; 
	      }
	      else{
	        unSelectedItems = unSelectedItems + 1;
	      }
      }
      
      if(selectedItems<1){
	     alert("请选择任务!");
	     return;
      }
      
      var params = "";
      var selectAll = $("input[name=selectAll]:checked").val(); 
      if(selectAll=="_all" && unSelectedItems==0){ // 所有记录
        if(!confirm("您选择了所有记录执行重分配，确认继续?")){
          return;
        }
        
        var caseType = $("#caseType").val();
		var bpName = $("#bpName").val();
		var province = $("#province").val();
		var city = $("#city").val();
		var region = $("#region").val();
		var taskUser = $("#taskUser").val();
		var psName = $("#psName").val();
		
		params = params + '&caseType=' + caseType 
		         + '&bpName=' + bpName 
		         + '&province=' + province
		         + '&city=' + city
		         + '&region=' + region
		         + '&taskUser=' + taskUser
		         + '&psName=' + psName
		         + '&selectAll=' + selectAll;
		         
           
      }
      else{// 当页选中记录
        var caseType = $("#caseType").val();
        params = params + '&taskIds=' + taskIds + '&caseType=' + caseType;
        
      }
      
	  
	  parent.parent.showDialog(window,600,150,"任务跟进人重分配","<%=basePath%>base/task/reassign/reassignPS.jsp?objectName=ReassignTask&objectEvent=PreReassignPS"+params);
	}
	
	// 查询
	function qryTasks(){
	   form1.action = "<%=basePath%>base/task/reassign/psList.jsp?objectName=ReassignTask&objectEvent=QueryPSTasks";
	   var rules = {
			  formName:'form1',
			  bpName:{minLength:0,maxLength:10,type:"string"},
			  province:{minLength:0,maxLength:10,type:"string"},
			  city:{minLength:0,maxLength:10,type:"string"},
			  region:{minLength:0,maxLength:10,type:"string"},
			  psName:{minLength:0,maxLength:10,type:"string"}
		  }; 
		validateForm(rules,"","");
	}
	
	// 取消重分配
	function cancelAssign(){
	  var taskArry= $("input[type=checkbox][name=cbTaskId]");
	  var selectedItems = 0;
	  var unSelectedItems = 0;
	  var taskIds = ""; // 选中的task id
	  for(var i=0;i<taskArry.length;i++){   
	      if(taskArry[i].checked==true){
	        selectedItems = selectedItems + 1;
	        taskIds = taskIds + taskArry[i].value + "_"; 
	      }
	      else{
	        unSelectedItems = unSelectedItems + 1;
	      }
      }
      
      if(selectedItems<1){
	     alert("请选择任务!");
	     return;
      }
      
    
      
      var params = "";
      var selectAll = $("input[name=selectAll]:checked").val(); 
      if(selectAll=="_all" && unSelectedItems==0){ // 所有记录
        if(!confirm("您选择了所有记录执行取消重分配，确认继续?")){
          return;
        }
      }
      else{
         params = params + "&taskIds=" +taskIds;
      }
         
      form1.action = "<%=basePath%>base/task/reassign/psList.jsp?objectName=ReassignTask&objectEvent=CancelAssign&taskIds="+taskIds+"&selectAll="+selectAll;
	   var rules = {
			  formName:'form1',
			  bpName:{minLength:0,maxLength:10,type:"string"},
			  province:{minLength:0,maxLength:10,type:"string"},
			  city:{minLength:0,maxLength:10,type:"string"},
			  region:{minLength:0,maxLength:10,type:"string"},
			  psName:{minLength:0,maxLength:10,type:"string"}
		  }; 
		validateForm(rules,"","");
		
	}  
	
	function handleReturnData(rtv){
		if(rtv=="Refresh"){
			qryTasks();
		}
    }
</script>
<form name="form1" id="form1" method="post" action="<%=basePath%>base/task/reassign/psList.jsp?objectName=ReassignTask&objectEvent=QueryPSTasks">
<input type="hidden" id="assignMethod" name="assignMethod" value="<c:out value="${taskCategory.assignMethod}"/>"/>
<table class="dataTable" >
	<tbody>
	   <tr>
	      <td colspan="2">
	         <label for="caseType">案件类型</label>
	       
	        <select id="caseType" name="caseType">
	    			<option value="OUTSR_COLL" <c:if test="${caseType=='OUTSR_COLL' }">selected</c:if>>外包</option>
	    			<option value="LITIG_COLL" <c:if test="${caseType=='LITIG_COLL' }">selected</c:if>>诉讼</option>			
			</select>
				
   	        <label for="bpName"><fmt:message key="GacBpMain.businessPartnerNme"/></label>
    		<input type="text" name="bpName" id="bpName" style="width:100px;" value="<c:out value='${bpName }'/>" maxlength="20" onblur="validInput_GbkAndChar(this)"/>
    		
    		<label for="province"><fmt:message key="CaseSum.stateNme"/></label>
    		<input type="text" name="province" id="province" style="width:100px;" value="<c:out value='${province }'/>"/>
    		
    		<label for="city"><fmt:message key="CaseSum.cityNme"/></label>
    		<input type="text" name="city" id="city" style="width:100px;" value="<c:out value='${city }'/>"/>
    		<label for="region"><fmt:message key="CityRegion"/></label>
    		<input type="text" name="region" id="region" style="width:100px;" value="<c:out value='${region }'/>"/>
    		
    		<label for="taskUser">催收员/外包公司</label>
    		<input type="text" name="taskUser" id="taskUser" style="width:100px;" value="<c:out value='${taskUser }'/>"/>
    		
    		<label for="psName"><%--<fmt:message key="psNme"/> --%>专员</label>
    		<input type="text" name="psName" id="psName" style="width:100px;" value="<c:out value='${psName }'/>"/>
    		
    		
    	</td>
	   </tr>
	   <tr>
	      <td colspan="2">
	      <label for="overDueDD_start">逾期天数范围</label>
    		<input type="text" name="overDueDD_start" id="overDueDD_start" style="width:100px;" value="<c:out value='${overDueDD_start }'/>"/>-
    		<input type="text" name="overDueDD_end" id="overDueDD_end" style="width:100px;" value="<c:out value='${overDueDD_end }'/>"/>

	      <label for="overDueAmt_start">逾期金额范围</label>
    		<input type="text" name="overDueAmt_start" id="overDueAmt_start" style="width:100px;" value="<c:out value='${overDueAmt_start }'/>"/>-
    		<input type="text" name="overDueAmt_end" id="overDueAmt_end" style="width:100px;" value="<c:out value='${overDueAmt_end }'/>"/>    		

    		<label for="lastActionCode">最近行动代码</label>
    		<input type="text" name="lastActionCode" id="lastActionCode" style="width:100px;" value="<c:out value='${lastActionCode }'/>"/>

			  <label for="contractNo">合同号</label>
			  <input type="text" name="contractNo" id="contractNo" style="width:100px;" value="<c:out value='${contractNo }'/>" maxlength="10" onblur="validInput_CharAndNum(this)"/>
    		<input type="button" class="btn btnSmall colors" value="<fmt:message key='Query'/>" onclick="qryTasks()"/>        
	      </td>
	   </tr>
   	   <tr>
   	    <td>
   	      <input type="radio" class="noBorder"  name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	      <input type="radio" class="noBorder"  name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	      <input type="radio" class="noBorder"  name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/>
   	    </td>
   	    
   	    <td align="right">
   	      <input type="button" id="btnReassign" value="<fmt:message key='Reassign'/>" class="Button" onclick="reassign()"/>
   	      <input type="button" id="btnCancel" value="取消重分配" class="Button" onclick="cancelAssign()"/>
   	    </td>
   	   </tr>   	   
   	</tbody>
</table>

<%-- 数据列表 --%>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th style="width: 80px"><fmt:message key="selectOp"/></th>
	    
			<th style="width: 150px;"><fmt:message key="GacBpMain.businessPartnerNme"/></th>
			<th style="width: 150px;"><fmt:message key="CaseSumNew.overdueDD"/></th>
		    <th style="width: 150px;"><fmt:message key="CaseSum.totalOdAmt"/></th>
		    <th style="width: 200px;"><fmt:message key="CaseSum.contractNo"/></th>
		    <th style="width: 325px;"><fmt:message key="CategoryName"/></th>
		    <th style="width: 80px;"><fmt:message key="stateCde"/></th>
		    <th style="width: 80px;"><fmt:message key="CaseSum.cityNme"/></th>
		    <th style="width: 200px;"><fmt:message key="CityRegion"/></th>
		    <th style="width: 550px;">催收员/外包公司</th>
		    <th style="width: 325px;">最近行动代码</th>
		    <th style="width: 325px;">跟进专员</th>
		</tr>
	</thead>
	<tbody>
	   <c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		 <tr>
			 <td>
		       <input type="checkBox" name="cbTaskId" id="" value="<c:out value="${_row.task_id}" />" class="noBorder" />
		     </td>
		
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.business_Partner_Nme}" />
			  </td>
		      <td style="word-break:break-all;word-wrap:break-word;">
			    <c:out value="${_row.overdue_DD}" />
			  </td>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.total_Od_Amt}" />
			  </td>
		      <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.contract_No}" />
			  </td>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.task_Category_Name}" />
			  </td>
		      <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.state_Nme}" />
			  </td>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.city_Nme}" />
			  </td>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.region_name}" />
			  </td>
		      <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.user_name_cn}" />
			  </td>		    
		      <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.last_collection_code}" />
			  </td>		  
		      <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row.follow_up_ps_n}" />
			  </td>  
		</tr>
		</c:forEach>	
   </tbody>
</table>

</form>

<script type="text/javascript">
	$(document).ready(function() {   
	   
	  }
	);
</script>
<%@ include file="/basepage/module/datalist_footer_s.jsp" %>




