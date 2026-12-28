/// Statistics that knows its units. A [jquanta.maths.stats.Sample] of lengths has a mean that is a length, and Java doesn't
/// let you compare it with a sample of durations.
///
/// Every chance is a [jquanta.common.Probability]: how sure you want to be, which part is below a value, and a p-value.
/// So 95 instead of 0.95 gives an error, and not a strange answer.
///
/// [Apache Commons Statistics](https://commons.apache.org/proper/commons-statistics/) does the difficult calculations. You
/// don't see it: no public method has one of its types.
package jquanta.maths.stats;
