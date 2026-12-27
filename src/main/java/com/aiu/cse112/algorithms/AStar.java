package com.aiu.cse112.algorithms;

import com.aiu.cse112.graph.Edge;
import com.aiu.cse112.graph.Graph;
import com.aiu.cse112.graph.Node;

import java.util.*;
import java.util.function.ToDoubleBiFunction;

/**
 * A* search for point-to-point shortest paths.
 *
 * <p>Compared in §6.3 of THEORETICAL_ANALYSIS.md. With an admissible
 * and consistent heuristic, A* returns an optimal path while
 * exploring only the part of the graph that lies "towards" the
 * target, often dramatically faster than Dijkstra in practice.</p>
 *
 * <p>The default heuristic is the great-circle (haversine) distance
 * to the target, scaled by {@link #admissibleScale}. The scaling is
 * needed because several roads in the dataset are recorded as shorter
 * than the straight line between their endpoints, so the raw distance
 * can overestimate the remaining cost. The scale is computed from the
 * current edge weights, so it also works for time-based weights.</p>
 *
 * <p>When the heuristic is identically zero, A* reduces to
 * Dijkstra's algorithm — this is a standard sanity check used in
 * the unit tests.</p>
 */
public final class AStar {

    private record HeapEntry(double f, String vertex) implements Comparable<HeapEntry> {
        @Override public int compareTo(HeapEntry o) { return Double.compare(this.f, o.f); }
    }

    private AStar() { /* static utility */ }

    /** Raw haversine distance (km). Not admissible on this dataset unless scaled. */
    public static final ToDoubleBiFunction<Node, Node> HAVERSINE_KM = Node::haversineKm;

    public static ShortestPathResult run(Graph g, String source, String target) {
        double scale = admissibleScale(g);
        return run(g, source, target, (a, b) -> scale * a.haversineKm(b));
    }

    /**
     * Largest factor c with {@code c * haversine(u, v) <= weight(u, v)} on every edge.
     * By the triangle inequality the scaled distance is then admissible and consistent.
     */
    public static double admissibleScale(Graph g) {
        double scale = Double.POSITIVE_INFINITY;
        for (String u : g.vertexIds()) {
            for (Edge e : g.neighbors(u)) {
                double km = g.node(u).haversineKm(g.node(e.dst()));
                if (km > 0) scale = Math.min(scale, e.weight() / km);
            }
        }
        return Double.isInfinite(scale) ? 0.0 : scale;
    }

    public static ShortestPathResult run(Graph g, String source, String target,
                                         ToDoubleBiFunction<Node, Node> heuristic) {
        if (g.node(source) == null) throw new NoSuchElementException(source);
        if (g.node(target) == null) throw new NoSuchElementException(target);

        Map<String, Double> gScore  = new HashMap<>();
        Map<String, String> prev    = new HashMap<>();
        Map<String, Boolean> closed = new HashMap<>();
        for (String v : g.vertexIds()) {
            gScore.put(v, Double.POSITIVE_INFINITY);
            prev.put(v, null);
            closed.put(v, false);
        }
        gScore.put(source, 0.0);

        Node tgt = g.node(target);
        PriorityQueue<HeapEntry> open = new PriorityQueue<>();
        open.add(new HeapEntry(heuristic.applyAsDouble(g.node(source), tgt), source));

        long ops = 0, pops = 0;
        while (!open.isEmpty()) {
            HeapEntry top = open.poll();
            String u = top.vertex();
            if (closed.get(u)) continue;
            closed.put(u, true);
            pops++;
            if (u.equals(target)) break;

            for (Edge e : g.neighbors(u)) {
                ops++;
                double tentative = gScore.get(u) + e.weight();
                if (tentative < gScore.get(e.dst())) {
                    gScore.put(e.dst(), tentative);
                    prev.put(e.dst(), u);
                    double f = tentative + heuristic.applyAsDouble(g.node(e.dst()), tgt);
                    open.add(new HeapEntry(f, e.dst()));
                }
            }
        }

        return new ShortestPathResult(gScore, prev, ops, pops);
    }
}
