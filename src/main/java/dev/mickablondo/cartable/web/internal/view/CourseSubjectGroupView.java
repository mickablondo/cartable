package dev.mickablondo.cartable.web.internal.view;

import java.util.List;

import dev.mickablondo.cartable.course.model.CourseSummary;

public record CourseSubjectGroupView(String subjectLabel, List<CourseSummary> courses) {

	public CourseSubjectGroupView {
		courses = List.copyOf(courses);
	}

}
