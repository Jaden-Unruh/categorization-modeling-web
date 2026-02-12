package org.j3lsmp.categorization_modeling.complete.utilities;

import java.util.ArrayList;
import java.util.List;

/**
 * Based on "The generalized context model: an exemplar model of classification"
 * by Robert M. Nosofsky in "Formal approaches in categorization" edited by E.
 * M. Pothos & A. J. Wills 2011
 * 
 * @author Jaden
 */
public class GeneralizedContextModel implements Model {

	final int NUM_TRAITS = 5;
	final double inCategoryResponseBias = 1.0, // bias of 'true' output
			outCategoryResponseBias = 1.0, // bias of 'false' output
			responseScalingParameter = 1.0, // determinism of agent
			distanceMetricForm = 1.0, // shape of distance metric
			sensitivityParameter = 1.0, // rate of similarity drop-off with distance
			similarityFunctionShape = 1.0, // idrk but keep it 1.
			attentionWeightParameters[] = { 0.2, 0.2, 0.2, 0.2, 0.2 }; // weights for each trait, must sum to 1

	final List<Entry> allEntries = new ArrayList<>();

	@Override
	public void learnCorrectCategorization(boolean[] traits, boolean isEvil) {
		allEntries.add(new Entry(traits, isEvil));

		calculateMemoryStrengths();
	}

	@Override
	public double getCertainty(boolean[] traits) {
		double numerator = 0, outDenominatorTerm = 0;
		for (Entry entry : allEntries)
			if (entry.inGroup)
				numerator += entry.memoryStrength * similarity(traits, entry.traits);
			else
				outDenominatorTerm += entry.memoryStrength * similarity(traits, entry.traits);
		numerator = Math.pow(numerator, responseScalingParameter);
		outDenominatorTerm = Math.pow(outDenominatorTerm, responseScalingParameter);
		numerator *= inCategoryResponseBias;
		outDenominatorTerm *= outCategoryResponseBias;

		return numerator / (outDenominatorTerm + numerator);
	}

	private double distance(boolean[] i, boolean[] j) {
		double ret = 0;
		for (int m = 0; m < NUM_TRAITS; m++)
			ret += i[m] ^ j[m] ? attentionWeightParameters[m] : 0;
		ret = Math.pow(ret, 1 / distanceMetricForm);
		return ret;
	}

	private double similarity(boolean[] i, boolean[] j) {
		return Math.pow(Math.E, -1 * sensitivityParameter * Math.pow(distance(i, j), similarityFunctionShape));
	}

	private void calculateMemoryStrengths() {
		// for now set all to 1.
		for (int i = 0; i < allEntries.size(); i++)
			allEntries.get(i).memoryStrength = 1;
	}
}

class Entry {
	boolean[] traits;
	boolean inGroup;
	double memoryStrength = 1;

	Entry(boolean[] traits, boolean inGroup) {
		this.traits = traits;
		this.inGroup = inGroup;
	}
}