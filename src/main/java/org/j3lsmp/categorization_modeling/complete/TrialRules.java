package org.j3lsmp.categorization_modeling.complete;

public class TrialRules {
	
	static final int[] TRAINING_RULE_OPTIONS = {
			0b1001, 0b0110
	};
	
	static final int[] PHASE_ZERO_RULE_OPTIONS = {
			0b0111, 0b1011, 0b1101, 0b1110
	};
	
	static final int[] PHASE_ONE_RULE_OPTIONS = {
			0b11100, 0b00111
	};

	/**
	 *  P&Q, of a four variable binary number with digits from most to least significant PQRS
	 *  
	 *  To use other formulations, we reorder digits before referencing this array
	 */
	static final boolean[] TRAINING_RULE = { false, false, false, false, false, false, false, false, false, false,
			false, false, true, true, true, true };

	/**
	 * P&(QvR), of a four variable binary number with digits from most to least significant PQRS
	 *  
	 *  To use other formulations, we reorder digits before referencing this array
	 */
	static final boolean[] PHASE_ZERO_RULE = { false, false, false, false, false, false, false, false, false, false, true,
			true, true, true, true, true };

	/**
	 * Any two of P,Q,R, of a five variable binary number with digits from most to least significant PQRST
	 *  
	 *  To use other formulations, we reorder digits before referencing this array
	 */
	static final boolean[] PHASE_ONE_RULE = { false, false, false, false, false, false, false, false, false, false, false,
			false, true, true, true, true, false, false, false, false, true, true, true, true, true, true,
			true, true, true, true, true, true };
}