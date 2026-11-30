package com.mxgraph.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class mxStyleUtilsTest
{
	@Test
	void setStyleAdicionaChaveNova()
	{
		assertEquals("rounded=1;fillColor=red",
				mxStyleUtils.setStyle("rounded=1", "fillColor", "red"));
	}

	@Test
	void setStyleEmEstiloVazioCriaPar()
	{
		assertEquals("fillColor=red",
				mxStyleUtils.setStyle(null, "fillColor", "red"));
	}

	@Test
	void setStyleSubstituiValorExistente()
	{
		assertEquals("rounded=1;fillColor=blue",
				mxStyleUtils.setStyle("rounded=1;fillColor=red", "fillColor", "blue"));
	}

	@Test
	void setStyleComValorNuloRemoveChave()
	{
		// caracterização: comportamento atual, possivelmente bug (";" sobrando)
		assertEquals("rounded=1;",
				mxStyleUtils.setStyle("rounded=1;fillColor=red", "fillColor", null));
	}

	@Test
	void addStylenameNaoDuplica()
	{
		assertEquals("a;b", mxStyleUtils.addStylename("a", "b"));
		assertEquals("a;b", mxStyleUtils.addStylename("a;b", "b"));
	}

	@Test
	void removeStylenameRemoveSoONome()
	{
		assertEquals("a;c", mxStyleUtils.removeStylename("a;b;c", "b"));
	}

	@Test
	void removeAllStylenamesMantemSoPares()
	{
		assertEquals("x=1;y=2",
				mxStyleUtils.removeAllStylenames("a;x=1;b;y=2"));
	}

	@Test
	void getStylenameDevolvePrimeiroNome()
	{
		assertEquals("rounded", mxStyleUtils.getStylename("rounded;fillColor=red"));
		assertEquals("", mxStyleUtils.getStylename("fillColor=red"));
	}
}
