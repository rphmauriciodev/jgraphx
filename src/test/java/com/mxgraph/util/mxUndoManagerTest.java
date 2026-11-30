package com.mxgraph.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mxgraph.view.mxGraph;

class mxUndoManagerTest
{
	private mxGraph graph;
	private mxUndoManager undo;

	@BeforeEach
	void setUp()
	{
		graph = new mxGraph();
		undo = new mxUndoManager();
		graph.getModel().addListener(mxEvent.UNDO,
				(sender, evt) -> undo.undoableEditHappened(
						(mxUndoableEdit) evt.getProperty("edit")));
	}

	private int vertices()
	{
		return graph.getChildVertices(graph.getDefaultParent()).length;
	}

	@Test
	void comecaVazio()
	{
		assertTrue(undo.isEmpty());
		assertFalse(undo.canUndo());
		assertFalse(undo.canRedo());
	}

	@Test
	void desfazERefazInsercao()
	{
		graph.insertVertex(graph.getDefaultParent(), null, "A", 0, 0, 10, 10);
		assertEquals(1, vertices());
		assertTrue(undo.canUndo());

		undo.undo();
		assertEquals(0, vertices());
		assertTrue(undo.canRedo());

		undo.redo();
		assertEquals(1, vertices());
	}

	@Test
	void transacaoDesfazComoUmaUnicaEdicao()
	{
		Object parent = graph.getDefaultParent();
		graph.getModel().beginUpdate();
		try
		{
			graph.insertVertex(parent, null, "A", 0, 0, 10, 10);
			graph.insertVertex(parent, null, "B", 50, 0, 10, 10);
		}
		finally
		{
			graph.getModel().endUpdate();
		}

		undo.undo();
		assertEquals(0, vertices());
		assertFalse(undo.canUndo());
	}

	@Test
	void novaEdicaoDescartaRedo()
	{
		Object parent = graph.getDefaultParent();
		graph.insertVertex(parent, null, "A", 0, 0, 10, 10);
		undo.undo();
		graph.insertVertex(parent, null, "B", 0, 0, 10, 10);

		assertFalse(undo.canRedo());
	}
}
