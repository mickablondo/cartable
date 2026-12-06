package dev.mickablondo.cartable.revision.internal.persistence;

import java.util.List;

import dev.mickablondo.cartable.revision.model.AnswerOption;

public record MultipleChoiceContent(String prompt, List<AnswerOption> options) {
}
