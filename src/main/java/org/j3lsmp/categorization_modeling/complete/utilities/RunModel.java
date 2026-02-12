package org.j3lsmp.categorization_modeling.complete.utilities;

import java.io.File;
import java.util.List;
import java.util.Map;

import tools.jackson.databind.ObjectMapper;

public class RunModel {
	
	static final File DIRECTORY = new File("E:\\Eclipse Spring\\workspace-spring-tool-suite-4-4.27.0.RELEASE\\categorization-modeling.complete\\outputs\\json");
	static final ObjectMapper objectMapper = new ObjectMapper();
	
	static int correct = 0, total = 0;
	static int pairCorrect = 0, pairTotal = 0;
	static int indvCorrect = 0, indvTotal = 0;
	static int modelIsWrong = 0;
	static int participantIndvCorrect = 0, participantPairCorrect = 0;
	static String phasePhrase = "Phase zero";
	
	static ExpandedModel model = new ExpandedModel(ChooseRule.BAYESIAN);
	
	public static void main(String[] args) {
		for (File file : DIRECTORY.listFiles()) {
			if (file.getName().endsWith(".json")) {
				List<Map<String, Object>> data = objectMapper.readValue(file, List.class);
				
				for (Map<String, Object> instance : data) {
					int currentIndex = 0;
					boolean isPair = instance.get("last2") != null;
					List<Map<String, Object>> responses = (List<Map<String, Object>>) instance.get("responses");
					if (responses.size() < 20) {
						System.out.println("Skip instance with less than 20 responses: " + responses.size());
						continue;
					}
					for (Map<String, Object> response : responses) {
						if (!response.get("phase").equals("PHASE_ZERO"))
							continue;
						else if (!((int) response.get("trialNumber") == currentIndex++)) {
							System.out.println("ERROR: TRIAL SKIPPED");
							continue;
						}
						
						boolean[] traits = ExpandedModel.traitsFromStr(String.format("%4s", Integer.toBinaryString((int) response.get("imageCode"))).replace(' ', '0'), 4);
						boolean participantResponse = (boolean) response.get("response");
						boolean modelPrediction = model.getCertainty(traits) > 50d;
						boolean actual = (boolean) response.get("correctAnswer");
						
						if (currentIndex > 19) {
						
							if (modelPrediction != actual)
								modelIsWrong++;
							
							total++;
							if (participantResponse == modelPrediction)
								correct++;
							
							if (isPair) {
								pairTotal++;
								if (participantResponse == modelPrediction)
									pairCorrect++;
								if (participantResponse == actual)
									participantPairCorrect++;
							} else {
								indvTotal++;
								if (participantResponse == modelPrediction)
									indvCorrect++;
								if (participantResponse == actual)
									participantIndvCorrect++;
							}
						}
						
						model.learnCorrectCategorization(traits, actual);
					}
					model.resetModel();
				}
			}
		}
		System.out.printf("%s accuracy: %d / %d = %f\n", phasePhrase, correct, total, (double) correct / (double) total);
		System.out.printf("%s pair accuracy: %d / %d = %f\n", phasePhrase, pairCorrect, pairTotal, (double) pairCorrect / (double) pairTotal);
		System.out.printf("%s indv accuracy: %d / %d = %f\n", phasePhrase, indvCorrect, indvTotal, (double) indvCorrect / (double) indvTotal);
		System.out.printf("Model was wrong %d times\n", modelIsWrong);
		System.out.printf("%s pair correctness: %d / %d = %f\n", phasePhrase, participantPairCorrect, pairTotal, (double) participantPairCorrect / (double) pairTotal);
		System.out.printf("%s indv correctness: %d / %d = %f\n", phasePhrase, participantIndvCorrect, indvTotal, (double) participantIndvCorrect / (double) indvTotal);
		
	}

}
