<%@ include file="/basepage/module/datalist_header.jsp"%>

<style>
	textarea.fiveoo{width:80%;}
	input[type=text]{width:80%;}
</style>

<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="javascript">
	var TABLE_NAME = "";
	$(":input").removeAttr("disabled");
	function getReturnData(){
				
		var rules = {
		  	formName:'form1',
		  	contactedBfVisit:{minLength:1,maxLength: 8,type:"string"},
		  	visitDate:{minLength:1,maxLength: 18,type:"string"},
		  	visitType:{minLength:1,maxLength: 8,type:"string"},
		  	odAmountWhenVisit:{minLength:0,maxLength: 10,type:"money"},
		  	nextAction:{minLength:1,maxLength: 8,type:"string"},
		  	detailOfNextAction:{minLength:0,maxLength: 1024,type:"string"},
		  	nextReviewDate :{minLength:1,maxLength: 10,type:"string"}
	    };
	    
		if(!validateField(rules)){
		   return false;
		}
		
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=cfvInfo&objectEvent=SaveCfvRecord";
	  
	    var data={
	           caseId: '<c:out value="${param['caseId']}"/>',
	           cfvRecordId: '<c:out value="${param['cfvRecordId']}"/>',
	           visitDate: $("#visitDate").attr("value"),
	           visitType: $("#visitType").attr("value"),
	           contactedBfVisit: $("#contactedBfVisit").attr("value"),
	           odAmountWhenVisit: $("#odAmountWhenVisit").attr("value"),
	           nextAction: $("#nextAction").attr("value"),
	           detailOfNextAction: $("#detailOfNextAction").attr("value"),
	           nextReviewDate: $("#nextReviewDate").attr("value")
	    };
	    
	    // initialize
	    $("#ajaxResult").attr("value", "");
	    $.ajax({
		  type: 'POST',
		  url: url,
		  data: data,
		  async:false,
		  contentType: "application/x-www-form-urlencoded; charset=utf-8", 
		  success: function(result){
			$("#ajaxResult").attr("value", result);
	      }
		});
		
		var retResult=$("#ajaxResult").attr("value");
	    return retResult;
	}
</script>

<c:set var="language">
	<c:choose>
		<c:when test="${sessionScope.language=='zh_CN'}">zh-cn</c:when>
		<c:when test="${sessionScope.language=='zh_TW'}">zh-tw</c:when>
		<c:when test="${sessionScope.language=='en_EN'}">en</c:when>
	</c:choose>
</c:set>

<form name="form1" id="form1" method="post" action="<%=basePath%>collection/field/editCfvRecord.jsp?objectName=cfvInfo&objectEvent=SaveCfvRecord">
<input type="hidden" name="caseId" value="<c:out value="${param['caseId']}"/>"/>
<input type="hidden" name="cfvRecordId" value="<c:out value="${param['cfvRecordId']}"/>"/>
<input type="hidden" id="ajaxResult"/>

<table class="dataTable table-striped table-hover table-border">
	
	<tr>
		<td style="width:140px;"><fmt:message key="cfv_contacted_bf_visit"/></td>
		<td>
			<select name="contactedBfVisit" id="contactedBfVisit">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvRecord.contactedBfVisit==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td style="width:80px;"><fmt:message key="cfv_visit_date"/></td>
		<td><input type="text" name="visitDate" id="visitDate" style = "width:150px" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd HH:mm'})" value="<c:out value="${visitDate}"/>"/></td>
	</tr>
	<tr>
		<td><fmt:message key="cfv_visit_type"/></td>
		<td>
		   <select name="visitType" id="visitType">
			  <c:forEach var="items" items="${visitAddrTypeMap}">
				 <option <c:if test="${cfvRecord.visitType==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="cfv_od_amount_when_visit"/></td>
		<td><input type="text" name="odAmountWhenVisit" id="odAmountWhenVisit" style = "width:100px" value="<c:out value="${cfvRecord.odAmountWhenVisit}"/>"/></td>
	</tr>
	<tr>
		<td><fmt:message key="cfv_next_action"/></td>
		<td>
			<select name="nextAction" id="nextAction">
			   <c:forEach var="items" items="${cfvNextActionMap}">
				 <option <c:if test="${cfvRecord.nextAction==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="cfv_detail_of_next_action"/></td>
		<td>
			<textarea name="detailOfNextAction" id="detailOfNextAction" rows="6" class="fiveoo"><c:out value="${cfvRecord.detailOfNextAction}"/></textarea>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="cfv_next_review_date"/></td>
		<td>
			<input type="text"  style = "width:100px" name="nextReviewDate" id="nextReviewDate" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})" value="<c:out value="${nextReviewDate}"/>"/>
		</td>
	</tr>
</table>

<script>
  jQuery(document).ready(function() {    
     var t = "<c:out value="${type}"/>";
     if(t=="saved"){
     	parent.closeDialog();
     	parent.parent.handleReturn("Refresh");
     }
  });
</script>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>