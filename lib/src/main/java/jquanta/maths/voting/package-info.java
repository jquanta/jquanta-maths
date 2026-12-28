/// Elections, and other ways to share: who wins, who gets how many seats, who has the most power, and what is fair.
///
/// - **Seats for parties:** a [jquanta.maths.voting.Tally] has the votes. A [jquanta.maths.voting.DivisorMethod] or a
///   [jquanta.maths.voting.QuotaMethod] turns them into [jquanta.maths.voting.Seats].
/// - **One winner:** [jquanta.maths.voting.Ballots] have the whole order of every voter. A
///   [jquanta.maths.voting.SingleWinner] finds the winner, and [jquanta.maths.voting.Condorcet] compares two by two.
/// - **A few winners:** [jquanta.maths.voting.SingleTransferableVote].
/// - **Power:** a [jquanta.maths.voting.WeightedVote] tells how often each member decides.
/// - **Fair shares:** [jquanta.maths.voting.RentDivision] and [jquanta.maths.voting.AdjustedWinner].
///
/// All of them count with whole numbers, so no seat ever moves because of a rounding mistake. And if there is a tie, they
/// don't choose silently: you get a [jquanta.maths.voting.TieException].
package jquanta.maths.voting;
