package com.mxgraph.io;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxUtils;
import com.mxgraph.util.mxXmlUtils;
import com.mxgraph.view.mxEdgeStyle;
import com.mxgraph.view.mxGraph;

class mxCodecTest
{
	static final AtomicInteger CARGAS_NAO_PERMITIDA = new AtomicInteger();

	static final AtomicInteger INSTANCIAS_NAO_PERMITIDA = new AtomicInteger();

	private static Object decodificar(String xml)
	{
		Document doc = mxXmlUtils.parseXml(xml);
		return new mxCodec(doc).decode(doc.getDocumentElement());
	}

	private static mxGraph criarGrafo()
	{
		mxGraph graph = new mxGraph();
		Object parent = graph.getDefaultParent();
		graph.getModel().beginUpdate();
		try
		{
			Object a = graph.insertVertex(parent, "a", "A", 20, 20, 80, 30,
					"rounded=1");
			Object b = graph.insertVertex(parent, "b", "B", 200, 150, 80, 30);
			graph.insertEdge(parent, "e", "liga", a, b);
		}
		finally
		{
			graph.getModel().endUpdate();
		}
		return graph;
	}

	private static mxGraphModel idaEVolta(mxGraphModel original)
	{
		String xml = mxXmlUtils.getXml(new mxCodec().encode(original));
		Document doc = mxXmlUtils.parseXml(xml);
		mxGraphModel copia = new mxGraphModel();
		new mxCodec(doc).decode(doc.getDocumentElement(), copia);
		return copia;
	}

	@Test
	void encodeGeraXmlComRaizMxGraphModel()
	{
		String xml = mxXmlUtils.getXml(
				new mxCodec().encode(criarGrafo().getModel()));

		assertTrue(xml.startsWith("<mxGraphModel>"), xml);
		assertTrue(xml.contains("id=\"a\""), xml);
		assertTrue(xml.contains("source=\"a\" target=\"b\""), xml);
	}

	@Test
	void idaEVoltaPreservaCelulas()
	{
		mxGraphModel copia = idaEVolta((mxGraphModel) criarGrafo().getModel());

		mxCell a = (mxCell) copia.getCell("a");
		mxCell e = (mxCell) copia.getCell("e");
		assertEquals("A", a.getValue());
		assertEquals("rounded=1", a.getStyle());
		assertTrue(a.isVertex());
		assertEquals(200, ((mxCell) copia.getCell("b")).getGeometry().getX());
		assertEquals("liga", e.getValue());
		assertTrue(e.isEdge());
	}

	@Test
	void idaEVoltaPreservaTerminaisDaAresta()
	{
		mxGraphModel copia = idaEVolta((mxGraphModel) criarGrafo().getModel());

		Object e = copia.getCell("e");
		assertSame(copia.getCell("a"), copia.getTerminal(e, true));
		assertSame(copia.getCell("b"), copia.getTerminal(e, false));
	}

	@Test
	void decodeNaoCarregaNemInstanciaClasseNaoPermitida()
	{
		String nome = "com.mxgraph.io.ClasseNaoPermitida";

		Object obj = decodificar("<" + nome + "/>");

		assertInstanceOf(Element.class, obj);
		assertNull(mxCodecRegistry.getClassForName(nome));
		assertNull(mxCodecRegistry.getCodec(nome));
		assertEquals(0, CARGAS_NAO_PERMITIDA.get());
		assertEquals(0, INSTANCIAS_NAO_PERMITIDA.get());
	}

	@Test
	void decodeResolveClassesDosPacotesPermitidos()
	{
		Object obj = decodificar("<mxPoint x=\"10\" y=\"20\"/>");

		assertEquals(new mxPoint(10, 20), obj);
		assertSame(mxEdgeStyle.ElbowConnector,
				mxUtils.eval("mxEdgeStyle.ElbowConnector"));
	}

	@Test
	void addAllowedClassLiberaClasseForaDosPacotes()
	{
		String nome = "com.mxgraph.io.ClasseLiberadaExplicitamente";
		assertNull(mxCodecRegistry.getClassForName(nome));

		mxCodecRegistry.addAllowedClass(nome);

		assertInstanceOf(ClasseLiberadaExplicitamente.class,
				decodificar("<" + nome + "/>"));
	}
}

/**
 * Fora dos pacotes permitidos do codec. Conta carga e instanciação para provar
 * que um nome vindo do XML não executa código dessa classe.
 */
class ClasseNaoPermitida
{
	static
	{
		mxCodecTest.CARGAS_NAO_PERMITIDA.incrementAndGet();
	}

	ClasseNaoPermitida()
	{
		mxCodecTest.INSTANCIAS_NAO_PERMITIDA.incrementAndGet();
	}
}

class ClasseLiberadaExplicitamente
{
}
