package org.j3lsmp.categorization_modeling.complete;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

@Component
class EventListeners {
	
	static final DateTimeFormatter FILE_TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss.SSS");
	
	@EventListener(classes = ContextClosedEvent.class)
	public void onApplicationEvent(ContextClosedEvent event) {
		@SuppressWarnings("unchecked")
		HashMap<String, Object>[] jsonData = new HashMap[Application.allKeys.size()];
		Iterator<TrialInstance> instances = Application.allKeys.values().iterator();
		for (int i = 0; i < Application.allKeys.size(); i++) {
			TrialInstance instance = instances.next();
			jsonData[i] = new HashMap<>();
			
			jsonData[i].put("key", instance.KEY);
			jsonData[i].put("first1", instance.first1);
			jsonData[i].put("last1", instance.last1);
			if (instance.first2.length() > 0) {
				jsonData[i].put("first2", instance.first2);
				jsonData[i].put("last2", instance.last2);
			}
			
			jsonData[i].put("group", instance.group);
			jsonData[i].put("rule", instance.rule);
			
			jsonData[i].put("currentTrial", instance.currentTrial);
			jsonData[i].put("currentImage", instance.image);
			jsonData[i].put("currentIsEvil", instance.isEvil);
			
			jsonData[i].put("perceivedRule", instance.perceivedRule);
			jsonData[i].put("perceivedQuestion", instance.perceivedQuestion);
			jsonData[i].put("perceivedSexTerms", instance.perceivedSexTerms);
			
			ArrayList<HashMap<String, Object>> responses = new ArrayList<>();
			for (Response response : instance.responses)
				responses.add(response.output());
			
			jsonData[i].put("responses", responses);
			
			jsonData[i].put("accessAddresses", instance.accessAddresses);
		}
		
		ObjectMapper mapper = new ObjectMapper();
		
		String jsonString = mapper.writeValueAsString(jsonData);
		
		String folderPath = (Application.IS_WINDOWS) ? "E:\\Eclipse Spring\\workspace-spring-tool-suite-4-4.27.0.RELEASE\\categorization-modeling.complete\\testing\\output" : "/home/jadenu/storage/output";
		try {
			File directory = new File(folderPath);
			if (!directory.exists())
				directory.mkdirs();
			
			String filename = "umw-cat-modeling-full-output_" + FILE_TIMESTAMP_FORMATTER.format(LocalDateTime.now()) + ".json";
			
			File file = new File(directory, filename);
			
			FileWriter writer = new FileWriter(file);
			
			writer.write(jsonString);
			
			writer.close();
			
			System.out.println("output written");
		} catch (IOException e) {
			System.out.println("ERROR WRITING OUTPUT");
			System.out.println("Dumping output to console:");
			int i;
			for (i = 0; i < jsonString.length() / 4000; i++)
				System.out.println(jsonString.substring(i * 4000, (i + 1) * 4000));
			System.out.println(jsonString.substring(i * 4000));
		}
	}
}