package org.j3lsmp.categorization_modeling.complete.utilities;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import tools.jackson.databind.ObjectMapper;

public class JsonToXssf {
	
	static final File DIRECTORY = new File("E:\\Eclipse Spring\\workspace-spring-tool-suite-4-4.27.0.RELEASE\\categorization-modeling.complete\\outputs\\json");
	static final ObjectMapper objectMapper = new ObjectMapper();
	
	static final String[] META_HEADERS = { "key", "first1", "last1", "first2", "last2", "group", "rule", "perceivedRule", "perceivedQuestion", "perceivedSexTerms" };
	static final String[] RESPONSES_HEADERS = { "key", "phase", "trialNumber", "imageCode", "response", "correctAnswer", "timeTaken" };
	
	public static void main(String[] args) throws FileNotFoundException, IOException {
		for (File file : DIRECTORY.listFiles()) {
			if (file.getName().endsWith(".json")) {
				List<Map<String, Object>> data = objectMapper.readValue(file, List.class);
				
				XSSFWorkbook workbook = new XSSFWorkbook();
				XSSFSheet meta = workbook.createSheet("Data");
				XSSFSheet responsesSheet = workbook.createSheet("Responses");
				
				XSSFRow headers = meta.createRow(0);
				int colNum = 0;
				for (String string : META_HEADERS) {
					XSSFCell cell = headers.createCell(colNum++);
					cell.setCellValue(string);
				}
				
				XSSFRow responseHeaders = responsesSheet.createRow(0);
				colNum = 0;
				for (String string : RESPONSES_HEADERS) {
					XSSFCell cell = responseHeaders.createCell(colNum++);
					cell.setCellValue(string);
				}
				
				int currentMetaRow = 1;
				int currentResponsesRow = 1;
				for (Map<String, Object> instance : data) {
					XSSFRow row = meta.createRow(currentMetaRow++);
					colNum = 0;
					for (String string : META_HEADERS) {
						XSSFCell cell = row.createCell(colNum++);
						try {
							cell.setCellValue(instance.get(string).toString());
						} catch (NullPointerException e) {
							if (!string.contains("2"))
								System.out.printf("Null pointer: %s on key %s\n", string, instance.get("key"));
						}
					}
					
					List<Map<String, Object>> responses = (List<Map<String, Object>>) instance.get("responses");
					for (Map<String, Object> response : responses) {
						XSSFRow responseRow = responsesSheet.createRow(currentResponsesRow++);
						colNum = 0;
						for (String string : RESPONSES_HEADERS) {
							XSSFCell cell = responseRow.createCell(colNum++);
							cell.setCellValue(response.get(string).toString());
						}
					}
				}
				
				try (FileOutputStream outputStream = new FileOutputStream(file.getAbsolutePath().replace(".json", ".xlsx"))) {
					workbook.write(outputStream);
				}
				
				workbook.close();
			}
		}
	}

}
