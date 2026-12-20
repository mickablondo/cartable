package dev.mickablondo.cartable.web.internal.controller;

import java.util.List;

import dev.mickablondo.cartable.reference.model.ReferenceUpdateIssue;
import dev.mickablondo.cartable.reference.model.ReferenceUpdateReport;
import dev.mickablondo.cartable.reference.api.ReferenceUpdateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(ReferenceController.class)
class ReferenceControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ReferenceUpdateService referenceUpdateService;

	@Test
	void displaysReferenceManagementOnDedicatedPage() throws Exception {
		mockMvc.perform(get("/references"))
			.andExpect(status().isOk())
			.andExpect(view().name("references"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Mettre à jour le référentiel")));
	}

	@Test
	void displaysReferenceUpdateReportOnDedicatedPage() throws Exception {
		ReferenceUpdateReport report = new ReferenceUpdateReport(
			1, 0, 3,
			List.of(new ReferenceUpdateIssue(
				"programme",
				"https://example.test/programme.pdf",
				"HTTP 403.",
				false)));

		mockMvc.perform(get("/references").flashAttr("referenceUpdateReport", report))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("1 document(s) mis à jour")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("https://example.test/programme.pdf")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("HTTP 403.")));
	}

	@Test
	void updatesReferenceOnExplicitActionAndReportsIssues() throws Exception {
		ReferenceUpdateReport report = new ReferenceUpdateReport(
			1, 2, 3,
			List.of(new ReferenceUpdateIssue(
				"programme",
				"https://example.test/programme.pdf",
				"HTTP 403. Déposez le PDF dans data/reference/programme.pdf.",
				false)));
		when(referenceUpdateService.updateReference()).thenReturn(report);

		mockMvc.perform(post("/references/update"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/references"))
			.andExpect(flash().attribute("referenceUpdateReport", report));

		verify(referenceUpdateService).updateReference();
	}

}
