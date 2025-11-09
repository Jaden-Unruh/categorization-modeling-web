package org.j3lsmp.categorization_modeling.complete;

import java.util.HashMap;

public record Response(String instanceKey, ExperimentPhase phase, int trialNumber, int shownImage, boolean isEvilResponse, boolean isEvilActual, long timeTaken) {
	HashMap<String, Object> output() {
		HashMap<String, Object> ret = new HashMap<>();
		
		ret.put("key", instanceKey);
		ret.put("trialNumber", trialNumber);
		ret.put("phase", phase);
		ret.put("imageCode", shownImage);
		ret.put("response", isEvilResponse);
		ret.put("correctAnswer", isEvilActual);
		ret.put("timeTaken", timeTaken);
		
		return ret;
	}
}
