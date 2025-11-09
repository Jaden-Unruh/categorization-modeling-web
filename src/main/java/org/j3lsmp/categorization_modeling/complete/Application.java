package org.j3lsmp.categorization_modeling.complete;

import java.util.HashMap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {

	@SuppressWarnings("unchecked")
	static final HashMap<String, TrialInstance>[] trialGroups = new HashMap[4];
	static final HashMap<String, TrialInstance> allKeys = new HashMap<>();
	
	public static final boolean IS_WINDOWS = System.getProperty("os.name").contains("Windows");

	public static void main(String[] args) {
		
		for (int i = 0; i < 4; i++) {
			trialGroups[i] = new HashMap<>();
		}

		SpringApplication.run(Application.class, args);
	}
}