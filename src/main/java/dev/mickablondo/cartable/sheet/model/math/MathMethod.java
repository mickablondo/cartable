package dev.mickablondo.cartable.sheet.model.math;

import java.util.List;

/**
 * Méthode mathématique présentée par étapes et étayée par ses passages.
 */
public record MathMethod(String name, List<String> steps, List<String> sourceIds) {
}
