package dev.mickablondo.cartable.sheet.model.french;

import java.util.List;

/**
 * Étape d'une méthode de français, étayée par ses passages.
 */
public record FrenchMethodStep(String instruction, List<String> sourceIds) {
}
