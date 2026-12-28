package jquanta.maths.voting;

/// A rule that turns votes into seats. Seats are whole, so somebody always gets a bit too much, and somebody a bit too
/// little. The rule says who.
///
/// It also divides the seats of a parliament over states: then the "votes" are the people who live there.
public interface Apportionment {

    /// Divides the seats.
    ///
    /// @param votes the votes of every party that takes part. For a threshold, use [Tally#withAtLeast] first
    /// @param seats how many seats there are
    /// @throws IllegalArgumentException if the number of seats is below 0
    /// @throws TieException if two parties have exactly the same right to the last seat
    <P> Seats<P> divide(Tally<P> votes, int seats);
}
