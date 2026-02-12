package org.j3lsmp.categorization_modeling.complete.utilities;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ModelTesting {

	static Model model = new GeneralizedContextModel();
	
	static final boolean doPrints = true;
	
	static boolean[] 
			image1 = { false, false, false, false, false }, 
			image2 = { true, true, true, true, true },
			image3 = { false, false, false, true, false }, 
			image4 = { false, true, true, true, true },
			image5 = { true, false, false, true, false };

	public static void main(String[] args) {
		try {
			runOnTylenData(GeneralizedContextModel.class);
			runOnTylenData(ExpandedModel.class);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	static void runManualTest() {
		model.learnCorrectCategorization(image1, false);
		model.learnCorrectCategorization(image2, true);
		System.out.printf("image1 categorized with %f\n", model.getCertainty(image1));
		System.out.printf("image2 categorized with %f\n", model.getCertainty(image2));
		System.out.printf("image3 categorized with %f\n", model.getCertainty(image3));
		System.out.printf("image4 categorized with %f\n", model.getCertainty(image4));
		System.out.printf("image5 categorized with %f\n", model.getCertainty(image5));
	}
	

	final static Pattern TYLEN_DATA_LINE_REGEX = Pattern.compile(
			"^(\\d+),\\d+,(\\d+),\\d+,\\d+,\\d+,([01]{5})(?:pt)?\\.jpg,\\d,(\\d),(\\d),\\d,\\d,[^,]+,\\d+,[^,]+,[^,]+,[^,]+,[^,]+$");

	static void runOnTylenData(Class<? extends Model> modelType) throws IOException {
		String path = "E:\\Categorization modeling project\\TylenEtAl\\Data\\AlienData.csv";
		List<String> lines = Files.readAllLines(Path.of(path));
		int correctCount = 0, totalCount = 0;
		int lastSession = 1;
		for (int i = 0; i < lines.size() - 1;) {
			Model model;
			try {
				model = modelType.getDeclaredConstructor().newInstance();
			} catch (InstantiationException | IllegalAccessException | IllegalArgumentException
					| InvocationTargetException | NoSuchMethodException | SecurityException e) {
				e.printStackTrace();
				return;
			}
			while (i < lines.size() - 1) {
				i++;
				if (doPrints && i % 1000 == 0)
					System.out.printf("Checking line %d of %d\n", i, lines.size() - 1);
				Matcher match = TYLEN_DATA_LINE_REGEX.matcher(lines.get(i));
				
				if (!match.find()) {
					System.out.printf("Match not found on line %d\n", i);
					continue;
				}
				
				int currentSession = Integer.parseInt(match.group(2));
				if (currentSession != lastSession) {
					i--;
					lastSession = currentSession;
					break;
				}
				
				boolean[] traits = ExpandedModel.traitsFromStr(match.group(3), 5);
				boolean isDangerous = match.group(5).equals("1"), response = Integer.parseInt(match.group(4)) > 2;
				boolean modelCorrect = (model.getCertainty(traits) > 50d) == response;
				
				totalCount++;
				if (modelCorrect)
					correctCount++;
				
				
				model.learnCorrectCategorization(traits, isDangerous);
			}
		}
		
		double ratio = (double) correctCount / totalCount;
		System.out.printf("Of %d trials on the tylen data, %d were predicted correctly, for a %f ratio\n", totalCount, correctCount, ratio);
	}
	
	
	final static Pattern TRAINING_DATA_LINE_REGEX = Pattern.compile("^(\\d{3}-\\d{3}),[^,]+,\\d+,\\d+,((?:TRUE)|(?:FALSE)),((?:TRUE)|(?:FALSE)),\\d+,\\d+,\\d+$");
	
	static void runOnOurData(Class<? extends Model> modelType) throws IOException {
		//RUN ON TRAINING FOR NOW
		String path = "E:\\Categorization modeling project\\umw-cat-modeling-all-data-separated(TRAINING).csv";
		List<String> lines = Files.readAllLines(Path.of(path));
		int correctCount = 0, totalCount = 0;
		Matcher firstMatch = TRAINING_DATA_LINE_REGEX.matcher(lines.get(1));
		if (!firstMatch.find())
			return;
		String lastSession = firstMatch.group(1);
		for (int i = 0; i < lines.size() - 1;) {
			Model model;
			try {
				model = modelType.getDeclaredConstructor().newInstance();
			} catch (InstantiationException | IllegalAccessException | IllegalArgumentException
					| InvocationTargetException | NoSuchMethodException | SecurityException e) {
				e.printStackTrace();
				return;
			}
			while (i < lines.size() - 1) {
				i++;
				if (doPrints && i % 1000 == 0)
					System.out.printf("Checking line %d of %d\n", i, lines.size() - 1);
				Matcher match = TRAINING_DATA_LINE_REGEX.matcher(lines.get(i));
				
				if (!match.find()) {
					System.out.printf("Match not found on line %d\n", i);
					continue;
				}
				
				String currentSession = match.group(1);
				if (!currentSession.equals(lastSession)) {
					i--;
					lastSession = currentSession;
					break;
				}
				
				boolean[] traits = ExpandedModel.traitsFromStr(match.group(3), 5);
				boolean isDangerous = match.group(5).equals("1"), response = Integer.parseInt(match.group(4)) > 2;
				boolean modelCorrect = (model.getCertainty(traits) > 50d) == response;
				
				totalCount++;
				if (modelCorrect)
					correctCount++;
				
				
				model.learnCorrectCategorization(traits, isDangerous);
			}
		}
		
		double ratio = (double) correctCount / totalCount;
		System.out.printf("Of %d trials on the tylen data, %d were predicted correctly, for a %f ratio\n", totalCount, correctCount, ratio);
	}
}