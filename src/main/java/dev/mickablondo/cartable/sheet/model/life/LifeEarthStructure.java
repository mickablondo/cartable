package dev.mickablondo.cartable.sheet.model.life;

import java.util.List;

/**
 * Structure vivante ou terrestre et rôle décrit dans un passage source.
 */
public record LifeEarthStructure(String name, String role, List<String> sourceIds) {

	public LifeEarthStructure {
		sourceIds = List.copyOf(sourceIds);
	}

}
