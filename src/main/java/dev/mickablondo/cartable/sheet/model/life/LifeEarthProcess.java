package dev.mickablondo.cartable.sheet.model.life;

import java.util.List;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import dev.mickablondo.cartable.sheet.model.SheetStatement;

/**
 * Processus dont les étapes sont étayées individuellement par des passages.
 */
public record LifeEarthProcess(String name, List<SheetStatement> steps, List<String> sourceIds) {

	public LifeEarthProcess {
		steps = List.copyOf(steps);
		sourceIds = List.copyOf(sourceIds);
	}

}
