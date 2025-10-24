package TestCases.APITest.ExcelUtils;

import Helpers.CommonMethods;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;

public class WriteExcel {

    File file = new File("src/test/java/TestReport/APIData.xlsx");
    Workbook wb;
    String sheetName = "sheet_"+CommonMethods.getTimestamp_DD_MM_YYYY();

    public void writeSiteIDinExcel(List<Integer> list) throws Exception {

        if (file.exists()) {
            FileInputStream fis = new FileInputStream(file);
            wb = new XSSFWorkbook(fis);
            Font font = wb.createFont();
            fis.close();
        } else {
            wb = new XSSFWorkbook();  // Create a new workbook if file doesn't exist
            Font font = wb.createFont();
        }

        Sheet sheet = wb.getSheet(sheetName);

        if (sheet == null) {
            // If the sheet doesn't exist, create a new sheet
            sheet = wb.createSheet(sheetName);
        }
        else {
            // If the sheet exists, clear its content (remove all rows)
            int numRows = sheet.getPhysicalNumberOfRows();
            System.out.println(numRows);
            for (int i = 0; i < numRows; i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    sheet.removeRow(row);
                }
            }
        }

        Row  _1stRow;
        _1stRow = sheet.getRow(0);

        if(_1stRow == null) {
            _1stRow = sheet.createRow(0);  // Create new row at position i
        }

        // Create first cell for camera ID and Set Camera IDs using list values
        Cell _1stCell = _1stRow.createCell(0);
        Cell _2ndCell = _1stRow.createCell(1);
        _1stCell.setCellValue("CameraID");
        _2ndCell.setCellValue("SiteID");


        // Iterate through the all Extract IDs and create Rows
        for (int i = 0; i<list.size(); i++)
        {
            Row  row;
            row = sheet.getRow(i+1);

            if(row == null) {
                row = sheet.createRow(i+1);  // Create new row at position i
            }

            // Create first cell for camera ID and Set Camera IDs using list values
            Cell cell1 = row.createCell(1);
            cell1.setCellValue(list.get(i));

        }

        FileOutputStream fos = new FileOutputStream(file);

        // Close Connection for workbook (file actions)
        wb.write(fos);

        // Close Connection and release system resource (Excel file)
        fos.close();
        Thread.sleep(1500);
    }

    public void writeCamerasIDinExcel(List<Integer> list) throws Exception {

        if (file.exists()) {
            FileInputStream fis = new FileInputStream(file);
            wb = new XSSFWorkbook(fis);
            fis.close();
        } else {
            wb = new XSSFWorkbook();  // Create a new workbook if file doesn't exist
        }

        Sheet sheet = wb.getSheet(sheetName);

        if (sheet == null) {
            // If the sheet doesn't exist, create a new sheet
            sheet = wb.createSheet(sheetName);
        }

        // Iterate through the all Extract IDs and create Rows
        for (int i = 0; i<list.size(); i++)
        {
            Row row;

            row = sheet.getRow(i+1);

            if(row == null)
            {
                row = sheet.createRow(i+1);  // Create new row at position i
            }

            // Create first cell for camera ID and Set Camera IDs using list values
            Cell cell1 = row.createCell(0);
            cell1.setCellValue(list.get(i));
        }

        FileOutputStream fos = new FileOutputStream(file);

        // Close Connection for workbook (file actions)
        wb.write(fos);

        // Close Connection and release system resource (Excel file)
        fos.close();
        Thread.sleep(1500);
    }
}
