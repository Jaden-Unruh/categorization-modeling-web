package org.j3lsmp.categorization_modeling.complete;

public class TrialRules {

	static final int[] TRAINING_RULE_OPTIONS = { 0b1001, 0b0110 };

	static final int[] PHASE_ZERO_RULE_OPTIONS = { 0b0111, 0b1110 };

	static final int[] PHASE_ONE_RULE_OPTIONS = { 0b11100, 0b00111 };

	static final String[] TRAINING_IMAGES = { "1011", "1110", "1001", "0111", "1111", "1101", "1010", "0111", "0101",
			"1001", "1111", "1100", "1101", "0111", "1111", "1110", "1101", "0110", "1001", "1110" };

	static final String[] PHASE_ZERO_IMAGES = { "1010", "1110", "1101", "0000", "1100", "1111", "0110", "0001", "1011",
			"1111", "0101", "1000", "1011", "1110", "0010", "1010", "0111", "0100", "0001", "1000", "1001", "0101",
			"1100", "0110", "0011", "1110", "1010", "0101", "1011", "0111", "1111", "1110", "1101", "1010", "0011",
			"0111", "0101", "1100", "0110", "1101" };

	static final String[] PHASE_ONE_IMAGES = { "10100", "00111", "11101", "11110", "00101", "10011", "00010", "10111",
			"01011", "10001", "11000", "11100", "10010", "10111", "00000", "10101", "01010", "00100", "01101", "10001",
			"00111", "01001", "10110", "00000", "11111", "00001", "01110", "11011", "01001", "10000", "11010", "11110",
			"01000", "11001", "00001", "00011", "01111", "11111", "01111", "01100" };

	/**
	 * P&Q, of a four variable binary number with digits from most to least
	 * significant PQRS
	 * 
	 * To use other formulations, we reorder digits before referencing this array
	 */
	static final boolean[] TRAINING_RULE = { false, false, false, false, false, false, false, false, false, false,
			false, false, true, true, true, true };

	/**
	 * P&(QvR), of a four variable binary number with digits from most to least
	 * significant PQRS
	 * 
	 * To use other formulations, we reorder digits before referencing this array
	 */
	static final boolean[] PHASE_ZERO_RULE = { false, false, false, false, false, false, false, false, false, false,
			true, true, true, true, true, true };

	/**
	 * Any two of P,Q,R, of a five variable binary number with digits from most to
	 * least significant PQRST
	 * 
	 * To use other formulations, we reorder digits before referencing this array
	 */
	static final boolean[] PHASE_ONE_RULE = { false, false, false, false, false, false, false, false, false, false,
			false, false, true, true, true, true, false, false, false, false, true, true, true, true, true, true, true,
			true, true, true, true, true };
}