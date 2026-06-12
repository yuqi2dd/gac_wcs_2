<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<script type="text/javascript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script type="text/javascript">

var selectValue;

function viewOpHistory(contractNo){
	parent.parent.showDialog(window,600,350,"操作记录","<%=basePath%>base/mandatoryColl/contractOPList.jsp?objectName=MandatoryCollMana&objectEvent=QueryContractOp&contractNo="+contractNo);
}

function toEdit(contractNo,stageTag){
	parent.parent.showDialog(window,600,350,"更新催收标识","<%=basePath%>base/mandatoryColl/contractStageEdit.jsp?objectName=MandatoryCollMana&objectEvent=ToEdit&contractNo="+contractNo+"&stageTag="+stageTag);
}

function selectAllCheckBox(obj){
	   
    if(obj.checked){
         selectValue=obj.value;
         var checkboxObjs=document.getElementsByName("_check_box_");
	     for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=true;
	        // form1.sendData.value=form1.sendData.value+obj.id+":"+obj.value;      
	    }
    }
}
function deSelectAllCheckBox(){
	selectValue=null;
      var checkboxObjs=document.getElementsByName("_check_box_");
	   for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=false;
	    }
}

function cancelColl(buttonObj){
	if(!confirm("确定取消选中的合同？")){
		return;
	}
    setData();
    var sendDataValue=form1.sendData.value;
    //var reasonId=form1.reasonId.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
    showWait(true);
    buttonObj.disabled=true;
   

    var url=formURLForExport("txt");
 	var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
    
      if(sendDataValue!=null&&sendDataValue!=''&&selectValue!='_all'){
           url=url+"&sendData="+sendDataValue;
        }
      if(selectValue!=null){
         url=url+"&selectAll="+selectValue;
      }
   
	 //var myAjax = new Ajax.Request(url, {method: 'post', onComplete: showSuccess});	
	 form1.action=url;
	 form1.submit(); 
    
}


function updatelCollTag(buttonObj){
	if(!confirm("确定更新选中的合同的入催标识？")){
		return;
	}
    setData();
    var sendDataValue=form1.sendData.value;
    //var reasonId=form1.reasonId.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
    showWait(true);
    buttonObj.disabled=true;
   

    var url=formURLForUpdate("txt");
 	var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
    
      if(sendDataValue!=null&&sendDataValue!=''&&selectValue!='_all'){
           url=url+"&sendData="+sendDataValue;
        }
      if(selectValue!=null){
         url=url+"&selectAll="+selectValue;
      }
	 //var myAjax = new Ajax.Request(url, {method: 'post', onComplete: showSuccess});	
	 form1.action=url;
	 form1.submit(); 
    
}


function formURLForExport(ExportType){
	 var url="<%=basePath%>base/mandatoryColl/mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=CancelColl";
	 return url;
}

function formURLForUpdate(ExportType){
	 var url="<%=basePath%>base/mandatoryColl/mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=UpdateStageTag";
	 return url;
}


function setData(){
	
	   var checkboxObjs=document.getElementsByName("_check_box_");
	   
	   for(var i=0;i<checkboxObjs.length;i++){
	      var obj=checkboxObjs[i];
	      if(obj.checked)
	         form1.sendData.value=form1.sendData.value+obj.value+";";      
	   }
}

function showWait(show)
{
		if(show)
		{
			//alert(show);
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
}

function search(){
	 var rules = {
		  formName:'form2',
		  contractNo:{minLength:0,maxLength:10,type:"string"}
	  };
	validateForm(rules,"","") 
}
</script>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>

<div style="padding:0px;width:100%;height:95%;line-height:20px;overflow:auto;overflow-x:hidden;">
  <!-- BEGIN int waive off list.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"> <fmt:message key="mandatoryContractMana" /></span></div>
    </div>
	<div>
	
	<form id="form2" action="mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=Query" method="post">
<table class="dataTable table-striped table-hover">
	<tr>
		<td><fmt:message key="contractNo"/>:<input type="text" name="contractNo" id="contractNo" value="<c:out value='${contractNo}'/>" maxlength="10" onblur="validInput_CharAndNum(this)"/></td>
		<td><fmt:message key="stageTag"/>:
		<select id="stageTag" name="stageTag">
			<option></option>
			<c:forEach items="${mandatoryStage}" var="rec3">
				<option value="<c:out value="${rec3.id}"/>" <c:if test="${stageTag==rec3.id}">selected</c:if>><c:out value="${rec3.value}"/></option>
				</c:forEach>
		</select> </td>
		<td><fmt:message key="isOut"/>
		<select id="isOut" name="isOut">
			<option></option>
				<option value="<c:out value="Y"/>" <c:if test="${isOut=='Y'}">selected</c:if>>Y</option>
				<option value="<c:out value="N"/>" <c:if test="${isOut=='N'}">selected</c:if>>N</option>
		</select>
		</td>
		<td><fmt:message key="isInCase"/>
		<select id="inCase" name="inCase">
			<option></option>
				<option value="<c:out value="Y"/>" <c:if test="${inCase=='Y'}">selected</c:if>>Y</option>
				<option value="<c:out value="N"/>" <c:if test="${inCase=='N'}">selected</c:if>>N</option>
		</select>
		</td>
		<td width="400px;"></td>
    	<td>
		<input type="button" class="btn btnSmall colors" value="<fmt:message key='Search'/>" onclick="search()"/>
		</td>
	</tr>
</table>
</form>


    <form name="form1" id="form1" method="post">
	<table width="100%" height="20px">
	   	   <tr>
	   	    <td>
	   	    	<input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
		   	   <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/>
		   	  <input type="hidden" name="sendData" value="">
	   	   </td>
	   	    <td align="right">
	   	    <select id="updateStageTag" name="updateStageTag">
			<option></option>
			<c:forEach items="${mandatoryStage}" var="rec3">
				<option value="<c:out value="${rec3.id}"/>" ><c:out value="${rec3.value}"/></option>
				</c:forEach>
			</select>&nbsp; 
	   	    <input type="button" id="" value="<fmt:message key='updateMandatoryFlag'/>" class="Button" onclick="updatelCollTag(this)"/>&nbsp; 
	   	    <input type="button" id="addTag" value="<fmt:message key='cancelColl'/>" class="Button" onclick="cancelColl(this)"/></td>
	   	   </tr>
	</table>
</form> 


                   
	<table class="dataTable table-striped table-hover table-border">
	<thead>
			<tr>
				<th>&nbsp; </th>
				<th><fmt:message key="CONTRACT_NUMBER" /></th>
				<th><fmt:message key="CUSTOMER_NAME" /></th>
				<th><fmt:message key="CaseSumNew.requestStatusCde" /></th>
				<th><fmt:message key="financialProductNme" /></th>
				<th><fmt:message key="stageTag" /></th>
				<th><fmt:message key="isOut" /></th>
				<th><fmt:message key="setInTime" /></th>
				<th><fmt:message key="updateTime" /></th>
				<th><fmt:message key="updateUser" /></th>
				<th align="center"><fmt:message key="Operation" /></th>
			</tr>
		</thead>
		<tbody>
			<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
				<tr>
				<td>
			<input type="checkBox" name="_check_box_" 
			id="<c:out value="${_row['EXTERNAL_CONTRACT_NBR']}"/>" value="<c:out value="${_row['EXTERNAL_CONTRACT_NBR']}"/>" 
			class="noBorder" />
			<a href="<%=basePath %>base/contractquery/contractInfo.jsp?objectName=ContractDetail&objectEvent=SearchDetail&contractId=<c:out value="${_row['CONTRACT_ID']}"/>&contractNo=<c:out value="${_row['EXTERNAL_CONTRACT_NBR']}"/>"><fmt:message key="View" /></a>
			</td>
				<td align="center"><c:out value="${_row['EXTERNAL_CONTRACT_NBR']}"/></td>
				<td align="center"><c:out value="${_row['BUSINESS_PARTNER_NME']}"/></td>
				<td align="center"><c:out value="${_row['REQUEST_STATUS_DSC']}"/></td>
				<td align="center"><c:out value="${_row['FINANCIAL_PRODUCT_NME']}"/></td>
				<td align="center">
				<c:forEach items="${mandatoryStage}" var="rec3">
					<c:choose>
					<c:when test="${rec3.id== _row['STAGE_TAG']}"> 
							<c:out value="${rec3.value}"/>
  					</c:when> 
  					</c:choose>
				</c:forEach></td>
				<td align="center"><c:out value="${_row['OUT_TAG']}"/></td>
				<td align="center"><fmt:formatDate value="${_row['IN_TIME']}" type="both" dateStyle="default" timeStyle="default"/></td>
				<td align="center"><fmt:formatDate value="${_row['UPDATE_TIME']}" type="both" dateStyle="default" timeStyle="default"/></td>
				<td align="center"><c:out value="${_row['UPDATE_USER']}"/></td>
				<td align="center">
				<!-- 
					<c:if test="${_row['OUT_TAG'] !='Y' && _row['IN_CASE'] != 'Y' && _row['IN_CASE'] != 'N'}"><a href="javascript:toEdit('<c:out value="${_row['EXTERNAL_CONTRACT_NBR']}"/>','<c:out value="${_row['STAGE_TAG']}"/>')"><fmt:message key="Update" /></a></c:if>
					 -->
					&nbsp;
					<a href="javascript:viewOpHistory('<c:out value="${_row['EXTERNAL_CONTRACT_NBR']}"/>')"><fmt:message key="opHistory" /></a>
				</td>
				</tr>
			</c:forEach>
	</tbody>
	</table>
	</div>
   </div>
   <!-- end int waive off. list-->
   <!-- END PAGE -->
   <div style="height:25%">
   </div>
</div>

   <!-- END CONTAINER -->
<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table width="169" height="62" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px"> 
       <tr align="center" valign="middle"> 
         <td><fmt:message key="PleaseWaiting"/></td> 
       </tr> 
     </table> 
    </td> 
 </tr> 
</table> 
</div>
<%@ include file="/basepage/module/datalist_footer.jsp" %>