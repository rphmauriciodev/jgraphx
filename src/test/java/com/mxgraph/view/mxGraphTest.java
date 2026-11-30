package com.mxgraph.view;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxIGraphModel;

class mxGraphTest
{
	private mxGraph graph;
	private mxIGraphModel model;
	private Object parent, a, b, edge;

	@BeforeEach
	void setUp()
	{
		graph = new mxGraph();
		model = graph.getModel();
		parent = graph.getDefaultParent();
		model.beginUpdate();
		try
		{
			a = graph.insertVertex(parent, "a", "A", 20, 20, 80, 30);
			b = graph.insertVertex(parent, "b", "B", 200, 150, 80, 30);
			edge = graph.insertEdge(parent, "e", "", a, b);
		}
		finally
		{
			model.endUpdate();
		}
	}

	@Test
	void insereVerticesEArestaNoParentPadrao()
	{
		assertEquals(2, graph.getChildVertices(parent).length);
		assertEquals(1, graph.getChildEdges(parent).length);
		assertTrue(model.isVertex(a));
		assertTrue(model.isEdge(edge));
	}

	@Test
	void arestaLigaOrigemADestino()
	{
		assertSame(a, model.getTerminal(edge, true));
		assertSame(b, model.getTerminal(edge, false));
		assertArrayEquals(new Object[] { edge }, graph.getOutgoingEdges(a));
		assertEquals(0, graph.getOutgoingEdges(b).length);
	}

	@Test
	void verticeGuardaValorEGeometria()
	{
		assertEquals("A", model.getValue(a));
		mxGeometry geo = model.getGeometry(a);
		assertEquals(20, geo.getX());
		assertEquals(20, geo.getY());
		assertEquals(80, geo.getWidth());
		assertEquals(30, geo.getHeight());
	}

	@Test
	void celulasSaoLocalizaveisPeloId()
	{
		assertSame(a, ((com.mxgraph.model.mxGraphModel) model).getCell("a"));
		assertSame(edge, ((com.mxgraph.model.mxGraphModel) model).getCell("e"));
	}

	@Test
	void removerVerticeRemoveArestaConectada()
	{
		graph.removeCells(new Object[] { a });

		assertEquals(1, graph.getChildVertices(parent).length);
		assertEquals(0, graph.getChildEdges(parent).length);
	}

	@Test
	void agruparMoveCelulasParaDentroDoGrupo()
	{
		Object group = graph.groupCells(null, 0, new Object[] { a, b });

		assertSame(group, model.getParent(a));
		assertSame(group, model.getParent(b));
		assertTrue(model.isAncestor(parent, group));
	}

	@Test
	void setCellStylesAlteraEstiloDaCelula()
	{
		graph.setCellStyles("fillColor", "red", new Object[] { a });

		assertEquals("fillColor=red", model.getStyle(a));
	}
}
