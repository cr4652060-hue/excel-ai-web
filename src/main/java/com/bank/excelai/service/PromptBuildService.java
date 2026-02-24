package com.bank.excelai.service;

import com.bank.excelai.model.TableProfile;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class PromptBuildService {

    public String build(TableProfile p, String goal) {
        String columns = String.join(" | ", p.columns());
        String sample = p.sampleRows().stream()
                .map(r -> r.stream().map(this::safe).collect(Collectors.joining(" | ")))
                .collect(Collectors.joining("\n"));

        return """
你是一名银行经营分析助手。你必须严格依据我提供的数据进行分析，不允许臆测；如果数据不足以支持结论，请明确写“无法从数据判断”。

【分析目标】
%s

【表信息】
文件：%s
Sheet：%s
数据行数（不含表头，近似）：%d
列数：%d

【字段（表头）】
%s

【抽样数据（前若干行，按列用 | 分隔）】
%s

【输出格式（必须按这个格式）】
1. 数据概览（数据量、字段、明显缺失/异常）
2. 关键发现（Top 5，要点化）
3. 异常点与可能原因（只允许基于数据推断；给出“下一步如何核验”）
4. 建议动作（可执行、分条）
5. 风险提示（合规/口径/数据质量）

【约束】
- 不要输出与数据无关的泛泛而谈。
- 如果需要额外字段/口径才能判断，写清楚需要什么。
""".formatted(goal, safe(p.filename()), safe(p.sheetName()), p.rowCount(), p.colCount(), columns, sample);
    }

    private String safe(String s) {
        if (s == null) return "";
        return s.replaceAll("[\\u0000-\\u001F]", " ").trim();
    }
}