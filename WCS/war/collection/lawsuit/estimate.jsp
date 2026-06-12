<%@ include file="/basepage/module/datalist_header.jsp" %>

<style>
	textarea.fiveoo{width:80%;}
	input[type=text]{width:80%;}
</style>

<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="javascript">
	var TABLE_NAME = "";
	$(":input").removeAttr("disabled");
	function setDate(){
		var date = document.getElementById("estimateDate");
		
		var time='<c:out value="${lawEstimate.estimateTime}"/>';
		if(time!=null&&time!="")
			date.value=time.substring(0,10);
	}
	
	function getReturnData()
	{	
		var rules = {
		  	formName:'form1',
		  	orgName:{minLength:1,maxLength: 30,type:"string"},
		  	estimateAmount:{minLength:0,maxLength: 10,type:"money"},
		  	startingPrice:{minLength:0,maxLength: 10,type:"money"},
		  	auctionPrice:{minLength:0,maxLength: 10,type:"money"},
		  	address:{minLength:0,maxLength: 100,type:"string"},
		  	memo:{minLength:0,maxLength: 500,type:"string"},
		  	linkman:{minLength:0,maxLength: 20,type:"string"},
		  	phone:{minLength:0,maxLength: 12,type:"string"}
	    };
	    
		if(!validateField(rules)){
		   return false;
		}
		
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=LitigaDetail&objectEvent=<c:if test="${lawEstimate.estimateId == null}">AddEstimate</c:if><c:if test="${lawEstimate.estimateId != null}">EditEstimate</c:if>";
	  
	    var data={
	           caseId: '<c:out value="${param['caseId']}"/>',
	           contractNo: '<c:out value="${param['contractNo']}"/>',
	           estimateId: '<c:out value="${lawEstimate.estimateId}"/>',
	           orgName: $("#orgName").attr("value"),
	           agencyProperty: $("#agencyProperty").attr("value"),
	           address: $("#address").attr("value"),
	           linkman: $("#linkman").attr("value"),
	           phone: $("#phone").attr("value"),
	           startingPrice: $("#startingPrice").attr("value"),
	           auctionPrice: $("#auctionPrice").attr("value"),
	           estimateDate: $("#estimateDate").attr("value"),
	           estimateAmount:$("#estimateAmount").attr("value"),
	           memo: $("#memo").attr("value")	           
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

<form name="form1" method="post" action="<%=basePath%>collection/lawsuit/estimate.jsp?objectName=LitigaDetail&objectEvent=<c:if test="${lawEstimate.estimateId == null}">AddEstimate</c:if><c:if test="${lawEstimate.estimateId != null}">EditEstimate</c:if>">
<input type="hidden" name="caseId" value="<c:out value="${param['caseId']}"/>"/>
<input type="hidden" name="contractNo" value="<c:out value="${param['contractNo']}"/>"/>
<input type="hidden" name="estimateId" value="<c:out value="${lawEstimate.estimateId}"/>"/>
<input type="hidden" id="ajaxResult"/>
<table class="dataTable table-striped table-hover table-border">	
	<tr class="tableContent">
		<td style="width:140px;"><fmt:message key="lawsuit.estimate"/></td>
		<td>
			<input type="text" maxLength="30" des="<fmt:message key="lawsuit.estimate"/>" name="orgName" id="orgName" value='<c:out value="${lawEstimate.orgName}"/>'/>
		</td>
	</tr>
		<tr class="tableContent">
		<td ><fmt:message key="lawsuit.agencyProperty"/></td>
		<td>
			<select name="agencyProperty" id="agencyProperty">
			<c:forEach var="ft" items="${agencyPropertyMap}">
				<c:choose >
					<c:when test="${ft.key==lawEstimate.agencyProperty}">
						<option value="<c:out value="${ft.key}"/>" selected><c:out value="${ft.value}"/></option>
					</c:when>
					<c:otherwise>
						<option value="<c:out value="${ft.key}"/>"><c:out value="${ft.value}"/></option>
					</c:otherwise>
				</c:choose>	
			</c:forEach>
			</select>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="Address"/></td>
		<td>
			<textarea id="address" maxLength="150" des="<fmt:message key="Address"/>" name="address" rows="2" class="fiveoo"><c:out value="${lawEstimate.orgAddress}"/></textarea>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="contactPerson"/></td>
		<td>
			<input type="text" id="linkman" maxLength="22" des="<fmt:message key="CONTACT_PERSON"/>" name="linkman" value='<c:out value="${lawEstimate.linkman}"/>'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="telphoneNo"/></td>
		<td>
			<input type="text" id="phone" maxLength="24" des="<fmt:message key="Phone"/>" name="phone" value='<c:out value="${lawEstimate.phone}"/>'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="startingPrice"/></td>
		<td>
			<input type="text"   id="startingPrice"  maxLength="24" des="<fmt:message key="startingPrice"/>" name="startingPrice" value='<c:out value="${lawEstimate.startingPrice}"/>'/></textarea>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="auctionPrice"/></td>
		<td>
			<input type="text"   id="auctionPrice"  maxLength="24" des="<fmt:message key="auctionPrice"/>" name="auctionPrice" value='<c:out value="${lawEstimate.auctionPrice}"/>'/></textarea>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="lawsuit.estimateDate"/></td>
		<td>
			<input type="text" readonly="readonly" id="estimateDate" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>',dateFmt:'yyyy-MM-dd'})" des="<fmt:message key="lawsuit.estimateDate"/>" name="estimateDate" value='<fmt:formatDate value="${lawEstimate.estimateTime}" pattern="yyyy-MM-dd" />'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="lawsuit.estimateAmount"/></td>
		<td>
			<input type="text" id="estimateAmount" maxLength="12" des="<fmt:message key="lawsuit.estimateAmount"/>" name="estimateAmount" value='<c:out value="${lawEstimate.estimateAmount}"/>'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="memo"/></td>
		<td>
			<textarea id="memo"  maxLength="500" des="<fmt:message key="memo"/>" name="memo" rows="15" class="fiveoo"><c:out value="${lawEstimate.memo}"/></textarea>
		</td>
	</tr>

</table>
</form>

<script>
  jQuery(document).ready(function() {    
     var t = "<c:out value="${type}"/>";
     if(t=="saved"){
     	parent.closeDialog();
		parent.handleReturn("Refresh");
     }
  });
</script>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>