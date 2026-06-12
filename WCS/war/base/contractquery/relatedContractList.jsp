<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
function viewRelated(contractId,caseId,contractNo){
	if(caseId ==null ||caseId ==""){
		parent.showDialog(window,980,500,'<fmt:message key="viewRelatedContract" />',"base/contractquery/contractInfo.jsp?objectName=ContractDetail&objectEvent=SearchDetail&contractId="+contractId);
	}else{
		parent.showDialog(window,980,500,'<fmt:message key="viewRelatedContract" />',"base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView&caseId="+caseId +"&contractNo="+contractNo);
	}
}
</script>
<div class="portlet colors">
		<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
				<thead>
					<tr>
					   <th style="text-align:center;"><fmt:message key="CaseSum.contractNo"/></th>
						<th style="text-align:center;"><fmt:message key="GacContract.proposalNbr"/></th>
						<th style="text-align:center;"><fmt:message key="customName"/></th>
						<th style="text-align:center;"><fmt:message key="CaseSumNew.bpMain.businessPartnerNbr"/></th>
						<th style="text-align:center;"><fmt:message key="Role"/></th>
						<th style="text-align:center;"><fmt:message key="Operation"/></th>
					</tr>
				</thead>
				<tbody>
				<c:forEach var="row" items="${relatedContracts}">
					<tr>
					    <td style="text-align: center;"><c:out value="${row['external_contract_nbr']}"   /></td>
						<td style="text-align:center;"><c:out value="${row['proposal_nbr']}"/></td>
						<td style="text-align:center;"><c:out value="${row['business_partner_nme']}"/></td>
						<td style="text-align:center;"><c:out value="${row['business_partner_nbr']}"/></td>
						<td style="text-align:center;"><c:out value="${row['role_dsc']}"/></td>
						<td style="text-align:center;"><a href="javascript:viewRelated('<c:out value="${row['contract_id']}"/>','<c:out value="${row['case_id']}"/>','<c:out value="${row['external_contract_nbr']}"/>')"> <fmt:message key="view" /></a></td>
					</tr>
				</c:forEach>
				<c:forEach var="row" items="${usccList}">
					<tr>
					    <td style="text-align: center;"><c:out value="${row['external_contract_nbr']}"   /></td>
						<td style="text-align:center;"><c:out value="${row['proposal_nbr']}"/></td>
						<td style="text-align:center;"><c:out value="${row['business_partner_nme']}"/></td>
						<td style="text-align:center;"><c:out value="${row['business_partner_nbr']}"/></td>
						<td style="text-align:center;"><c:out value="${row['role_dsc']}"/></td>
						<td style="text-align:center;"><a href="javascript:viewRelated('<c:out value="${row['contract_id']}"/>','<c:out value="${row['case_id']}"/>','<c:out value="${row['external_contract_nbr']}"/>')"> <fmt:message key="view" /></a></td>
					</tr>
				</c:forEach>
				</tbody>
			</table>
		</div>
</div>

<%@ include file="/basepage/module/datalist_footer.jsp" %>
