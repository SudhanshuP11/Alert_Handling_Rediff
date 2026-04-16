
package org.example;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;

import java.io.*;

public class ExcelUtils {

    private static final int COL_ACTUAL  = 1; //Actual Value
    private static final int COL_STATUS  = 2; // PASS / FAIL

    public static String getCellData(String xlFile, String xlSheet,
                                     int rowNum, int colNum) throws IOException {
        try (FileInputStream fi = new FileInputStream(xlFile);
             XSSFWorkbook wb  = new XSSFWorkbook(fi)) {

            XSSFSheet ws = wb.getSheet(xlSheet);
            if (ws == null) {
                throw new IllegalArgumentException(
                        "Sheet '" + xlSheet + "' not found in: " + xlFile);
            }

            XSSFRow  row  = ws.getRow(rowNum);
            if (row == null) return "";

            XSSFCell cell = row.getCell(colNum);
            return (cell == null) ? "" : new DataFormatter().formatCellValue(cell);
        }
    }

    public static void writeResult(String xlFile, String xlSheet,
                                   int rowNum, String actualValue,
                                   boolean isPassed) throws IOException {

        try (FileInputStream fi  = new FileInputStream(xlFile);
             XSSFWorkbook    wb  = new XSSFWorkbook(fi)) {

            XSSFSheet ws = wb.getSheet(xlSheet);
            if (ws == null) ws = wb.createSheet(xlSheet);

            XSSFRow row = ws.getRow(rowNum);
            if (row == null) row = ws.createRow(rowNum);

            row.createCell(COL_ACTUAL).setCellValue(actualValue);

            XSSFCell statusCell = row.createCell(COL_STATUS);
            statusCell.setCellValue(isPassed ? "PASS" : "FAIL");

            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(
                    isPassed ? IndexedColors.GREEN.getIndex()
                            : IndexedColors.RED.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            statusCell.setCellStyle(style);

            try (FileOutputStream fo = new FileOutputStream(xlFile)) {
                wb.write(fo);
            }
        }

        // Print on console
        String tag = isPassed ? "[PASS]" : "[FAIL]";
        System.out.println(tag + " Row " + rowNum + " → " + actualValue);
    }
}
