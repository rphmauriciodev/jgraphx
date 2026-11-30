package com.mxgraph.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;

import org.w3c.dom.Attr;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/**
 * Support for golden-file (characterization) tests of XML output.
 * <p>
 * The DOM is rendered into a canonical, line-oriented text: one tag per line,
 * attributes sorted by name, fixed indentation and "\n" line endings. This makes
 * the comparison independent of the serializer used by a given JDK and keeps
 * golden files readable in code review diffs.
 * <p>
 * Run with -Dgolden.update=true to (re)write the golden files from the current
 * behaviour. Review the resulting diff before committing it.
 */
final class SvgGolden
{
	private static final Path DIR = Paths.get(System.getProperty("golden.dir",
			"src/test/resources/golden/mxSvgCanvas"));

	private static final boolean UPDATE = Boolean.getBoolean("golden.update");

	private SvgGolden()
	{
	}

	static String normalize(Node node)
	{
		StringBuilder sb = new StringBuilder();
		write(node, 0, sb);
		return sb.toString();
	}

	private static void write(Node node, int depth, StringBuilder sb)
	{
		switch (node.getNodeType())
		{
		case Node.DOCUMENT_NODE:
			write(((org.w3c.dom.Document) node).getDocumentElement(), depth, sb);
			return;
		case Node.TEXT_NODE:
		case Node.CDATA_SECTION_NODE:
			String text = node.getNodeValue().trim();
			if (!text.isEmpty())
			{
				indent(depth, sb).append(text).append('\n');
			}
			return;
		case Node.ELEMENT_NODE:
			break;
		default:
			return;
		}

		indent(depth, sb).append('<').append(node.getNodeName());

		NamedNodeMap map = node.getAttributes();
		Attr[] attrs = new Attr[map.getLength()];
		for (int i = 0; i < attrs.length; i++)
		{
			attrs[i] = (Attr) map.item(i);
		}
		Arrays.sort(attrs, Comparator.comparing(Attr::getName));

		for (Attr a : attrs)
		{
			sb.append(' ').append(a.getName()).append("=\"").append(a.getValue()).append('"');
		}

		if (!node.hasChildNodes())
		{
			sb.append("/>\n");
			return;
		}

		sb.append(">\n");
		for (Node c = node.getFirstChild(); c != null; c = c.getNextSibling())
		{
			write(c, depth + 1, sb);
		}
		indent(depth, sb).append("</").append(node.getNodeName()).append(">\n");
	}

	private static StringBuilder indent(int depth, StringBuilder sb)
	{
		for (int i = 0; i < depth; i++)
		{
			sb.append("  ");
		}
		return sb;
	}

	/** Compares the document with the golden file called {@code name}. */
	static void assertMatches(String name, Node document)
	{
		String actual = normalize(document);
		Path file = DIR.resolve(name + ".svg");

		try
		{
			if (UPDATE)
			{
				Files.createDirectories(DIR);
				Files.write(file, actual.getBytes(StandardCharsets.UTF_8));
				return;
			}

			if (!Files.exists(file))
			{
				fail("Missing golden file " + file + ". Generate it with -Dgolden.update=true and review it.");
			}

			// Tolerates CRLF checkouts (git autocrlf on Windows).
			String expected = new String(Files.readAllBytes(file), StandardCharsets.UTF_8)
					.replace("\r\n", "\n");
			assertEquals(expected, actual, "SVG differs from golden file " + file);
		}
		catch (IOException e)
		{
			throw new IllegalStateException(e);
		}
	}
}
