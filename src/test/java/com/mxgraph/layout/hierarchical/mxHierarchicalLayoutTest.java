package com.mxgraph.layout.hierarchical;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.mxgraph.model.mxGeometry;
import com.mxgraph.view.mxGraph;

class mxHierarchicalLayoutTest
{
	@Test
	void posicionaFilhosAbaixoDoPaiSemSobreposicao()
	{
		mxGraph graph = new mxGraph();
		Object parent = graph.getDefaultParent();
		Object raiz = graph.insertVertex(parent, "r", "R", 0, 0, 80, 30);
		Object f1 = graph.insertVertex(parent, "f1", "F1", 0, 0, 80, 30);
		Object f2 = graph.insertVertex(parent, "f2", "F2", 0, 0, 80, 30);
		graph.insertEdge(parent, null, null, raiz, f1);
		graph.insertEdge(parent, null, null, raiz, f2);

		new mxHierarchicalLayout(graph).execute(parent);

		mxGeometry r = graph.getModel().getGeometry(raiz);
		mxGeometry g1 = graph.getModel().getGeometry(f1);
		mxGeometry g2 = graph.getModel().getGeometry(f2);
		assertTrue(g1.getY() > r.getY());
		assertEquals(g1.getY(), g2.getY());
		assertTrue(Math.abs(g1.getX() - g2.getX()) >= 80);
	}
}
