package com.bank.excelai.model;

import java.util.List;

public record TableProfile(
        String filename,
        String sheetName,
        int rowCount,
        int colCount,
        List<String> columns,
        List<List<String>> sampleRows
) {}