package dev.mickablondo.cartable.web.internal.controller;

import dev.mickablondo.cartable.reference.api.ReferenceUpdateService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class ReferenceController {

	private final ReferenceUpdateService referenceUpdateService;

	ReferenceController(ReferenceUpdateService referenceUpdateService) {
		this.referenceUpdateService = referenceUpdateService;
	}

	@GetMapping("/references")
	String references() {
		return "references";
	}

	@PostMapping("/references/update")
	String updateReference(RedirectAttributes redirectAttributes) {
		redirectAttributes.addFlashAttribute("referenceUpdateReport", referenceUpdateService.updateReference());
		return "redirect:/references";
	}

}
