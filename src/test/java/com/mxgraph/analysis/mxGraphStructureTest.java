package com.mxgraph.analysis;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mxgraph.view.mxGraph;

class mxGraphStructureTest
{
	private mxGraph graph;
	private Object parent;
	private mxAnalysisGraph aGraph;

	@BeforeEach
	void setUp()
	{
		graph = new mxGraph();
		parent = graph.getDefaultParent();
		Map<String, Object> props = new HashMap<String, Object>();
		mxGraphProperties.setDirected(props, true);
		aGraph = new mxAnalysisGraph();
		aGraph.setGraph(graph);
		aGraph.setProperties(props);
	}

	private Object v(String id)
	{
		return graph.insertVertex(parent, id, id, 0, 0, 10, 10);
	}

	@Test
	void cadeiaEConexaEAciclica()
	{
		Object a = v("a"), b = v("b"), c = v("c");
		graph.insertEdge(parent, null, null, a, b);
		graph.insertEdge(parent, null, null, b, c);

		assertTrue(mxGraphStructure.isConnected(aGraph));
		assertFalse(mxGraphStructure.isCyclicDirected(aGraph));
		// areConnected testa adjacência direta, não alcançabilidade
		assertTrue(mxGraphStructure.areConnected(aGraph, a, b));
		assertFalse(mxGraphStructure.areConnected(aGraph, a, c));
	}

	@Test
	void verticeIsoladoTornaDesconexo()
	{
		Object a = v("a"), b = v("b");
		v("c");
		graph.insertEdge(parent, null, null, a, b);

		assertFalse(mxGraphStructure.isConnected(aGraph));
		assertEquals(2, mxGraphStructure.getGraphComponents(aGraph).length);
	}

	@Test
	void arestaDeVoltaCriaCiclo()
	{
		Object a = v("a"), b = v("b");
		graph.insertEdge(parent, null, null, a, b);
		graph.insertEdge(parent, null, null, b, a);

		assertTrue(mxGraphStructure.isCyclicDirected(aGraph));
	}

	@Test
	void grausDeEntradaESaida()
	{
		Object a = v("a"), b = v("b"), c = v("c");
		graph.insertEdge(parent, null, null, a, b);
		graph.insertEdge(parent, null, null, a, c);

		assertEquals(2, mxGraphStructure.outdegree(aGraph, a));
		assertEquals(0, mxGraphStructure.indegree(aGraph, a));
		assertEquals(1, mxGraphStructure.indegree(aGraph, b));
	}

	@Test
	void grafoVazioLancaExcecaoEmIsConnected()
	{
		assertThrows(IllegalArgumentException.class,
				() -> mxGraphStructure.isConnected(aGraph));
	}
}
