package dev.mickablondo.cartable.sheet;

import java.util.List;

/**
 * Processus dont les étapes sont étayées individuellement par des passages.
 */
public record LifeEarthProcess(String name, List<SheetStatement> steps, List<String> sourceIds) {

	public LifeEarthProcess {
		steps = List.copyOf(steps);
		sourceIds = List.copyOf(sourceIds);
	}

}
