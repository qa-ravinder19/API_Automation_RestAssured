package TestCases.APITest;

import ExtentReporter.ExtentLogger;
import TestCases.APITest.ExcelUtils.ReadExcel;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

public class DeleteMultipeCamerasWithIDs {

    ReadExcel readExcel;

    @Test(priority = 1, description = "Delete Multiple Cameras via Camera IDs")
    public void deleteCameraAPI() throws Exception
    {
        // API Base URL
        RestAssured.baseURI = "https://web.vxgdemo.vxgdemo.cloud-vms.com";
        RequestSpecification requestForLogin = RestAssured.given()
                .header("Authorization", "LKey co.f3baa61e394dc3c4aa4e")
                .header("accept", "application/json");

        readExcel = new ReadExcel();

        List<Integer> deletedCamIDCount = new ArrayList<>();

        // Loop condition for read all ids and hit Delete API with CamID Path/Endpoint
        for(int id : readExcel.readCamIDsFromExcel())
        {
            // Hit Delete API request - Delete Method
            Response response = requestForLogin.delete("/api/v2/cameras/"+id+"/");

            // Condition to verify status code and print logs in Console
            if(response.getStatusCode()==204)
            {
                deletedCamIDCount.add(id);
                System.out.println("Camera ID = "+id+" Deleted");
                ExtentLogger.pass("Camera ID = "+id+" Deleted");
            }
            else {
                System.out.println(response.asPrettyString());
                ExtentLogger.fail("Camera ID = "+id+" not found");

            }
        }
        ExtentLogger.pass("Total: "+deletedCamIDCount.size()+" Cameras Deleted");

    }
}