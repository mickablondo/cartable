package dev.mickablondo.cartable.web.internal.view;

import dev.mickablondo.cartable.sheet.model.Sheet;
import dev.mickablondo.cartable.sheet.model.SheetGeneralKnowledge;
import dev.mickablondo.cartable.sheet.model.SheetStatement;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Component
public class SheetDiagramRenderer {

	private static final int MAX_NODES = 5;
	private static final int NODE_WIDTH = 530;
	private static final int NODE_HEIGHT = 96;
	private static final int NODE_GAP = 20;
	private static final int TOP_MARGIN = 30;

	public String render(Sheet sheet) {
		List<String> concepts = Stream.concat(
				sheet.keyConcepts().stream().map(SheetStatement::text),
				sheet.generalKnowledge().stream().map(SheetGeneralKnowledge::text))
			.map(String::strip)
			.filter(text -> !text.isEmpty())
			.distinct()
			.limit(MAX_NODES)
			.toList();
		if (concepts.isEmpty()) {
			concepts = List.of("Aucune notion n'est encore disponible dans cette fiche.");
		}

		int height = TOP_MARGIN * 2 + concepts.size() * (NODE_HEIGHT + NODE_GAP) - NODE_GAP;
		int themeX = 45;
		int themeWidth = 275;
		int themeHeight = 116;
		int themeY = (height - themeHeight) / 2;
		int nodeX = 390;

		StringBuilder svg = new StringBuilder()
			.append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 980 ")
			.append(height)
			.append("\" role=\"img\" aria-labelledby=\"diagram-title diagram-description\">")
			.append("<title id=\"diagram-title\">Carte des notions : ")
			.append(escapeXml(sheet.theme()))
			.append("</title><desc id=\"diagram-description\">Le thème est relié aux notions présentes dans la fiche.</desc>")
			.append("<rect width=\"980\" height=\"").append(height).append("\" fill=\"#ffffff\"/>");

		for (int index = 0; index < concepts.size(); index++) {
			int nodeY = TOP_MARGIN + index * (NODE_HEIGHT + NODE_GAP);
			svg.append("<path d=\"M")
				.append(themeX + themeWidth).append(' ').append(themeY + themeHeight / 2)
				.append(" L").append(nodeX).append(' ').append(nodeY + NODE_HEIGHT / 2)
				.append("\" fill=\"none\" stroke=\"#7893a8\" stroke-width=\"3\"/>");
		}

		appendBox(svg, themeX, themeY, themeWidth, themeHeight, "#dceaf5");
		appendText(svg, sheet.theme(), themeX + 18, themeY + 36, 24, 24, 3);

		for (int index = 0; index < concepts.size(); index++) {
			int nodeY = TOP_MARGIN + index * (NODE_HEIGHT + NODE_GAP);
			appendBox(svg, nodeX, nodeY, NODE_WIDTH, NODE_HEIGHT, "#f2f6f9");
			appendText(svg, concepts.get(index), nodeX + 20, nodeY + 30, 48, 24, 3);
		}
		return svg.append("</svg>").toString();
	}

	private static void appendBox(StringBuilder svg, int x, int y, int width, int height, String fill) {
		svg.append("<rect x=\"").append(x).append("\" y=\"").append(y)
			.append("\" width=\"").append(width).append("\" height=\"").append(height)
			.append("\" rx=\"14\" fill=\"").append(fill)
			.append("\" stroke=\"#1b4965\" stroke-width=\"3\"/>");
	}

	private static void appendText(
			StringBuilder svg, String value, int x, int firstLineY, int maxLineLength, int lineHeight, int maxLines) {
		List<String> lines = wrap(value, maxLineLength, maxLines);
		int firstBaseline = firstLineY - (lines.size() - 1) * lineHeight / 2;
		svg.append("<text x=\"").append(x).append("\" y=\"").append(firstBaseline)
			.append("\" fill=\"#172b4d\" font-family=\"sans-serif\" font-size=\"20\" font-weight=\"600\">");
		for (int index = 0; index < lines.size(); index++) {
			svg.append("<tspan x=\"").append(x).append("\" dy=\"")
				.append(index == 0 ? 0 : lineHeight).append("\">")
				.append(escapeXml(lines.get(index))).append("</tspan>");
		}
		svg.append("</text>");
	}

	private static List<String> wrap(String value, int maxLineLength, int maxLines) {
		String text = value.length() > 180 ? value.substring(0, 177).stripTrailing() + "…" : value;
		List<String> lines = new ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String word : text.split("\\s+")) {
			String remainingWord = word;
			while (remainingWord.length() > maxLineLength) {
				if (!line.isEmpty()) {
					lines.add(line.toString());
					line.setLength(0);
				}
				lines.add(remainingWord.substring(0, maxLineLength));
				remainingWord = remainingWord.substring(maxLineLength);
			}
			if (!line.isEmpty() && line.length() + remainingWord.length() + 1 > maxLineLength) {
				lines.add(line.toString());
				line.setLength(0);
			}
			if (!line.isEmpty()) {
				line.append(' ');
			}
			line.append(remainingWord);
		}
		if (!line.isEmpty()) {
			lines.add(line.toString());
		}
		if (lines.size() <= maxLines) {
			return List.copyOf(lines);
		}
		List<String> shortened = new ArrayList<>(lines.subList(0, maxLines));
		String lastLine = shortened.get(maxLines - 1);
		shortened.set(maxLines - 1, lastLine.substring(0, Math.min(lastLine.length(), maxLineLength - 1)) + "…");
		return List.copyOf(shortened);
	}

	private static String escapeXml(String value) {
		return value.replace("&", "&amp;")
			.replace("<", "&lt;")
			.replace(">", "&gt;")
			.replace("\"", "&quot;")
			.replace("'", "&apos;");
	}
}
