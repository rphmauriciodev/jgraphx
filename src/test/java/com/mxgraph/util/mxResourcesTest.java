package com.mxgraph.util;

import java.util.Locale;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class mxResourcesTest
{
	@ParameterizedTest
	@ValueSource(strings = { "expanded.gif", "collapsed.gif", "rotate.gif",
			"warning.gif" })
	void iconesDoSwingEstaoNoClasspath(String icone)
	{
		assertNotNull(getClass().getResource("/com/mxgraph/swing/images/" + icone));
	}

	@Test
	void bundleDeTextosCarregaEmPortugues()
	{
		ResourceBundle bundle = ResourceBundle.getBundle(
				"com.mxgraph.resources.graph", Locale.forLanguageTag("pt"));

		assertEquals("pt", bundle.getLocale().getLanguage());
		assertFalse(bundle.getString("alreadyConnected").isEmpty());
	}

	@Test
	void mxResourcesResolveChaveDoBundlePadrao()
	{
		mxResources.add("com.mxgraph.resources.graph", Locale.ROOT);

		assertEquals("Nodes already connected", mxResources.get("alreadyConnected"));
	}
}
