package dev.mickablondo.cartable.web.internal.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(HomeController.class)
class HomeControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void displaysNavigationCardsWithoutCourseProcessingContent() throws Exception {
		mockMvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(view().name("home"))
			.andExpect(content().string(containsString("Importer un cours")))
			.andExpect(content().string(containsString("Mes cours")))
			.andExpect(content().string(containsString("Créer une fiche de révision")))
			.andExpect(content().string(containsString("Mes fiches")))
			.andExpect(content().string(containsString("Réviser")))
			.andExpect(content().string(containsString("Référentiel officiel")))
			.andExpect(content().string(containsString("href=\"/courses/import\"")))
			.andExpect(content().string(containsString("<summary>Cours</summary>")))
			.andExpect(content().string(containsString("<summary>Fiches</summary>")))
			.andExpect(content().string(containsString("href=\"/courses\">Mes cours</a>")))
			.andExpect(content().string(containsString("href=\"/courses/import\">Importer un cours</a>")))
			.andExpect(content().string(containsString("href=\"/sheets\">Mes fiches</a>")))
			.andExpect(content().string(containsString("href=\"/sheets/new\">Créer une fiche</a>")))
			.andExpect(content().string(not(containsString("id=\"course-file\""))))
			.andExpect(content().string(not(containsString("Cours importés"))))
			.andExpect(content().string(not(containsString("Mettre à jour le référentiel"))));
	}

}
