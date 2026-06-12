<%@page contentType="text/html;charset=GBK" %>

<%
    String userName = (String) session.getAttribute("userLocalName");
    String userId = (String) request.getSession().getAttribute("username");
%>

<!-- 水印功能 -->
<div id="watermark" style="
    position: fixed !important;
    top: 0 !important;
    left: 0 !important;
    width: 100% !important;
    height: 100% !important;
    background-repeat: repeat !important;
    background-size: 280px 140px !important;
    pointer-events: none !important;
    z-index: 999999 !important;
    opacity: 0.3 !important;
    display: block !important;
">
</div>

<script type="text/javascript">
    // 水印功能脚本

    // 确保jQuery加载后再执行
    function initWatermark() {
        if (typeof $ === 'undefined') {
            // 如果jQuery未加载，500ms后重试
            setTimeout(initWatermark, 500);
            return;
        }

        $(document).ready(function () {
            var userName = '<%= userName %>';

            // 更新水印时间每分钟
            function updateWatermark() {
                try {
                    var now = new Date();
                    var month = (now.getMonth() + 1).toString();
                    var day = now.getDate().toString();
                    var hours = now.getHours().toString();
                    var minutes = now.getMinutes().toString();
                    var seconds = now.getSeconds().toString();

                    // 手动添加前导零，避免使用padStart
                    if (month.length < 2) month = '0' + month;
                    if (day.length < 2) day = '0' + day;
                    if (hours.length < 2) hours = '0' + hours;
                    if (minutes.length < 2) minutes = '0' + minutes;
                    if (seconds.length < 2) seconds = '0' + seconds;

                    var timeString = now.getFullYear() + '-' + month + '-' + day + ' ' +
                        hours + ':' + minutes + ':' + seconds;

                    var watermarkText = 'GSAFC WCS ' + userName + ' ' + timeString;

                    // 使用Canvas生成水印图片
                    try {
                        var canvas = document.createElement('canvas');
                        canvas.width = 500;
                        canvas.height = 200;
                        var ctx = canvas.getContext('2d');

                        // 清除画布
                        ctx.clearRect(0, 0, canvas.width, canvas.height);

                        // 设置文本样式
                        ctx.font = 'bold 20px Arial, sans-serif';
                        ctx.fillStyle = 'rgba(0, 0, 0, 0.25)'; // 提高透明度使水印更明显
                        ctx.textAlign = 'center';
                        ctx.textBaseline = 'middle';

                        // 保存当前状态
                        ctx.save();

                        // 移动到画布中心并旋转
                        ctx.translate(250, 100);
                        ctx.rotate(-25 * Math.PI / 180); // 稍微调整角度

                        // 绘制水印文本
                        ctx.fillText(watermarkText, 0, 0);

                        // 恢复状态
                        ctx.restore();

                        var canvasUrl = canvas.toDataURL('image/png');
                        // 使用attr方式设置样式，确保覆盖其他CSS
                        var currentStyle = $('#watermark').attr('style');
                        var newStyle = currentStyle.replace(/background-image:[^;]*;?/g, '') +
                            'background-image: url(' + canvasUrl + ') !important; ' +
                            'background-size: 280px 140px !important; ' +
                            'background-repeat: repeat !important;';
                        $('#watermark').attr('style', newStyle);

                    } catch (canvasError) {
                        // Canvas失败时使用CSS文本水印作为备用方案
                        $('#watermark').html('<div style="position:absolute;top:50%;left:50%;transform:translate(-50%,-50%) rotate(-25deg);font-size:32px;color:rgba(0,0,0,0.25);white-space:nowrap;pointer-events:none;font-weight:bold;">' + watermarkText + '</div>');
                    }
                } catch (e) {
                    console.error('水印更新失败: ', e);
                }
            }

            // 立即更新水印
            updateWatermark();

        });
    }

    // 启动水印初始化
    initWatermark();
</script>
