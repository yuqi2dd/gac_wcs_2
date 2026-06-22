package com.worldline.wcs.web.tabpage.carinfo;

import com.worldline.wcs.base.jpa.carinfo.CarInfo;
import com.worldline.wcs.base.jpa.carinfo.CarInfoMain;
import com.worldline.wcs.base.jpa.carinfo.CarInfoMainRepository;
import com.worldline.wcs.base.jpa.carinfo.CarInfoRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.base.util.WcsDates;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 车辆信息页签服务。
 * 这里复刻旧 `CarInfoWebAction` 的核心闭环：读取最近三条历史、默认展示最新内容、保存后同步回写案件汇总和车辆主表。
 */
@Service
public class CarInfoTabService {


    private final CarInfoRepository carInfoRepository;
    private final CarInfoMainRepository carInfoMainRepository;
    private final CaseSumNewRepository caseSumNewRepository;

    public CarInfoTabService(
            CarInfoRepository carInfoRepository,
            CarInfoMainRepository carInfoMainRepository,
            CaseSumNewRepository caseSumNewRepository) {
        this.carInfoRepository = carInfoRepository;
        this.carInfoMainRepository = carInfoMainRepository;
        this.caseSumNewRepository = caseSumNewRepository;
    }

    /**
     * 查询车辆信息页签。
     *
     * @param caseId 案件ID
     * @param contractNo 旧页面附带的合同号，本轮仅用于空表单回显
     * @return 车辆信息页签完整数据
     */
    @Transactional(readOnly = true)
    public CarInfoTabDto detail(String caseId, String contractNo) {
        CaseSumNew caseSum = loadCaseSum(caseId);
        return buildTabDto(caseSum, WcsStrings.blankToNull(contractNo), null);
    }

    /**
     * 保存车辆信息并返回刷新后的页签数据。
     *
     * @param userId 当前用户ID，本轮未做权限分支，但保留方法签名便于后续扩展审计字段
     * @param request 前端提交的车辆信息表单
     * @return 保存后的页签数据，当前表单默认切回刚保存的记录
     */
    @Transactional
    public CarInfoTabDto save(String userId, SaveCarInfoRequest request) {
        Objects.requireNonNull(request, "request");
        CaseSumNew caseSum = loadCaseSum(request.caseId());
        validateRequest(request);

        CarInfo carInfo = StringUtils.hasText(request.carInfoId())
                ? carInfoRepository.findById(request.carInfoId().trim())
                .orElseThrow(() -> new WcsException("CAR_INFO_NOT_FOUND", "车辆信息记录不存在"))
                : new CarInfo();
        Date now = new Date();

        if (!StringUtils.hasText(carInfo.getId())) {
            carInfo.setId(WcsIds.newUuidHex());
            // 旧逻辑依赖 CREATE_TIME 非空才能出现在顶部列表，因此新增时必须主动补时间。
            carInfo.setCreateTime(now);
        } else if (carInfo.getCreateTime() == null) {
            carInfo.setCreateTime(now);
        }

        String resolvedContractNo = WcsStrings.firstNonBlank(WcsStrings.blankToNull(request.contractNo()), WcsStrings.blankToNull(caseSum.getContractNo()));
        applyCarInfo(carInfo, request, caseSum.getCaseId(), resolvedContractNo);
        carInfoRepository.save(carInfo);

        // 旧页签保存后会同步案件汇总中的车牌、车架号、车型和发动机号，任务概览等区域仍依赖这些字段。
        caseSum.setVehicleRegNbr(WcsStrings.blankToNull(request.vehicleNo()));
        caseSum.setVinNbr(WcsStrings.blankToNull(request.vinNbr()));
        caseSum.setAssetModelDsc(WcsStrings.blankToNull(request.assetModelDsc()));
        caseSum.setEngineNo(WcsStrings.blankToNull(request.engineNo()));
        caseSumNewRepository.save(caseSum);

        CarInfoMain carInfoMain = carInfoMainRepository.findFirstByCaseId(caseSum.getCaseId()).orElseGet(CarInfoMain::new);
        if (!StringUtils.hasText(carInfoMain.getId())) {
            carInfoMain.setId(WcsIds.newUuidHex());
            carInfoMain.setCaseId(caseSum.getCaseId());
            carInfoMain.setContractNo(resolvedContractNo);
            carInfoMain.setCreateTime(now);
        }
        carInfoMain.setVehicleNo(WcsStrings.blankToNull(request.vehicleNo()));
        carInfoMain.setVinNbr(WcsStrings.blankToNull(request.vinNbr()));
        carInfoMain.setEngineNo(WcsStrings.blankToNull(request.engineNo()));
        carInfoMain.setAssetModelDsc(WcsStrings.blankToNull(request.assetModelDsc()));
        carInfoMain.setCarColor(WcsStrings.blankToNull(request.carColor()));
        carInfoMainRepository.save(carInfoMain);

        return buildTabDto(caseSum, resolvedContractNo, carInfo.getId());
    }

    private CarInfoTabDto buildTabDto(CaseSumNew caseSum, String contractNo, String preferredCarInfoId) {
        List<CarInfo> rows = carInfoRepository.findTop3ByCaseIdAndCreateTimeIsNotNullOrderByCreateTimeDesc(caseSum.getCaseId());
        CarInfoMain carInfoMain = carInfoMainRepository.findFirstByCaseId(caseSum.getCaseId()).orElse(null);
        CarInfo selected = pickSelectedRow(rows, preferredCarInfoId);

        return new CarInfoTabDto(
                rows.stream().map(this::toRow).toList(),
                buildForm(caseSum, contractNo, carInfoMain, selected),
                true,
                buildOptions());
    }

    private CarInfo pickSelectedRow(List<CarInfo> rows, String preferredCarInfoId) {
        if (rows.isEmpty()) {
            return null;
        }
        if (StringUtils.hasText(preferredCarInfoId)) {
            for (CarInfo row : rows) {
                if (preferredCarInfoId.trim().equals(row.getId())) {
                    return row;
                }
            }
        }
        return rows.get(0);
    }

    private CarInfoTabDto.CarInfoForm buildForm(
            CaseSumNew caseSum,
            String contractNo,
            CarInfoMain carInfoMain,
            CarInfo selected) {
        String fallbackContractNo = WcsStrings.firstNonBlank(contractNo, WcsStrings.blankToNull(caseSum.getContractNo()));
        if (selected == null) {
            return new CarInfoTabDto.CarInfoForm(
                    null,
                    caseSum.getCaseId(),
                    fallbackContractNo,
                    WcsStrings.blankToNull(caseSum.getVehicleRegNbr()),
                    carInfoMain == null ? null : WcsStrings.blankToNull(carInfoMain.getCarColor()),
                    null,
                    null,
                    WcsStrings.blankToNull(caseSum.getVinNbr()),
                    WcsStrings.blankToNull(caseSum.getEngineNo()),
                    WcsStrings.blankToNull(caseSum.getAssetModelDsc()),
                    null,
                    WcsStrings.blankToNull(caseSum.getRepossStatus()),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    "0");
        }

        return new CarInfoTabDto.CarInfoForm(
                selected.getId(),
                caseSum.getCaseId(),
                fallbackContractNo,
                WcsStrings.firstNonBlank(WcsStrings.blankToNull(caseSum.getVehicleRegNbr()), WcsStrings.blankToNull(selected.getVehicleNo())),
                WcsStrings.firstNonBlank(carInfoMain == null ? null : WcsStrings.blankToNull(carInfoMain.getCarColor()), WcsStrings.blankToNull(selected.getCarColor())),
                WcsStrings.blankToNull(selected.getIsStrawbuyer()),
                WcsStrings.blankToNull(selected.getIsGps()),
                WcsStrings.firstNonBlank(WcsStrings.blankToNull(caseSum.getVinNbr()), WcsStrings.blankToNull(selected.getVinNbr())),
                WcsStrings.firstNonBlank(WcsStrings.blankToNull(caseSum.getEngineNo()), WcsStrings.blankToNull(selected.getEngineNo())),
                WcsStrings.firstNonBlank(WcsStrings.blankToNull(caseSum.getAssetModelDsc()), WcsStrings.blankToNull(selected.getAssetModelDsc())),
                WcsStrings.blankToNull(selected.getCarYear()),
                WcsStrings.firstNonBlank(WcsStrings.blankToNull(caseSum.getRepossStatus()), WcsStrings.blankToNull(selected.getIsReposs())),
                WcsStrings.blankToNull(selected.getRepossPerson()),
                WcsStrings.blankToNull(selected.getIsSell()),
                WcsStrings.blankToNull(selected.getBeforeRepossStatus()),
                WcsStrings.blankToNull(selected.getCarLocation()),
                WcsStrings.blankToNull(selected.getCarAppearance()),
                WcsStrings.blankToNull(selected.getCarStatus()),
                WcsStrings.blankToNull(selected.getCarStatusInfo()),
                WcsStrings.blankToNull(selected.getCarControlman()),
                WcsStrings.blankToNull(selected.getCarControlmanRel()),
                WcsStrings.blankToNull(selected.getCarControlmanPhone()),
                WcsStrings.blankToNull(selected.getCarControlmanName()),
                WcsStrings.blankToNull(selected.getCarControlmanAddr()),
                formatDecimal(selected.getDrivingDistance()));
    }

    private CarInfoTabDto.CarInfoRow toRow(CarInfo carInfo) {
        return new CarInfoTabDto.CarInfoRow(
                WcsStrings.blankToNull(carInfo.getId()),
                WcsStrings.blankToNull(carInfo.getCaseId()),
                WcsStrings.blankToNull(carInfo.getContractNo()),
                WcsStrings.blankToNull(carInfo.getVehicleNo()),
                WcsStrings.blankToNull(carInfo.getCarColor()),
                WcsStrings.blankToNull(carInfo.getIsStrawbuyer()),
                WcsStrings.blankToNull(carInfo.getIsGps()),
                WcsStrings.blankToNull(carInfo.getVinNbr()),
                WcsStrings.blankToNull(carInfo.getEngineNo()),
                WcsStrings.blankToNull(carInfo.getAssetModelDsc()),
                WcsStrings.blankToNull(carInfo.getCarYear()),
                WcsStrings.blankToNull(carInfo.getIsReposs()),
                WcsStrings.blankToNull(carInfo.getRepossPerson()),
                WcsStrings.blankToNull(carInfo.getIsSell()),
                WcsStrings.blankToNull(carInfo.getBeforeRepossStatus()),
                WcsStrings.blankToNull(carInfo.getCarLocation()),
                WcsStrings.blankToNull(carInfo.getCarAppearance()),
                WcsStrings.blankToNull(carInfo.getCarStatus()),
                WcsStrings.blankToNull(carInfo.getCarStatusInfo()),
                WcsStrings.blankToNull(carInfo.getCarControlman()),
                WcsStrings.blankToNull(carInfo.getCarControlmanRel()),
                WcsStrings.blankToNull(carInfo.getCarControlmanPhone()),
                WcsStrings.blankToNull(carInfo.getCarControlmanName()),
                WcsStrings.blankToNull(carInfo.getCarControlmanAddr()),
                formatDecimal(carInfo.getDrivingDistance()),
                WcsDates.formatDateTime(carInfo.getCreateTime()));
    }

    private CarInfoTabDto.Options buildOptions() {
        return new CarInfoTabDto.Options(
                List.of(option("Y", "Y"), option("N", "N")),
                List.of(option("1", "电催"), option("2", "诉讼"), option("3", "外包")),
                List.of(option("1", "好"), option("2", "中"), option("3", "差")),
                List.of(option("1", "查封"), option("2", "盗抢"), option("3", "正常"), option("4", "事故")),
                List.of(option("1", "客人"), option("2", "第三方"), option("3", "其他")),
                List.of(option("1", "亲戚"), option("2", "配偶"), option("3", "债主"), option("4", "朋友")));
    }

    private void applyCarInfo(CarInfo carInfo, SaveCarInfoRequest request, String caseId, String contractNo) {
        carInfo.setCaseId(caseId);
        carInfo.setContractNo(contractNo);
        carInfo.setVehicleNo(WcsStrings.blankToNull(request.vehicleNo()));
        carInfo.setCarColor(WcsStrings.blankToNull(request.carColor()));
        carInfo.setIsStrawbuyer(WcsStrings.blankToNull(request.isStrawbuyer()));
        carInfo.setIsGps(WcsStrings.blankToNull(request.isGps()));
        carInfo.setVinNbr(WcsStrings.blankToNull(request.vinNbr()));
        carInfo.setEngineNo(WcsStrings.blankToNull(request.engineNo()));
        carInfo.setAssetModelDsc(WcsStrings.blankToNull(request.assetModelDsc()));
        carInfo.setCarYear(WcsStrings.blankToNull(request.carYear()));
        carInfo.setIsReposs(WcsStrings.blankToNull(request.isReposs()));
        carInfo.setRepossPerson(WcsStrings.blankToNull(request.repossPerson()));
        carInfo.setIsSell(WcsStrings.blankToNull(request.isSell()));
        carInfo.setBeforeRepossStatus(WcsStrings.blankToNull(request.beforeRepossStatus()));
        carInfo.setCarLocation(WcsStrings.blankToNull(request.carLocation()));
        carInfo.setCarAppearance(WcsStrings.blankToNull(request.carAppearance()));
        carInfo.setCarStatus(WcsStrings.blankToNull(request.carStatus()));
        carInfo.setCarStatusInfo(WcsStrings.blankToNull(request.carStatusInfo()));
        carInfo.setCarControlman(WcsStrings.blankToNull(request.carControlman()));
        carInfo.setCarControlmanRel(WcsStrings.blankToNull(request.carControlmanRel()));
        carInfo.setCarControlmanPhone(WcsStrings.blankToNull(request.carControlmanPhone()));
        carInfo.setCarControlmanName(WcsStrings.blankToNull(request.carControlmanName()));
        carInfo.setCarControlmanAddr(WcsStrings.blankToNull(request.carControlmanAddr()));
        carInfo.setDrivingDistance(parseDrivingDistance(request.drivingDistance()));
    }

    private void validateRequest(SaveCarInfoRequest request) {
        WcsValidation.requireText(request.caseId(), "CAR_INFO_BAD_REQUEST", "caseId 不能为空");
        String vehicleNo = WcsStrings.blankToNull(request.vehicleNo());
        if (vehicleNo != null && vehicleNo.length() > 12) {
            throw new WcsException("CAR_INFO_BAD_REQUEST", "车牌号码长度不能超过12");
        }
        parseDrivingDistance(request.drivingDistance());
    }

    private CaseSumNew loadCaseSum(String caseId) {
        String normalizedCaseId = WcsValidation.requireText(caseId, "CAR_INFO_BAD_REQUEST", "caseId 不能为空");
        return caseSumNewRepository.findById(normalizedCaseId)
                .orElseThrow(() -> new WcsException("CASE_NOT_FOUND", "案件不存在"));
    }

    private Double parseDrivingDistance(String value) {
        if (!StringUtils.hasText(value)) {
            return 0D;
        }
        try {
            double parsed = Double.parseDouble(value.trim());
            if (parsed < 0) {
                throw new WcsException("CAR_INFO_BAD_REQUEST", "行驶里程不能为负数");
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new WcsException("CAR_INFO_BAD_REQUEST", "行驶里程必须为非负数字");
        }
    }

    private String formatDecimal(Number value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.stripTrailingZeros().toPlainString();
        }
        return BigDecimal.valueOf(value.doubleValue()).stripTrailingZeros().toPlainString();
    }







    private CarInfoTabDto.Option option(String value, String label) {
        return new CarInfoTabDto.Option(value, label);
    }
}
