package org.j3lsmp.categorization_modeling.complete.utilities;

/**
 * Different methods to decide which hypothesis to use in predicting behavior, and how to treat learned categorizations:
 * - Bayesian means to sum the weight of all hypotheses that deem the queried image 'positive', and if this sum is greater than 50, the response is 'positive'
 * - Highest confidence means to respond with the outcome of the hypothesis with the highest weight
 * - Ratio by confidence means to choose a hypothesis randomly, weighting by their respective weights, and respond with the outcome of this hypothesis
 * - Random responds randomly
 * - Consistent will respond 'negative' the first time, then respond to every future query with the learned-correct response to that first image
 * - Zeros will always respond 'negative'
 * 'Strict', applied to an above-listed rule means that in the update weights step, instead of multiplying by the specified Confidence Factor, set weight of known-wrong hypotheses to 0.
 */
public enum ChooseRule {
	BAYESIAN, HIGHEST_CONFIDENCE, RATIO_BY_CONFIDENCE, RANDOM, STRICT_BAYESIAN, CONSISTENT, STRICT_HIGH_CONFIDENCE, STRICT_RATIO_BY_CONFIDENCE, ZEROS
}