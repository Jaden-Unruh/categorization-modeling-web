package org.j3lsmp.categorization_modeling.complete;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api")
public class ApiController {

	static final HashSet<Integer> allIds = new HashSet<>();
	static final Random rand = new Random();

	@PostMapping("/getKey")
	public ResponseEntity<?> getNewKey(@RequestBody FormData data) {
		System.out.printf("Key requested with:\nf1: %s\nl1: %s\nf2: %s\nl2: %s\ngroup: %d\ntraining: %s\n\n",
				data.first1(), data.last1(), data.first2(), data.last2(), data.group(), data.training());
		boolean isPair = data.last2().length() > 0;
		int assignGroup = (data.group() > 0) ? data.group().intValue() : getBestGroup(isPair);
		String key = getNewKey();

		new TrialInstance(key, data.first1(), data.last1(), data.first2(), data.last2(), assignGroup, data.training());

		System.out.printf("Generated %s\n\n", key);

		return ResponseEntity.ok(Map.of("received", true, "assignedKey", key));
	}

	@GetMapping("/keyList")
	public ResponseEntity<?> getKeyList() {
		HashMap<String, String> allKeys = new HashMap<>();
		for (String key : Application.allKeys.keySet()) {
			TrialInstance instance = Application.allKeys.get(key);
			String names = instance.first1 + " " + instance.last1
					+ ((instance.first2.length() == 0) ? "" : ", " + instance.first2 + " " + instance.last2)
					+ "; Stage: " + instance.currentPhase;
			allKeys.put(key, names);
		}
		return ResponseEntity.ok(allKeys);
	}

	@GetMapping("/checkId/{sessionId}")
	public ResponseEntity<Boolean> checkId(@PathVariable String sessionId) {
		String key = sessionId.substring(0, 3) + "-" + sessionId.substring(3);
		return ResponseEntity
				.ok(Application.allKeys.containsKey(key) && Application.allKeys.get(key).currentTrial > -100);
	}

	@GetMapping("/session/{sessionId}")
	public ResponseEntity<?> getSessionInfo(@PathVariable String sessionId, HttpServletRequest request) {
		String key = sessionId.substring(0, 3) + "-" + sessionId.substring(3);
		TrialInstance instance = Application.allKeys.get(key);
		String names = instance.first1 + ((instance.first2.length() > 0) ? " & " + instance.first2 : "");
		int phase = switch (instance.currentPhase) {
		case TRAINING -> -1;
		case PHASE_ZERO -> 0;
		case PHASE_ONE -> 1;
		};
		int trialNumber = instance.currentTrial;
		instance.accessAddresses.add(request.getRemoteAddr());
		return ResponseEntity.ok(Map.of("firstName", names, "phase", phase, "trialNumber", trialNumber));
	}

	@GetMapping("/trial/{sessionId}/{trial}")
	public ResponseEntity<?> getTrialInfo(@PathVariable String sessionId, @PathVariable String trial,
			HttpServletRequest request) {
		String key = sessionId.substring(0, 3) + "-" + sessionId.substring(3);
		TrialInstance instance = Application.allKeys.get(key);
		int trialNum;
		try {
			trialNum = Integer.parseInt(trial);
		} catch (NumberFormatException e) {
			return new ResponseEntity<>("Invalid Trial Number.", HttpStatus.BAD_REQUEST);
		}

		if (trialNum != instance.currentTrial)
			return new ResponseEntity<>("Trial number mismatch!", HttpStatus.CONFLICT);

		String imageUrl = "", imageNum = String.format((instance.currentPhase == ExperimentPhase.PHASE_ONE) ? "%5s" : "%4s", Integer.toBinaryString(instance.image)).replace(" ", "0");

		switch (instance.currentPhase) {
		case TRAINING, PHASE_ZERO:
			imageUrl = "/images/fruit/" + imageNum + ".svg";
			break;
		case PHASE_ONE:
			imageUrl = "/images/flowers/" + imageNum + ".svg";
			break;
		}

		instance.accessAddresses.add(request.getRemoteAddr());

		return ResponseEntity.ok(Map.of("imageUrl", imageUrl, "imageNum", imageNum, "isEvil", instance.isEvil));
	}

	@PostMapping("/endTrial/{sessionId}")
	public ResponseEntity<?> submitQuestions(@PathVariable String sessionId, @RequestBody EndTrialResponses responses, HttpServletRequest request) {
		String key = sessionId.substring(0, 3) + "-" + sessionId.substring(3);
		TrialInstance instance = Application.allKeys.get(key);
		
		instance.perceivedRule = responses.perceived_rule();
		instance.perceivedQuestion = responses.perceived_question();
		instance.perceivedSexTerms = responses.perceived_sex_terms();

		instance.accessAddresses.add(request.getRemoteAddr());
		instance.write();
		
		return ResponseEntity.ok("All done.");
	}
	
	/**
	 * Yeah it's hella insecure but there's nothing sensitive. Just to make it a little harder for any CS majors taking the study to get at it.
	 */
	@PostMapping("/checkPass")
	public ResponseEntity<?> checkPass(@RequestBody WordSubmit check, HttpServletRequest request) {
		if (check.word().equals("jadenIsVeryCool"))
			return ResponseEntity.ok(null);
		else
			return new ResponseEntity<>("Bad password", HttpStatus.FORBIDDEN);
	}
	
	@PostMapping("/submit/{sessionId}/{trial}")
	public ResponseEntity<?> submitResponse(@PathVariable String sessionId, @PathVariable String trial,
			@RequestBody Choice choice, HttpServletRequest request) {
		String key = sessionId.substring(0, 3) + "-" + sessionId.substring(3);
		TrialInstance instance = Application.allKeys.get(key);
		int trialNum;
		try {
			trialNum = Integer.parseInt(trial);
		} catch (NumberFormatException e) {
			return new ResponseEntity<>("Invalid Trial Number.", HttpStatus.BAD_REQUEST);
		}

		if (trialNum != instance.currentTrial)
			return new ResponseEntity<>("Trial number mismatch!", HttpStatus.CONFLICT);

		if (trialNum < -1000)
			return new ResponseEntity<>("This Phase is Dead!", HttpStatus.FORBIDDEN);

		instance.accessAddresses.add(request.getRemoteAddr());

		instance.responses.add(new Response(instance.KEY, instance.currentPhase, trialNum, instance.image,
				choice.choice().equals("discard"), instance.isEvil, choice.timeTaken()));

		String feedback;
		if (instance.isEvil)
			if (choice.choice().equals("discard"))
				feedback = switch (instance.currentPhase) {
				case TRAINING, PHASE_ZERO -> "Correct, that was inedible.";
				case PHASE_ONE -> "Correct, the flower is staminate.";
				};
			else
				feedback = switch (instance.currentPhase) {
				case TRAINING, PHASE_ZERO -> "Incorrect, you shouldn't have eaten that...";
				case PHASE_ONE -> "Incorrect, the flower is staminate.";
				};
		else if (choice.choice().equals("discard"))
			feedback = switch (instance.currentPhase) {
			case TRAINING, PHASE_ZERO -> "Incorrect, you should've eaten that...";
			case PHASE_ONE -> "Incorrect, the flower is pistillate.";
			};
		else
			feedback = switch (instance.currentPhase) {
			case TRAINING, PHASE_ZERO -> "Correct, that was delicious.";
			case PHASE_ONE -> "Correct, the flower is pistillate.";
			};

		String redir = "";

		if ((instance.currentTrial == 19 && instance.currentPhase == ExperimentPhase.TRAINING) || instance.currentTrial == 39) {
			switch (instance.currentPhase) {
			case TRAINING:
				redir = "training";
			case PHASE_ONE:
				redir += "end";
				instance.currentTrial = Integer.MIN_VALUE;
				break;
			case PHASE_ZERO:
				redir = "phaseOne";
				instance.currentPhase = ExperimentPhase.PHASE_ONE;
				instance.currentTrial = -1;
				instance.nextTrial();
			}
		} else {
			instance.nextTrial();
		}


		return ResponseEntity.ok(Map.of("feedback", feedback, "redir", redir));
	}

	
	
	private String getNewKey() {
		int id;
		do {
			id = rand.nextInt(1_000_000);
		} while (allIds.add(id)); // keep generating until we get a new one
		String s = String.format("%06d", id);
		return s.substring(0, 3) + "-" + s.substring(3);
	}

	private int getBestGroup(boolean isPair) {
		int minSize = Integer.MAX_VALUE;
		int minIndex = -1;

		for (int i = (isPair) ? 1 : 0; i < Application.trialGroups.length; i += 2)
			if (Application.trialGroups[i] != null) {
				int currentSize = Application.trialGroups[i].size();
				if (currentSize < minSize) {
					minSize = currentSize;
					minIndex = i;
				}
			}

		return minIndex;
	}
}

record FormData(String first1, String last1, String first2, String last2, Integer group, boolean training) {
}

record Choice(String choice, long timeTaken) {
}

record EndTrialResponses(String perceived_rule, String perceived_question, String perceived_sex_terms) {
}

record WordSubmit(String word) {
	
}