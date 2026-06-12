/**
 * 脱敏工具类
 * 用于实现各种类型数据的脱敏处理
 */
var DesensitizationUtils = {

    /**
     * 姓名脱敏
     * 规则：2、3个字脱敏1个字，4-6个字脱敏2个字，大于6个字脱敏第3-6个字
     */
    maskName: function (name) {
        if (!name || typeof name !== 'string') return name;

        var length = name.length;
        if (length <= 1) {
            return name;
        } else if (length === 2 || length === 3) {
            // 脱敏1个字（中间）
            return name.charAt(0) + '*' + (length === 3 ? name.charAt(2) : '');
        } else if (length >= 4 && length <= 6) {
            // 脱敏2个字（中间）
            var start = name.charAt(0);
            var end = length > 4 ? name.substring(length - 2) : name.charAt(length - 1);
            return start + '**' + end;
        } else {
            // 大于6个字，脱敏第3-6个字
            return name.substring(0, 2) + '****' + name.substring(6);
        }
    },

    /**
     * 手机号脱敏
     * 规则：仅显示前三位和后四位数字，中间用*代替
     */
    maskPhone: function (phone) {
        if (!phone || typeof phone !== 'string') return phone;

        // 移除非数字字符
        var cleanPhone = phone.replace(/\D/g, '');
        if (cleanPhone.length === 11) {
            return cleanPhone.substring(0, 3) + '*****' + cleanPhone.substring(8);
        } else if (cleanPhone.length >= 7) {
            return cleanPhone.substring(0, 3) + '*'.repeat(cleanPhone.length - 7) + cleanPhone.substring(cleanPhone.length - 4);
        }
        return phone;
    },

    /**
     * 固话脱敏
     * 规则：小于5位数，脱敏前3位；大于或等于5位数，脱敏后4位
     */
    maskLandline: function (landline) {
        if (!landline || typeof landline !== 'string') return landline;

        // 移除非数字字符
        var cleanLandline = landline.replace(/\D/g, '');
        if (cleanLandline.length < 5) {
            return '***' + cleanLandline.substring(3);
        } else {
            return cleanLandline.substring(0, cleanLandline.length - 4) + '****';
        }
    },

    /**
     * 身份证号脱敏
     * 规则：隐藏第4位至第15位
     */
    maskIdCard: function (idCard) {
        if (!idCard || typeof idCard !== 'string') return idCard;

        if (idCard.length === 18) {
            return idCard.substring(0, 3) + '************' + idCard.substring(15);
        } else if (idCard.length === 15) {
            return idCard.substring(0, 3) + '*********' + idCard.substring(12);
        }
        return idCard;
    },

    /**
     * 组织机构代码脱敏
     * 规则：保留前3位，后3位，其他全部隐藏
     */
    maskOrgCode: function (orgCode) {
        if (!orgCode || typeof orgCode !== 'string') return orgCode;

        if (orgCode.length >= 6) {
            var start = orgCode.substring(0, 3);
            var end = orgCode.substring(orgCode.length - 3);
            var middle = '*'.repeat(orgCode.length - 6);
            return start + middle + end;
        }
        return orgCode;
    },

    /**
     * 银行账号脱敏
     * 规则：保留前6位，脱敏其他位数
     */
    maskBankAccount: function (account) {
        if (!account || typeof account !== 'string') return account;

        // 移除非数字字符
        var cleanAccount = account.replace(/\D/g, '');
        if (cleanAccount.length > 6) {
            return cleanAccount.substring(0, 6) + '*'.repeat(cleanAccount.length - 6);
        }
        return account;
    },

    /**
     * 地址脱敏
     * 规则：仅保留省市县/区信息，其他信息用*代替
     * 如果长度小于3 不脱敏
     */
    maskAddress: function (address) {
        if (!address || typeof address !== 'string') return address;
        if (address.length < 3) {
            return address;
        }

        // 简单的省市区匹配正则
        var regex = /(.*?[省市区县])/;
        var match = address.match(regex);

        if (match && match[1]) {
            var regionPart = match[1];
            var remainingLength = address.length - regionPart.length;
            return regionPart + '*'.repeat(Math.max(4, remainingLength));
        }

        // 如果没有匹配到标准的省市区，则保留前1/3，其余用*替代
        var keepLength = Math.floor(address.length / 3);
        return address.substring(0, keepLength) + '*'.repeat(address.length - keepLength);
    },

    /**
     * 根据字段类型自动选择脱敏方法
     */
    autoMask: function (value, fieldType) {
        if (!value) return value;

        switch (fieldType) {
            case 'name':
            case 'customerName':
            case 'guarantor':
            case 'coBorrower':
            case 'lawyerName':
            case 'handlerName':
            case 'keyKeeper':
            case 'carTaker':
            case 'carBuyer':
            case 'repayer':
            case 'party':
            case 'bankName':
                return this.maskName(value);

            case 'phone':
            case 'mobile':
            case 'contactPhone':
                return this.maskPhone(value);

            case 'landline':
            case 'fax':
                return this.maskLandline(value);

            case 'idCard':
            case 'customerIdCard':
            case 'guarantorIdCard':
            case 'coBorrowerIdCard':
            case 'carTakerIdCard':
            case 'carBuyerIdCard':
                return this.maskIdCard(value);

            case 'orgCode':
                return this.maskOrgCode(value);

            case 'bankAccount':
            case 'accountNo':
                return this.maskBankAccount(value);

            case 'address':
            case 'homeAddress':
            case 'workAddress':
            case 'companyAddress':
            case 'residenceAddress':
                return this.maskAddress(value);

            default:
                return value;
        }
    },

    /**
     * 初始化页面脱敏
     * 在页面加载时调用，对指定的元素进行脱敏处理
     */
    initPageDesensitization: function (config) {
        var self = this;

        // 如果用户在白名单中，不进行脱敏
        if (window.isWhiteListUser === true) {
            return;
        }

        // 处理每个配置的字段
        if (config && config.fields) {
            config.fields.forEach(function (fieldConfig) {
                var selector = fieldConfig.selector;
                var fieldType = fieldConfig.type;
                var enableToggle = fieldConfig.enableToggle !== false; // 默认允许切换

                $(selector).each(function () {
                    var $element = $(this);
                    var originalValue = $element.text() || $element.val();
                    var desensitizedValue = self.autoMask(originalValue, fieldType);

                    // 保存原始值和脱敏值
                    $element.data('original-value', originalValue);
                    $element.data('desensitized-value', desensitizedValue);
                    $element.data('field-type', fieldType);
                    $element.data('enable-toggle', enableToggle);

                    // 添加脱敏标记类
                    $element.addClass('desensitized-field');

                    // 如果不允许切换查看，直接显示脱敏值
                    if (!enableToggle) {
                        $element.text(desensitizedValue);
                        $element.addClass('permanent-desensitized');
                    } else {
                        // 默认显示脱敏值
                        $element.text(desensitizedValue);
                    }
                });
            });
        }
    },

    /**
     * 切换显示模式（脱敏/原始）
     */
    toggleDisplay: function (showOriginal) {
        $('.desensitized-field').each(function () {
            var $element = $(this);
            var enableToggle = $element.data('enable-toggle');

            // 如果不允许切换，跳过
            if (enableToggle === false) {
                return;
            }

            if (showOriginal) {
                var originalValue = $element.data('original-value');
                $element.text(originalValue);
            } else {
                var desensitizedValue = $element.data('desensitized-value');
                $element.text(desensitizedValue);
            }
        });
    }
};

// 自动扫描和初始化脱敏字段
DesensitizationUtils.autoInitialize = function () {
    // 扫描所有带有 desensitized-field 类的元素
    $('.desensitized-field').each(function () {
        var $element = $(this);
        var originalValue = $element.data('original-value') || $element.text().trim();
        var fieldType = $element.data('field-type');
        var enableToggle = $element.data('enable-toggle');
        console.log('处理脱敏字段:', 'element:', $element, 'originalValue:', originalValue, 'fieldType:', fieldType, 'enableToggle:', enableToggle);

        if (!originalValue || !fieldType) {
            console.log('跳过无效配置的元素:', $element, 'originalValue:', originalValue, 'fieldType:', fieldType);
            return; // 跳过无效配置的元素
        }

        // 应用脱敏规则
        var maskedValue = DesensitizationUtils.autoMask(originalValue, fieldType);
        console.log('脱敏处理:', 'fieldType:', fieldType, 'originalValue:', originalValue, 'maskedValue:', maskedValue);
        // 存储脱敏前的原值
        $element.data('original-value', originalValue);
        // 存储脱敏后的值
        $element.data('desensitized-value', maskedValue);

        // 标记元素类型
        if (enableToggle === true || enableToggle === 'true') {
            $element.addClass('desensitized-toggleable');
        } else {
            $element.addClass('desensitized-fixed');
        }

        // 显示脱敏后的值
        $element.text(maskedValue);
    });

    console.log('脱敏字段自动初始化完成，共处理 ' + $('.desensitized-field').length + ' 个字段');
};

