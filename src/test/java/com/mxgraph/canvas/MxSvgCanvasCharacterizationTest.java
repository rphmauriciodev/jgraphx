package com.mxgraph.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxDomUtils;
import com.mxgraph.util.mxPoint;

/**
 * Characterization tests (Feathers) for {@link mxSvgCanvas}: they record what
 * the code does today, including oddities, so that refactorings can be proven
 * behaviour-preserving. Do not "fix" an expectation here unless the behaviour
 * change is intentional; in that case regenerate the golden file and review
 * the diff.
 * <p>
 * Scope: shapes and lines only. Text labels are deliberately excluded because
 * they depend on font metrics, which differ between machines.
 */
public class MxSvgCanvasCharacterizationTest
{
	// ---- helpers -----------------------------------------------------------

	/** Builds a style map from alternating key/value arguments (order kept). */
	private static Map<String, Object> style(String... kv)
	{
		Map<String, Object> m = new HashMap<>();
		for (int i = 0; i < kv.length; i += 2)
		{
			m.put(kv[i], kv[i + 1]);
		}
		return m;
	}

	private static Map<String, Object> shapeStyle(String shape, String... more)
	{
		List<String> kv = new ArrayList<>(Arrays.asList(
				mxConstants.STYLE_SHAPE, shape,
				mxConstants.STYLE_FILLCOLOR, "#C3D9FF",
				mxConstants.STYLE_STROKECOLOR, "#6482B9"));
		kv.addAll(Arrays.asList(more));
		return style(kv.toArray(new String[0]));
	}

	private static Document draw(Consumer<mxSvgCanvas> action)
	{
		Document doc = mxDomUtils.createSvgDocument(200, 150);
		mxSvgCanvas canvas = new mxSvgCanvas(doc);
		action.accept(canvas);
		return doc;
	}

	private static void golden(String name, Consumer<mxSvgCanvas> action)
	{
		SvgGolden.assertMatches(name, draw(action));
	}

	private static void shape(String name, Map<String, Object> style)
	{
		golden(name, c -> c.drawShape(10, 20, 100, 60, style));
	}

	// ---- basic shapes ------------------------------------------------------

	@Test
	public void rectangle()
	{
		shape("rectangle", style(mxConstants.STYLE_FILLCOLOR, "#FFFFFF", mxConstants.STYLE_STROKECOLOR, "#000000"));
	}

	@Test
	public void roundedRectangle()
	{
		shape("rounded-rectangle", shapeStyle("", mxConstants.STYLE_ROUNDED, "1"));
	}

	@Test
	public void ellipse()
	{
		shape("ellipse", shapeStyle(mxConstants.SHAPE_ELLIPSE));
	}

	@Test
	public void doubleEllipse()
	{
		shape("double-ellipse", shapeStyle(mxConstants.SHAPE_DOUBLE_ELLIPSE, mxConstants.STYLE_STROKEWIDTH, "2"));
	}

	@Test
	public void rhombus()
	{
		shape("rhombus", shapeStyle(mxConstants.SHAPE_RHOMBUS));
	}

	@Test
	public void triangleEastIsTheDefault()
	{
		shape("triangle-east", shapeStyle(mxConstants.SHAPE_TRIANGLE));
	}

	@Test
	public void triangleNorth()
	{
		shape("triangle-north", shapeStyle(mxConstants.SHAPE_TRIANGLE, mxConstants.STYLE_DIRECTION, mxConstants.DIRECTION_NORTH));
	}

	@Test
	public void triangleSouth()
	{
		shape("triangle-south", shapeStyle(mxConstants.SHAPE_TRIANGLE, mxConstants.STYLE_DIRECTION, mxConstants.DIRECTION_SOUTH));
	}

	@Test
	public void triangleWest()
	{
		shape("triangle-west", shapeStyle(mxConstants.SHAPE_TRIANGLE, mxConstants.STYLE_DIRECTION, mxConstants.DIRECTION_WEST));
	}

	@Test
	public void hexagonHorizontal()
	{
		shape("hexagon-horizontal", shapeStyle(mxConstants.SHAPE_HEXAGON));
	}

	@Test
	public void hexagonVertical()
	{
		shape("hexagon-vertical", shapeStyle(mxConstants.SHAPE_HEXAGON, mxConstants.STYLE_DIRECTION, mxConstants.DIRECTION_NORTH));
	}

	@Test
	public void cloud()
	{
		shape("cloud", shapeStyle(mxConstants.SHAPE_CLOUD));
	}

	@Test
	public void actor()
	{
		shape("actor", shapeStyle(mxConstants.SHAPE_ACTOR));
	}

	@Test
	public void cylinder()
	{
		shape("cylinder", shapeStyle(mxConstants.SHAPE_CYLINDER));
	}

	@Test
	public void lineHorizontal()
	{
		shape("line-horizontal", shapeStyle(mxConstants.SHAPE_LINE));
	}

	@Test
	public void lineVertical()
	{
		shape("line-vertical", shapeStyle(mxConstants.SHAPE_LINE, mxConstants.STYLE_DIRECTION, mxConstants.DIRECTION_NORTH));
	}

	// ---- style effects shared by all shapes --------------------------------

	@Test
	public void oddDimensionsExposeIntegerDivision()
	{
		golden("odd-dimensions", c -> {
			c.drawShape(3, 5, 101, 61, shapeStyle(mxConstants.SHAPE_ELLIPSE));
			c.drawShape(3, 5, 101, 61, shapeStyle(mxConstants.SHAPE_RHOMBUS));
			c.drawShape(3, 5, 101, 61, shapeStyle(mxConstants.SHAPE_CYLINDER));
		});
	}

	@Test
	public void gradientFill()
	{
		shape("gradient-fill", shapeStyle(mxConstants.SHAPE_ELLIPSE,
				mxConstants.STYLE_GRADIENTCOLOR, "#FFFFFF",
				mxConstants.STYLE_GRADIENT_DIRECTION, mxConstants.DIRECTION_EAST));
	}

	@Test
	public void gradientIsDefinedOnceAndReused()
	{
		golden("gradient-reused", c -> {
			Map<String, Object> s = shapeStyle("", mxConstants.STYLE_GRADIENTCOLOR, "#FFFFFF");
			c.drawShape(10, 10, 50, 50, s);
			c.drawShape(80, 10, 50, 50, s);
		});
	}

	@Test
	public void gradientIdsAreDeterministicAcrossCanvases()
	{
		Map<String, Object> s = shapeStyle("", mxConstants.STYLE_GRADIENTCOLOR, "#AABBCC");
		String first = SvgGolden.normalize(draw(c -> c.drawShape(0, 0, 10, 10, s)));
		String second = SvgGolden.normalize(draw(c -> c.drawShape(0, 0, 10, 10, s)));
		assertEquals(first, second);
	}

	@Test
	public void shadowIsDrawnBeforeTheShape()
	{
		shape("shadow", shapeStyle(mxConstants.SHAPE_RHOMBUS, mxConstants.STYLE_SHADOW, "1"));
	}

	@Test
	public void shadowIsSkippedWhenThereIsNoFill()
	{
		shape("shadow-without-fill", style(mxConstants.STYLE_SHADOW, "1", mxConstants.STYLE_STROKECOLOR, "#000000"));
	}

	@Test
	public void shadowFollowsRotationAndOpacity()
	{
		shape("shadow-rotation-opacity", shapeStyle("", mxConstants.STYLE_SHADOW, "1",
				mxConstants.STYLE_ROTATION, "30", mxConstants.STYLE_OPACITY, "50"));
	}

	@Test
	public void rotation()
	{
		shape("rotation", shapeStyle(mxConstants.SHAPE_TRIANGLE, mxConstants.STYLE_ROTATION, "45"));
	}

	@Test
	public void opacity()
	{
		shape("opacity", shapeStyle("", mxConstants.STYLE_OPACITY, "50",
				mxConstants.STYLE_FILL_OPACITY, "80", mxConstants.STYLE_STROKE_OPACITY, "40"));
	}

	@Test
	public void dashedWithDefaultPattern()
	{
		shape("dashed-default", shapeStyle("", mxConstants.STYLE_DASHED, "1"));
	}

	@Test
	public void dashedWithCustomPattern()
	{
		shape("dashed-custom", shapeStyle("", mxConstants.STYLE_DASHED, "1", mxConstants.STYLE_DASH_PATTERN, "8, 2"));
	}

	@Test
	public void scaleMultipliesStrokeWidthOnly()
	{
		golden("scale", c -> {
			c.setScale(2);
			c.drawShape(10, 20, 100, 60, shapeStyle(mxConstants.SHAPE_DOUBLE_ELLIPSE, mxConstants.STYLE_STROKEWIDTH, "3"));
		});
	}

	// ---- images and labels (non-embedded: no resource access) ---------------

	@Test
	public void imageShapeWithFlip()
	{
		shape("image-flip", style(mxConstants.STYLE_SHAPE, mxConstants.SHAPE_IMAGE,
				mxConstants.STYLE_IMAGE, "icon.png",
				mxConstants.STYLE_IMAGE_FLIPH, "1", mxConstants.STYLE_IMAGE_FLIPV, "1"));
	}

	@Test
	public void imageShapeWithoutImageFailsWithNullPointerException()
	{
		// Existing defect, recorded on purpose: elem stays null and is dereferenced.
		// A refactoring must not silently change this; fixing it is a separate, deliberate step.
		Map<String, Object> s = style(mxConstants.STYLE_SHAPE, mxConstants.SHAPE_IMAGE);
		assertThrows(NullPointerException.class, () -> draw(c -> c.drawShape(0, 0, 10, 10, s)));
	}

	@Test
	public void labelWithImageLeftMiddle()
	{
		shape("label-image-left-middle", shapeStyle(mxConstants.SHAPE_LABEL, mxConstants.STYLE_IMAGE, "icon.png",
				mxConstants.STYLE_IMAGE_WIDTH, "16", mxConstants.STYLE_IMAGE_HEIGHT, "16"));
	}

	@Test
	public void labelWithImageCenterTop()
	{
		shape("label-image-center-top", shapeStyle(mxConstants.SHAPE_LABEL, mxConstants.STYLE_IMAGE, "icon.png",
				mxConstants.STYLE_IMAGE_ALIGN, mxConstants.ALIGN_CENTER,
				mxConstants.STYLE_IMAGE_VERTICAL_ALIGN, mxConstants.ALIGN_TOP));
	}

	@Test
	public void labelWithImageRightBottomAndOpacity()
	{
		shape("label-image-right-bottom", shapeStyle(mxConstants.SHAPE_LABEL, mxConstants.STYLE_IMAGE, "icon.png",
				mxConstants.STYLE_IMAGE_ALIGN, mxConstants.ALIGN_RIGHT,
				mxConstants.STYLE_IMAGE_VERTICAL_ALIGN, mxConstants.ALIGN_BOTTOM,
				mxConstants.STYLE_OPACITY, "60", mxConstants.STYLE_FILL_OPACITY, "50"));
	}

	@Test
	public void labelWithGlassEffectAndRoundedCorners()
	{
		shape("label-glass", shapeStyle(mxConstants.SHAPE_LABEL, mxConstants.STYLE_GLASS, "1",
				mxConstants.STYLE_ROUNDED, "1"));
	}

	// ---- edges --------------------------------------------------------------

	private static List<mxPoint> polyline()
	{
		return Arrays.asList(new mxPoint(10, 10), new mxPoint(80, 10), new mxPoint(80, 70));
	}

	@Test
	public void plainEdge()
	{
		golden("edge-plain", c -> c.drawLine(polyline(), style(mxConstants.STYLE_STROKECOLOR, "#000000")));
	}

	@Test
	public void edgeWithMarkers()
	{
		golden("edge-markers", c -> c.drawLine(polyline(), style(
				mxConstants.STYLE_STROKECOLOR, "#000000",
				mxConstants.STYLE_STARTARROW, mxConstants.ARROW_DIAMOND,
				mxConstants.STYLE_ENDARROW, mxConstants.ARROW_CLASSIC)));
	}

	@Test
	public void roundedDashedEdge()
	{
		golden("edge-rounded-dashed", c -> c.drawLine(polyline(), style(
				mxConstants.STYLE_STROKECOLOR, "#CC0000", mxConstants.STYLE_ROUNDED, "1",
				mxConstants.STYLE_DASHED, "1", mxConstants.STYLE_STROKEWIDTH, "2")));
	}
}
