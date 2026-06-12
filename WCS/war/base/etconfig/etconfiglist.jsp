<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
    var TABLE_NAME = "<fmt:message key="ET_CHARGE_PERCENTAGE_RULE_SETTINGS" />";
</script>
<table class="dataTable table-striped table-hover table-border">
    <thead class="flip-content">
    <th><fmt:message key="EtChargeType"/></th>
    <th><fmt:message key="priority"/></th>
    <th><fmt:message key="RENTAL_ID_START"/></th>
    <th><fmt:message key="RENTAL_ID_END"/></th>
    <th><fmt:message key="CUSTOMER_RTE_START"/></th>
    <th><fmt:message key="CUSTOMER_RTE_END"/></th>
    <th><fmt:message key="OVERDUE_DD_START"/></th>
    <th><fmt:message key="OVERDUE_DD_END"/></th>
    <th><fmt:message key="REQUEST_STATUS_DSC"/></th>
    <th><fmt:message key="FINANCIAL_PRODUCT_NME"/></th>
    <th><fmt:message key="ET_CHARGE_PERCENTAGE"/></th>
    <th><fmt:message key="remark"/></th>
    <th>
        <a class="btn blue" href="etconfignew.jsp?objectName=EtConfig&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
    </th>
    </thead>
    <tbody>
    <c:forEach var="list" items="${lists}">
        <tr>
            <td>
                <c:if test='${list.etConfigType=="1"}'> <fmt:message key="EtCharge"/> </c:if>
                <c:if test='${list.etConfigType=="2"}'> <fmt:message key="EtChargeReference"/> </c:if>
            </td>
            <td><c:out value="${list['priorityId']}"/></td>
            <td><c:out value="${list['rentalIdStart']}"/></td>
            <td><c:out value="${list['rentalIdEnd']}"/></td>
            <td><c:out value="${list['customerRteStart']}"/></td>
            <td><c:out value="${list['customerRteEnd']}"/></td>
            <td><c:out value="${list['overdueDdStart']}"/></td>
            <td><c:out value="${list['overdueDdEnd']}"/></td>
            <td><c:out value="${list['requestStatusDsc']}"/></td>
            <td><c:out value="${list['financialProductNme']}"/></td>
            <td><c:out value="${list['etChargePercentage']}"/></td>
            <td><c:out value="${list['remark']}"/></td>
            <td>
                <a href="etconfigedit.jsp?objectName=EtConfig&objectEvent=Edit&id=<c:out value="${list['id']}"/>"><fmt:message
                        key="Edit"/></a>
                <a onclick="del();"
                   href="etconfiglist.jsp?objectName=EtConfig&objectEvent=Remove&id=<c:out value="${list['id']}"/>"><fmt:message
                        key="delete"/></a>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script language="javascript">
    function del() {
        if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
    }
</script>
