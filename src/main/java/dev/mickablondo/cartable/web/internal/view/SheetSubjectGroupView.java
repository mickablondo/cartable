package dev.mickablondo.cartable.web.internal.view;

import java.util.List;

import dev.mickablondo.cartable.sheet.model.SheetSummary;

public record SheetSubjectGroupView(String subjectLabel, List<SheetSummary> sheets) {
}
