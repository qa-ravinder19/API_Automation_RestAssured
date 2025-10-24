package TestCases.APITest.ExcelUtils;

import Helpers.CommonMethods;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class ReadExcel {

    List<Integer> list =list = new ArrayList<>();

    //  Read Camera ID from Excel file
    FileInputStream fs = new FileInputStream("src/test/java/TestReport/APIData.xlsx");
    Workbook workbook = new XSSFWorkbook(fs);
    ReadExcel readExcel;
    String sheetName = "sheet_"+CommonMethods.getTimestamp_DD_MM_YYYY();

    public ReadExcel() throws Exception {
    }

    public List<Integer> readSiteIDsFromExcel() throws Exception
    {
        Sheet sheet = workbook.getSheet(sheetName);

        // Get counting of all available Rows for Loop Condition
        int rowCount = sheet.getLastRowNum()+1;

        // Loop condition for read all ids
        for(int i=1; i<rowCount; i++)
        {
            if((sheet.getRow(i).getCell(1) != null)) {
                int id = (int) sheet.getRow(i).getCell(1).getNumericCellValue();
                list.add(id);
            }
            else
            {
                break;
            }
        }

        readExcel = new ReadExcel();
        readExcel.sessionTerminate();
        Thread.sleep(1500);
        return list;
    }

    public List<Integer> readCamIDsFromExcel() throws Exception
    {
        Sheet sheet = workbook.getSheet(sheetName);

        // Get counting of all available Rows for Loop Condition
        int rowCount = sheet.getLastRowNum()+1;

        // Loop condition for read all ids and
        for(int i=1; i<rowCount; i++)
        {
            if(sheet.getRow(i).getCell(0) != null) {
                int id = (int) sheet.getRow(i).getCell(0).getNumericCellValue();
                list.add(id);
            }
            else {
                break;
            }
        }

        readExcel = new ReadExcel();
        readExcel.sessionTerminate();
        Thread.sleep(1500);
        return list;
    }

    public void sessionTerminate() throws Exception
    {
        // Close Connection for workbook (file actions)
        workbook.close();

        // Close Connection and release system resource (Excel file)
        fs.close();
    }
}