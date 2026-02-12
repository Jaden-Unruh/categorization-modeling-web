package org.j3lsmp.categorization_modeling.complete.utilities;

public interface Model {
	public void learnCorrectCategorization(boolean[] traits, boolean isEvil);
	public double getCertainty(boolean[] traits);
}
