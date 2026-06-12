<%@page contentType="text/html;charset=GBK" %>
<!-- 引入脱敏工具JS -->
<script language="JavaScript" src="<%=basePath%>base/js/desensitization.js"></script>
<!-- 小眼睛+倒计时悬浮组件 -->
<div id="desensitizationEye" style="
    position: fixed;
    top: 100px;
    right: 20px;
    width: 50px;
    height: 50px;
    background: transparent;
    border: none;
    border-radius: 50%;
    cursor: move;
    z-index: 1000;
    text-align: center;
    padding: 5px;
    box-shadow: none;
    font-size: 12px;
    display: none;
">
    <div id="eyeIcon" style="
        width: 40px;
        height: 40px;
        cursor: pointer;
        margin: 3px auto;
        position: relative;
        display: flex;
        align-items: center;
        justify-content: center;
    " title="查看原值">
        <!-- 完整眼睛图标 -->
        <div id="eyeContainer" style="
            width: 30px;
            height: 20px;
            position: relative;
        ">
            <!-- 眼睛轮廓 -->
            <div id="eyeShape" style="
                width: 30px;
                height: 20px;
                background: white;
                border: 2px solid #dc3545;
                border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;
                position: relative;
                box-sizing: border-box;
            ">
                <!-- 瞳孔 -->
                <div id="eyePupil" style="
                    width: 10px;
                    height: 10px;
                    background: #dc3545;
                    border-radius: 50%;
                    position: absolute;
                    top: 50%;
                    left: 50%;
                    transform: translate(-50%, -50%);
                "></div>
            </div>
        </div>
    </div>
    <div id="countdown" style="
        color: #dc3545;
        font-weight: bold;
        font-size: 10px;
        line-height: 1.2;
        text-shadow: 1px 1px 2px rgba(255, 255, 255, 0.8);
        display: none;
    ">5:00
    </div>
    <div id="statusText" style="
        color: #6c757d;
        font-size: 9px;
        line-height: 1.2;
        display: none;
    "></div>
</div>

<!-- 快速申请弹窗 -->
<div id="applyModal" style="
    display: none;
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    z-index: 1001;
">
    <div style="
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        background: white;
        padding: 20px;
        border-radius: 8px;
        width: 400px;
    ">
        <h4>敏感信息查看申请</h4>
        <div style="margin: 15px 0;">
            <label>用户：</label>
            <input type="text" id="applyUserId" readonly style="width: 100%; padding: 5px; background: #f8f9fa;">
        </div>
        <div style="margin: 15px 0;">
            <label>合同号：</label>
            <input type="text" id="applyContractNo" readonly style="width: 100%; padding: 5px; background: #f8f9fa;">
        </div>
        <div style="margin: 20px 0; text-align: right;">
            <button onclick="submitApply()" style="
                background: #007bff;
                color: white;
                border: none;
                padding: 8px 16px;
                border-radius: 4px;
                margin-right: 10px;
                cursor: pointer;
            ">确定
            </button>
            <button onclick="closeApplyModal()" style="
                background: #6c757d;
                color: white;
                border: none;
                padding: 8px 16px;
                border-radius: 4px;
                cursor: pointer;
            ">取消
            </button>
        </div>
    </div>
</div>

<script type="text/javascript">
    var desensitizationTimer = null;
    var timeRemaining = 300; // 5分钟 = 300秒
    var isDesensitized = true; // 默认脱敏状态
    // 优先从全局变量contractNo（如JSP传递）获取，否则从URL参数获取
    var contractNo = (typeof contractNo !== 'undefined' && contractNo) ? contractNo : (function () {
        var match = window.location.search.match(/[?&]contractNo=([^&]*)/);
        return match ? decodeURIComponent(match[1]) : '';
    })();

    var currentUserId = '<%= userId %>';

    $(document).ready(function () {

        checkDesensitizationOpen(function (isOpen) {
            if (!isOpen) {
                console.log('[脱敏] 脱敏功能关闭状态');
            } else {
                console.log('[脱敏] 页面初始化开始');
                console.log('[脱敏] 当前用户ID:', currentUserId);
                console.log('[脱敏] 合同号:', contractNo);

                // 初始化脱敏系统
                initializeDesensitization();

                // 让悬浮窗可拖拽
                makeDraggable();

                // 点击眼睛图标
                $('#eyeIcon').click(function () {
                    console.log('[脱敏] 眼睛图标被点击，当前状态:', isDesensitized ? '脱敏' : '查看中');

                    if (isDesensitized) {
                        // 脱敏状态，处理查看请求
                        handleViewRequest();
                    } else {
                        // 已经是查看状态，点击关闭
                        closeDesensitization();
                    }
                })
            }
        });

    });

    // 设置眼睛状态：红色（未申请/无效）、黄色（审批中）、绿色（已审批且有效）
    function setEyeStatus(status) {
        var color, statusText;

        switch (status) {
            case 'red':
            case 'pending':
            case 'invalid':
                color = '#dc3545'; // 红色
                statusText = '未申请/无效/红色';
                break;
            case 'yellow':
            case 'approving':
                color = '#ffc107'; // 黄色
                statusText = '审批中/黄色';
                break;
            case 'green':
            case 'approved':
            case 'valid':
                color = '#28a745'; // 绿色
                statusText = '已审批且有效/绿色';
                break;
            default:
                // 兼容旧的boolean参数
                if (status === true) {
                    color = '#dc3545'; // 红色
                    statusText = '待申请/红色(兼容模式)';
                } else if (status === false) {
                    color = '#28a745'; // 绿色
                    statusText = '可用/绿色(兼容模式)';
                } else {
                    color = '#dc3545'; // 默认红色
                    statusText = '默认/红色';
                }
                break;
        }

        console.log('[脱敏] 设置眼睛状态:', statusText, '颜色:', color);
        $('#eyeShape').css('border-color', color);
        $('#eyePupil').css('background', color);
    }

    // 初始化脱敏系统
    function initializeDesensitization() {
        console.log('[脱敏] 开始初始化脱敏系统...');

        //开始脱敏
        DesensitizationUtils.autoInitialize();
        setupNormalMode();
        getApprovalStatus(function (status) {
            if (status.startsWith('APPROVED_VIEWING:')) {
                console.log("[脱敏] 已经查看了，直接显示")
                var remainingSeconds = parseInt(status.split(':')[1]);
                startViewingWithCountdown(remainingSeconds);
            }
        });
    }

    // 初始化脱敏系统
    function initializeDesensitizationWithCheckWhiteList() {
        console.log('[脱敏] 开始初始化脱敏系统...');

        checkWhiteList(function (isWhiteList) {
            if (!isWhiteList) {
                //开始脱敏
                DesensitizationUtils.autoInitialize();
                setupNormalMode();
                getApprovalStatus(function (status) {
                    if (status.startsWith('APPROVED_VIEWING:')) {
                        console.log("[脱敏] 已经查看了，直接显示")
                        var remainingSeconds = parseInt(status.split(':')[1]);
                        startViewingWithCountdown(remainingSeconds);
                    }
                });
            } else {
                isDesensitized = false;
                console.log('[脱敏] 白名单用户，不做处理，显示原值、不初始化小眼睛');
            }
        });
    }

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

    // 设置白名单模式
    function setupWhiteListMode() {
        console.log('[脱敏] 用户在白名单中，隐藏小眼睛，显示原始数据');
        $('#desensitizationEye').hide();
        isDesensitized = false;
        showOriginalData();
    }

    // 设置普通模式
    function setupNormalMode() {
        console.log('[脱敏] 用户不在白名单中，显示小眼睛，显示脱敏数据');
        $('#desensitizationEye').show();
        isDesensitized = true;

        // 获取审批状态并设置眼睛颜色
        getApprovalStatus(function (status) {
            setEyeStatusByApprovalResult(status);
        });
    }

    // 处理查看请求（点击小眼睛时调用）
    function handleViewRequest() {
        console.log('[脱敏] 处理查看请求...');

        getApprovalStatus(function (status) {
            processViewRequest(status);
        });
    }

    // 获取审批状态
    function getApprovalStatus(callback) {
        $.ajax({
            url: '<%=basePath%>base/ajaxpage.jsp',
            type: 'POST',
            data: {
                objectName: 'DesensitizationAuth',
                objectEvent: 'CheckApprovalStatus',
                userId: currentUserId,
                contractNo: contractNo
            },
            success: function (result) {
                result = result.replace(/\r\n/g, '');
                console.log('[脱敏] 审批状态:', result);
                callback(result);
            },
            error: function () {
                console.log('[脱敏] 获取审批状态失败');
                callback('ERROR');
            }
        });
    }

    // 处理查看请求（根据审批状态）
    function processViewRequest(status) {
        switch (status) {
            case 'APPROVED_NOT_STARTED':
                startViewingWithTimeSetup();
                break;
            case 'REJECTED':
                console.log("申请被拒绝，重新发起申请！")
                showApplyModal();
                break;
            case 'APPROVED_EXPIRED':
                showApplyModal();
                break;
            case 'PENDING':
                alert('您的申请正在审批中，请稍后再试');
                break;
            case 'ERROR':
                alert('检查审批状态失败，请稍后再试');
                break;
            default:
                if (status.startsWith('APPROVED_VIEWING:')) {
                    var remainingSeconds = parseInt(status.split(':')[1]);
                    startViewingWithCountdown(remainingSeconds);
                } else {
                    // 未申请
                    showApplyModal();
                }
                break;
        }
    }

    // 根据审批状态设置眼睛颜色（仅用于初始化）
    function setEyeStatusByApprovalResult(status) {
        switch (status) {
            case 'APPROVED_NOT_STARTED':
                setEyeStatus('green');
                $('#eyeIcon').attr('title', '查看原值');
                break;
            case 'PENDING':
                setEyeStatus('yellow');
                $('#eyeIcon').attr('title', '查看原值审批中');
                break;
            case 'ERROR':
            case 'REJECTED':
            case 'APPROVED_EXPIRED':
                setEyeStatus('red');
                $('#eyeIcon').attr('title', '查看原值');
                break;
            default:
                if (status.startsWith('APPROVED_VIEWING:')) {
                    setEyeStatus('green');
                    $('#eyeIcon').attr('title', '查看原值');
                    var remainingSeconds = parseInt(status.split(':')[1]);
                    startCountdown(remainingSeconds);
                    $('#countdown').show();
                } else {
                    setEyeStatus('red');
                    $('#eyeIcon').attr('title', '查看原值');
                }
                break;
        }
    }


    // 直接开始查看（无需审批）
    function startViewingDirectly() {
        console.log('[脱敏] 无需审批，直接开始查看');
        setEyeStatus('green');
        startDesensitization();
        startCountdown();
    }

    // 开始查看（需要设置查看时间）
    function startViewingWithTimeSetup() {
        console.log('[脱敏] 审批通过但未开始查看，设置查看开始时间');
        setEyeStatus('green');

        setViewingStartTime(function (success) {
            if (success) {
                // 重新获取剩余时间并开始查看
                getApprovalStatus(function (status) {
                    if (status.startsWith('APPROVED_VIEWING:')) {
                        var remainingSeconds = parseInt(status.split(':')[1]);
                        startViewingWithCountdown(remainingSeconds);
                    } else {
                        alert('获取查看时间失败，请稍后再试');
                    }
                });
            } else {
                alert('开始查看失败，请稍后再试');
            }
        });
    }

    // 设置查看开始时间
    function setViewingStartTime(callback) {
        $.ajax({
            url: '<%=basePath%>base/ajaxpage.jsp',
            type: 'POST',
            data: {
                objectName: 'DesensitizationAuth',
                objectEvent: 'StartViewing',
                userId: currentUserId,
                contractNo: contractNo
            },
            success: function (result) {
                result = result.replace(/\r\n/g, '');
                console.log('[脱敏] 设置查看时间结果:', result);
                callback(result === 'SUCCESS');
            },
            error: function () {
                console.log('[脱敏] 设置查看时间请求失败');
                callback(false);
            }
        });
    }

    // 开始查看（有剩余时间）
    function startViewingWithCountdown(remainingSeconds) {
        console.log('[脱敏] 在有效查看时间内，剩余秒数:', remainingSeconds);
        setEyeStatus('green');
        startDesensitization();
        startCountdown(remainingSeconds);
    }

    // 显示申请窗口
    function showApplyModal() {
        $('#applyUserId').val(currentUserId);
        $('#applyContractNo').val(contractNo);
        $('#applyModal').show();
    }

    // 关闭申请窗口
    function closeApplyModal() {
        $('#applyModal').hide();
    }

    // 提交申请
    function submitApply() {
        console.log('[脱敏] 开始提交申请...');
        $.ajax({
            url: '<%=basePath%>base/ajaxpage.jsp',
            type: 'POST',
            data: {
                objectName: 'DesensitizationAuth',
                objectEvent: 'SubmitApply',
                userId: currentUserId,
                contractNo: contractNo
            },
            success: function (result) {
                result = result.replace(/\r\n/g, '');
                console.log('[脱敏] 申请提交结果:', result);
                if (result === 'SUCCESS') {
                    console.log('[脱敏] 申请提交成功');
                    setEyeStatus('yellow'); // 设置为黄色（审批中）
                    alert('申请提交成功，请等待审批');
                    closeApplyModal();
                } else if (result === 'APPLY_FAILED') {
                    console.log('[脱敏] 申请提交失败');
                    alert('检查审批状态失败，请稍后再试');
                    closeApplyModal();
                } else {
                    console.log('[脱敏] 申请提交失败，详细信息:', result);
                    alert('申请提交失败：' + result);
                    closeApplyModal();
                }
            },
            error: function () {
                console.log('[脱敏] 申请提交请求失败');
                alert('申请提交失败，请稍后再试');
            }
        });
    }

    // 开始脱敏查看
    function startDesensitization() {
        console.log('[脱敏] 开始脱敏查看');
        isDesensitized = false;

        // 显示倒计时
        $('#countdown').show();
        $('#eyeIcon').attr('title', '点击关闭查看');

        // 显示原始数据
        showOriginalData();
    }

    // 关闭脱敏查看
    function closeDesensitization(skipStatusCheck) {
        console.log('[脱敏] 关闭脱敏查看, skipStatusCheck:', skipStatusCheck);
        isDesensitized = true;

        // 隐藏倒计时
        $('#countdown').hide();
        $('#eyeIcon').attr('title', '点击查看原值');

        // 停止倒计时
        if (desensitizationTimer) {
            console.log('[脱敏] 清除倒计时定时器');
            clearInterval(desensitizationTimer);
            desensitizationTimer = null;
        }

        // 显示脱敏数据
        showDesensitizedData();

        // 重新设置眼睛状态（如果不跳过状态检查）
        if (!skipStatusCheck) {
            getApprovalStatus(function (status) {
                setEyeStatusByApprovalResult(status);
            });
        }
    }

    // 开始倒计时（从指定秒数开始）
    function startCountdown(seconds) {
        // 如果传入了秒数参数，则使用该值，否则使用默认值300秒
        if (seconds !== undefined) {
            timeRemaining = seconds;
            console.log('[脱敏] 开始倒计时，剩余秒数:', seconds);
        } else {
            timeRemaining = 300; // 默认5分钟
            console.log('[脱敏] 开始倒计时，使用默认时间: 300秒');
        }

        if (desensitizationTimer) {
            console.log('[脱敏] 清除之前的倒计时定时器');
            clearInterval(desensitizationTimer);
        }

        // 立即更新一次显示
        var minutes = Math.floor(timeRemaining / 60);
        var seconds = timeRemaining % 60;
        var timeStr = minutes + ':' + (seconds < 10 ? '0' : '') + seconds;
        $('#countdown').text(timeStr);
        console.log('[脱敏] 倒计时显示:', timeStr);

        desensitizationTimer = setInterval(function () {
            timeRemaining--;

            var minutes = Math.floor(timeRemaining / 60);
            var seconds = timeRemaining % 60;
            var timeStr = minutes + ':' + (seconds < 10 ? '0' : '') + seconds;

            $('#countdown').text(timeStr);

            if (timeRemaining <= 0) {
                // 时间到，自动关闭
                console.log('[脱敏] 倒计时结束，自动关闭查看');
                closeDesensitization(true); // 跳过状态检查，避免重复提示
                setEyeStatus('red');
                alert('查看时间已到，已自动恢复脱敏状态');
            }
        }, 1000);
    }

    // 显示原始数据
    function showOriginalData() {
        console.log('[脱敏] 开始显示原始数据');
        var count = 0;
        $('.desensitized-field').each(function () {
            var $this = $(this);
            var enableToggle = $this.data('enable-toggle');
            console.log('[脱敏] enable-toggle:', enableToggle);

            // 只处理可切换的字段（data-enable-toggle="true"）
            if (enableToggle === true || enableToggle === 'true') {
                var originalValue = $this.data('original-value');
                if (originalValue !== undefined && originalValue !== '') {
                    if ($this.is('input')) {
                        // 对于input字段，设置原始值
                        $this.val(originalValue);
                        console.log('[脱敏] 恢复input原值:', originalValue);
                    } else {
                        // 对于其他元素，直接设置文本
                        $this.text(originalValue);
                        console.log('[脱敏] 恢复文本原值:', originalValue);
                    }
                    count++;
                } else {
                    // 如果没有原值数据，尝试从当前文本获取
                    var currentText = $this.text().trim();
                    if (currentText && currentText !== '') {
                        console.log('[脱敏] 字段已是原值:', currentText);
                        count++;
                    }
                }
            }
        });
        console.log('[脱敏] 显示了', count, '个可切换字段的原始数据');
    }

    // 显示脱敏数据
    function showDesensitizedData() {
        console.log('[脱敏] 开始显示脱敏数据');
        var count = 0;
        $('.desensitized-field').each(function () {
            var $this = $(this);
            var desensitizedValue = $this.data('desensitized-value');

            if (desensitizedValue !== undefined && desensitizedValue !== '') {
                if ($this.is('input')) {
                    // 对于input字段，设置脱敏值
                    $this.val(desensitizedValue);
                    console.log('[脱敏] 恢复input脱敏值:', desensitizedValue);
                } else {
                    // 对于其他元素，直接设置文本
                    $this.text(desensitizedValue);
                    console.log('[脱敏] 恢复文本脱敏值:', desensitizedValue);
                }
                count++;
            } else {
                // 如果没有脱敏值，但有字段类型，尝试重新脱敏
                var fieldType = $this.data('field-type');
                var originalValue = $this.data('original-value') || ($this.is('input') ? $this.val() : $this.text().trim());

                if (fieldType && originalValue && typeof DesensitizationUtils !== 'undefined') {
                    var newDesensitizedValue = DesensitizationUtils.autoMask(originalValue, fieldType);
                    $this.data('desensitized-value', newDesensitizedValue);

                    if ($this.is('input')) {
                        // 为input字段设置脱敏值
                        $this.val(newDesensitizedValue);
                        console.log('[脱敏] 重新脱敏input字段:', fieldType, originalValue, '->', newDesensitizedValue);
                    } else {
                        $this.text(newDesensitizedValue);
                        console.log('[脱敏] 重新脱敏文本字段:', fieldType, originalValue, '->', newDesensitizedValue);
                    }
                    count++;
                }
            }
        });
        console.log('[脱敏] 显示了', count, '个字段的脱敏数据');
    }

    // 使悬浮窗可拖拽
    function makeDraggable() {
        var isDragging = false;
        var dragOffset = {x: 0, y: 0};

        $('#desensitizationEye').mousedown(function (e) {
            if (e.target.id === 'eyeIcon') return; // 不拖拽眼睛图标

            isDragging = true;
            var offset = $(this).offset();
            dragOffset.x = e.pageX - offset.left;
            dragOffset.y = e.pageY - offset.top;

            $(document).mousemove(function (e) {
                if (isDragging) {
                    $('#desensitizationEye').css({
                        left: e.pageX - dragOffset.x + 'px',
                        top: e.pageY - dragOffset.y + 'px',
                        right: 'auto'
                    });
                }
            });

            $(document).mouseup(function () {
                isDragging = false;
                $(document).unbind('mousemove mouseup');
            });
        });
    }

    // 页面卸载时清理定时器
    $(window).on('beforeunload', function () {
        console.log('[脱敏] 页面卸载，清理定时器');
        if (desensitizationTimer) {
            clearInterval(desensitizationTimer);
        }
    });
</script>
