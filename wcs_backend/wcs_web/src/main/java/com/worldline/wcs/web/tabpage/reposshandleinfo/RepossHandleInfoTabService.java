package com.worldline.wcs.web.tabpage.reposshandleinfo;

import com.worldline.wcs.base.jpa.assesscompany.AssessCompanyRepository;
import com.worldline.wcs.base.jpa.assessestimate.AssessEstimate;
import com.worldline.wcs.base.jpa.assessestimate.AssessEstimateRepository;
import com.worldline.wcs.base.jpa.buyerprice.BuyerPrice;
import com.worldline.wcs.base.jpa.buyerprice.BuyerPriceRepository;
import com.worldline.wcs.base.jpa.carinfo.CarInfoMain;
import com.worldline.wcs.base.jpa.carinfo.CarInfoMainRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.legacycss.Attachment;
import com.worldline.wcs.base.jpa.legacycss.AttachmentRepository;
import com.worldline.wcs.base.jpa.repossessionentry.RepossEntry;
import com.worldline.wcs.base.jpa.repossessionentry.RepossEntryRepository;
import com.worldline.wcs.base.jpa.repossessionprocess.RepossProcess;
import com.worldline.wcs.base.jpa.repossessionprocess.RepossProcessRepository;
import com.worldline.wcs.base.jpa.repossessionput.RepossPut;
import com.worldline.wcs.base.jpa.repossessionput.RepossPutRepository;
import com.worldline.wcs.base.jpa.repossmemo.RepossMemo;
import com.worldline.wcs.base.jpa.repossmemo.RepossMemoRepository;
import com.worldline.wcs.base.jpa.systementity.attachmenttype.AttachmentType;
import com.worldline.wcs.base.jpa.systementity.attachmenttype.AttachmentTypeRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.web.tabpage.reposshandleinfo.RepossHandleInfoRequests.SaveBuyerPriceRequest;
import com.worldline.wcs.web.tabpage.reposshandleinfo.RepossHandleInfoRequests.SaveEstimateRequest;
import com.worldline.wcs.web.tabpage.reposshandleinfo.RepossHandleInfoRequests.SaveMemoRequest;
import com.worldline.wcs.web.tabpage.reposshandleinfo.RepossHandleInfoRequests.SaveRepossEntryRequest;
import com.worldline.wcs.web.tabpage.reposshandleinfo.RepossHandleInfoRequests.SaveRepossProcessRequest;
import com.worldline.wcs.web.tabpage.reposshandleinfo.RepossHandleInfoRequests.SaveRepossPutRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Sort;
import com.worldline.wcs.web.support.HttpContentDispositions;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class RepossHandleInfoTabService {
    private static final Logger log = LoggerFactory.getLogger(RepossHandleInfoTabService.class);

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final SimpleDateFormat LEGACY_DATE_TIME = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT);
    private static final SimpleDateFormat LEGACY_DATE = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);

    private final CaseSumNewRepository caseSumNewRepository;
    private final ContractSumRepository contractSumRepository;
    private final RepossEntryRepository repossEntryRepository;
    private final RepossProcessRepository repossProcessRepository;
    private final RepossPutRepository repossPutRepository;
    private final CarInfoMainRepository carInfoMainRepository;
    private final AssessEstimateRepository assessEstimateRepository;
    private final BuyerPriceRepository buyerPriceRepository;
    private final RepossMemoRepository repossMemoRepository;
    private final AttachmentRepository attachmentRepository;
    private final AttachmentTypeRepository attachmentTypeRepository;
    private final AssessCompanyRepository assessCompanyRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final Path attachmentBasePath;

    public RepossHandleInfoTabService(
            CaseSumNewRepository caseSumNewRepository,
            ContractSumRepository contractSumRepository,
            RepossEntryRepository repossEntryRepository,
            RepossProcessRepository repossProcessRepository,
            RepossPutRepository repossPutRepository,
            CarInfoMainRepository carInfoMainRepository,
            AssessEstimateRepository assessEstimateRepository,
            BuyerPriceRepository buyerPriceRepository,
            RepossMemoRepository repossMemoRepository,
            AttachmentRepository attachmentRepository,
            AttachmentTypeRepository attachmentTypeRepository,
            AssessCompanyRepository assessCompanyRepository,
            NamedParameterJdbcTemplate jdbcTemplate,
            @Value("${wcs.attachments.base-path}") String attachmentBasePath) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.contractSumRepository = contractSumRepository;
        this.repossEntryRepository = repossEntryRepository;
        this.repossProcessRepository = repossProcessRepository;
        this.repossPutRepository = repossPutRepository;
        this.carInfoMainRepository = carInfoMainRepository;
        this.assessEstimateRepository = assessEstimateRepository;
        this.buyerPriceRepository = buyerPriceRepository;
        this.repossMemoRepository = repossMemoRepository;
        this.attachmentRepository = attachmentRepository;
        this.attachmentTypeRepository = attachmentTypeRepository;
        this.assessCompanyRepository = assessCompanyRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.attachmentBasePath = Path.of(attachmentBasePath);
    }

    @Transactional(readOnly = true)
    public RepossHandleInfoTabDto detail(String caseId, String positionId) {
        String normalizedCaseId = WcsValidation.requireText(caseId, "REPOSS_HANDLE_BAD_REQUEST", "caseId 不能为空");
        CaseSumNew caseSum = loadCaseSum(normalizedCaseId);
        RepossEntry repossEntry = repossEntryRepository.findFirstByCaseId(normalizedCaseId).orElse(null);
        RepossProcess repossProcess = repossProcessRepository.findFirstByCaseId(normalizedCaseId).orElse(null);
        RepossPut repossPut = repossPutRepository.findFirstByCaseId(normalizedCaseId).orElse(null);
        CarInfoMain carInfoMain = carInfoMainRepository.findFirstByCaseId(normalizedCaseId).orElse(null);
        ContractSum contractSum = caseSum.getContractId() == null
                ? null
                : contractSumRepository.findFirstByContractId(caseSum.getContractId()).orElse(null);

        List<AssessEstimate> estimates = assessEstimateRepository.findByCaseIdOrderByEstimateDateDescAddTimeDesc(normalizedCaseId);
        List<BuyerPrice> buyerPrices = buyerPriceRepository.findByCaseIdOrderByBuyerPriceDescAddTimeDesc(normalizedCaseId);
        List<RepossMemo> memos = repossMemoRepository.findByCaseIdOrderByAddTimeDesc(normalizedCaseId);
        List<Attachment> attachments = attachmentRepository.findByCaseIdOrderByUploadTimeDesc(normalizedCaseId);
        Map<String, String> attachmentTypeNames = loadAttachmentTypeNameMap();
        boolean editable = canEdit(positionId);

        SummaryNumbers summaryNumbers = buildSummary(estimates, buyerPrices, repossProcess, repossEntry);
        FeeSummary feeSummary = loadFeeSummary(caseSum.getContractId());

        return new RepossHandleInfoTabDto(
                buildBasicInfo(caseSum, feeSummary),
                toRepossEntryForm(normalizedCaseId, caseSum, repossEntry, carInfoMain),
                toRepossProcessForm(normalizedCaseId, repossEntry, repossProcess, summaryNumbers),
                toRepossPutForm(normalizedCaseId, repossProcess, repossPut),
                new RepossHandleInfoTabDto.Summary(
                        formatDecimal(summaryNumbers.redBookPrice),
                        formatDecimal(summaryNumbers.averageEstimate),
                        formatDecimal(summaryNumbers.distanceAmt),
                        summaryNumbers.distancePercentLabel),
                estimates.stream().map(this::toEstimateRow).toList(),
                buyerPrices.stream().map(this::toBuyerPriceRow).toList(),
                memos.stream().map(this::toMemoRow).toList(),
                attachments.stream().map(row -> toAttachmentRow(row, attachmentTypeNames)).toList(),
                editable,
                buildOptions());
    }

    @Transactional
    public RepossHandleInfoTabDto.RepossEntryForm saveRepossEntry(String userId, SaveRepossEntryRequest request) {
        WcsValidation.requireText(userId, "REPOSS_HANDLE_BAD_REQUEST", "X-User-Id 不能为空");
        String caseId = WcsValidation.requireText(request.caseId(), "REPOSS_HANDLE_BAD_REQUEST", "caseId 不能为空");
        CaseSumNew caseSum = loadCaseSum(caseId);
        ContractSum contractSum = loadContractSum(caseSum);
        RepossEntry repossEntry = repossEntryRepository.findFirstByCaseId(caseId).orElseGet(RepossEntry::new);
        CarInfoMain carInfoMain = carInfoMainRepository.findFirstByCaseId(caseId).orElseGet(CarInfoMain::new);

        Date now = new Date();
        if (!StringUtils.hasText(repossEntry.getId())) {
            repossEntry.setId(WcsIds.newUuidHex());
            repossEntry.setCaseId(caseId);
            repossEntry.setContractNo(caseSum.getContractNo());
            repossEntry.setEntryDate(now);
            repossEntry.setOperator(userId.trim());
        }

        repossEntry.setVehicleRegNbr(WcsStrings.blankToNull(request.vehicleRegNbr()));
        repossEntry.setCarStyle(WcsStrings.blankToNull(request.carStyle()));
        repossEntry.setVinNbr(trimOrNull(request.vinNbr()));
        repossEntry.setColor(WcsStrings.blankToNull(request.color()));
        repossEntry.setCarEngineNbr(WcsStrings.blankToNull(request.carEngineNbr()));
        repossEntry.setCarSource(WcsStrings.blankToNull(request.carSource()));
        repossEntry.setSignDate(parseDate(request.signDate()));
        repossEntry.setKeliometer(parseLong(request.keliometer()));
        repossEntry.setCarPrice(parseDouble(request.carPrice()));
        repossEntry.setLicenceType(WcsStrings.blankToNull(request.idType()));
        repossEntry.setQuantityKey(parseInteger(request.quantityKey()));
        repossEntry.setKeyManager(WcsStrings.blankToNull(request.keyManager()));
        repossEntry.setKeyManagerPhone(WcsStrings.blankToNull(request.keyManagerPhone()));
        repossEntry.setParkingFee(defaultZero(parseDouble(request.parkingFees())));
        repossEntry.setRepossPerson(WcsStrings.blankToNull(request.repossPerson()));
        repossEntry.setParkingLocation(WcsStrings.blankToNull(request.parkingLocation()));
        repossEntry.setParkingCity(WcsStrings.blankToNull(request.parkingCity()));
        repossEntry.setParkingStationPro(WcsStrings.blankToNull(request.parkingStationPro()));
        repossEntry.setParkingStationInfo(WcsStrings.blankToNull(request.parkingStationInfo()));
        repossEntry.setRepossDate(parseDate(request.repossDate()));
        repossEntry.setRepossDays(parseInteger(request.repossDays()));
        repossEntry.setCarSituation(WcsStrings.blankToNull(request.carSituation()));
        repossEntry.setCustRemainGoods(WcsStrings.blankToNull(request.custRemainGoods()));
        repossEntry.setUpdateDate(now);
        repossEntry.setRepossStatus(repossEntry.getRepossDate() == null ? "N" : "Y");
        repossEntryRepository.save(repossEntry);

        caseSum.setAssetModelDsc(WcsStrings.blankToNull(request.carStyle()));
        caseSum.setVehicleRegNbr(WcsStrings.blankToNull(request.vehicleRegNbr()));
        caseSum.setVinNbr(trimOrNull(request.vinNbr()));
        caseSum.setEngineNo(WcsStrings.blankToNull(request.carEngineNbr()));
        caseSum.setRepossDate(parseDate(request.repossDate()));
        caseSum.setRepossStatus(repossEntry.getRepossStatus());
        caseSumNewRepository.save(caseSum);

        if (contractSum != null) {
            contractSum.setAssetModelDsc(WcsStrings.blankToNull(request.carStyle()));
            contractSum.setVehicleRegNbr(WcsStrings.blankToNull(request.vehicleRegNbr()));
            contractSum.setVinNbr(trimOrNull(request.vinNbr()));
            contractSum.setEngineNo(WcsStrings.blankToNull(request.carEngineNbr()));
            contractSum.setRepossDate(parseDate(request.repossDate()));
            contractSum.setRepossStatus(repossEntry.getRepossStatus());
            contractSumRepository.save(contractSum);
        }

        if (!StringUtils.hasText(carInfoMain.getId())) {
            carInfoMain.setId(StringUtils.hasText(request.carInfoMainId()) ? request.carInfoMainId().trim() : WcsIds.newUuidHex());
            carInfoMain.setCaseId(caseId);
            carInfoMain.setContractNo(caseSum.getContractNo());
            carInfoMain.setCreateTime(now);
        }
        carInfoMain.setVehicleNo(WcsStrings.blankToNull(request.vehicleRegNbr()));
        carInfoMain.setVinNbr(trimOrNull(request.vinNbr()));
        carInfoMain.setEngineNo(WcsStrings.blankToNull(request.carEngineNbr()));
        carInfoMain.setAssetModelDsc(WcsStrings.blankToNull(request.carStyle()));
        carInfoMain.setCarColor(WcsStrings.blankToNull(request.color()));
        carInfoMainRepository.save(carInfoMain);

        return toRepossEntryForm(caseId, caseSum, repossEntry, carInfoMain);
    }

    @Transactional
    public RepossHandleInfoTabDto.RepossProcessForm saveRepossProcess(String userId, SaveRepossProcessRequest request) {
        String normalizedUserId = WcsValidation.requireText(userId, "REPOSS_HANDLE_BAD_REQUEST", "X-User-Id 不能为空");
        String caseId = WcsValidation.requireText(request.caseId(), "REPOSS_HANDLE_BAD_REQUEST", "caseId 不能为空");
        CaseSumNew caseSum = loadCaseSum(caseId);
        ContractSum contractSum = loadContractSum(caseSum);
        RepossProcess repossProcess = repossProcessRepository.findFirstByCaseId(caseId).orElseGet(RepossProcess::new);
        RepossEntry repossEntry = repossEntryRepository.findFirstByCaseId(caseId)
                .orElseThrow(() -> new WcsException("REPOSS_ENTRY_NOT_FOUND", "请先维护收车信息"));

        if (!StringUtils.hasText(repossProcess.getId())) {
            repossProcess.setId(WcsIds.newUuidHex());
            repossProcess.setCaseId(caseId);
            repossProcess.setContractNo(caseSum.getContractNo());
        }

        repossProcess.setCollectionPart(WcsStrings.blankToNull(request.collectionPart()));
        repossProcess.setCollectionPartInfo(WcsStrings.blankToNull(request.collectionPartInfo()));
        repossProcess.setClinchPrice(parseDouble(request.clinchPrice()));
        repossProcess.setCarSellTime(parseDate(request.carSellTime()));
        repossProcess.setCarHandleMode(WcsStrings.blankToNull(request.carHandleMode()));
        repossProcess.setCarPutTime(parseDate(request.carPutTime()));
        repossProcess.setDischargeMode(WcsStrings.blankToNull(request.dischargeMode()));
        repossProcess.setBuyerName(WcsStrings.blankToNull(request.buyerName()));
        repossProcess.setBuyerPhone(WcsStrings.blankToNull(request.buyerPhone()));
        repossProcess.setBuyerId(WcsStrings.blankToNull(request.buyerId()));
        repossProcess.setBuyerWorkUnit(WcsStrings.blankToNull(request.buyerWorkUnit()));
        repossProcess.setReduceFees(parseDouble(request.reduceFees()));
        repossProcess.setReduceInt(parseDouble(request.reduceInt()));
        repossProcess.setWriteOffInt(parseDouble(request.writeOffInt()));
        repossProcess.setWriteOffBalance(parseDouble(request.writeOffBalance()));
        repossProcess.setSignContract(WcsStrings.blankToNull(request.signContract()));
        repossProcess.setDebtExpect(WcsStrings.blankToNull(request.debtExpect()));
        repossProcess.setSellDebtAgio(parseDouble(request.sellDebtAgio()));
        repossProcess.setViolateRegulationInfo(WcsStrings.blankToNull(request.violateRegulationInfo()));
        repossProcess.setEstimateValue(WcsStrings.blankToNull(request.estimateValue()));
        repossProcess.setUserId(normalizedUserId);
        repossProcessRepository.save(repossProcess);

        repossEntry.setHandoverWish(WcsStrings.blankToNull(request.handoverWish()));
        repossEntry.setIsSeal(WcsStrings.blankToNull(request.isSeal()));
        repossEntry.setSealPartInfo(WcsStrings.blankToNull(request.sealPartInfo()));
        repossEntry.setCollectionPart(WcsStrings.blankToNull(request.collectionPart()));
        repossEntry.setUpdateDate(new Date());
        if (parseDate(request.carPutTime()) != null) {
            repossEntry.setRepossStatus("P");
            caseSum.setRepossStatus("P");
            applyManWriteoffFlag(caseSum, "P");
            if (contractSum != null) {
                contractSum.setRepossStatus("P");
                contractSumRepository.save(contractSum);
            }
        }
        if (StringUtils.hasText(request.repossInfoOperator())) {
            repossEntry.setOperator(request.repossInfoOperator().trim());
        }
        repossEntryRepository.save(repossEntry);
        caseSumNewRepository.save(caseSum);

        SummaryNumbers summaryNumbers = buildSummary(
                assessEstimateRepository.findByCaseIdOrderByEstimateDateDescAddTimeDesc(caseId),
                buyerPriceRepository.findByCaseIdOrderByBuyerPriceDescAddTimeDesc(caseId),
                repossProcess,
                repossEntry);
        return toRepossProcessForm(caseId, repossEntry, repossProcess, summaryNumbers);
    }

    @Transactional
    public RepossHandleInfoTabDto.RepossPutForm saveRepossPut(String userId, SaveRepossPutRequest request) {
        String normalizedUserId = WcsValidation.requireText(userId, "REPOSS_HANDLE_BAD_REQUEST", "X-User-Id 不能为空");
        String caseId = WcsValidation.requireText(request.caseId(), "REPOSS_HANDLE_BAD_REQUEST", "caseId 不能为空");
        RepossPut repossPut = repossPutRepository.findFirstByCaseId(caseId).orElseGet(RepossPut::new);
        if (!StringUtils.hasText(repossPut.getId())) {
            repossPut.setId(WcsIds.newUuidHex());
            repossPut.setCaseId(caseId);
            repossPut.setContractNo(loadCaseSum(caseId).getContractNo());
        }
        repossPut.setTakerName(WcsStrings.blankToNull(request.takerName()));
        repossPut.setTakerId(WcsStrings.blankToNull(request.takerId()));
        repossPut.setTakerPhone(WcsStrings.blankToNull(request.takerPhone()));
        repossPut.setApprover(WcsStrings.blankToNull(request.approver()));
        repossPut.setStopStation(WcsStrings.blankToNull(request.stopStation()));
        repossPut.setVehicleKeyQuantity(parseInteger(request.vehicleKeyQuantity()));
        repossPut.setKeyStation(WcsStrings.blankToNull(request.keyStation()));
        repossPut.setVehicleColor(WcsStrings.blankToNull(request.vehicleColor()));
        repossPut.setKilometer(parseLong(request.kilometer()));
        repossPut.setVehicleSituation(WcsStrings.blankToNull(request.vehicleSituation()));
        repossPut.setPutName(normalizedUserId);
        repossPut.setPutDate(new Date());
        repossPutRepository.save(repossPut);

        RepossProcess repossProcess = repossProcessRepository.findFirstByCaseId(caseId).orElse(null);
        return toRepossPutForm(caseId, repossProcess, repossPut);
    }

    @Transactional
    public RepossHandleInfoTabDto.EstimateRow createEstimate(String userId, SaveEstimateRequest request) {
        WcsValidation.requireText(userId, "REPOSS_HANDLE_BAD_REQUEST", "X-User-Id 不能为空");
        String caseId = WcsValidation.requireText(request.caseId(), "REPOSS_HANDLE_BAD_REQUEST", "caseId 不能为空");
        AssessEstimate estimate = new AssessEstimate();
        estimate.setEstimateId(WcsIds.newUuidHex());
        estimate.setCaseId(caseId);
        estimate.setContractNo(loadCaseSum(caseId).getContractNo());
        applyEstimate(estimate, userId, request);
        assessEstimateRepository.save(estimate);
        return toEstimateRow(estimate);
    }

    @Transactional
    public RepossHandleInfoTabDto.EstimateRow updateEstimate(String userId, String estimateId, SaveEstimateRequest request) {
        WcsValidation.requireText(userId, "REPOSS_HANDLE_BAD_REQUEST", "X-User-Id 不能为空");
        AssessEstimate estimate = assessEstimateRepository.findById(WcsValidation.requireText(estimateId, "REPOSS_HANDLE_BAD_REQUEST", "estimateId 不能为空"))
                .orElseThrow(() -> new WcsException("ESTIMATE_NOT_FOUND", "评估记录不存在"));
        applyEstimate(estimate, userId, request);
        assessEstimateRepository.save(estimate);
        return toEstimateRow(estimate);
    }

    @Transactional
    public void deleteEstimate(String positionId, String estimateId) {
        ensureEditable(positionId);
        assessEstimateRepository.deleteById(WcsValidation.requireText(estimateId, "REPOSS_HANDLE_BAD_REQUEST", "estimateId 不能为空"));
    }

    @Transactional
    public RepossHandleInfoTabDto.BuyerPriceRow createBuyerPrice(String userId, SaveBuyerPriceRequest request) {
        WcsValidation.requireText(userId, "REPOSS_HANDLE_BAD_REQUEST", "X-User-Id 不能为空");
        String caseId = WcsValidation.requireText(request.caseId(), "REPOSS_HANDLE_BAD_REQUEST", "caseId 不能为空");
        BuyerPrice buyerPrice = new BuyerPrice();
        buyerPrice.setBuyerPriceId(WcsIds.newUuidHex());
        buyerPrice.setCaseId(caseId);
        buyerPrice.setContractNo(loadCaseSum(caseId).getContractNo());
        applyBuyerPrice(buyerPrice, userId, request);
        buyerPriceRepository.save(buyerPrice);
        return toBuyerPriceRow(buyerPrice);
    }

    @Transactional
    public RepossHandleInfoTabDto.BuyerPriceRow updateBuyerPrice(String userId, String buyerPriceId, SaveBuyerPriceRequest request) {
        WcsValidation.requireText(userId, "REPOSS_HANDLE_BAD_REQUEST", "X-User-Id 不能为空");
        BuyerPrice buyerPrice = buyerPriceRepository.findById(WcsValidation.requireText(buyerPriceId, "REPOSS_HANDLE_BAD_REQUEST", "buyerPriceId 不能为空"))
                .orElseThrow(() -> new WcsException("BUYER_PRICE_NOT_FOUND", "报价记录不存在"));
        applyBuyerPrice(buyerPrice, userId, request);
        buyerPriceRepository.save(buyerPrice);
        return toBuyerPriceRow(buyerPrice);
    }

    @Transactional
    public void deleteBuyerPrice(String positionId, String buyerPriceId) {
        ensureEditable(positionId);
        buyerPriceRepository.deleteById(WcsValidation.requireText(buyerPriceId, "REPOSS_HANDLE_BAD_REQUEST", "buyerPriceId 不能为空"));
    }

    @Transactional
    public RepossHandleInfoTabDto.MemoRow createMemo(String userId, SaveMemoRequest request) {
        String normalizedUserId = WcsValidation.requireText(userId, "REPOSS_HANDLE_BAD_REQUEST", "X-User-Id 不能为空");
        String caseId = WcsValidation.requireText(request.caseId(), "REPOSS_HANDLE_BAD_REQUEST", "caseId 不能为空");
        RepossMemo memo = new RepossMemo();
        memo.setRepossMemoId(WcsIds.newUuidHex());
        memo.setCaseId(caseId);
        memo.setContractNo(loadCaseSum(caseId).getContractNo());
        memo.setRepossMemo(WcsValidation.requireText(request.repossMemo(), "REPOSS_HANDLE_BAD_REQUEST", "备注内容不能为空"));
        memo.setOperator(normalizedUserId);
        memo.setAddTime(new Date());
        repossMemoRepository.save(memo);
        return toMemoRow(memo);
    }

    @Transactional
    public RepossHandleInfoTabDto.AttachmentRow uploadAttachment(
            String userId,
            String positionId,
            String caseId,
            String atmtType,
            String realName,
            MultipartFile file) {
        String normalizedUserId = WcsValidation.requireText(userId, "REPOSS_HANDLE_BAD_REQUEST", "X-User-Id 不能为空");
        String normalizedPositionId = WcsValidation.requireText(positionId, "REPOSS_HANDLE_BAD_REQUEST", "X-Position-Id 不能为空");
        String normalizedCaseId = WcsValidation.requireText(caseId, "REPOSS_HANDLE_BAD_REQUEST", "caseId 不能为空");
        String normalizedType = WcsValidation.requireText(atmtType, "REPOSS_HANDLE_BAD_REQUEST", "附件类型不能为空");
        if (file == null || file.isEmpty()) {
            throw new WcsException("ATTACHMENT_FILE_REQUIRED", "上传文件不能为空");
        }

        String originalName = StringUtils.hasText(realName) ? realName.trim() : file.getOriginalFilename();
        String safeName = StringUtils.hasText(originalName) ? originalName.trim() : file.getOriginalFilename();
        String storedName = WcsIds.newUuidHex() + extensionOf(safeName);
        Path targetDir = attachmentBasePath.resolve(normalizedCaseId);
        Path targetFile = targetDir.resolve(storedName);
        try {
            Files.createDirectories(targetDir);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new WcsException("ATTACHMENT_UPLOAD_FAILED", "附件上传失败", ex);
        }

        Attachment attachment = new Attachment();
        attachment.setAtmtId(WcsIds.newUuidHex());
        attachment.setCaseId(normalizedCaseId);
        attachment.setContractNo(loadCaseSum(normalizedCaseId).getContractNo());
        attachment.setAtmtType(normalizedType);
        attachment.setRealName(safeName);
        attachment.setFileName(storedName);
        attachment.setFileLocation(targetFile.toString());
        attachment.setUploadUserId(normalizedUserId);
        attachment.setUploadPosition(normalizedPositionId);
        attachment.setUploadTime(new Date());
        attachmentRepository.save(attachment);
        return toAttachmentRow(attachment, loadAttachmentTypeNameMap());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> downloadAttachment(String attachmentId) {
        Attachment attachment = attachmentRepository.findById(WcsValidation.requireText(attachmentId, "REPOSS_HANDLE_BAD_REQUEST", "attachmentId 不能为空"))
                .orElseThrow(() -> new WcsException("ATTACHMENT_NOT_FOUND", "附件不存在"));
        Path path = Path.of(attachment.getFileLocation());
        if (!Files.exists(path)) {
            throw new WcsException("ATTACHMENT_FILE_NOT_FOUND", "附件文件不存在");
        }
        try {
            Resource resource = new UrlResource(path.toUri());
            String downloadName = StringUtils.hasText(attachment.getRealName())
                    ? attachment.getRealName()
                    : attachment.getFileName();
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, HttpContentDispositions.attachment(downloadName))
                    .body(resource);
        } catch (MalformedURLException ex) {
            throw new WcsException("ATTACHMENT_DOWNLOAD_FAILED", "附件下载失败",ex);
        }
    }

    @Transactional
    public void deleteAttachment(String positionId, String attachmentId) {
        ensureEditable(positionId);
        Attachment attachment = attachmentRepository.findById(WcsValidation.requireText(attachmentId, "REPOSS_HANDLE_BAD_REQUEST", "attachmentId 不能为空"))
                .orElseThrow(() -> new WcsException("ATTACHMENT_NOT_FOUND", "附件不存在"));
        attachmentRepository.delete(attachment);
        if (StringUtils.hasText(attachment.getFileLocation())) {
            try {
                Files.deleteIfExists(Path.of(attachment.getFileLocation()));
            } catch (IOException ex) {
                throw new WcsException("ATTACHMENT_DELETE_FAILED", "附件删除失败", ex);
            }
        }
    }

    private void applyEstimate(AssessEstimate estimate, String userId, SaveEstimateRequest request) {
        estimate.setAssessCompany(WcsValidation.requireText(request.assessCompany(), "REPOSS_HANDLE_BAD_REQUEST", "评估公司不能为空"));
        estimate.setAssessPrice(parseDouble(request.assessPrice()));
        estimate.setEstimateDate(parseDate(request.estimateDate()));
        estimate.setAssessRecord(WcsStrings.blankToNull(request.assessRecord()));
        estimate.setAssessMode(WcsStrings.blankToNull(request.assessMode()));
        estimate.setOperator(userId.trim());
        estimate.setAddTime(new Date());
    }

    private void applyBuyerPrice(BuyerPrice buyerPrice, String userId, SaveBuyerPriceRequest request) {
        buyerPrice.setBuyerName(WcsValidation.requireText(request.buyerName(), "REPOSS_HANDLE_BAD_REQUEST", "报价人不能为空"));
        buyerPrice.setBuyerPrice(parseDouble(request.buyerPrice()));
        buyerPrice.setBuyerPhone(WcsStrings.blankToNull(request.buyerPhone()));
        buyerPrice.setBuyerPriceDate(parseDate(request.buyerPriceDate()));
        buyerPrice.setBuyerPriceMode(WcsStrings.blankToNull(request.buyerPriceMode()));
        buyerPrice.setOperator(userId.trim());
        buyerPrice.setAddTime(new Date());
    }

    private RepossHandleInfoTabDto.BasicInfo buildBasicInfo(CaseSumNew caseSum, FeeSummary feeSummary) {
        return new RepossHandleInfoTabDto.BasicInfo(
                caseSum.getBusinessPartnerName(),
                caseSum.getContractNo(),
                formatDecimal(caseSum.getFinancedAmt()),
                formatDecimal(calculateCashDeposit(caseSum)),
                formatDecimal(caseSum.getCashDepositPct()),
                formatInteger(caseSum.getRentalTerms()),
                caseSum.getPaidRentals(),
                formatDecimal(caseSum.getResiduePrincipalAmt()),
                formatDecimal(caseSum.getOdInterestAmt()),
                formatDecimal(caseSum.getOdPenaltyAmt()),
                formatDecimal(feeSummary.etFee),
                formatDecimal(feeSummary.collectionFee),
                formatDecimal(caseSum.getLegalFeeAmt()),
                formatDecimal(caseSum.getResidueTotalAmt()),
                caseSum.getOccupationDsc());
    }

    private RepossHandleInfoTabDto.RepossEntryForm toRepossEntryForm(
            String caseId,
            CaseSumNew caseSum,
            RepossEntry repossEntry,
            CarInfoMain carInfoMain) {
        return new RepossHandleInfoTabDto.RepossEntryForm(
                caseId,
                WcsStrings.firstNonBlank(repossEntry == null ? null : repossEntry.getVehicleRegNbr(), caseSum.getVehicleRegNbr()),
                WcsStrings.firstNonBlank(repossEntry == null ? null : repossEntry.getCarStyle(), caseSum.getAssetModelDsc()),
                WcsStrings.firstNonBlank(repossEntry == null ? null : repossEntry.getVinNbr(), caseSum.getVinNbr()),
                carInfoMain == null ? null : carInfoMain.getCarColor(),
                carInfoMain == null ? null : carInfoMain.getId(),
                WcsStrings.firstNonBlank(repossEntry == null ? null : repossEntry.getCarEngineNbr(), caseSum.getEngineNo()),
                repossEntry == null ? null : repossEntry.getCarSource(),
                formatDate(repossEntry == null ? null : repossEntry.getSignDate()),
                formatLong(repossEntry == null ? null : repossEntry.getKeliometer()),
                formatDecimal(repossEntry == null ? null : repossEntry.getCarPrice()),
                repossEntry == null ? null : repossEntry.getLicenceType(),
                formatInteger(repossEntry == null ? null : repossEntry.getQuantityKey()),
                repossEntry == null ? null : repossEntry.getKeyManager(),
                repossEntry == null ? null : repossEntry.getKeyManagerPhone(),
                formatDecimal(repossEntry == null ? null : repossEntry.getParkingFee()),
                repossEntry == null ? null : repossEntry.getRepossPerson(),
                repossEntry == null ? null : repossEntry.getParkingLocation(),
                repossEntry == null ? null : repossEntry.getParkingCity(),
                repossEntry == null ? null : repossEntry.getParkingStationPro(),
                repossEntry == null ? null : repossEntry.getParkingStationInfo(),
                formatDate(repossEntry == null ? null : repossEntry.getRepossDate()),
                formatInteger(repossEntry == null ? null : repossEntry.getRepossDays()),
                repossEntry == null ? null : repossEntry.getCarSituation(),
                repossEntry == null ? null : repossEntry.getCustRemainGoods());
    }

    private RepossHandleInfoTabDto.RepossProcessForm toRepossProcessForm(
            String caseId,
            RepossEntry repossEntry,
            RepossProcess repossProcess,
            SummaryNumbers summaryNumbers) {
        return new RepossHandleInfoTabDto.RepossProcessForm(
                caseId,
                repossProcess == null ? null : repossProcess.getCollectionPart(),
                repossProcess == null ? null : repossProcess.getCollectionPartInfo(),
                repossEntry == null ? null : repossEntry.getOperator(),
                formatDecimal(repossProcess == null ? null : repossProcess.getClinchPrice()),
                formatDecimal(summaryNumbers.highestPrice),
                formatDate(repossProcess == null ? null : repossProcess.getCarSellTime()),
                formatLong(summaryNumbers.sellVehicleDays),
                formatLong(summaryNumbers.daysFromStandardSell),
                repossProcess == null ? null : repossProcess.getCarHandleMode(),
                formatDate(repossProcess == null ? null : repossProcess.getCarPutTime()),
                repossProcess == null ? null : repossProcess.getDischargeMode(),
                repossProcess == null ? null : repossProcess.getBuyerName(),
                repossProcess == null ? null : repossProcess.getBuyerPhone(),
                repossProcess == null ? null : repossProcess.getBuyerId(),
                repossProcess == null ? null : repossProcess.getBuyerWorkUnit(),
                formatDecimal(repossProcess == null ? null : repossProcess.getReduceFees()),
                formatDecimal(repossProcess == null ? null : repossProcess.getReduceInt()),
                formatDecimal(repossProcess == null ? null : repossProcess.getWriteOffInt()),
                formatDecimal(repossProcess == null ? null : repossProcess.getWriteOffBalance()),
                formatDecimal(summaryNumbers.distanceAmt),
                repossEntry == null ? null : repossEntry.getIsSeal(),
                repossEntry == null ? null : repossEntry.getHandoverWish(),
                repossProcess == null ? null : repossProcess.getSignContract(),
                repossProcess == null ? null : repossProcess.getDebtExpect(),
                formatDecimal(repossProcess == null ? null : repossProcess.getSellDebtAgio()),
                repossEntry == null ? null : repossEntry.getSealPartInfo(),
                repossProcess == null ? null : repossProcess.getViolateRegulationInfo(),
                repossProcess == null ? null : repossProcess.getEstimateValue());
    }

    private RepossHandleInfoTabDto.RepossPutForm toRepossPutForm(
            String caseId,
            RepossProcess repossProcess,
            RepossPut repossPut) {
        return new RepossHandleInfoTabDto.RepossPutForm(
                caseId,
                repossPut == null ? null : repossPut.getTakerName(),
                repossPut == null ? null : repossPut.getTakerId(),
                repossPut == null ? null : repossPut.getTakerPhone(),
                repossPut == null ? null : repossPut.getApprover(),
                repossPut == null ? null : repossPut.getStopStation(),
                formatInteger(repossPut == null ? null : repossPut.getVehicleKeyQuantity()),
                repossPut == null ? null : repossPut.getKeyStation(),
                repossPut == null ? null : repossPut.getVehicleColor(),
                formatLong(repossPut == null ? null : repossPut.getKilometer()),
                repossPut == null ? null : repossPut.getVehicleSituation(),
                repossProcess == null ? null : repossProcess.getSignContract(),
                repossProcess == null ? null : repossProcess.getViolateRegulationInfo());
    }

    private RepossHandleInfoTabDto.EstimateRow toEstimateRow(AssessEstimate estimate) {
        return new RepossHandleInfoTabDto.EstimateRow(
                estimate.getEstimateId(),
                estimate.getAssessCompany(),
                formatDecimal(estimate.getAssessPrice()),
                formatDate(estimate.getEstimateDate()),
                yesNoLabel(estimate.getAssessRecord()),
                estimate.getAssessMode());
    }

    private RepossHandleInfoTabDto.BuyerPriceRow toBuyerPriceRow(BuyerPrice buyerPrice) {
        return new RepossHandleInfoTabDto.BuyerPriceRow(
                buyerPrice.getBuyerPriceId(),
                buyerPrice.getBuyerName(),
                formatDecimal(buyerPrice.getBuyerPrice()),
                buyerPrice.getBuyerPhone(),
                formatDate(buyerPrice.getBuyerPriceDate()),
                buyerPrice.getBuyerPriceMode(),
                buyerPriceModeLabel(buyerPrice.getBuyerPriceMode()));
    }

    private RepossHandleInfoTabDto.MemoRow toMemoRow(RepossMemo memo) {
        return new RepossHandleInfoTabDto.MemoRow(
                memo.getRepossMemoId(),
                memo.getRepossMemo(),
                formatDateTime(memo.getAddTime()),
                memo.getOperator());
    }

    private RepossHandleInfoTabDto.AttachmentRow toAttachmentRow(Attachment attachment, Map<String, String> attachmentTypeNames) {
        return new RepossHandleInfoTabDto.AttachmentRow(
                attachment.getAtmtId(),
                attachment.getAtmtType(),
                attachmentTypeNames.getOrDefault(attachment.getAtmtType(), attachment.getAtmtType()),
                StringUtils.hasText(attachment.getRealName()) ? attachment.getRealName() : attachment.getFileName(),
                attachment.getUploadUserId(),
                attachment.getUploadPosition(),
                formatDateTime(attachment.getUploadTime()));
    }

    private RepossHandleInfoTabDto.Options buildOptions() {
        return new RepossHandleInfoTabDto.Options(
                List.of(
                        option("善意还车", "善意还车"),
                        option("委外收车", "委外收车")),
                List.of(
                        option("车辆行驶证", "车辆行驶证"),
                        option("车辆购置税完税证明", "车辆购置税完税证明"),
                        option("车辆发票", "车辆发票"),
                        option("驾驶证", "驾驶证"),
                        option("保险单", "保险单"),
                        option("其他", "其他")),
                List.of(
                        option("D", "经销商"),
                        option("S", "签约停放点")),
                List.of(
                        option("转卖", "转卖"),
                        option("客户全额还清", "客户全额还清"),
                        option("客户分期付款", "客户分期付款"),
                        option("客户还部分款项后核销", "客户还部分款项后核销"),
                        option("法院拍卖", "法院拍卖"),
                        option("其他", "其他")),
                List.of(
                        option("现场评估", "现场评估"),
                        option("网络评估", "网络评估"),
                        option("基于相片评估", "基于相片评估"),
                        option("其他", "其他")),
                List.of(
                        option("过户价", "过户价"),
                        option("不过户价", "不过户价")),
                buildAssessCompanyOptions(),
                buildAttachmentTypeOptions(),
                List.of(option("Y", "是"), option("N", "否")));
    }

    private List<RepossHandleInfoTabDto.Option> buildAssessCompanyOptions() {
        Map<String, String> ordered = new LinkedHashMap<>();
        assessCompanyRepository.findAll(Sort.by("company")).forEach(company -> ordered.put(company.getCompany(), company.getCompany()));
        ordered.put("Red BooK", "Red BooK");
        return ordered.entrySet().stream().map(entry -> option(entry.getKey(), entry.getValue())).toList();
    }

    private List<RepossHandleInfoTabDto.Option> buildAttachmentTypeOptions() {
        return attachmentTypeRepository.findAll(Sort.by("typId")).stream()
                .filter(type -> !"N".equalsIgnoreCase(type.getIsvalid()))
                .map(type -> option(type.getTypId(), type.getTypName()))
                .toList();
    }

    private Map<String, String> loadAttachmentTypeNameMap() {
        Map<String, String> result = new LinkedHashMap<>();
        for (AttachmentType type : attachmentTypeRepository.findAll()) {
            result.put(type.getTypId(), type.getTypName());
        }
        return result;
    }

    private boolean canEdit(String positionId) {
        if (!StringUtils.hasText(positionId)) {
            return false;
        }
        Map<String, Object> row = jdbcTemplate.queryForMap("""
                select count(1) cnt
                  from sm_system_param ssp
                  join sm_role_position srp
                    on ssp.param_value = srp.role_id
                 where ssp.param_name = 'REPOSS_ROLE'
                   and srp.position_id = :positionId
                """, params("positionId", positionId.trim()));
        return numberValue(row.get("CNT")) > 0;
    }

    private void ensureEditable(String positionId) {
        if (!canEdit(positionId)) {
            throw new WcsException("REPOSS_EDIT_FORBIDDEN", "当前岗位没有车辆处置编辑权限");
        }
    }

    private CaseSumNew loadCaseSum(String caseId) {
        return caseSumNewRepository.findById(caseId)
                .orElseThrow(() -> new WcsException("CASE_NOT_FOUND", "案件不存在"));
    }

    private ContractSum loadContractSum(CaseSumNew caseSum) {
        if (caseSum.getContractId() == null) {
            return null;
        }
        return contractSumRepository.findFirstByContractId(caseSum.getContractId()).orElse(null);
    }

    private SummaryNumbers buildSummary(
            List<AssessEstimate> estimates,
            List<BuyerPrice> buyerPrices,
            RepossProcess repossProcess,
            RepossEntry repossEntry) {
        BigDecimal redBookPrice = null;
        BigDecimal totalEstimate = BigDecimal.ZERO;
        int includedCount = 0;
        for (AssessEstimate estimate : estimates) {
            if (estimate.getAssessPrice() == null) {
                continue;
            }
            if ("Red BooK".equalsIgnoreCase(blank(estimate.getAssessCompany()))) {
                redBookPrice = BigDecimal.valueOf(estimate.getAssessPrice());
            } else {
                totalEstimate = totalEstimate.add(BigDecimal.valueOf(estimate.getAssessPrice()));
            }
            includedCount++;
        }
        BigDecimal averageEstimate = null;
        if (redBookPrice != null && includedCount > 0) {
            averageEstimate = totalEstimate.add(redBookPrice)
                    .divide(BigDecimal.valueOf(includedCount), 2, RoundingMode.HALF_UP);
        }
        BigDecimal highestPrice = buyerPrices.stream()
                .filter(Objects::nonNull)
                .map(BuyerPrice::getBuyerPrice)
                .filter(Objects::nonNull)
                .map(BigDecimal::valueOf)
                .max(BigDecimal::compareTo)
                .orElse(null);
        BigDecimal distanceAmt = null;
        String distancePercentLabel = null;
        if (repossProcess != null && repossProcess.getClinchPrice() != null && averageEstimate != null
                && averageEstimate.compareTo(BigDecimal.ZERO) != 0) {
            distanceAmt = BigDecimal.valueOf(repossProcess.getClinchPrice()).subtract(averageEstimate);
            BigDecimal percent = distanceAmt.multiply(BigDecimal.valueOf(100))
                    .divide(averageEstimate, 2, RoundingMode.HALF_UP);
            distancePercentLabel = percent.stripTrailingZeros().toPlainString() + "%";
        }
        Long sellVehicleDays = null;
        Long daysFromStandardSell = null;
        if (repossProcess != null && repossProcess.getCarSellTime() != null) {
            Date repossDate = repossEntry == null ? null : repossEntry.getRepossDate();
            if (repossDate != null) {
                sellVehicleDays = (repossProcess.getCarSellTime().getTime() - repossDate.getTime()) / (24L * 60L * 60L * 1000L);
                daysFromStandardSell = 30L - sellVehicleDays;
            }
        }
        return new SummaryNumbers(redBookPrice, averageEstimate, distanceAmt, distancePercentLabel, highestPrice, sellVehicleDays, daysFromStandardSell);
    }

    private FeeSummary loadFeeSummary(Long contractId) {
        if (contractId == null) {
            return new FeeSummary(null, null);
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select charge_cde, charge_amt
                  from ctr_charge_receivable
                 where contract_id = :contractId
                """, params("contractId", contractId));
        BigDecimal etFee = BigDecimal.ZERO;
        BigDecimal collectionFee = BigDecimal.ZERO;
        for (Map<String, Object> row : rows) {
            String chargeCode = WcsStrings.asString(rawValue(row, "charge_cde"));
            BigDecimal amount = decimalValue(rawValue(row, "charge_amt"));
            if (amount == null) {
                continue;
            }
            if ("00016".equals(chargeCode)) {
                etFee = etFee.add(amount);
            }
            if ("00121".equals(chargeCode)) {
                collectionFee = collectionFee.add(amount);
            }
        }
        return new FeeSummary(etFee, collectionFee);
    }

    private void applyManWriteoffFlag(CaseSumNew caseSum, String opType) {
        String current = WcsStrings.blankToNull(caseSum.getManWriteoffColl());
        if ("P".equals(opType)) {
            if ("M".equals(current)) {
                caseSum.setManWriteoffColl("Y");
            } else if (!"P".equals(current)) {
                caseSum.setManWriteoffColl("P");
            }
        } else if ("W".equals(opType)) {
            if ("P".equals(current)) {
                caseSum.setManWriteoffColl("Y");
            } else if (!"M".equals(current)) {
                caseSum.setManWriteoffColl("M");
            }
        }
    }

    private MapSqlParameterSource params(String key, Object value) {
        return new MapSqlParameterSource().addValue(key, value);
    }



    private String trimOrNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }


    private String blank(String value) {
        return value == null ? "" : value.trim();
    }

    private Date parseDate(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return java.sql.Date.valueOf(LocalDate.parse(value.trim(), DATE_FORMATTER));
        } catch (DateTimeParseException ex) {
            throw new WcsException("REPOSS_HANDLE_BAD_DATE", "日期格式必须为 yyyy-MM-dd", ex);
        }
    }

    private Integer parseInteger(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return Integer.valueOf(value.trim());
    }

    private Long parseLong(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return Long.valueOf(value.trim());
    }

    private Double parseDouble(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return Double.valueOf(value.trim());
    }

    private Double defaultZero(Double value) {
        return value == null ? 0D : value;
    }

    private String formatDate(Date date) {
        return date == null ? null : LEGACY_DATE.format(date);
    }

    private String formatDateTime(Date date) {
        return date == null ? null : LEGACY_DATE_TIME.format(date);
    }

    private String formatInteger(Number value) {
        return value == null ? null : String.valueOf(value.intValue());
    }

    private String formatLong(Number value) {
        return value == null ? null : String.valueOf(value.longValue());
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

    private BigDecimal calculateCashDeposit(CaseSumNew caseSum) {
        if (caseSum.getFinancedAmt() == null || caseSum.getCashDepositPct() == null) {
            return null;
        }
        return caseSum.getFinancedAmt()
                .multiply(caseSum.getCashDepositPct())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private String yesNoLabel(String value) {
        if ("Y".equalsIgnoreCase(blank(value))) {
            return "是";
        }
        if ("N".equalsIgnoreCase(blank(value))) {
            return "否";
        }
        return value;
    }

    private String buyerPriceModeLabel(String value) {
        if ("过户价".equals(blank(value))) {
            return "过户价";
        }
        if ("不过户价".equals(blank(value))) {
            return "不过户价";
        }
        return value;
    }

    private RepossHandleInfoTabDto.Option option(String value, String label) {
        return new RepossHandleInfoTabDto.Option(value, label);
    }

    private String extensionOf(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "";
        }
        int index = fileName.lastIndexOf('.');
        return index >= 0 ? fileName.substring(index) : "";
    }

    private Object rawValue(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        Object value = row.get(key);
        if (value == null) {
            value = row.get(key.toUpperCase(Locale.ROOT));
        }
        if (value == null) {
            value = row.get(key.toLowerCase(Locale.ROOT));
        }
        return value;
    }


    private int numberValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private BigDecimal decimalValue(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        if (value == null) {
            return null;
        }
        return new BigDecimal(String.valueOf(value));
    }


    private record FeeSummary(BigDecimal etFee, BigDecimal collectionFee) {
    }

    private record SummaryNumbers(
            BigDecimal redBookPrice,
            BigDecimal averageEstimate,
            BigDecimal distanceAmt,
            String distancePercentLabel,
            BigDecimal highestPrice,
            Long sellVehicleDays,
            Long daysFromStandardSell) {
    }
}
