package dev.mickablondo.cartable.sheet.model.french;

import java.util.List;

/**
 * Personnage d'une œuvre, étayé par les passages fournis.
 */
public record FrenchWorkCharacter(String name, String description, List<String> sourceIds) {
}
