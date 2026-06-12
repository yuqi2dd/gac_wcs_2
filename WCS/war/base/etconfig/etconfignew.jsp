<%
    String TABLE_COLOR = "blue"; //green red blue yellow purple
%>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
    var TABLE_NAME = "<fmt:message key="ET_CHARGE_PERCENTAGE_RULE_SETTINGS" />";
</script>

<form name="form1" method="post" action="">
    <table class="dataTable table-border">
        <tbody>
        <tr>
            <td class="tdTitle" style="width:250px;"><font color="red">*</font><fmt:message key="EtChargeType"/></td>
            <td>
                <select id="etConfigType" name="etConfigType">
                    <option value="1"><fmt:message key="EtCharge"/></option>
                    <option value="2"><fmt:message key="EtChargeReference"/></option>
                </select>
            </td>
        </tr>

        <tr>
            <td class="tdTitle" style="width:250px;"><font color="red">*</font><fmt:message key="priority"/></td>
            <td><input type="text" id="priorityId" name="priorityId"/></td>
        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="RENTAL_ID_START"/></td>
            <td><input type="text" id="rentalIdStart" name="rentalIdStart"/></td>

        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="RENTAL_ID_END"/></td>
            <td><input type="text" id="rentalIdEnd" name="rentalIdEnd"/></td>

        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="CUSTOMER_RTE_START"/></td>
            <td><input type="text" id="customerRteStart" name="customerRteStart"/></td>

        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="CUSTOMER_RTE_END"/></td>
            <td><input type="text" id="customerRteEnd" name="customerRteEnd"/></td>

        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="OVERDUE_DD_START"/></td>
            <td><input type="text" id="overdueDdStart" name="overdueDdStart"/></td>

        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="OVERDUE_DD_END"/></td>
            <td><input type="text" id="overdueDdEnd" name="overdueDdEnd"/></td>

        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="REQUEST_STATUS_DSC"/></td>
            <td><input type="text" id="requestStatusDsc" name="requestStatusDsc"/></td>

        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="FINANCIAL_PRODUCT_NME"/></td>
            <td><input type="text" id="financialProductNme" name="financialProductNme"/></td>

        </tr>
        <tr>
            <td class="tdTitle"><font color="red">*</font><fmt:message key="ET_CHARGE_PERCENTAGE"/></td>
            <td><input type="text" id="etChargePercentage" name="etChargePercentage"/></td>

        </tr>
        <tr>
            <td class="tdTitle"><fmt:message key="remark"/></td>
            <td><input type="text" id="remark" name="remark"/></td>

        </tr>
        </tbody>
    </table>
    <div class="form-actions nobg fluid">
        <button type="button" onclick="save()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
        <button type="button" onclick="window.location.href='etconfiglist.jsp?objectName=EtConfig&objectEvent=Query'"
                class="btn default"><fmt:message key="Back"/></button>
    </div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script language="javascript">
    function save() {
        var rules = {
            formName: 'form1',
            etConfigType: {minLength: 1, maxLength: 8, type: "string"},
            priorityId: {minLength: 1, maxLength: 8, type: "int"},
            rentalIdStart: {minLength: 0, maxLength: 8, type: "int"},
            rentalIdEnd: {minLength: 0, maxLength: 8, type: "int"},
            customerRteStart: {minLength: 0, maxLength: 8, type: "money"},
            customerRteEnd: {minLength: 0, maxLength: 8, type: "money"},
            overdueDdStart: {minLength: 0, maxLength: 8, type: "int"},
            overdueDdEnd: {minLength: 0, maxLength: 8, type: "int"},
            requestStatusDsc: {minLength: 0, maxLength: 100, type: "string"},
            financialProductNme: {minLength: 0, maxLength: 100, type: "string"},
            etChargePercentage: {minLength: 1, maxLength: 8, type: "money"},
            remark: {minLength: 0, maxLength: 120, type: "string"}
        };

        if (!validateField(rules)) {
            return false;
        }
        var etConfigType = $("#etConfigType").val();
        var priorityId = $("#priorityId").val();
        var rentalIdStart = $("#rentalIdStart").val();
        var rentalIdEnd = $("#rentalIdEnd").val();
        var customerRteStart = $("#customerRteStart").val();
        var customerRteEnd = $("#customerRteEnd").val();
        var overdueDdStart = $("#overdueDdStart").val();
        var overdueDdEnd = $("#overdueDdEnd").val();
        var requestStatusDsc = $("#requestStatusDsc").val();
        var financialProductNme = $("#requestStatusDsc").val();
        var etChargePercentage = $("#etChargePercentage").val();
        var remark = $("#remark").val();

        if (parseInt(rentalIdStart) > parseInt(rentalIdEnd)) {
            alert("<fmt:message key="rentalIdStartMustLessThanrentalIdEnd"/>");
            return false;
        }
        if (parseFloat(customerRteStart) > parseFloat(customerRteEnd)) {
            alert("<fmt:message key="customerRteStartMustLessThancustomerRteEnd"/>");
            return false;
        }
        if (parseInt(overdueDdStart) > parseInt(overdueDdEnd)) {
            alert("<fmt:message key="overdueDdStartMustLessThanoverdueDdEnd"/>");
            return false;
        }

        var formaction = 'etconfiglist.jsp?objectName=EtConfig&objectEvent=Add';
        form1.action = formaction;
        form1.submit();
    }
</script>