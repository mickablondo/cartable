package dev.mickablondo.cartable.sheet.model;

import java.util.List;
import java.util.UUID;

import dev.mickablondo.cartable.course.model.Subject;

public record VerifiedSheetCourseContent(
		UUID sheetId,
		Subject subject,
		String theme,
		List<SheetCourseElement> elements) {

	public VerifiedSheetCourseContent {
		elements = List.copyOf(elements);
	}

}
