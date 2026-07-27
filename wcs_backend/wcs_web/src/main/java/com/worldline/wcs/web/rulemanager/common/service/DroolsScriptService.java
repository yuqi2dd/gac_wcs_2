package com.worldline.wcs.web.rulemanager.common.service;

import com.worldline.wcs.web.rulemanager.common.ReuiConstants;
import com.worldline.wcs.web.rulemanager.common.domain.ConditionCell;
import com.worldline.wcs.web.rulemanager.common.domain.ConditionDef;
import com.worldline.wcs.web.rulemanager.common.domain.ResultCell;
import com.worldline.wcs.web.rulemanager.common.domain.ResultDef;
import com.worldline.wcs.web.rulemanager.common.domain.RuleEntity;
import com.worldline.wcs.web.rulemanager.common.domain.RuleRow;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSet;
import com.worldline.wcs.web.rulemanager.common.domain.RuleTable;
import com.worldline.wcs.web.rulemanager.common.dto.RuleScriptDto;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.Results;
import org.kie.api.runtime.KieContainer;
import org.springframework.stereotype.Service;

/**
 * DRL 生成与语法校验；部署容器缓存在内存 map。
 *
 * <p>校验与部署共用同一套「无桩」编译：缺 Wrapper 类时明确失败，避免申请发布假通过。
 */
@Service
public class DroolsScriptService {

    private final RuleSetAssemblyService assemblyService;
    private final Map<String, KieContainer> containers = new HashMap<>();

    public DroolsScriptService(RuleSetAssemblyService assemblyService) {
        this.assemblyService = assemblyService;
    }

    /** 生成 Drools DRL 文本。 */
    public String getDrl(RuleSet ruleSet) {
        StringBuilder drl = new StringBuilder();
        drl.append("package ").append(ruleSet.getPkg()).append(";\n\n");
        Map<String, String> entitySimple = new HashMap<>();
        for (RuleEntity entity : ruleSet.getEntityMap().values()) {
            String cls = entity.getCls();
            drl.append("import ").append(cls).append(";\n\n");
            entitySimple.put(entity.getAlias(), cls.substring(cls.lastIndexOf('.') + 1));
            drl.append("//").append(ruleSet.getRuleSetTypeInfo().getSeq()).append("\n");
            if (ruleSet.getRuleSetInfo() != null && ruleSet.getRuleSetInfo().getSeq() != null) {
                drl.append("//").append(ruleSet.getRuleSetInfo().getSeq()).append("\n\n");
            } else {
                drl.append("\n");
            }
        }
        Map<String, String> resultScripts = new HashMap<>();
        for (ResultDef resultDef : ruleSet.getResultDefMap().values()) {
            resultScripts.put(resultDef.getKey(), resultDef.getScript());
        }

        int salience = 0;
        for (RuleTable table : assemblyService.sortedTables(ruleSet)) {
            if (ReuiConstants.TABLE_STATUS_DELETED.equals(table.getStatus())) {
                continue;
            }
            for (RuleRow row : assemblyService.sortedRows(table)) {
                if ("delete".equals(row.getStatusCode())) {
                    continue;
                }
                drl.append("rule \"TK_")
                        .append(table.getKey())
                        .append("_TR_")
                        .append(row.getSeq())
                        .append("\"\n");
                drl.append("\tsalience ").append(++salience).append("\n");
                drl.append("\twhen\n");
                drl.append(buildWhenClause(row, table, entitySimple));
                drl.append("\tthen\n");
                for (ResultCell resultCell : row.getResultCellMap().values()) {
                    String script = resultScripts.get(resultCell.getKey());
                    if (script == null) {
                        continue;
                    }
                    String value = resultCell.getValue() == null ? "" : resultCell.getValue();
                    drl.append("\t\t").append(script.replace("@param", value)).append("\n");
                }
                drl.append("end\n\n");
            }
        }
        return drl.toString();
    }

    private String buildWhenClause(
            RuleRow row, RuleTable table, Map<String, String> entitySimple) {
        LinkedHashMap<String, String> aliasToClass = new LinkedHashMap<>();
        LinkedHashMap<String, List<String>> aliasToConstraints = new LinkedHashMap<>();
        String defaultWhen = "";

        for (ConditionDef def : assemblyService.sortedConditionDefs(table)) {
            ConditionCell cell = row.getConditionCellMap().get(def.getKey());
            if (cell == null || def.getAttribute() == null || cell.getOperator() == null) {
                continue;
            }
            String attr = def.getAttribute().getAttr();
            String alias = attr.substring(0, attr.indexOf('.'));
            String simple = entitySimple.get(alias);
            if (simple == null) {
                continue;
            }
            defaultWhen = "\t\t" + alias + ":" + simple + "() \n";
            String[] parts = cell.getOperator().getDrlStr(simple, def, cell.getValue());
            for (String part : parts) {
                if (part == null || part.isBlank()) {
                    continue;
                }
                ConstraintPattern parsed = parsePatternLine(part.trim());
                if (parsed == null) {
                    aliasToConstraints
                            .computeIfAbsent("__raw__", k -> new ArrayList<>())
                            .add(part.trim());
                    continue;
                }
                aliasToClass.put(parsed.alias(), parsed.simpleClass());
                aliasToConstraints
                        .computeIfAbsent(parsed.alias(), k -> new ArrayList<>())
                        .add(parsed.constraint());
            }
        }

        StringBuilder when = new StringBuilder();
        if (aliasToConstraints.isEmpty()) {
            when.append(defaultWhen);
            return when.toString();
        }
        for (Map.Entry<String, List<String>> entry : aliasToConstraints.entrySet()) {
            String alias = entry.getKey();
            if ("__raw__".equals(alias)) {
                for (String raw : entry.getValue()) {
                    when.append("\t\t").append(raw).append("\n");
                }
                continue;
            }
            String simple = aliasToClass.get(alias);
            List<String> constraints = entry.getValue();
            when.append("\t\t")
                    .append(alias)
                    .append(":")
                    .append(simple)
                    .append("( ")
                    .append(String.join(", ", constraints))
                    .append(" )\n");
        }
        return when.toString();
    }

    private ConstraintPattern parsePatternLine(String part) {
        int colon = part.indexOf(':');
        int open = part.indexOf('(', colon + 1);
        int close = part.lastIndexOf(')');
        if (colon <= 0 || open < 0 || close <= open) {
            return null;
        }
        String alias = part.substring(0, colon).trim();
        String simple = part.substring(colon + 1, open).trim();
        String constraint = part.substring(open + 1, close).trim();
        if (alias.isEmpty() || simple.isEmpty() || constraint.isEmpty()) {
            return null;
        }
        return new ConstraintPattern(alias, simple, constraint);
    }

    /** 语法校验（与 deploy 相同：仅规范化注释，不注入 declare 桩）。 */
    public String parseCheck(String content) {
        return parseCheck(null, content);
    }

    public String parseCheck(RuleSet ruleSet, String content) {
        try {
            if (ruleSet != null) {
                List<String> missing = missingFactClasses(ruleSet);
                if (!missing.isEmpty()) {
                    return "Test Faild! [规则事实类不在 classpath，无法校验/部署："
                            + String.join(", ", missing)
                            + "]";
                }
            }
            CompileOutcome outcome = compileInternal("check.drl", content);
            if (!outcome.ok()) {
                return "Test Faild! [" + String.join("; ", outcome.errors()) + "]";
            }
            return ReuiConstants.RULE_CHECK_SUCCESS;
        } catch (Throwable ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            return "Test Faild! [" + msg + "]";
        }
    }

    /** 部署到内存 KieContainer（与 parseCheck 同一套规范化）。 */
    public boolean deploy(String ruleTypeSeq, String content) {
        try {
            CompileOutcome outcome = compileInternal(ruleTypeSeq + ".drl", content);
            if (!outcome.ok()) {
                return false;
            }
            KieServices ks = KieServices.Factory.get();
            KieContainer container = ks.newKieContainer(ks.getRepository().getDefaultReleaseId());
            containers.put(ruleTypeSeq, container);
            return true;
        } catch (Throwable ex) {
            return false;
        }
    }

    /** 部署失败时返回错误明细。 */
    public String deployWithDetail(String ruleTypeSeq, String content) {
        try {
            CompileOutcome outcome = compileInternal(ruleTypeSeq + ".drl", content);
            if (!outcome.ok()) {
                return String.join("; ", outcome.errors());
            }
            KieServices ks = KieServices.Factory.get();
            KieContainer container = ks.newKieContainer(ks.getRepository().getDefaultReleaseId());
            containers.put(ruleTypeSeq, container);
            return null;
        } catch (Throwable ex) {
            return ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        }
    }

    public void undeploy(String ruleTypeSeq) {
        containers.remove(ruleTypeSeq);
    }

    private CompileOutcome compileInternal(String resourceName, String content) {
        String normalized = normalizeComments(content);
        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();
        kfs.write("src/main/resources/rules/" + resourceName, normalized);
        KieBuilder builder = ks.newKieBuilder(kfs).buildAll();
        Results results = builder.getResults();
        if (!results.hasMessages(Message.Level.ERROR)) {
            return new CompileOutcome(true, List.of());
        }
        List<String> errors = new ArrayList<>();
        for (Message message : results.getMessages(Message.Level.ERROR)) {
            errors.add(message.getText());
        }
        return new CompileOutcome(false, errors);
    }

    static String normalizeComments(String content) {
        if (content == null) {
            return "";
        }
        return content.replaceAll("(?m)^#(.*)$", "//$1");
    }

    private List<String> missingFactClasses(RuleSet ruleSet) {
        List<String> missing = new ArrayList<>();
        if (ruleSet.getEntityMap() == null) {
            return missing;
        }
        for (RuleEntity entity : ruleSet.getEntityMap().values()) {
            String fqcn = entity.getCls();
            if (fqcn == null || fqcn.isBlank()) {
                continue;
            }
            try {
                Class.forName(fqcn);
            } catch (ClassNotFoundException | NoClassDefFoundError ex) {
                missing.add(fqcn);
            }
        }
        return missing;
    }

    public RuleScriptDto buildScriptView(RuleSet ruleSet) {
        String content = getDrl(ruleSet);
        RuleScriptDto dto = new RuleScriptDto();
        dto.setContent(content);
        dto.setHtmlContent(content4View(content));
        dto.setCheckResult(parseCheck(ruleSet, content));
        return dto;
    }

    public String content4View(String content) {
        StringBuilder buffer = new StringBuilder();
        for (int i = 0; i < content.length(); i++) {
            char ch = content.charAt(i);
            if (ch == '\t') {
                buffer.append("&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;");
            } else if (ch == '\n') {
                buffer.append("<BR>");
            } else {
                buffer.append(ch);
            }
        }
        return buffer.toString();
    }

    private record ConstraintPattern(String alias, String simpleClass, String constraint) {}

    private record CompileOutcome(boolean ok, List<String> errors) {}
}
