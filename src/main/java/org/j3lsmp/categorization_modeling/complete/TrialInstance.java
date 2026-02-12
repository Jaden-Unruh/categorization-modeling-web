package org.j3lsmp.categorization_modeling.complete;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Random;

import tools.jackson.databind.ObjectMapper;

public class TrialInstance {

	final String KEY, first1, last1, first2, last2;
	final int group;
	final HashSet<String> accessAddresses = new HashSet<>();
	
	String perceivedRule = "", perceivedQuestion = "", perceivedSexTerms = "";

	/**
	 * This number tells us which of the variables to use for the rule - for
	 * training, it should have two 'on' digits in binary. For phases 0 and 1, it
	 * should have three. We take the image number, shift these digits to the front,
	 * and then apply that to the corresponding rule. In this way, we get different
	 * rules that have the same logical structure.
	 */
	int rule;

	final Random actualRand = new Random(); // unseeded, for rule selection

	TrialInstance(String key, String first1, String last1, String first2, String last2, int group, boolean training) {
		this.KEY = key;
		this.first1 = first1;
		this.last1 = last1;
		this.first2 = first2;
		this.last2 = last2;
		this.group = group;
		this.currentPhase = (training) ? ExperimentPhase.TRAINING : ExperimentPhase.PHASE_ZERO;

		Application.trialGroups[group].put(key, this);
		Application.allKeys.put(key, this);

		selectRule();

		nextTrial();
	}

	int currentTrial = -1;
	ExperimentPhase currentPhase = ExperimentPhase.PHASE_ZERO;

	int image = -1;
	boolean isEvil = false;

	final ArrayList<Response> responses = new ArrayList<>();

	void selectRule() {
		switch (currentPhase) {
		case TRAINING:
			rule = TrialRules.TRAINING_RULE_OPTIONS[actualRand.nextInt(2)];
			break;
		case PHASE_ZERO:
			rule = TrialRules.PHASE_ZERO_RULE_OPTIONS[actualRand.nextInt(2)];
			break;
		case PHASE_ONE:
			rule = TrialRules.PHASE_ONE_RULE_OPTIONS[group % 2];
			break;
		}
	}

	void nextTrial() {

		currentTrial++;
		
		image = Integer.parseInt(switch(currentPhase) {
		case TRAINING -> TrialRules.TRAINING_IMAGES[currentTrial];
		case PHASE_ZERO -> TrialRules.PHASE_ZERO_IMAGES[currentTrial];
		case PHASE_ONE -> TrialRules.PHASE_ONE_IMAGES[currentTrial];
		}, 2);

		int index = rearrangeNum(Integer.toBinaryString(image), rule);

		switch (currentPhase) {
		case TRAINING:
			isEvil = TrialRules.TRAINING_RULE[index];
			break;
		case PHASE_ZERO:
			isEvil = TrialRules.PHASE_ZERO_RULE[index];
			break;
		case PHASE_ONE:
			isEvil = TrialRules.PHASE_ONE_RULE[index];
			break;
		}
	}

	static int rearrangeNum(String binaryNum, int rule) {
		StringBuilder front = new StringBuilder();
		StringBuilder back = new StringBuilder();

		binaryNum = String.format("%4s", binaryNum).replace(" ", "0");

		// fucky bit manipulation - take the characters at index with on bit, put them
		// in front, take characters at index with off bit, put them in back
		for (int i = 0; i < 4; i++)
			((((rule >> 3 - i) & 1) == 1) ? front : back).append(binaryNum.charAt(i));

		return Integer.parseInt(front.toString() + back.toString(), 2);
	}

	void write() {
		HashMap<String, Object> jsonData = new HashMap<>();

		jsonData.put("key", KEY);
		jsonData.put("first1", first1);
		jsonData.put("last1", last1);
		if (first2.length() > 0) {
			jsonData.put("first2", first2);
			jsonData.put("last2", last2);
		}

		jsonData.put("group", group);
		jsonData.put("rule", rule);

		jsonData.put("currentTrial", currentTrial);
		jsonData.put("currentImage", image);
		jsonData.put("currentIsEvil", isEvil);
		
		jsonData.put("perceivedRule", perceivedRule);
		jsonData.put("perceivedQuestion", perceivedQuestion);
		jsonData.put("perceivedSexTerms", perceivedSexTerms);

		ArrayList<HashMap<String, Object>> responsesJson = new ArrayList<>();
		for (Response response : responses)
			responsesJson.add(response.output());

		jsonData.put("responses", responsesJson);

		jsonData.put("accessAddresses", accessAddresses);

		ObjectMapper mapper = new ObjectMapper();

		String jsonString = mapper.writeValueAsString(jsonData);

		String folderPath = (Application.IS_WINDOWS)
				? "E:\\Eclipse Spring\\workspace-spring-tool-suite-4-4.27.0.RELEASE\\categorization-modeling.complete\\testing\\output\\" + KEY
				: "/home/jadenu/storage/output/" + KEY;
		try {
			File directory = new File(folderPath);
			if (!directory.exists())
				directory.mkdirs();

			String filename = "umw-cat-modeling-full-output_" + EventListeners.FILE_TIMESTAMP_FORMATTER.format(LocalDateTime.now())
					+ ".json";

			File file = new File(directory, filename);

			FileWriter writer = new FileWriter(file);

			writer.write(jsonString);

			writer.close();

			System.out.println("output written: " + KEY);
		} catch (IOException e) {
			System.out.println("ERROR WRITING OUTPUT");
			System.out.println("Dumping output to console:");
			System.out.println("----" + KEY + "--------------------------");
			int i;
			for (i = 0; i < jsonString.length() / 4000; i++)
				System.out.println(jsonString.substring(i * 4000, (i + 1) * 4000));
			System.out.println(jsonString.substring(i * 4000));
			System.out.printf("---- END %s -----------------------------\n\n\n", KEY);
		}
	}

}
