package com.worldline.wcs.web.rulemanager.common.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.rulemanager.common.domain.ResultDef;
import com.worldline.wcs.web.rulemanager.common.domain.RuleAttribute;
import com.worldline.wcs.web.rulemanager.common.domain.RuleEntity;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSetDef;
import com.worldline.wcs.web.rulemanager.common.operator.RuleParamTypeCatalog;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * 加载 classpath 下 ruleDef XML，组装规则集静态定义。
 * 不反射加载旧实体类，仅保存 cls 字符串供 DRL import 使用。
 */
@Service
public class RuleSetDefService {

    private static final String PATH = "resource/ruleDef/";
    private final Map<String, RuleSetDef> cache = new ConcurrentHashMap<>();

    /** 按规则类型 SEQ 加载定义；支持文件名带尾随空格的历史文件。 */
    public RuleSetDef getRuleSetDef(String typeSeq) {
        if (typeSeq == null || typeSeq.isBlank()) {
            throw new WcsException("RULE_DEF_KEY_EMPTY", "规则定义 key 不能为空");
        }
        return cache.computeIfAbsent(typeSeq, this::load);
    }

    private RuleSetDef load(String typeSeq) {
        try (InputStream in = openStream(typeSeq)) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setExpandEntityReferences(false);
            Document document = factory.newDocumentBuilder().parse(in);
            Element root = document.getDocumentElement();
            RuleSetDef def = new RuleSetDef();
            def.setPkg(attr(root, "package"));
            def.setEntities(parseEntities(root));
            def.setResultDefs(parseResultDefs(root));
            return def;
        } catch (WcsException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new WcsException("RULE_DEF_LOAD_FAILED", "加载规则定义失败：" + typeSeq, ex);
        }
    }

    private InputStream openStream(String typeSeq) throws Exception {
        ClassPathResource primary = new ClassPathResource(PATH + typeSeq + ".xml");
        if (primary.exists()) {
            return primary.getInputStream();
        }
        // 兼容旧文件名 calcOcaRemindRule .xml（seq 与文件名之间多空格）
        ClassPathResource spaced = new ClassPathResource(PATH + typeSeq + " .xml");
        if (spaced.exists()) {
            return spaced.getInputStream();
        }
        throw new WcsException("RULE_DEF_NOT_FOUND", "未找到规则定义文件：" + typeSeq);
    }

    private List<RuleEntity> parseEntities(Element root) {
        List<RuleEntity> entities = new ArrayList<>();
        Element entitys = child(root, "entitys");
        if (entitys == null) {
            return entities;
        }
        Map<String, Boolean> aliasSeen = new LinkedHashMap<>();
        for (Element entityEl : children(entitys, "entity")) {
            RuleEntity entity = new RuleEntity();
            entity.setNote(attr(entityEl, "note"));
            entity.setCls(attr(entityEl, "cls"));
            entity.setAlias(attr(entityEl, "alias"));
            if (aliasSeen.put(entity.getAlias(), Boolean.TRUE) != null) {
                throw new WcsException("RULE_DEF_DUP_ALIAS", "实体 alias 重复：" + entity.getAlias());
            }
            Map<String, Boolean> attrSeen = new LinkedHashMap<>();
            List<RuleAttribute> attributes = new ArrayList<>();
            for (Element attrEl : children(entityEl, "attribute")) {
                RuleAttribute attribute = new RuleAttribute();
                attribute.setAttr(attr(attrEl, "attr"));
                attribute.setNote(attr(attrEl, "note"));
                attribute.setDescription(attr(attrEl, "description"));
                attribute.setUnit(attr(attrEl, "unit"));
                attribute.setEnumKey(attr(attrEl, "enumKey"));
                attribute.setDataType(RuleParamTypeCatalog.resolve(attribute.getAttr()));
                attribute.setEntity(entity);
                if (attrSeen.put(attribute.getAttr(), Boolean.TRUE) != null) {
                    throw new WcsException("RULE_DEF_DUP_ATTR", "属性重复：" + attribute.getAttr());
                }
                attributes.add(attribute);
            }
            entity.setAttributes(attributes);
            entities.add(entity);
        }
        return entities;
    }

    private List<ResultDef> parseResultDefs(Element root) {
        List<ResultDef> resultDefs = new ArrayList<>();
        Element resultDefsEl = child(root, "resultDefs");
        if (resultDefsEl == null) {
            return resultDefs;
        }
        for (Element resultEl : children(resultDefsEl, "resultDef")) {
            ResultDef resultDef = new ResultDef();
            resultDef.setKey(attr(resultEl, "key"));
            resultDef.setSeq(attr(resultEl, "seq"));
            resultDef.setNote(attr(resultEl, "note"));
            resultDef.setDescription(attr(resultEl, "description"));
            resultDef.setUnit(attr(resultEl, "unit"));
            resultDef.setEnumKey(attr(resultEl, "enumKey"));
            Element scriptEl = child(resultEl, "script");
            resultDef.setScript(scriptEl != null ? scriptEl.getTextContent() : null);
            resultDefs.add(resultDef);
        }
        return resultDefs;
    }

    private static String attr(Element element, String name) {
        String value = element.getAttribute(name);
        return value == null || value.isBlank() ? null : value;
    }

    private static Element child(Element parent, String name) {
        NodeList nodes = parent.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && name.equals(node.getNodeName())) {
                return (Element) node;
            }
        }
        return null;
    }

    private static List<Element> children(Element parent, String name) {
        List<Element> list = new ArrayList<>();
        NodeList nodes = parent.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && name.equals(node.getNodeName())) {
                list.add((Element) node);
            }
        }
        return list;
    }
}
