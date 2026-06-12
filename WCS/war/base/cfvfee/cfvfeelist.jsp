<%@ include file="/basepage/module/datalist_header.jsp" %>

<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>


<script>
 	var TABLE_NAME ="<fmt:message key='cfvFeeList'/>";
	
</script>
<script type="text/javascript">

	
//补登费用
	function fillCfvFee(routeId,bsdt){
		var routeId=routeId;
		var currentDt = "<c:out value="${currentDt}" />";
		var url= '';
		if(bsdt ==currentDt ){
			url="<%=basePath%>base/cfvfee/fillCfvFee2.jsp?objectName=CfvFeeManager&objectEvent=PreFillCfvFee&routeId="+routeId;
		}else{
			url="<%=basePath%>base/cfvfee/fillCfvFee.jsp?objectName=CfvFeeManager&objectEvent=PreFillCfvFee&routeId="+routeId;
		}
		parent.showDialog(window,600,400,"补登实地费用",url);
	}

//关闭补登费用窗口
	jQuery(document).ready(function() {    
        var t = "<c:out value="${type}"/>";
        if(t=="saved"){
        	parent.closeDialog();
        	parent.handleParentReturn("Refresh");
        }
     });
     function handleReturnData(rtv){
		if(rtv=="Refresh"){
		var url = "<%=basePath%>base/cfvfee/cfvfeelist.jsp?objectName=CfvFeeManager&objectEvent=Query";
		window.location = url;
		}
	}
	
	//费用清单导出
	function exportCfvFee(){
		var feeMoth=document.getElementById("feeMoth").value;
		if(feeMoth==""){
			alert("<fmt:message key='mustMoth'/>");
			return;
		}
		 
		var flag=document.getElementById("flag").value;
		
		var url = '<%=basePath%>base/blank.jsp?objectName=CfvFeeManager&objectEvent=ExportFeeList&feeMoth='+feeMoth+'&flag='+flag;
		window.open(url);
		
	}
//
</script>

<form id="form1" action="cfvfeelist.jsp?objectName=CfvFeeManager&objectEvent=Query" method="post">

<table class="dataTable table-striped table-hover">
	<tr>
		<td><fmt:message key='cfvFee.feeDate'/>
		<input type="text" name="feeDate1" id="feeDate1" style="width:100px;" value="<c:out value='${feeDate1}'/>" 
			class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
		-
		<input type="text" name="feeDate2" id="feeDate2" style="width:100px;" value="<c:out value='${feeDate2}'/>" 
			class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
		</td>
		<td>
		<input type="submit" class="btn btnSmall colors" value="<fmt:message key='Search'/>" />
		</td>
	</tr>
	
</table>

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th width="6%"><fmt:message key ='cfvFee.feeDate'/></th>
			<th width="5%"><fmt:message key ='CaseSum.contractNo'/></th>
			<th width="5%"><fmt:message key ='cfvFee.businessPartnerName'/></th>
		    <th width="5%"><fmt:message key ='cfvFee.startTime'/></th>
		    <th width="5%"><fmt:message key ='cfvFee.endTime'/></th>
		    <th width="15%"><fmt:message key ='cfvFee.startPoint'/></th>
		    <th width="14%"><fmt:message key ='cfvFee.endPoint'/></th>
		    <th width="4%"><fmt:message key ='cfvFee.mileage'/></th>
		    <th width="4%"><fmt:message key ='cfvFee.parkingFee'/></th>
		    <th width="4%"><fmt:message key ='cfvFee.tollFee'/></th>
		    <th width="4%"><fmt:message key ='cfvFee.hotelFee'/></th>
		    <th width="4%"><fmt:message key ='cfvFee.refuelingFee'/></th>
		    <th width="5%"><fmt:message key ='cfvFee.otherFee'/></th>
		    <th width="11%"><fmt:message key ='cfvFee.feeDemo'/></th>
		    <th width="6%"><fmt:message key ='cfvFee.createDatetime'/></th>
		   <%--  <th width="3%"><fmt:message key ='Operation'/></th> --%>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<td width="6%"><c:out value="${_row['create_date']}" /></td>
	 	<td  width="5%"><c:out value="${_row['contract_no']}" /></td>
	 	<td  width="5%"><c:out value="${_row['business_Partner_Nme']}" /></td>
	 	<td  width="5%"><c:out value="${_row['start_date']}" /></td>
	 	<td  width="5%"><c:out value="${_row['end_date']}" /></td>
	 	<td width="15%"><c:out value="${_row['start_address']}" /></td>
	 	<td width="14%"><c:out value="${_row['end_address']}" /></td>
	 	<td width="4%"><c:out value="${_row['distance']}" /></td>
	 	<td width="4%"><c:out value="${_row['parking_Fee']}" /></td>
	 	<td width="4%"><c:out value="${_row['toll_Fee']}" /></td>
	 	<td width="4%"><c:out value="${_row['hotel_Fee']}" /></td>
	 	<td width="4%"><c:out value="${_row['refueling_Fee']}" /></td>
	 	<td width="5%" ><c:out value="${_row['other_Fee']}" /></td>
	 	<td width="11%"><c:out value="${_row['fee_Demo']}" /></td>
	 	<td width="6%"><c:out value="${_row['create_Datetime']}" /></td>
	 	<%-- <td  width="3%"><a href="javascript:fillCfvFee('<c:out value="${_row['route_id']}" />','<c:out value="${_row['create_date']}" />')" >补登</a></td> --%>
	 	</tr>
	 </c:forEach>
</tbody>
</table>
</form>
<fmt:message key='cfvFee.feeDate'/>
<input type="text" name="feeMoth" id="feeMoth" style="width:100px;" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M',dateFmt:'yyyy-MM',maxDate:'%y-%M'})"/>
<fmt:message key='type'/>
<select name="flag" id="flag" autofocus="autofocus">
	<option value="O" selected="selected" <c:if test="${flag=='O'}">selected</c:if>>自有车</option>
	<option value="R" <c:if test="${flag=='R'}">selected</c:if>>租车</option>
</select>
<input type="button" class="btn btnSmall colors" value="<fmt:message key='exportCfvFeeList'/>" onclick="exportCfvFee()"/>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
