package com.bank.excelai.service;

import com.bank.excelai.model.TableProfile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;

@Service
public class ExcelParseService {

    public TableProfile profile(MultipartFile file, String sheetName) {
        try (InputStream in = file.getInputStream();
             Workbook wb = new XSSFWorkbook(in)) {

            Sheet sheet = (sheetName == null || sheetName.isBlank())
                    ? wb.getSheetAt(0)
                    : wb.getSheet(sheetName);

            if (sheet == null) throw new IllegalArgumentException("找不到sheet: " + sheetName);

            int lastRow = sheet.getLastRowNum();
            if (lastRow < 0) throw new IllegalArgumentException("空表");

            // 取表头（第一行）
            Row header = sheet.getRow(0);
            int colCount = header == null ? 0 : header.getLastCellNum();
            List<String> columns = new ArrayList<>();
            for (int c = 0; c < colCount; c++) {
                columns.add(getCellString(header.getCell(c)));
            }

            // 抽样前 N 行（比如 50 行）
            int sampleN = Math.min(50, lastRow);
            List<List<String>> sampleRows = new ArrayList<>();
            for (int r = 1; r <= sampleN; r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                List<String> one = new ArrayList<>();
                for (int c = 0; c < colCount; c++) {
                    one.add(getCellString(row.getCell(c)));
                }
                sampleRows.add(one);
            }

            return new TableProfile(
                    file.getOriginalFilename(),
                    sheet.getSheetName(),
                    lastRow, // 数据行数（不含表头）近似
                    colCount,
                    columns,
                    sampleRows
            );

        } catch (Exception e) {
            throw new RuntimeException("解析Excel失败: " + e.getMessage(), e);
        }
    }

    private String getCellString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getDateCellValue().toString()
                    : String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }
}