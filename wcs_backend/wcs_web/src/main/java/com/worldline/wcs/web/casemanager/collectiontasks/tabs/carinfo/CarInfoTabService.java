package com.worldline.wcs.web.casemanager.collectiontasks.tabs.carinfo;

import com.worldline.wcs.base.jpa.carinfo.CarInfo;
import com.worldline.wcs.base.jpa.carinfo.CarInfoMain;
import com.worldline.wcs.base.jpa.carinfo.CarInfoMainRepository;
import com.worldline.wcs.base.jpa.carinfo.CarInfoRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.model.WcsException;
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

    private static final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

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
        return buildTabDto(caseSum, blankToNull(contractNo), null);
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
            carInfo.setId(newId());
            // 旧逻辑依赖 CREATE_TIME 非空才能出现在顶部列表，因此新增时必须主动补时间。
            carInfo.setCreateTime(now);
        } else if (carInfo.getCreateTime() == null) {
            carInfo.setCreateTime(now);
        }

        String resolvedContractNo = firstNonBlank(blankToNull(request.contractNo()), blankToNull(caseSum.getContractNo()));
        applyCarInfo(carInfo, request, caseSum.getCaseId(), resolvedContractNo);
        carInfoRepository.save(carInfo);

        // 旧页签保存后会同步案件汇总中的车牌、车架号、车型和发动机号，任务概览等区域仍依赖这些字段。
        caseSum.setVehicleRegNbr(blankToNull(request.vehicleNo()));
        caseSum.setVinNbr(trimToNull(request.vinNbr()));
        caseSum.setAssetModelDsc(blankToNull(request.assetModelDsc()));
        caseSum.setEngineNo(blankToNull(request.engineNo()));
        caseSumNewRepository.save(caseSum);

        CarInfoMain carInfoMain = carInfoMainRepository.findFirstByCaseId(caseSum.getCaseId()).orElseGet(CarInfoMain::new);
        if (!StringUtils.hasText(carInfoMain.getId())) {
            carInfoMain.setId(newId());
            carInfoMain.setCaseId(caseSum.getCaseId());
            carInfoMain.setContractNo(resolvedContractNo);
            carInfoMain.setCreateTime(now);
        }
        carInfoMain.setVehicleNo(blankToNull(request.vehicleNo()));
        carInfoMain.setVinNbr(trimToNull(request.vinNbr()));
        carInfoMain.setEngineNo(blankToNull(request.engineNo()));
        carInfoMain.setAssetModelDsc(blankToNull(request.assetModelDsc()));
        carInfoMain.setCarColor(blankToNull(request.carColor()));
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
        String fallbackContractNo = firstNonBlank(contractNo, blankToNull(caseSum.getContractNo()));
        if (selected == null) {
            return new CarInfoTabDto.CarInfoForm(
                    null,
                    caseSum.getCaseId(),
                    fallbackContractNo,
                    blankToNull(caseSum.getVehicleRegNbr()),
                    carInfoMain == null ? null : blankToNull(carInfoMain.getCarColor()),
                    null,
                    null,
                    trimToNull(caseSum.getVinNbr()),
                    blankToNull(caseSum.getEngineNo()),
                    blankToNull(caseSum.getAssetModelDsc()),
                    null,
                    blankToNull(caseSum.getRepossStatus()),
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
                firstNonBlank(blankToNull(caseSum.getVehicleRegNbr()), blankToNull(selected.getVehicleNo())),
                firstNonBlank(carInfoMain == null ? null : blankToNull(carInfoMain.getCarColor()), blankToNull(selected.getCarColor())),
                blankToNull(selected.getIsStrawbuyer()),
                blankToNull(selected.getIsGps()),
                firstNonBlank(trimToNull(caseSum.getVinNbr()), trimToNull(selected.getVinNbr())),
                firstNonBlank(blankToNull(caseSum.getEngineNo()), blankToNull(selected.getEngineNo())),
                firstNonBlank(blankToNull(caseSum.getAssetModelDsc()), blankToNull(selected.getAssetModelDsc())),
                blankToNull(selected.getCarYear()),
                firstNonBlank(blankToNull(caseSum.getRepossStatus()), blankToNull(selected.getIsReposs())),
                blankToNull(selected.getRepossPerson()),
                blankToNull(selected.getIsSell()),
                blankToNull(selected.getBeforeRepossStatus()),
                blankToNull(selected.getCarLocation()),
                blankToNull(selected.getCarAppearance()),
                blankToNull(selected.getCarStatus()),
                blankToNull(selected.getCarStatusInfo()),
                blankToNull(selected.getCarControlman()),
                blankToNull(selected.getCarControlmanRel()),
                blankToNull(selected.getCarControlmanPhone()),
                blankToNull(selected.getCarControlmanName()),
                blankToNull(selected.getCarControlmanAddr()),
                formatDecimal(selected.getDrivingDistance()));
    }

    private CarInfoTabDto.CarInfoRow toRow(CarInfo carInfo) {
        return new CarInfoTabDto.CarInfoRow(
                blankToNull(carInfo.getId()),
                blankToNull(carInfo.getCaseId()),
                blankToNull(carInfo.getContractNo()),
                blankToNull(carInfo.getVehicleNo()),
                blankToNull(carInfo.getCarColor()),
                blankToNull(carInfo.getIsStrawbuyer()),
                blankToNull(carInfo.getIsGps()),
                trimToNull(carInfo.getVinNbr()),
                blankToNull(carInfo.getEngineNo()),
                blankToNull(carInfo.getAssetModelDsc()),
                blankToNull(carInfo.getCarYear()),
                blankToNull(carInfo.getIsReposs()),
                blankToNull(carInfo.getRepossPerson()),
                blankToNull(carInfo.getIsSell()),
                blankToNull(carInfo.getBeforeRepossStatus()),
                blankToNull(carInfo.getCarLocation()),
                blankToNull(carInfo.getCarAppearance()),
                blankToNull(carInfo.getCarStatus()),
                blankToNull(carInfo.getCarStatusInfo()),
                blankToNull(carInfo.getCarControlman()),
                blankToNull(carInfo.getCarControlmanRel()),
                blankToNull(carInfo.getCarControlmanPhone()),
                blankToNull(carInfo.getCarControlmanName()),
                blankToNull(carInfo.getCarControlmanAddr()),
                formatDecimal(carInfo.getDrivingDistance()),
                formatDateTime(carInfo.getCreateTime()));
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
        carInfo.setVehicleNo(blankToNull(request.vehicleNo()));
        carInfo.setCarColor(blankToNull(request.carColor()));
        carInfo.setIsStrawbuyer(blankToNull(request.isStrawbuyer()));
        carInfo.setIsGps(blankToNull(request.isGps()));
        carInfo.setVinNbr(trimToNull(request.vinNbr()));
        carInfo.setEngineNo(blankToNull(request.engineNo()));
        carInfo.setAssetModelDsc(blankToNull(request.assetModelDsc()));
        carInfo.setCarYear(blankToNull(request.carYear()));
        carInfo.setIsReposs(blankToNull(request.isReposs()));
        carInfo.setRepossPerson(blankToNull(request.repossPerson()));
        carInfo.setIsSell(blankToNull(request.isSell()));
        carInfo.setBeforeRepossStatus(blankToNull(request.beforeRepossStatus()));
        carInfo.setCarLocation(blankToNull(request.carLocation()));
        carInfo.setCarAppearance(blankToNull(request.carAppearance()));
        carInfo.setCarStatus(blankToNull(request.carStatus()));
        carInfo.setCarStatusInfo(blankToNull(request.carStatusInfo()));
        carInfo.setCarControlman(blankToNull(request.carControlman()));
        carInfo.setCarControlmanRel(blankToNull(request.carControlmanRel()));
        carInfo.setCarControlmanPhone(blankToNull(request.carControlmanPhone()));
        carInfo.setCarControlmanName(blankToNull(request.carControlmanName()));
        carInfo.setCarControlmanAddr(blankToNull(request.carControlmanAddr()));
        carInfo.setDrivingDistance(parseDrivingDistance(request.drivingDistance()));
    }

    private void validateRequest(SaveCarInfoRequest request) {
        requireText(request.caseId(), "caseId 不能为空");
        String vehicleNo = blankToNull(request.vehicleNo());
        if (vehicleNo != null && vehicleNo.length() > 12) {
            throw new WcsException("CAR_INFO_BAD_REQUEST", "车牌号码长度不能超过12");
        }
        parseDrivingDistance(request.drivingDistance());
    }

    private CaseSumNew loadCaseSum(String caseId) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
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

    private String formatDateTime(Date date) {
        return date == null ? null : DATE_TIME_FORMAT.format(date);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CAR_INFO_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String trimToNull(String value) {
        return blankToNull(value);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private CarInfoTabDto.Option option(String value, String label) {
        return new CarInfoTabDto.Option(value, label);
    }
}
