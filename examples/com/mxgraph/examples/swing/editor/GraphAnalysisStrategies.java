package com.mxgraph.examples.swing.editor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Predicate;

import com.mxgraph.analysis.StructuralException;
import com.mxgraph.analysis.mxAnalysisGraph;
import com.mxgraph.analysis.mxGraphProperties;
import com.mxgraph.analysis.mxGraphStructure;
import com.mxgraph.analysis.mxTraversal;
import com.mxgraph.costfunction.mxCostFunction;
import com.mxgraph.examples.swing.editor.EditorMenuBar.AnalyzeType;
import com.mxgraph.model.mxIGraphModel;
import com.mxgraph.view.mxGraph;
import com.mxgraph.view.mxGraphView;

/**
 * Factory and polymorphic strategy implementations for all {@link AnalyzeType}
 * operations supported by {@link EditorMenuBar.AnalyzeGraph}.
 */
public final class GraphAnalysisStrategies
{
	private static final GraphAnalysisStrategy NO_OP = new NoOpStrategy();

	private GraphAnalysisStrategies()
	{
	}

	/**
	 * Builds the unmodifiable strategy map covering every {@link AnalyzeType}
	 * value.
	 *
	 * @return map from {@link AnalyzeType} to its {@link GraphAnalysisStrategy}
	 */
	public static Map<AnalyzeType, GraphAnalysisStrategy> createStrategyMap()
	{
		Map<AnalyzeType, GraphAnalysisStrategy> map = new EnumMap<AnalyzeType, GraphAnalysisStrategy>(
				AnalyzeType.class);

		registerBooleanStrategies(map);
		registerVertexListStrategies(map);
		registerMutationStrategies(map);
		registerComplexAnalysisStrategies(map);
		registerPlaceholderStrategies(map);

		return Collections.unmodifiableMap(map);
	}

	private static void registerBooleanStrategies(
			Map<AnalyzeType, GraphAnalysisStrategy> map)
	{
		map.put(AnalyzeType.IS_CONNECTED, new BooleanPropertyStrategy(
				mxGraphStructure::isConnected, "The graph is connected",
				"The graph is not connected"));
		map.put(AnalyzeType.IS_SIMPLE, new BooleanPropertyStrategy(
				mxGraphStructure::isSimple, "The graph is simple",
				"The graph is not simple"));
		map.put(AnalyzeType.IS_CYCLIC_DIRECTED, new BooleanPropertyStrategy(
				mxGraphStructure::isCyclicDirected,
				"The graph is cyclic directed",
				"The graph is acyclic directed"));
		map.put(AnalyzeType.IS_CYCLIC_UNDIRECTED, new BooleanPropertyStrategy(
				mxGraphStructure::isCyclicUndirected,
				"The graph is cyclic undirected",
				"The graph is acyclic undirected"));
		map.put(AnalyzeType.IS_TREE, new BooleanPropertyStrategy(
				mxGraphStructure::isTree, "The graph is a tree",
				"The graph is not a tree"));
		map.put(AnalyzeType.IS_DIRECTED, new BooleanPropertyStrategy(
				aGraph -> mxGraphProperties.isDirected(aGraph.getProperties(),
						mxGraphProperties.DEFAULT_DIRECTED),
				"The graph is directed.", "The graph is undirected."));
		map.put(AnalyzeType.IS_BICONNECTED, new BooleanPropertyStrategy(
				mxGraphStructure::isBiconnected, "The graph is biconnected.",
				"The graph is not biconnected."));
	}

	private static void registerVertexListStrategies(
			Map<AnalyzeType, GraphAnalysisStrategy> map)
	{
		map.put(AnalyzeType.GET_CUT_VERTEXES, new VertexListStrategy(
				mxGraphStructure::getCutVertices,
				"Cut vertices of the graph are:"));
		map.put(AnalyzeType.GET_SOURCES, new VertexListStrategy(
				mxGraphStructure::getSourceVertices,
				"Source vertices of the graph are:"));
		map.put(AnalyzeType.GET_SINKS, new VertexListStrategy(
				mxGraphStructure::getSinkVertices,
				"Sink vertices of the graph are:"));
	}

	private static void registerMutationStrategies(
			Map<AnalyzeType, GraphAnalysisStrategy> map)
	{
		map.put(AnalyzeType.COMPLEMENTARY, new ComplementaryStrategy());
		map.put(AnalyzeType.MAKE_CONNECTED, new MakeConnectedStrategy());
		map.put(AnalyzeType.MAKE_SIMPLE, new MakeSimpleStrategy());
		map.put(AnalyzeType.ONE_SPANNING_TREE, new OneSpanningTreeStrategy());
	}

	private static void registerComplexAnalysisStrategies(
			Map<AnalyzeType, GraphAnalysisStrategy> map)
	{
		map.put(AnalyzeType.REGULARITY, new RegularityStrategy());
		map.put(AnalyzeType.COMPONENTS, new ComponentsStrategy());
		map.put(AnalyzeType.GET_CUT_EDGES, new CutEdgesStrategy());
		map.put(AnalyzeType.FLOYD_ROY_WARSHALL,
				new FloydRoyWarshallStrategy());
	}

	private static void registerPlaceholderStrategies(
			Map<AnalyzeType, GraphAnalysisStrategy> map)
	{
		map.put(AnalyzeType.PLANARITY, NO_OP);
		map.put(AnalyzeType.GET_BICONNECTED, NO_OP);
		map.put(AnalyzeType.SPANNING_TREE, NO_OP);
	}

	/**
	 * Executes a graph mutation inside a {@code beginUpdate}/{@code endUpdate}
	 * model transaction.
	 */
	static void runInModelUpdate(mxGraph graph, ThrowingGraphMutation mutation)
			throws StructuralException
	{
		mxIGraphModel model = graph.getModel();
		model.beginUpdate();
		try
		{
			mutation.run();
		}
		finally
		{
			model.endUpdate();
		}
	}

	@FunctionalInterface
	interface ThrowingGraphMutation
	{
		void run() throws StructuralException;
	}

	@FunctionalInterface
	interface VertexExtractor
	{
		Object[] extract(mxAnalysisGraph aGraph) throws StructuralException;
	}

	/**
	 * Evaluates a boolean graph predicate and selects the corresponding message.
	 */
	static final class BooleanPropertyStrategy implements GraphAnalysisStrategy
	{
		private final Predicate<mxAnalysisGraph> predicate;
		private final String trueMessage;
		private final String falseMessage;

		BooleanPropertyStrategy(Predicate<mxAnalysisGraph> predicate,
				String trueMessage, String falseMessage)
		{
			this.predicate = predicate;
			this.trueMessage = trueMessage;
			this.falseMessage = falseMessage;
		}

		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			return predicate.test(aGraph) ? trueMessage : falseMessage;
		}
	}

	/**
	 * Extracts a list of vertices and formats them as {@code "<prefix> [ v1 v2 ]"}.
	 */
	static final class VertexListStrategy implements GraphAnalysisStrategy
	{
		private final VertexExtractor extractor;
		private final String prefix;

		VertexListStrategy(VertexExtractor extractor, String prefix)
		{
			this.extractor = extractor;
			this.prefix = prefix;
		}

		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			try
			{
				Object[] vertices = extractor.extract(aGraph);
				return formatVertexList(prefix, vertices,
						aGraph.getGraph().getModel());
			}
			catch (StructuralException e)
			{
				return e.toString();
			}
		}

		private static String formatVertexList(String prefix, Object[] vertices,
				mxIGraphModel model)
		{
			StringBuilder sb = new StringBuilder(prefix).append(" [");
			for (Object vertex : vertices)
			{
				sb.append(' ').append(model.getValue(vertex));
			}
			sb.append(" ]");
			return sb.toString();
		}
	}

	/**
	 * Formats the graph's cut edges as {@code "Cut edges of the graph are: [ u-v ... ]"}.
	 */
	static final class CutEdgesStrategy implements GraphAnalysisStrategy
	{
		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			Object[] cutEdges = mxGraphStructure.getCutEdges(aGraph);
			mxIGraphModel model = aGraph.getGraph().getModel();
			StringBuilder sb = new StringBuilder(
					"Cut edges of the graph are: [");

			for (Object edge : cutEdges)
			{
				int source = Integer.parseInt(
						(String) model.getValue(aGraph.getTerminal(edge, true)));
				int target = Integer.parseInt((String) model
						.getValue(aGraph.getTerminal(edge, false)));
				sb.append(' ').append(source).append('-').append(target);
			}

			sb.append(" ]");
			return sb.toString();
		}
	}

	/**
	 * Computes graph regularity or reports irregularity when
	 * {@link StructuralException} is thrown.
	 */
	static final class RegularityStrategy implements GraphAnalysisStrategy
	{
		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			try
			{
				int regularity = mxGraphStructure.regularity(aGraph);
				return "Graph regularity is: " + regularity;
			}
			catch (StructuralException e)
			{
				return "The graph is irregular";
			}
		}
	}

	/**
	 * Lists connected components and the total component count.
	 */
	static final class ComponentsStrategy implements GraphAnalysisStrategy
	{
		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			Object[][] components = mxGraphStructure
					.getGraphComponents(aGraph);
			mxIGraphModel model = aGraph.getGraph().getModel();
			StringBuilder sb = new StringBuilder();
			String ls = System.lineSeparator();

			for (int i = 0; i < components.length; i++)
			{
				appendComponentLine(sb, i, components[i], model);
				sb.append(ls);
			}

			sb.append("Number of components: ").append(components.length);
			return sb.toString();
		}

		private static void appendComponentLine(StringBuilder sb, int index,
				Object[] component, mxIGraphModel model)
		{
			sb.append("Component ").append(index).append(" :");
			for (Object vertex : component)
			{
				sb.append(' ').append(model.getValue(vertex));
			}
			sb.append('.');
		}
	}

	/**
	 * Transforms the graph into its complement within a model update.
	 */
	static final class ComplementaryStrategy implements GraphAnalysisStrategy
	{
		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			try
			{
				runInModelUpdate(aGraph.getGraph(), () -> {
					mxGraphStructure.complementaryGraph(aGraph);
					mxGraphStructure.setDefaultGraphStyle(aGraph, true);
				});
			}
			catch (StructuralException e)
			{
				// complementaryGraph does not throw StructuralException
			}
			return null;
		}
	}

	/**
	 * Connects disconnected components within a model update when needed.
	 */
	static final class MakeConnectedStrategy implements GraphAnalysisStrategy
	{
		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			try
			{
				runInModelUpdate(aGraph.getGraph(), () -> {
					if (!mxGraphStructure.isConnected(aGraph))
					{
						mxGraphStructure.makeConnected(aGraph);
						mxGraphStructure.setDefaultGraphStyle(aGraph, false);
					}
				});
			}
			catch (StructuralException e)
			{
				// makeConnected does not throw StructuralException
			}
			return null;
		}
	}

	/**
	 * Simplifies the graph by removing self-loops and parallel edges.
	 */
	static final class MakeSimpleStrategy implements GraphAnalysisStrategy
	{
		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			mxGraphStructure.makeSimple(aGraph);
			return null;
		}
	}

	/**
	 * Reduces the graph to one spanning tree within a model update.
	 */
	static final class OneSpanningTreeStrategy implements GraphAnalysisStrategy
	{
		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			try
			{
				runInModelUpdate(aGraph.getGraph(), () -> {
					aGraph.getGenerator().oneSpanningTree(aGraph, true, true);
					mxGraphStructure.setDefaultGraphStyle(aGraph, false);
				});
				return null;
			}
			catch (StructuralException e)
			{
				return "The graph must be simple and connected";
			}
		}
	}

	/**
	 * Computes all-pairs shortest paths via Floyd-Roy-Warshall and formats the
	 * distance matrix, path matrix, and sample path between first and last
	 * vertices.
	 */
	static final class FloydRoyWarshallStrategy implements GraphAnalysisStrategy
	{
		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			try
			{
				ArrayList<Object[][]> fwiResult = mxTraversal
						.floydRoyWarshall(aGraph);
				Object[][] dist = fwiResult.get(0);
				Object[][] paths = fwiResult.get(1);
				Object[] vertices = aGraph.getChildVertices(
						aGraph.getGraph().getDefaultParent());
				mxCostFunction costFunction = aGraph.getGenerator()
						.getCostFunction();
				mxGraphView view = aGraph.getGraph().getView();

				StringBuilder sb = new StringBuilder();
				appendDistances(sb, dist, vertices.length);
				appendPathInfo(sb, paths, vertices.length, costFunction, view);
				appendSamplePath(sb, aGraph, fwiResult, vertices, costFunction,
						view);
				return sb.toString();
			}
			catch (StructuralException e)
			{
				return e.toString();
			}
		}

		private static void appendDistances(StringBuilder sb, Object[][] dist,
				int vertexNum)
		{
			String ls = System.lineSeparator();
			sb.append("Distances are:").append(ls);
			for (int i = 0; i < vertexNum; i++)
			{
				appendDistanceRow(sb, dist[i], vertexNum);
				sb.append(ls);
			}
		}

		private static void appendDistanceRow(StringBuilder sb, Object[] row,
				int vertexNum)
		{
			sb.append('[');
			for (int j = 0; j < vertexNum; j++)
			{
				double rounded = Math.round((Double) row[j] * 100.0) / 100.0;
				sb.append(' ').append(rounded);
			}
			sb.append("] ");
		}

		private static void appendPathInfo(StringBuilder sb, Object[][] paths,
				int vertexNum, mxCostFunction costFunction, mxGraphView view)
		{
			String ls = System.lineSeparator();
			sb.append("Path info:").append(ls);
			for (int i = 0; i < vertexNum; i++)
			{
				appendPathInfoRow(sb, paths[i], vertexNum, costFunction, view);
				sb.append(ls);
			}
		}

		private static void appendPathInfoRow(StringBuilder sb, Object[] row,
				int vertexNum, mxCostFunction costFunction, mxGraphView view)
		{
			sb.append('[');
			for (int j = 0; j < vertexNum; j++)
			{
				if (row[j] != null)
				{
					sb.append(' ').append(
							costFunction.getCost(view.getState(row[j])));
				}
				else
				{
					sb.append(" -");
				}
			}
			sb.append(" ]");
		}

		private static void appendSamplePath(StringBuilder sb,
				mxAnalysisGraph aGraph, ArrayList<Object[][]> fwiResult,
				Object[] vertices, mxCostFunction costFunction,
				mxGraphView view)
		{
			int vertexNum = vertices.length;
			try
			{
				Object[] path = mxTraversal.getWFIPath(aGraph, fwiResult,
						vertices[0], vertices[vertexNum - 1]);
				sb.append("The path from ")
						.append(costFunction
								.getCost(view.getState(vertices[0])))
						.append(" to ")
						.append(costFunction.getCost(
								view.getState(vertices[vertexNum - 1])))
						.append(" is:");

				for (Object node : path)
				{
					sb.append(' ')
							.append(costFunction.getCost(view.getState(node)));
				}
			}
			catch (StructuralException e)
			{
				sb.append(e.toString());
			}
		}
	}

	/**
	 * Placeholder strategy for analysis types marked as unimplemented.
	 */
	static final class NoOpStrategy implements GraphAnalysisStrategy
	{
		@Override
		public String analyze(mxAnalysisGraph aGraph)
		{
			return null;
		}
	}
}
