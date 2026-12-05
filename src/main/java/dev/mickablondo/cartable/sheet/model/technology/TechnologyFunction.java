package dev.mickablondo.cartable.sheet.model.technology;

import java.util.List;

/**
 * Fonction technique et description rattachées à leurs sources.
 */
public record TechnologyFunction(String name, String description, List<String> sourceIds) {

	public TechnologyFunction {
		sourceIds = List.copyOf(sourceIds);
	}

}
