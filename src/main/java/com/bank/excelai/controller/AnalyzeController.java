package com.bank.excelai.controller;

import com.bank.excelai.service.ReportService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
public class AnalyzeController {

    private final ReportService reportService;

    public AnalyzeController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping(value = "/api/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> analyze(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "sheet", required = false) String sheetName,
            @RequestParam(value = "goal", required = false, defaultValue = "生成经营数据分析报告") String goal
    ) {
        String report = reportService.analyzeExcel(file, sheetName, goal);
        return Map.of("ok", true, "report", report);
    }
}