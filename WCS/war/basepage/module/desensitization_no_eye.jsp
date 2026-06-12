<%@page contentType="text/html;charset=GBK" %>
<!-- 引入脱敏工具JS -->
<script language="JavaScript" src="<%=basePath%>base/js/desensitization.js"></script>

<script type="text/javascript">
    var currentUserId = '<%= userId %>';

    $(document).ready(function () {
        checkDesensitizationOpen(function (isOpen) {
            if (isOpen) {
                //开始脱敏
                DesensitizationUtils.autoInitialize();
                setupNormalMode();
            }
        });
    });


    // 检查脱敏功能开关
    function checkDesensitizationOpen(callback) {
        $.ajax({
            url: '<%=basePath%>base/ajaxpage.jsp',
            type: 'POST',
            data: {
                objectName: 'DesensitizationAuth',
                objectEvent: 'checkDesensitizationOpen',
            },
            success: function (result) {
                result = result.replace(/\r\n/g, '');
                console.log('[脱敏] 检查脱敏功能开关:', result);
                callback(result === 'Y');
            },
            error: function () {
                console.log('[脱敏] 检查脱敏功能开关');
                callback(false);
            }
        });
    }
    // 检查白名单状态
    function checkWhiteList(callback) {
        $.ajax({
            url: '<%=basePath%>base/ajaxpage.jsp',
            type: 'POST',
            data: {
                objectName: 'DesensitizationAuth',
                objectEvent: 'CheckWhiteList',
                userId: currentUserId
            },
            success: function (result) {
                result = result.replace(/\r\n/g, '');
                console.log('[脱敏] 白名单检查结果:', result);
                callback(result === 'Y');
            },
            error: function () {
                console.log('[脱敏] 白名单检查失败，按普通用户处理');
                callback(false);
            }
        });
    }

</script>
