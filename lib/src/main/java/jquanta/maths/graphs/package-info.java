/// Networks: things that are connected, such as friends, web pages, airports or towns. In maths, they are called graphs.
///
/// - **Who is connected to whom:** a [jquanta.maths.graphs.Graph] has nodes and [jquanta.maths.graphs.Link]s. It tells how many
///   steps it takes to get somewhere, and which parts are left after something breaks.
/// - **How far, how long, how much:** in a [jquanta.maths.graphs.WeightedGraph], every link has a length, a time, or another
///   quantity. It finds the shortest [jquanta.maths.graphs.Path], and the cheapest way to connect everything.
/// - **Who is important:** [jquanta.maths.graphs.PageRank] and [jquanta.maths.graphs.Centrality].
///
/// A node can be anything: a `String`, your own `record` or an `enum`. No graph ever changes: `with` and `without` give you a
/// new one.
package jquanta.maths.graphs;
