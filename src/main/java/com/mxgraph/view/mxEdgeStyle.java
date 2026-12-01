/**
 * Copyright (c) 2007, Gaudenz Alder
 */
package com.mxgraph.view;

import java.util.List;

import com.mxgraph.model.mxGeometry;
import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxUtils;

/**
 * Provides various edge styles to be used as the values for
 * mxConstants.STYLE_EDGE in a cell style. Alternatevly, the mxConstants.
 * EDGESTYLE_* constants can be used to reference an edge style via the
 * mxStyleRegistry.
 */
public class mxEdgeStyle
{

	/**
	 * Defines the requirements for an edge style function.
	 */
	public interface mxEdgeStyleFunction
	{

		/**
		 * Implements an edge style function. At the time the function is called, the result
		 * array contains a placeholder (null) for the first absolute point,
		 * that is, the point where the edge and source terminal are connected.
		 * The implementation of the style then adds all intermediate waypoints
		 * except for the last point, that is, the connection point between the
		 * edge and the target terminal. The first ant the last point in the
		 * result array are then replaced with mxPoints that take into account
		 * the terminal's perimeter and next point on the edge.
		 * 
		 * @param state Cell state that represents the edge to be updated.
		 * @param source Cell state that represents the source terminal.
		 * @param target Cell state that represents the target terminal.
		 * @param points List of relative control points.
		 * @param result Array of points that represent the actual points of the
		 * edge.
		 */
		void apply(mxCellState state, mxCellState source, mxCellState target,
				List<mxPoint> points, List<mxPoint> result);

	}

	/**
	 * Provides an entity relation style for edges (as used in database
	 * schema diagrams).
	 */
	public static mxEdgeStyleFunction EntityRelation = new mxEdgeStyleFunction()
	{

		/* (non-Javadoc)
		 * @see com.mxgraph.view.mxEdgeStyle.mxEdgeStyleFunction#apply(com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, java.util.List, java.util.List)
		 */
		public void apply(mxCellState state, mxCellState source,
				mxCellState target, List<mxPoint> points, List<mxPoint> result)
		{
			mxGraphView view = state.getView();
			mxIGraphModel model = view.getGraph().getModel();
			double segment = mxUtils.getDouble(state.getStyle(),
					mxConstants.STYLE_SEGMENT, mxConstants.ENTITY_SEGMENT)
					* state.view.getScale();

			mxPoint p0 = state.getAbsolutePoint(0);
			mxPoint pe = state
					.getAbsolutePoint(state.getAbsolutePointCount() - 1);

			boolean isSourceLeft = false;

			if (p0 != null)
			{
				source = new mxCellState();
				source.setX(p0.getX());
				source.setY(p0.getY());
			}
			else if (source != null)
			{
				int constraint = mxUtils.getPortConstraints(source, state, true, mxConstants.DIRECTION_MASK_NONE);
				
				if (constraint != mxConstants.DIRECTION_MASK_NONE)
				{
					isSourceLeft = constraint == mxConstants.DIRECTION_MASK_WEST;
				}
				else
				{
					mxGeometry sourceGeometry = model.getGeometry(source.cell);
	
					if (sourceGeometry.isRelative())
					{
						isSourceLeft = sourceGeometry.getX() <= 0.5;
					}
					else if (target != null)
					{
						isSourceLeft = target.getX() + target.getWidth() < source
								.getX();
					}
				}
			}

			boolean isTargetLeft = true;

			if (pe != null)
			{
				target = new mxCellState();
				target.setX(pe.getX());
				target.setY(pe.getY());
			}
			else if (target != null)
			{
				int constraint = mxUtils.getPortConstraints(target, state, false, mxConstants.DIRECTION_MASK_NONE);
				
				if (constraint != mxConstants.DIRECTION_MASK_NONE)
				{
					isTargetLeft = constraint == mxConstants.DIRECTION_MASK_WEST;
				}
				else
				{
					mxGeometry targetGeometry = model.getGeometry(target.cell);
	
					if (targetGeometry.isRelative())
					{
						isTargetLeft = targetGeometry.getX() <= 0.5;
					}
					else if (source != null)
					{
						isTargetLeft = source.getX() + source.getWidth() < target
								.getX();
					}
				}
			}

			if (source != null && target != null)
			{
				double x0 = (isSourceLeft) ? source.getX() : source.getX()
						+ source.getWidth();
				double y0 = view.getRoutingCenterY(source);

				double xe = (isTargetLeft) ? target.getX() : target.getX()
						+ target.getWidth();
				double ye = view.getRoutingCenterY(target);

				double seg = segment;

				double dx = (isSourceLeft) ? -seg : seg;
				mxPoint dep = new mxPoint(x0 + dx, y0);
				result.add(dep);

				dx = (isTargetLeft) ? -seg : seg;
				mxPoint arr = new mxPoint(xe + dx, ye);

				// Adds intermediate points if both go out on same side
				if (isSourceLeft == isTargetLeft)
				{
					double x = (isSourceLeft) ? Math.min(x0, xe) - segment
							: Math.max(x0, xe) + segment;
					result.add(new mxPoint(x, y0));
					result.add(new mxPoint(x, ye));
				}
				else if ((dep.getX() < arr.getX()) == isSourceLeft)
				{
					double midY = y0 + (ye - y0) / 2;
					result.add(new mxPoint(dep.getX(), midY));
					result.add(new mxPoint(arr.getX(), midY));
				}

				result.add(arr);
			}
		}
	};

	/**
	 * Provides a self-reference, aka. loop.
	 */
	public static mxEdgeStyleFunction Loop = new mxEdgeStyleFunction()
	{

		/* (non-Javadoc)
		 * @see com.mxgraph.view.mxEdgeStyle.mxEdgeStyleFunction#apply(com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, java.util.List, java.util.List)
		 */
		public void apply(mxCellState state, mxCellState source,
				mxCellState target, List<mxPoint> points, List<mxPoint> result)
		{
			if (source != null)
			{
				mxGraphView view = state.getView();
				mxGraph graph = view.getGraph();
				mxPoint pt = (points != null && points.size() > 0) ? points
						.get(0) : null;

				if (pt != null)
				{
					pt = view.transformControlPoint(state, pt);

					if (source.contains(pt.getX(), pt.getY()))
					{
						pt = null;
					}
				}

				double x = 0;
				double dx = 0;
				double y = 0;
				double dy = 0;

				double seg = mxUtils.getDouble(state.getStyle(),
						mxConstants.STYLE_SEGMENT, graph.getGridSize())
						* view.getScale();
				String dir = mxUtils
						.getString(state.getStyle(),
								mxConstants.STYLE_DIRECTION,
								mxConstants.DIRECTION_WEST);

				if (dir.equals(mxConstants.DIRECTION_NORTH)
						|| dir.equals(mxConstants.DIRECTION_SOUTH))
				{
					x = view.getRoutingCenterX(source);
					dx = seg;
				}
				else
				{
					y = view.getRoutingCenterY(source);
					dy = seg;
				}

				if (pt == null || pt.getX() < source.getX()
						|| pt.getX() > source.getX() + source.getWidth())
				{
					if (pt != null)
					{
						x = pt.getX();
						dy = Math.max(Math.abs(y - pt.getY()), dy);
					}
					else
					{
						if (dir.equals(mxConstants.DIRECTION_NORTH))
						{
							y = source.getY() - 2 * dx;
						}
						else if (dir.equals(mxConstants.DIRECTION_SOUTH))
						{
							y = source.getY() + source.getHeight() + 2 * dx;
						}
						else if (dir.equals(mxConstants.DIRECTION_EAST))
						{
							x = source.getX() - 2 * dy;
						}
						else
						{
							x = source.getX() + source.getWidth() + 2 * dy;
						}
					}
				}
				else
				{
					// pt != null
					x = view.getRoutingCenterX(source);
					dx = Math.max(Math.abs(x - pt.getX()), dy);
					y = pt.getY();
					dy = 0;
				}

				result.add(new mxPoint(x - dx, y - dy));
				result.add(new mxPoint(x + dx, y + dy));
			}
		}
	};

	/**
	 * Uses either SideToSide or TopToBottom depending on the horizontal
	 * flag in the cell style. SideToSide is used if horizontal is true or
	 * unspecified.
	 */
	public static mxEdgeStyleFunction ElbowConnector = new mxEdgeStyleFunction()
	{

		/* (non-Javadoc)
		 * @see com.mxgraph.view.mxEdgeStyle.mxEdgeStyleFunction#apply(com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, java.util.List, java.util.List)
		 */
		public void apply(mxCellState state, mxCellState source,
				mxCellState target, List<mxPoint> points, List<mxPoint> result)
		{
			mxPoint pt = (points != null && points.size() > 0) ? points.get(0)
					: null;

			boolean vertical = false;
			boolean horizontal = false;

			if (source != null && target != null)
			{
				if (pt != null)
				{
					double left = Math.min(source.getX(), target.getX());
					double right = Math.max(source.getX() + source.getWidth(),
							target.getX() + target.getWidth());

					double top = Math.min(source.getY(), target.getY());
					double bottom = Math.max(
							source.getY() + source.getHeight(), target.getY()
									+ target.getHeight());

					pt = state.getView().transformControlPoint(state, pt);

					vertical = pt.getY() < top || pt.getY() > bottom;
					horizontal = pt.getX() < left || pt.getX() > right;
				}
				else
				{
					double left = Math.max(source.getX(), target.getX());
					double right = Math.min(source.getX() + source.getWidth(),
							target.getX() + target.getWidth());

					vertical = left == right;

					if (!vertical)
					{
						double top = Math.max(source.getY(), target.getY());
						double bottom = Math.min(
								source.getY() + source.getHeight(),
								target.getY() + target.getHeight());

						horizontal = top == bottom;
					}
				}
			}

			if (!horizontal
					&& (vertical || mxUtils.getString(state.getStyle(),
							mxConstants.STYLE_ELBOW, "").equals(
							mxConstants.ELBOW_VERTICAL)))
			{
				mxEdgeStyle.TopToBottom.apply(state, source, target, points,
						result);
			}
			else
			{
				mxEdgeStyle.SideToSide.apply(state, source, target, points,
						result);
			}
		}
	};

	/**
	 * Provides a vertical elbow edge.
	 */
	public static mxEdgeStyleFunction SideToSide = new mxEdgeStyleFunction()
	{

		/* (non-Javadoc)
		 * @see com.mxgraph.view.mxEdgeStyle.mxEdgeStyleFunction#apply(com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, java.util.List, java.util.List)
		 */
		public void apply(mxCellState state, mxCellState source,
				mxCellState target, List<mxPoint> points, List<mxPoint> result)
		{
			mxGraphView view = state.getView();
			mxPoint pt = ((points != null && points.size() > 0) ? points.get(0)
					: null);
			mxPoint p0 = state.getAbsolutePoint(0);
			mxPoint pe = state
					.getAbsolutePoint(state.getAbsolutePointCount() - 1);

			if (pt != null)
			{
				pt = view.transformControlPoint(state, pt);
			}

			if (p0 != null)
			{
				source = new mxCellState();
				source.setX(p0.getX());
				source.setY(p0.getY());
			}

			if (pe != null)
			{
				target = new mxCellState();
				target.setX(pe.getX());
				target.setY(pe.getY());
			}

			if (source != null && target != null)
			{
				double l = Math.max(source.getX(), target.getX());
				double r = Math.min(source.getX() + source.getWidth(),
						target.getX() + target.getWidth());

				double x = (pt != null) ? pt.getX() : r + (l - r) / 2;

				double y1 = view.getRoutingCenterY(source);
				double y2 = view.getRoutingCenterY(target);

				if (pt != null)
				{
					if (pt.getY() >= source.getY()
							&& pt.getY() <= source.getY() + source.getHeight())
					{
						y1 = pt.getY();
					}

					if (pt.getY() >= target.getY()
							&& pt.getY() <= target.getY() + target.getHeight())
					{
						y2 = pt.getY();
					}
				}

				if (!target.contains(x, y1) && !source.contains(x, y1))
				{
					result.add(new mxPoint(x, y1));
				}

				if (!target.contains(x, y2) && !source.contains(x, y2))
				{
					result.add(new mxPoint(x, y2));
				}

				if (result.size() == 1)
				{
					if (pt != null)
					{
						if (!target.contains(x, pt.getY()) && !source.contains(x, pt.getY()))
						{
							result.add(new mxPoint(x, pt.getY()));
						}
					}
					else
					{
						double t = Math.max(source.getY(), target.getY());
						double b = Math.min(source.getY() + source.getHeight(),
								target.getY() + target.getHeight());

						result.add(new mxPoint(x, t + (b - t) / 2));
					}
				}
			}
		}
	};

	/**
	 * Provides a horizontal elbow edge.
	 */
	public static mxEdgeStyleFunction TopToBottom = new mxEdgeStyleFunction()
	{

		/* (non-Javadoc)
		 * @see com.mxgraph.view.mxEdgeStyle.mxEdgeStyleFunction#apply(com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, java.util.List, java.util.List)
		 */
		public void apply(mxCellState state, mxCellState source,
				mxCellState target, List<mxPoint> points, List<mxPoint> result)
		{
			mxGraphView view = state.getView();
			mxPoint pt = ((points != null && points.size() > 0) ? points.get(0)
					: null);
			mxPoint p0 = state.getAbsolutePoint(0);
			mxPoint pe = state
					.getAbsolutePoint(state.getAbsolutePointCount() - 1);

			if (pt != null)
			{
				pt = view.transformControlPoint(state, pt);
			}

			if (p0 != null)
			{
				source = new mxCellState();
				source.setX(p0.getX());
				source.setY(p0.getY());
			}

			if (pe != null)
			{
				target = new mxCellState();
				target.setX(pe.getX());
				target.setY(pe.getY());
			}

			if (source != null && target != null)
			{
				double t = Math.max(source.getY(), target.getY());
				double b = Math.min(source.getY() + source.getHeight(),
						target.getY() + target.getHeight());

				double x = view.getRoutingCenterX(source);

				if (pt != null && pt.getX() >= source.getX()
						&& pt.getX() <= source.getX() + source.getWidth())
				{
					x = pt.getX();
				}

				double y = (pt != null) ? pt.getY() : b + (t - b) / 2;

				if (!target.contains(x, y) && !source.contains(x, y))
				{
					result.add(new mxPoint(x, y));
				}

				if (pt != null && pt.getX() >= target.getX()
						&& pt.getX() <= target.getX() + target.getWidth())
				{
					x = pt.getX();
				}
				else
				{
					x = view.getRoutingCenterX(target);
				}

				if (!target.contains(x, y) && !source.contains(x, y))
				{
					result.add(new mxPoint(x, y));
				}

				if (result.size() == 1)
				{
					if (pt != null)
					{
						if (!target.contains(pt.getX(), y) && !source.contains(pt.getX(), y))
						{
							result.add(new mxPoint(pt.getX(), y));
						}
					}
					else
					{
						double l = Math.max(source.getX(), target.getX());
						double r = Math.min(source.getX() + source.getWidth(),
								target.getX() + target.getWidth());

						result.add(new mxPoint(l + (r - l) / 2, y));
					}
				}
			}
		}
	};

	/**
	 * Implements an orthogonal edge style. Use <mxEdgeSegmentHandler>
	 * as an interactive handler for this style.
	 */
	public static mxEdgeStyleFunction SegmentConnector = new mxEdgeStyleFunction()
	{

		/* (non-Javadoc)
		 * @see com.mxgraph.view.mxEdgeStyle.mxEdgeStyleFunction#apply(com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, java.util.List, java.util.List)
		 */
		public void apply(mxCellState state, mxCellState source, mxCellState target, List<mxPoint> hints, List<mxPoint> result)
		{
			// Creates array of all way- and terminalpoints
			List<mxPoint> pts = state.absolutePoints;
			boolean horizontal = true;
			mxPoint hint = null;

			// Adds the first point
			mxPoint pt = pts.get(0);

			if (pt == null && source != null)
			{
				pt = new mxPoint(state.view.getRoutingCenterX(source), state.view.getRoutingCenterY(source));
			}
			else if (pt != null)
			{
				pt = (mxPoint) pt.clone();
			}

			int lastInx = pts.size() - 1;

			// Adds the waypoints
			if (hints != null && hints.size() > 0)
			{
				hint = state.view.transformControlPoint(state, hints.get(0));

				mxCellState currentTerm = source;
				mxPoint currentPt = pts.get(0);
				boolean hozChan = false;
				boolean vertChan = false;
				mxPoint currentHint = hint;
				int hintsLen = hints.size();

				for (int i = 0; i < 2; i++)
				{
					boolean fixedVertAlign = currentPt != null && currentPt.getX() == currentHint.getX();
					boolean fixedHozAlign = currentPt != null && currentPt.getY() == currentHint.getY();
					boolean inHozChan = currentTerm != null
							&& (currentHint.getY() >= currentTerm.getY() && currentHint.getY() <= currentTerm.getY()
									+ currentTerm.getHeight());
					boolean inVertChan = currentTerm != null
							&& (currentHint.getX() >= currentTerm.getX() && currentHint.getX() <= currentTerm.getX()
									+ currentTerm.getWidth());

					hozChan = fixedHozAlign || (currentPt == null && inHozChan);
					vertChan = fixedVertAlign || (currentPt == null && inVertChan);

					if (currentPt != null && (!fixedHozAlign && !fixedVertAlign) && (inHozChan || inVertChan))
					{
						horizontal = inHozChan ? false : true;
						break;
					}

					if (vertChan || hozChan)
					{
						horizontal = hozChan;

						if (i == 1)
						{
							// Work back from target end
							horizontal = hints.size() % 2 == 0 ? hozChan : vertChan;
						}

						break;
					}

					currentTerm = target;
					currentPt = pts.get(lastInx);
					currentHint = state.view.transformControlPoint(state, hints.get(hintsLen - 1));
				}

				if (horizontal
						&& ((pts.get(0) != null && pts.get(0).getY() != hint.getY()) || (pts.get(0) == null && source != null && (hint
								.getY() < source.getY() || hint.getY() > source.getY() + source.getHeight()))))
				{
					result.add(new mxPoint(pt.getX(), hint.getY()));
				}
				else if (!horizontal
						&& ((pts.get(0) != null && pts.get(0).getX() != hint.getX()) || (pts.get(0) == null && source != null && (hint
								.getX() < source.getX() || hint.getX() > source.getX() + source.getWidth()))))
				{
					result.add(new mxPoint(hint.getX(), pt.getY()));
				}

				if (horizontal)
				{
					pt.setY(hint.getY());
				}
				else
				{
					pt.setX(hint.getX());
				}

				for (int i = 0; i < hints.size(); i++)
				{
					horizontal = !horizontal;
					hint = state.view.transformControlPoint(state, hints.get(i));

					//				mxLog.show();
					//				mxLog.debug('hint', i, hint.x, hint.y);

					if (horizontal)
					{
						pt.setY(hint.getY());
					}
					else
					{
						pt.setX(hint.getX());
					}

					result.add((mxPoint) pt.clone());
				}
			}
			else
			{
				hint = pt;
				// FIXME: First click in connect preview toggles orientation
				horizontal = true;
			}

			// Adds the last point
			pt = pts.get(lastInx);

			if (pt == null && target != null)
			{
				pt = new mxPoint(state.view.getRoutingCenterX(target), state.view.getRoutingCenterY(target));
			}

			if (horizontal
					&& ((pts.get(lastInx) != null && pts.get(lastInx).getY() != hint.getY()) || (pts.get(lastInx) == null && target != null && (hint
							.getY() < target.getY() || hint.getY() > target.getY() + target.getHeight()))))
			{
				result.add(new mxPoint(pt.getX(), hint.getY()));
			}
			else if (!horizontal
					&& ((pts.get(lastInx) != null && pts.get(lastInx).getX() != hint.getX()) || (pts.get(lastInx) == null && target != null && (hint
							.getX() < target.getX() || hint.getX() > target.getX() + target.getWidth()))))
			{
				result.add(new mxPoint(hint.getX(), pt.getY()));
			}

			// Removes bends inside the source terminal for floating ports
			if (pts.get(0) == null && source != null)
			{
				while (result.size() > 1 && source.contains(result.get(1).getX(), result.get(1).getY()))
				{
					result.remove(1);
				}
			}

			// Removes bends inside the target terminal
			if (pts.get(lastInx) == null && target != null)
			{
				while (result.size() > 1 && target.contains(result.get(result.size() - 1).getX(), result.get(result.size() - 1).getY()))
				{
					result.remove(result.size() - 1);
				}
			}
		}
	};
	
	public static double orthBuffer = 10;

	public static double[][] dirVectors = new double[][] { { -1, 0 },
			{ 0, -1 }, { 1, 0 }, { 0, 1 }, { -1, 0 }, { 0, -1 }, { 1, 0 } };

	public static double[][] wayPoints1 = new double[128][2];

	/**
	 * The default routing patterns for orthogonal connections
	 */
	public static int[][][] routePatterns = new int[][][] {
			{ { 513, 2308, 2081, 2562 }, { 513, 1090, 514, 2184, 2114, 2561 },
					{ 513, 1090, 514, 2564, 2184, 2562 },
					{ 513, 2308, 2561, 1090, 514, 2568, 2308 } },
			{ { 514, 1057, 513, 2308, 2081, 2562 }, { 514, 2184, 2114, 2561 },
					{ 514, 2184, 2562, 1057, 513, 2564, 2184 },
					{ 514, 1057, 513, 2568, 2308, 2561 } },
			{ { 1090, 514, 1057, 513, 2308, 2081, 2562 }, { 2114, 2561 },
					{ 1090, 2562, 1057, 513, 2564, 2184 },
					{ 1090, 514, 1057, 513, 2308, 2561, 2568 } },
			{ { 2081, 2562 }, { 1057, 513, 1090, 514, 2184, 2114, 2561 },
					{ 1057, 513, 1090, 514, 2184, 2562, 2564 },
					{ 1057, 2561, 1090, 514, 2568, 2308 } } };

	/**
	 * Overriden routing patterns for orthogonal connections
	 * where the vertices have 
	 */
	public static int[][][] inlineRoutePatterns = new int[][][] {
			{ null, { 2114, 2568 }, null, null },
			{ null, { 514, 2081, 2114, 2568 }, null, null },
			{ null, { 2114, 2561 }, null, null },
			{ { 2081, 2562 }, { 1057, 2114, 2568 }, { 2184, 2562 }, null } };

	public static double[] vertexSeperations = new double[5];

	public static double[][] limits = new double[2][9];

	public static int LEFT_MASK = 32;

	public static int TOP_MASK = 64;

	public static int RIGHT_MASK = 128;

	public static int BOTTOM_MASK = 256;

	public static int LEFT = 1;

	public static int TOP = 2;

	public static int RIGHT = 4;

	public static int BOTTOM = 8;

	public static int SIDE_MASK = LEFT_MASK | TOP_MASK | RIGHT_MASK
			| BOTTOM_MASK;

	public static int CENTER_MASK = 512;

	public static int SOURCE_MASK = 1024;

	public static int TARGET_MASK = 2048;

	public static int VERTEX_MASK = SOURCE_MASK | TARGET_MASK;

	public static double vertBendProportion = 0.5;

	public static double hozBendProportion = 0.5;

	/**
 * Um conector ortogonal que evita conectar vértices entre si e
 * respeita as restrições das portas de conexão.
 */
public static mxEdgeStyleFunction OrthConnector = new mxEdgeStyleFunction()
{

    /* (não-Javadoc)
     * @see com.mxgraph.view.mxEdgeStyle.mxEdgeStyleFunction#apply(com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, com.mxgraph.view.mxCellState, java.util.List, java.util.List)
     */
    public void apply(mxCellState state, mxCellState source,
            mxCellState target, List<mxPoint> points, List<mxPoint> result)
    {
        if (usesSegmentConnector(state, source, target, points))
        {
            mxEdgeStyle.SegmentConnector.apply(state, source, target, points, result);
            return;
        }

        if (source == null || target == null)
        {
            return;
        }

        OrthogonalRoute route = new OrthogonalRoute(state, source, target);
        route.chooseDirections();

        int[] routePattern = getRoutePattern(route.dir, route.quad, route.dx,
                route.dy);
        route.addWayPoints(routePattern, result);
    }

    /**
     * Os pontos de controle e as extremidades das conexões não são
     * tratados pelo roteador ortogonal. Eles são delegados ao
     * conector de segmentos.
     */
    private boolean usesSegmentConnector(mxCellState state,
            mxCellState source, mxCellState target, List<mxPoint> points)
    {
        mxIGraphModel model = state.view.graph.getModel();
        boolean sourceEdge = source != null && model.isEdge(source.cell);
        boolean targetEdge = target != null && model.isEdge(target.cell);

        return (points != null && points.size() > 0) || sourceEdge
                || targetEdge;
    }

    /**
     * Método de extensão que retorna o padrão de roteamento para o
     * estado informado.
     * @param dir
     * @param quad
     * @param dx
     * @param dy
     * @return
     */
    protected int[] getRoutePattern(int[] dir, double quad, double dx,
            double dy)
    {
        int sourceIndex = dir[0] == mxConstants.DIRECTION_MASK_EAST ? 3
                : dir[0];
        int targetIndex = dir[1] == mxConstants.DIRECTION_MASK_EAST ? 3
                : dir[1];

        sourceIndex -= quad;
        targetIndex -= quad;

        if (sourceIndex < 1)
        {
            sourceIndex += 4;
        }
        if (targetIndex < 1)
        {
            targetIndex += 4;
        }

        int[] result = routePatterns[sourceIndex - 1][targetIndex - 1];

        if (dx == 0 || dy == 0)
        {
            if (inlineRoutePatterns[sourceIndex - 1][targetIndex - 1] != null)
            {
                result = inlineRoutePatterns[sourceIndex - 1][targetIndex - 1];
            }
        }

        return result;
    }
};

/**
 * Calcula uma única rota ortogonal entre dois vértices para o
 * {@link #OrthConnector} (substituição do método por um objeto de método).
 *
 * O cálculo ocorre em duas etapas:
 * {@link #chooseDirections()} determina em quais direções a conexão
 * sai da origem e do destino, enquanto {@link #addWayPoints(int[], List)}
 * percorre o padrão de roteamento correspondente a essas direções.
 *
 * Os arrays estáticos compartilhados de trabalho {@link #limits},
 * {@link #vertexSeperations} e {@link #wayPoints1} continuam sendo
 * preenchidos como anteriormente.
 */
private static final class OrthogonalRoute
{
    private final mxCellState state;

    private final double scaledOrthBuffer;

    /** Restrição da porta de conexão -> [origem, destino] */
    private final int[] portConstraint = new int[2];

    /** direção -> [origem, destino]: direção inicial de saída dos vértices */
    final int[] dir = new int[2];

    /** geometria -> [origem, destino] [x, y, largura, altura] */
    final double[][] geo = new double[2][4];

    /** restrição -> [origem, destino] [x, y] em relação ao vértice */
    private final double[][] constraint = new double[][] { { 0.5, 0.5 },
            { 0.5, 0.5 } };

    /** Quadrante (0-3) da origem em relação ao destino */
    final int quad;

    final double dx;

    final double dy;

    private double sourceTopDist;

    private double sourceLeftDist;

    private double sourceBottomDist;

    private double sourceRightDist;

    private final int[] horPref = new int[2];

    private final int[] vertPref = new int[2];

    private double preferredHorizDist;

    private double preferredVertDist;

    private final int[][] prefOrdering = new int[2][2];

    /** Índice do último ponto intermediário escrito em wayPoints1 */
    private int currentIndex = 0;

    /** 0 se o último segmento foi horizontal, 1 se foi vertical */
    private int lastOrientation;

    OrthogonalRoute(mxCellState state, mxCellState source,
            mxCellState target)
    {
        this.state = state;
        scaledOrthBuffer = orthBuffer * state.getView().getScale();

        // Determina o(s) lado(s) dos vértices de origem e destino
        // aos quais a conexão pode ser ligada.
        portConstraint[0] = mxUtils.getPortConstraints(source, state, true);
        portConstraint[1] = mxUtils.getPortConstraints(target, state, false);

        readGeometry(source, 0);
        readGeometry(target, 1);
        updateLimits();

        // Determina em qual quadrante o destino está localizado.
        dx = centerX(0) - centerX(1);
        dy = centerY(0) - centerY(1);
        quad = computeQuad(dx, dy);

        readTerminalConstraints();
        computeVertexSeparations();
    }

    private void readGeometry(mxCellState vertex, int index)
    {
        geo[index][0] = vertex.getX();
        geo[index][1] = vertex.getY();
        geo[index][2] = vertex.getWidth();
        geo[index][3] = vertex.getHeight();
    }

    private void updateLimits()
    {
        for (int i = 0; i < 2; i++)
        {
            limits[i][1] = geo[i][0] - scaledOrthBuffer;
            limits[i][2] = geo[i][1] - scaledOrthBuffer;
            limits[i][4] = geo[i][0] + geo[i][2] + scaledOrthBuffer;
            limits[i][8] = geo[i][1] + geo[i][3] + scaledOrthBuffer;
        }
    }

    private double centerX(int index)
    {
        return geo[index][0] + geo[index][2] / 2.0;
    }

    private double centerY(int index)
    {
        return geo[index][1] + geo[index][3] / 2.0;
    }

    private static int computeQuad(double dx, double dy)
    {
        if (dx < 0)
        {
            return (dy < 0) ? 2 : 1;
        }

        if (dy <= 0)
        {
            // Caso especial em que x = 0 e y é negativo.
            return (dx == 0) ? 2 : 3;
        }

        return 0;
    }

    /**
     * Verifica as restrições de conexão: um ponto terminal localizado
     * na borda de seu vértice determina a direção na qual a conexão
     * deve sair dele.
     */
    private void readTerminalConstraints()
    {
        mxPoint p0 = state.getAbsolutePoint(0);
        mxPoint pe = state.getAbsolutePoint(state.getAbsolutePointCount() - 1);
        mxPoint[] terminals = new mxPoint[] { p0, pe };

        for (int i = 0; i < 2; i++)
        {
            if (terminals[i] != null)
            {
                readTerminalConstraint(i, terminals[i]);
            }
        }
    }

    private void readTerminalConstraint(int i, mxPoint terminal)
    {
        constraint[i][0] = (terminal.getX() - geo[i][0]) / geo[i][2];

        if (constraint[i][0] < 0.01)
        {
            dir[i] = mxConstants.DIRECTION_MASK_WEST;
        }
        else if (constraint[i][0] > 0.99)
        {
            dir[i] = mxConstants.DIRECTION_MASK_EAST;
        }

        constraint[i][1] = (terminal.getY() - geo[i][1]) / geo[i][3];

        if (constraint[i][1] < 0.01)
        {
            dir[i] = mxConstants.DIRECTION_MASK_NORTH;
        }
        else if (constraint[i][1] > 0.99)
        {
            dir[i] = mxConstants.DIRECTION_MASK_SOUTH;
        }
    }

    private void computeVertexSeparations()
    {
        sourceTopDist = geo[0][1] - (geo[1][1] + geo[1][3]);
        sourceLeftDist = geo[0][0] - (geo[1][0] + geo[1][2]);
        sourceBottomDist = geo[1][1] - (geo[0][1] + geo[0][3]);
        sourceRightDist = geo[1][0] - (geo[0][0] + geo[0][2]);

        vertexSeperations[1] = Math.max(sourceLeftDist - 2
                * scaledOrthBuffer, 0);
        vertexSeperations[2] = Math.max(sourceTopDist - 2
                * scaledOrthBuffer, 0);
        vertexSeperations[4] = Math.max(sourceBottomDist - 2
                * scaledOrthBuffer, 0);
        vertexSeperations[3] = Math.max(sourceRightDist - 2
                * scaledOrthBuffer, 0);
    }

    //==================================================================
    // Determinação das direções de origem e destino

    /**
     * Percorre as orientações preferenciais com base no posicionamento
     * relativo dos vértices e preenche dir com a direção na qual a
     * conexão sai da origem e do destino.
     */
    void chooseDirections()
    {
        readSidePreferences();
        makePreferredPortsAvailable();
        chooseSideOrdering();
        resolveDirections();
    }

    private void readSidePreferences()
    {
        horPref[0] = sourceLeftDist >= sourceRightDist ? mxConstants.DIRECTION_MASK_WEST
                : mxConstants.DIRECTION_MASK_EAST;
        vertPref[0] = sourceTopDist >= sourceBottomDist ? mxConstants.DIRECTION_MASK_NORTH
                : mxConstants.DIRECTION_MASK_SOUTH;

        horPref[1] = mxUtils.reversePortConstraints(horPref[0]);
        vertPref[1] = mxUtils.reversePortConstraints(vertPref[0]);

        preferredHorizDist = sourceLeftDist >= sourceRightDist ? sourceLeftDist
                : sourceRightDist;
        preferredVertDist = sourceTopDist >= sourceBottomDist ? sourceTopDist
                : sourceBottomDist;
    }

    /** Se a porta preferencial não estiver disponível, substitui-a. */
    private void makePreferredPortsAvailable()
    {
        for (int i = 0; i < 2; i++)
        {
            if (dir[i] != 0x0)
            {
                continue;
            }

            horPref[i] = availableOrReversed(horPref[i], portConstraint[i]);
            vertPref[i] = availableOrReversed(vertPref[i], portConstraint[i]);

            prefOrdering[i][0] = vertPref[i];
            prefOrdering[i][1] = horPref[i];
        }
    }

    private static int availableOrReversed(int preference, int portConstraint)
    {
        return (preference & portConstraint) == 0 ? mxUtils
                .reversePortConstraints(preference) : preference;
    }

    private void chooseSideOrdering()
    {
        boolean verticalRoom = preferredVertDist > scaledOrthBuffer * 2;
        boolean horizontalRoom = preferredHorizDist > scaledOrthBuffer * 2;

        if (verticalRoom && horizontalRoom && useTwoSegmentOrdering())
        {
            return;
        }

        if (verticalRoom)
        {
            setOrdering(vertPref[0], horPref[0], vertPref[1], horPref[1]);
        }
        else if (horizontalRoom)
        {
            setOrdering(horPref[0], vertPref[0], horPref[1], vertPref[1]);
        }
    }

    /**
     * Possibilidade de conexão da aresta utilizando dois segmentos:
     * essa opção só é utilizada quando as restrições das portas
     * de conexão permitem.
     */
    private boolean useTwoSegmentOrdering()
    {
        if (((horPref[0] & portConstraint[0]) > 0)
                && ((vertPref[1] & portConstraint[1]) > 0))
        {
            setOrdering(horPref[0], vertPref[0], vertPref[1], horPref[1]);
            return true;
        }

        if (((vertPref[0] & portConstraint[0]) > 0)
                && ((horPref[1] & portConstraint[1]) > 0))
        {
            setOrdering(vertPref[0], horPref[0], horPref[1], vertPref[1]);
            return true;
        }

        return false;
    }

    private void setOrdering(int source0, int source1, int target0,
            int target1)
    {
        prefOrdering[0][0] = source0;
        prefOrdering[0][1] = source1;
        prefOrdering[1][0] = target0;
        prefOrdering[1][1] = target1;
    }

    /**
     * As preferências de origem e destino agora formam uma lista
     * ordenada de seleções preferenciais de portas de conexão.
     * Essa lista pode conter lacunas; compacte-a.
     */
    private void resolveDirections()
    {
        for (int i = 0; i < 2; i++)
        {
            if (dir[i] != 0x0)
            {
                continue;
            }

            if ((prefOrdering[i][0] & portConstraint[i]) == 0)
            {
                prefOrdering[i][0] = prefOrdering[i][1];
            }

            dir[i] = compactPreferences(i) & 0xF;

            if (isSingleDirection(portConstraint[i]))
            {
                dir[i] = portConstraint[i];
            }
        }
    }

    private int compactPreferences(int i)
    {
        int dirPref = prefOrdering[i][0] & portConstraint[i];
        dirPref |= (prefOrdering[i][1] & portConstraint[i]) << 8;
        dirPref |= (prefOrdering[1 - i][i] & portConstraint[i]) << 16;
        dirPref |= (prefOrdering[1 - i][1 - i] & portConstraint[i]) << 24;

        if ((dirPref & 0xF) == 0)
        {
            dirPref = dirPref << 8;
        }
        if ((dirPref & 0xF00) == 0)
        {
            dirPref = (dirPref & 0xF) | dirPref >> 8;
        }
        if ((dirPref & 0xF0000) == 0)
        {
            dirPref = (dirPref & 0xFFFF) | ((dirPref & 0xF000000) >> 8);
        }

        return dirPref;
    }

    private static boolean isSingleDirection(int portConstraint)
    {
        return portConstraint == mxConstants.DIRECTION_MASK_WEST
                || portConstraint == mxConstants.DIRECTION_MASK_NORTH
                || portConstraint == mxConstants.DIRECTION_MASK_EAST
                || portConstraint == mxConstants.DIRECTION_MASK_SOUTH;
    }

    //==================================================================
    // Pontos intermediários da rota

    /**
     * Percorre o padrão de roteamento e adiciona os pontos intermediários
     * resultantes à lista de resultados.
     */
    void addWayPoints(int[] routePattern, List<mxPoint> result)
    {
        startAtSource();

        for (int i = 0; i < routePattern.length; i++)
        {
            followStep(routePattern[i]);
        }

        for (int i = 0; i <= currentIndex; i++)
        {
            result.add(new mxPoint(wayPoints1[i][0], wayPoints1[i][1]));
        }
    }

    private void startAtSource()
    {
        wayPoints1[0][0] = geo[0][0];
        wayPoints1[0][1] = geo[0][1];

        switch (dir[0])
        {
            case mxConstants.DIRECTION_MASK_WEST:
                wayPoints1[0][0] -= scaledOrthBuffer;
                wayPoints1[0][1] += constraint[0][1] * geo[0][3];
                break;
            case mxConstants.DIRECTION_MASK_SOUTH:
                wayPoints1[0][0] += constraint[0][0] * geo[0][2];
                wayPoints1[0][1] += geo[0][3] + scaledOrthBuffer;
                break;
            case mxConstants.DIRECTION_MASK_EAST:
                wayPoints1[0][0] += geo[0][2] + scaledOrthBuffer;
                wayPoints1[0][1] += constraint[0][1] * geo[0][3];
                break;
            case mxConstants.DIRECTION_MASK_NORTH:
                wayPoints1[0][0] += constraint[0][0] * geo[0][2];
                wayPoints1[0][1] -= scaledOrthBuffer;
                break;
        }

        currentIndex = 0;
        lastOrientation = (dir[0] & (mxConstants.DIRECTION_MASK_EAST | mxConstants.DIRECTION_MASK_WEST)) > 0 ? 0
                : 1;
    }

    private void followStep(int step)
    {
        int directionIndex = rotateByQuad(step & 0xF);
        double[] direction = dirVectors[directionIndex - 1];
        int orientation = (directionIndex % 2 > 0) ? 0 : 1;

        // Atualiza o índice atual somente se o ponto se deslocar
        // na direção do movimento do segmento atual.
        // Caso contrário, o mesmo ponto é deslocado até que haja
        // uma mudança na direção do segmento.
        if (orientation != lastOrientation)
        {
            startNewSegment();
        }

        moveWayPoint(step, directionIndex, direction, orientation);

        if (currentIndex > 0
                && wayPoints1[currentIndex][orientation] == wayPoints1[currentIndex - 1][orientation])
        {
            currentIndex--;
        }
        else
        {
            lastOrientation = orientation;
        }
    }

    /**
     * Rotaciona o índice desta direção de acordo com o quadrante
     * para obter a direção real.
     */
    private int rotateByQuad(int nextDirection)
    {
        int directionIndex = nextDirection == mxConstants.DIRECTION_MASK_EAST ? 3
                : nextDirection;

        directionIndex += quad;

        if (directionIndex > 4)
        {
            directionIndex -= 4;
        }

        return directionIndex;
    }

    /**
     * Copia o ponto intermediário anterior para o novo ponto.
     * Não podemos basear a nova posição no índice - 1, pois às vezes
     * as curvas não chegam a existir e, nesse caso, precisaríamos
     * retroceder no percurso.
     */
    private void startNewSegment()
    {
        currentIndex++;
        wayPoints1[currentIndex][0] = wayPoints1[currentIndex - 1][0];
        wayPoints1[currentIndex][1] = wayPoints1[currentIndex - 1][1];
    }

    private void moveWayPoint(int step, int directionIndex,
            double[] direction, int orientation)
    {
        boolean tar = (step & TARGET_MASK) > 0;
        boolean sou = (step & SOURCE_MASK) > 0;
        boolean center = (step & CENTER_MASK) > 0;
        int side = sideOf(step);

        if ((sou || tar) && side < 9)
        {
            int souTar = sou ? 0 : 1;
            double limit = terminalLimit(souTar, side, center, orientation);

            pushToLimit(orientation, limit, direction[orientation]);
        }
        else if (center)
        {
            // O centro para o qual estamos nos deslocando depende
            // da direção atual do movimento.
            wayPoints1[currentIndex][0] += direction[0]
                    * Math.abs(vertexSeperations[directionIndex] / 2);
            wayPoints1[currentIndex][1] += direction[1]
                    * Math.abs(vertexSeperations[directionIndex] / 2);
        }
    }

    private int sideOf(int step)
    {
        int side = (step & SIDE_MASK) >> 5;
        side = side << quad;

        if (side > 0xF)
        {
            side = side >> 4;
        }

        return side;
    }

    private double terminalLimit(int souTar, int side, boolean center,
            int orientation)
    {
        if (center && orientation == 0)
        {
            return geo[souTar][0] + constraint[souTar][0] * geo[souTar][2];
        }

        if (center)
        {
            return geo[souTar][1] + constraint[souTar][1] * geo[souTar][3];
        }

        return limits[souTar][side];
    }

    /**
     * Move o ponto intermediário atual (eixo 0 = x, 1 = y) em direção
     * ao limite, mas somente no sentido do deslocamento.
     */
    private void pushToLimit(int axis, double limit, double directionComponent)
    {
        double last = wayPoints1[currentIndex][axis];
        double delta = (limit - last) * directionComponent;

        if (delta > 0)
        {
            wayPoints1[currentIndex][axis] += directionComponent * delta;
        }
    }
}
}
