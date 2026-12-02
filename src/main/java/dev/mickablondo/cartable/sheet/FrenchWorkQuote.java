package dev.mickablondo.cartable.sheet;

import java.util.List;

/**
 * Citation courte provenant exactement d'un passage de cours cité.
 */
public record FrenchWorkQuote(String text, List<String> sourceIds) {
}
