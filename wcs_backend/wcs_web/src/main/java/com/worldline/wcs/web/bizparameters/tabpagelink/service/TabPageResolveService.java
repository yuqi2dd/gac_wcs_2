package com.worldline.wcs.web.bizparameters.tabpagelink.service;

import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageDto;
import com.worldline.wcs.web.bizparameters.tabpagelink.entity.TabPage;
import com.worldline.wcs.web.bizparameters.tabpagelink.entity.TabPageLink;
import com.worldline.wcs.web.bizparameters.tabpagelink.repository.TabPageLinkRepository;
import com.worldline.wcs.web.bizparameters.tabpagelink.repository.TabPageRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TabPageResolveService {

    public static final String CASE_TYPE = "C";
    public static final String TASK_TYPE = "T";

    private final TabPageLinkRepository tabPageLinkRepository;
    private final TabPageRepository tabPageRepository;
    private volatile Map<String, List<TabPageDto>> tabPageLinkMap = Map.of();

    public TabPageResolveService(TabPageLinkRepository tabPageLinkRepository, TabPageRepository tabPageRepository) {
        this.tabPageLinkRepository = tabPageLinkRepository;
        this.tabPageRepository = tabPageRepository;
    }

    public void reload() {
        Map<String, List<TabPageDto>> next = new LinkedHashMap<>();
        Map<String, TabPage> tabPages = tabPageRepository.findAll().stream()
                .collect(Collectors.toMap(TabPage::getTabPageCode, Function.identity(), (left, right) -> left));
        tabPageLinkRepository.findAll(Sort.by("pageOrder")).forEach(link -> {
            TabPage tabPageEntity = tabPages.get(blankToEmpty(link.getTabPageCode()));
            if (tabPageEntity == null) {
                return;
            }
            String type = blankToEmpty(link.getType());
            String key = type + normalizeIsSme(link.getIsSme())
                    + blankToEmpty(link.getCaseTypeId())
                    + blankToEmpty(link.getTaskCategoryId())
                    + blankToEmpty(link.getPositionId());
            TabPageDto tabPage = new TabPageDto(
                    blankToEmpty(tabPageEntity.getTabPageCode()),
                    blankToEmpty(tabPageEntity.getTabPageName()),
                    blankToEmpty(tabPageEntity.getTabPageNameEn()),
                    blankToEmpty(tabPageEntity.getTabPageScript()),
                    blankToEmpty(tabPageEntity.getTabPageUrl()),
                    link.getPageOrder());
            next.computeIfAbsent(key, ignored -> new ArrayList<>()).add(tabPage);
        });
        tabPageLinkMap = next;
    }

    public List<TabPageDto> resolveTaskTabs(String caseTypeId, String taskCategoryId, String positionId) {
        return resolveTaskTabs(caseTypeId, taskCategoryId, positionId, "0");
    }

    public List<TabPageDto> resolveTaskTabs(String caseTypeId, String taskCategoryId, String positionId, String isSme) {
        ensureLoaded();
        List<TabPageDto> tabs = new ArrayList<>();
        String sme = normalizeIsSme(isSme);
        tabs.addAll(tabPageLinkMap.getOrDefault(TASK_TYPE + sme, List.of()));
        tabs.addAll(tabPageLinkMap.getOrDefault(TASK_TYPE + sme + blankToEmpty(caseTypeId), List.of()));
        tabs.addAll(tabPageLinkMap.getOrDefault(TASK_TYPE + sme + blankToEmpty(caseTypeId) + blankToEmpty(taskCategoryId), List.of()));
        tabs.addAll(tabPageLinkMap.getOrDefault(TASK_TYPE + sme + blankToEmpty(caseTypeId) + blankToEmpty(taskCategoryId) + blankToEmpty(positionId), List.of()));
        return dedupeAndSort(tabs);
    }

    public List<TabPageDto> resolveCaseTabs(String positionId) {
        return resolveCaseTabs(positionId, "0");
    }

    public List<TabPageDto> resolveCaseTabs(String positionId, String isSme) {
        ensureLoaded();
        List<TabPageDto> tabs = new ArrayList<>();
        String sme = normalizeIsSme(isSme);
        tabs.addAll(tabPageLinkMap.getOrDefault(CASE_TYPE + sme, List.of()));
        tabs.addAll(tabPageLinkMap.getOrDefault(CASE_TYPE + sme + blankToEmpty(positionId), List.of()));
        return dedupeAndSort(tabs);
    }

    private void ensureLoaded() {
        if (tabPageLinkMap.isEmpty()) {
            reload();
        }
    }

    private List<TabPageDto> dedupeAndSort(List<TabPageDto> tabs) {
        Map<String, TabPageDto> byCode = new LinkedHashMap<>();
        for (TabPageDto tab : tabs) {
            if (StringUtils.hasText(tab.tabPageCode())) {
                byCode.put(tab.tabPageCode(), tab);
            }
        }
        return byCode.values().stream()
                .sorted(Comparator.comparing(tab -> tab.tabPageOrder() == null ? Integer.MAX_VALUE : tab.tabPageOrder()))
                .toList();
    }

    private String blankToEmpty(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private String normalizeIsSme(String value) {
        return "1".equals(blankToEmpty(value)) ? "1" : "0";
    }

}
