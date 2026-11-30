package com.mxgraph.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class mxGeometryPrimitivesTest
{
	@Test
	void addUneDoisRetangulos()
	{
		mxRectangle r = new mxRectangle(0, 0, 10, 10);
		r.add(new mxRectangle(20, 5, 10, 20));

		assertEquals(new mxRectangle(0, 0, 30, 25), r);
	}

	@Test
	void containsIncluiBordas()
	{
		mxRectangle r = new mxRectangle(10, 10, 20, 20);

		assertTrue(r.contains(10, 10));
		assertTrue(r.contains(30, 30));
		assertFalse(r.contains(31, 15));
	}

	@Test
	void growExpandeParaTodosOsLados()
	{
		mxRectangle r = new mxRectangle(10, 10, 20, 20);
		r.grow(5);

		assertEquals(new mxRectangle(5, 5, 30, 30), r);
	}

	@Test
	void centroDoRetangulo()
	{
		mxRectangle r = new mxRectangle(10, 20, 40, 60);

		assertEquals(30, r.getCenterX());
		assertEquals(50, r.getCenterY());
	}

	@Test
	void cloneDeRetanguloEIndependente()
	{
		mxRectangle r = new mxRectangle(1, 2, 3, 4);
		mxRectangle c = (mxRectangle) r.clone();
		c.setWidth(99);

		assertEquals(3, r.getWidth());
	}

	@Test
	void pontoEqualsECloneIndependente()
	{
		mxPoint p = new mxPoint(3, 4);
		mxPoint c = (mxPoint) p.clone();

		assertEquals(p, c);
		c.setX(10);
		assertEquals(3, p.getX());
		assertNotEquals(p, c);
	}
}
