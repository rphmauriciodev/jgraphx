package com.mxgraph.view;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxPoint;

/**
 * Testes de caracterização de {@link mxEdgeStyle#OrthConnector}.
 * 
 * Os valores esperados foram obtidos executando o código ANTES da
 * decomposição de {@code apply} (CCN 75). Eles fixam o que o conector faz hoje,
 * sem julgar se o traçado é o ideal (alguns têm pontos colineares).
 */
class mxEdgeStyleOrthConnectorTest
{
	private static final double DELTA = 0.001;

	private mxGraph graph;
	private Object parent;

	@BeforeEach
	void setUp()
	{
		graph = new mxGraph();
		parent = graph.getDefaultParent();
	}

	private static double[] g(double x, double y, double w, double h)
	{
		return new double[] { x, y, w, h };
	}

	/** Cria A -> B com estilo orthogonalEdgeStyle e devolve os pontos absolutos da aresta. */
	private double[] rota(double scale, double[] a, double[] b, String estiloA,
			String estiloB, String estiloAresta)
	{
		graph.getView().setScale(scale);
		Object v1 = graph.insertVertex(parent, "a", "A", a[0], a[1], a[2], a[3], estiloA);
		Object v2 = graph.insertVertex(parent, "b", "B", b[0], b[1], b[2], b[3], estiloB);
		Object e = graph.insertEdge(parent, "e", "", v1, v2, mxConstants.STYLE_EDGE
				+ "=" + mxConstants.EDGESTYLE_ORTHOGONAL + ";" + estiloAresta);
		graph.getView().revalidate();

		return achata(graph.getView().getState(e).getAbsolutePoints());
	}

	private static double[] achata(List<mxPoint> pontos)
	{
		double[] out = new double[pontos.size() * 2];

		for (int i = 0; i < pontos.size(); i++)
		{
			out[2 * i] = pontos.get(i).getX();
			out[2 * i + 1] = pontos.get(i).getY();
		}

		return out;
	}

	// ---- Rotas entre dois vértices (as quatro quadrantes, alinhados, restrições) ----

	@Test
	void rotaDireitaAbaixo()
	{
		double[] esperado = { 80.0, 20.0, 340.0, 20.0, 340.0, 70.0, 340.0, 100.0 };

		assertArrayEquals(esperado, rota(1.0, g(0, 0, 80, 40),
				g(300, 100, 80, 40), "", "", ""), DELTA);
	}

	@Test
	void rotaDireitaAcima()
	{
		double[] esperado = { 80.0, 220.0, 340.0, 220.0, 340.0, 120.0, 340.0, 40.0 };

		assertArrayEquals(esperado, rota(1.0, g(0, 200, 80, 40),
				g(300, 0, 80, 40), "", "", ""), DELTA);
	}

	@Test
	void rotaEsquerdaAbaixo()
	{
		double[] esperado = { 300.0, 20.0, 40.0, 20.0, 40.0, 120.0, 40.0, 200.0 };

		assertArrayEquals(esperado, rota(1.0, g(300, 0, 80, 40),
				g(0, 200, 80, 40), "", "", ""), DELTA);
	}

	@Test
	void rotaEsquerdaAcima()
	{
		double[] esperado = { 300.0, 220.0, 40.0, 220.0, 40.0, 120.0, 40.0, 40.0 };

		assertArrayEquals(esperado, rota(1.0, g(300, 200, 80, 40),
				g(0, 0, 80, 40), "", "", ""), DELTA);
	}

	@Test
	void rotaAlinhadosNaVertical()
	{
		double[] esperado = { 140.0, 40.0, 140.0, 120.0, 140.0, 200.0 };

		assertArrayEquals(esperado, rota(1.0, g(100, 0, 80, 40),
				g(100, 200, 80, 40), "", "", ""), DELTA);
	}

	@Test
	void rotaAlinhadosNaHorizontal()
	{
		double[] esperado = { 80.0, 120.0, 190.0, 120.0, 300.0, 120.0 };

		assertArrayEquals(esperado, rota(1.0, g(0, 100, 80, 40),
				g(300, 100, 80, 40), "", "", ""), DELTA);
	}

	@Test
	void rotaVerticesSobrepostos()
	{
		double[] esperado = { 40.0, 40.0, 40.0, 50.0, 90.0, 50.0, 90.0, 20.0, 100.0, 20.0, 100.0, 30.0 };

		assertArrayEquals(esperado, rota(1.0, g(0, 0, 80, 40),
				g(60, 30, 80, 40), "", "", ""), DELTA);
	}

	@Test
	void rotaVerticesComFolgaMenorQueOBuffer()
	{
		double[] esperado = { 40.0, 40.0, 40.0, 50.0, 90.0, 50.0, 90.0, 40.0, 140.0, 40.0, 140.0, 50.0 };

		assertArrayEquals(esperado, rota(1.0, g(0, 0, 80, 40),
				g(100, 50, 80, 40), "", "", ""), DELTA);
	}

	@Test
	void rotaRestricaoNorteNaOrigemSulNoDestino()
	{
		double[] esperado = { 40.0, 200.0, 40.0, 120.0, 340.0, 120.0, 340.0, 40.0 };

		assertArrayEquals(esperado, rota(1.0, g(0, 200, 80, 40),
				g(300, 0, 80, 40), "portConstraint=north;", "portConstraint=south;", ""), DELTA);
	}

	@Test
	void rotaRestricaoSulNaOrigemOesteNoDestino()
	{
		double[] esperado = { 40.0, 40.0, 40.0, 320.0, 190.0, 320.0, 300.0, 320.0 };

		assertArrayEquals(esperado, rota(1.0, g(0, 0, 80, 40),
				g(300, 300, 80, 40), "portConstraint=south;", "portConstraint=west;", ""), DELTA);
	}

	@Test
	void rotaRestricaoOesteOuLesteNosDois()
	{
		double[] esperado = { 80.0, 20.0, 140.0, 20.0, 140.0, 220.0, 200.0, 220.0 };

		assertArrayEquals(esperado, rota(1.0, g(0, 0, 80, 40),
				g(200, 200, 80, 40), "portConstraint=west|east;", "portConstraint=west|east;", ""), DELTA);
	}

	@Test
	void rotaPontosDeConexaoFixos()
	{
		double[] esperado = { 80.0, 20.0, 240.0, 20.0, 240.0, 120.0, 240.0, 200.0 };

		assertArrayEquals(esperado, rota(1.0, g(0, 0, 80, 40),
				g(200, 200, 80, 40), "", "", "exitX=1;exitY=0.5;entryX=0.5;entryY=0;"), DELTA);
	}

	@Test
	void rotaEscalaDois()
	{
		double[] esperado = { 160.0, 40.0, 680.0, 40.0, 680.0, 140.0, 680.0, 200.0 };

		assertArrayEquals(esperado, rota(2.0, g(0, 0, 80, 40),
				g(300, 100, 80, 40), "", "", ""), DELTA);
	}

	// ---- Casos em que o conector delega ou não produz pontos ----

	@Test
	void semDestinoNaoAcrescentaPontos()
	{
		Object v1 = graph.insertVertex(parent, "a", "A", 0, 0, 80, 40);
		Object v2 = graph.insertVertex(parent, "b", "B", 300, 100, 80, 40);
		Object e = graph.insertEdge(parent, "e", "", v1, v2);
		graph.getView().revalidate();

		List<mxPoint> resultado = new ArrayList<mxPoint>();
		mxEdgeStyle.OrthConnector.apply(graph.getView().getState(e),
				graph.getView().getState(v1), null, null, resultado);

		assertTrue(resultado.isEmpty());
	}

	@Test
	void comPontosDeControleDelegaParaSegmentConnector()
	{
		Object v1 = graph.insertVertex(parent, "a", "A", 0, 0, 80, 40);
		Object v2 = graph.insertVertex(parent, "b", "B", 300, 100, 80, 40);
		Object e = graph.insertEdge(parent, "e", "", v1, v2);
		graph.getView().revalidate();

		mxCellState estado = graph.getView().getState(e);
		mxCellState origem = graph.getView().getState(v1);
		mxCellState destino = graph.getView().getState(v2);
		List<mxPoint> pontos = Arrays.asList(new mxPoint(150, 20));

		List<mxPoint> viaOrth = new ArrayList<mxPoint>();
		List<mxPoint> viaSegmento = new ArrayList<mxPoint>();
		mxEdgeStyle.OrthConnector.apply(estado, origem, destino, pontos, viaOrth);
		mxEdgeStyle.SegmentConnector.apply(estado, origem, destino, pontos, viaSegmento);

		assertFalse(viaSegmento.isEmpty());
		assertArrayEquals(achata(viaSegmento), achata(viaOrth), DELTA);
	}

	@Test
	void comArestaComoTerminalDelegaParaSegmentConnector()
	{
		Object v1 = graph.insertVertex(parent, "a", "A", 0, 0, 80, 40);
		Object v2 = graph.insertVertex(parent, "b", "B", 300, 100, 80, 40);
		Object v3 = graph.insertVertex(parent, "c", "C", 150, 300, 80, 40);
		Object e1 = graph.insertEdge(parent, "e1", "", v1, v2);
		Object e2 = graph.insertEdge(parent, "e2", "", e1, v3);
		graph.getView().revalidate();

		mxCellState estado = graph.getView().getState(e2);
		mxCellState origem = graph.getView().getState(e1);
		mxCellState destino = graph.getView().getState(v3);

		List<mxPoint> viaOrth = new ArrayList<mxPoint>();
		List<mxPoint> viaSegmento = new ArrayList<mxPoint>();
		mxEdgeStyle.OrthConnector.apply(estado, origem, destino, null, viaOrth);
		mxEdgeStyle.SegmentConnector.apply(estado, origem, destino, null, viaSegmento);

		assertFalse(viaSegmento.isEmpty());
		assertArrayEquals(achata(viaSegmento), achata(viaOrth), DELTA);
	}
}