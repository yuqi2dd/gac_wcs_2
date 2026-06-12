package workbench.functions.report;

import java.util.ArrayList;
import java.util.List;

/**
 * 报表明细
 *
 */
public class ReportDetail {
    // 名称
    private String name;

    // 明细头
    private List meta;

    // 明细行
    private List lines;

    /**
     * 创建报表明细对象
     */
    public ReportDetail(String name) {
        this.name = name;
        this.meta = new ArrayList();
        this.lines = new ArrayList();
    }

    /**
     * 创建报表明细对象
     *
     * @param meta 报表明细头
     * @param lines 报表明细行
     */
    public ReportDetail(String name, List meta, List lines,List cnLine) {
        // assert(meta.size(), lines.line.size());
        this.name = name;
        this.meta = meta;
        this.lines = lines;
    }

    /**
     * 获取报表明细的名称
     *
     * @return 明细名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 获取报表明细头
     *
     * @return meta 报表明细头
     */
    public List getMeta() {
        return this.meta;
    }

    /**
     * 获取报表明细行
     *
     * @return lines 报表明细行
     */
    public List getLines() {
        return this.lines;
    }

    /**
     * 附加报表明细，用于自定义报表。
     *
     * @param meta 明细头
     * @param lines 明细行
     */
    public void appendDetail(List meta, List lines) {
        // assert(meta.size() == lines.line.size());
        appendMeta(meta);
        appendLines(lines);
    }

    /*
     * 附加报表明细头
     */
    private void appendMeta(List meta) {
        this.meta.addAll(meta);
    }

    /*
     * 附加报表明细行
     */
    private void appendLines(List lines) {
    	// 若报表明细为空，则相当于重新为表明细赋值
        if (this.lines.size() == 0) {
            this.lines = lines;

            return;
        }

        // assert(this.lines.size() == lines.size());
        // assert(this.lines.line.size() == lines.line.size());
        for (int i = 0; i < this.lines.size(); i++) {
            List thisLine = (List) this.lines.get(i);
            List thatLine = (List) lines.get(i);

            thisLine.addAll(thatLine);
        }
    }
}

