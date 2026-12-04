package dev.mickablondo.cartable.sheet;

import java.util.List;

/**
 * Composant technique et rôle décrit dans un passage source.
 */
public record TechnologyComponent(String name, String role, List<String> sourceIds) {

	public TechnologyComponent {
		sourceIds = List.copyOf(sourceIds);
	}

}
