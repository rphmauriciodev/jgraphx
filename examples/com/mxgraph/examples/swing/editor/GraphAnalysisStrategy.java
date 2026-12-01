package com.mxgraph.examples.swing.editor;

import com.mxgraph.analysis.mxAnalysisGraph;

/**
 * Strategy contract for executing a graph analysis or structural transformation
 * on an {@link mxAnalysisGraph} and returning an optional textual report for
 * presentation.
 */
@FunctionalInterface
public interface GraphAnalysisStrategy
{
	/**
	 * Executes the analysis or transformation on the given graph.
	 *
	 * @param aGraph the analysis graph already bound to the target {@code mxGraph}
	 * @return formatted output text to present to the user, or {@code null} when
	 *         the operation produces no output
	 */
	String analyze(mxAnalysisGraph aGraph);
}
