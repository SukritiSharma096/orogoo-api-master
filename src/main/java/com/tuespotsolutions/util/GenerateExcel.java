package com.tuespotsolutions.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

@Component
public class GenerateExcel {

    public ResponseEntity<byte[]> generateExcel(List<Object> data, String sheetName) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(sheetName);
        // Create a style with a specific background color
     // Create a style with a specific background color and text color
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.BLACK.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        Font font = workbook.createFont();
        font.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(font);
        // Center the text in the cell
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        createHeaderRow(sheet, data, headerStyle);
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        int rowNum = 1;
        for (Object obj : data) {
            createDataRow(sheet.createRow(rowNum++), obj, cellStyle);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sample.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(outputStream.toByteArray());
    }

    private void createHeaderRow(Sheet sheet, List<Object> data, CellStyle headerStyle) {
        if (!data.isEmpty()) {
            Object firstObject = data.get(0);
            Field[] fields = firstObject.getClass().getDeclaredFields();

           
            
            Row headerRow = sheet.createRow(0);
            int columnIndex = 0;
            for (Field field : fields) {
            	// Capitalize the first character
             String   headerText = field.getName().substring(0, 1).toUpperCase() + field.getName().substring(1);

                // Insert a space after the first word
                int firstSpaceIndex = headerText.indexOf(" ");
                if (firstSpaceIndex != -1) {
                	headerText = headerText.substring(0, firstSpaceIndex + 1) + headerText.substring(firstSpaceIndex + 1, firstSpaceIndex + 2).toUpperCase() + headerText.substring(firstSpaceIndex + 2);
                }
                
                StringBuilder result = new StringBuilder();
                for (int i = 0; i < headerText.length(); i++) {
                    char currentChar = headerText.charAt(i);

                    if (i > 0 && Character.isUpperCase(currentChar)) {
                        result.append(' ').append(currentChar);
                    } else {
                        result.append(currentChar);
                    }
                }

                
                Cell cell = headerRow.createCell(columnIndex);
                cell.setCellValue(result.toString());
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(columnIndex, 15 * 298); 
                columnIndex++;
            }
        }
    }

    private void createDataRow(Row dataRow, Object obj,  CellStyle cellStyle) {
        int cellIndex = 0;
        for (Field field : obj.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object value = field.get(obj);
                Cell cell = dataRow.createCell(cellIndex++);
                setCellValue(cell, value, cellStyle);
            } catch (IllegalAccessException e) {
                e.printStackTrace(); // Handle the exception according to your needs
            }
        }
    }

    private void setCellValue(Cell cell, Object value, CellStyle cellStyle) {
        if (value != null) {
            if (value instanceof String) {
                cell.setCellValue((String) value);
                cell.setCellStyle(cellStyle);
            } else if (value instanceof Number) {
                cell.setCellValue(((Number) value).doubleValue());
                cell.setCellStyle(cellStyle);
            } else {
                cell.setCellValue(value.toString());
                cell.setCellStyle(cellStyle);
            }
        }
    }
}
