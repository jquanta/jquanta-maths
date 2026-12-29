package jquanta.maths.queues;

import jquanta.common.Probability;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Frequency;

/// One line of customers, and one or more servers, such as the cashiers in a shop, or the beds in a hospital. Who comes first
/// is helped first, by the first server that is free.
///
/// Customers come at random, and also the time that it takes to help them is random (it has an exponential distribution).
/// In books, this is called an M/M/c queue. All answers are averages over a long time, in which nothing changes.
///
/// ```
/// Frequency arrivals = Duration.of(75, "s").reciprocal();    // one customer in 75 seconds
/// Duration service = Duration.of(1, "min");
/// new WaitingLine(arrivals, service, 1).waiting();    // 4 minutes, with one cashier
/// new WaitingLine(arrivals, service, 2).waiting();    // 11 seconds, with two
/// ```
///
/// @param arrivals how often a new customer comes, on average
/// @param service how long it takes to help one customer, on average
/// @param servers how many customers can be helped at the same time
public record WaitingLine(Frequency arrivals, Duration service, int servers) {

    /// Makes the line.
    ///
    /// @throws IllegalArgumentException if there is nobody to help the customers, if a number isn't positive, or if more
    ///                                  customers come than the servers can help. Then the line grows forever, and there is no
    ///                                  average
    public WaitingLine {
        if (servers < 1) {
            throw new IllegalArgumentException("Somebody must help the customers, so not " + servers + " servers");
        }
        if (!(arrivals.si() > 0 && service.si() > 0)) {
            throw new IllegalArgumentException("Customers must come, and helping them must take some time, not "
                    + arrivals + " and " + service);
        }
        double busy = arrivals.multiply(service).si();
        if (!(busy < servers)) {
            throw new IllegalArgumentException("There is work for " + busy + " servers, and there are only " + servers
                    + ", so this line grows forever");
        }
    }

    /// Which part of the time a server is busy: 0.8 if they help customers for 48 minutes of every hour.
    public double load() {
        return work() / servers;
    }

    /// The chance that a new customer has to wait, because all servers are busy. This is the formula Erlang C.
    public Probability chanceToWait() {
        // First Erlang B, the chance if nobody would wait. This way, no number gets too large, not even for 1000 servers
        double lost = 1;
        for (int server = 1; server <= servers; server++) {
            lost = work() * lost / (server + work() * lost);
        }
        return new Probability(lost / (1 - load() * (1 - lost)));
    }

    /// The chance that a new customer waits longer than this.
    ///
    /// @throws IllegalArgumentException if the time is negative
    public Probability chanceToWaitLongerThan(Duration time) {
        if (!(time.si() >= 0)) {
            throw new IllegalArgumentException("Nobody waits less than no time, so not " + time);
        }
        return new Probability(chanceToWait().value() * Math.exp(-time.si() / waitingIfYouWait()));
    }

    /// How long a customer waits, on average, before somebody helps them. Those who don't have to wait count too.
    public Duration waiting() {
        return Duration.ofSi(chanceToWait().value() * waitingIfYouWait());
    }

    /// How long a customer is here, on average: waiting, and being helped.
    public Duration timeInside() {
        return waiting().add(service);
    }

    /// How many customers are waiting, on average. This is Little's law: how often they come × how long they wait.
    public double peopleWaiting() {
        return arrivals.multiply(waiting()).si();
    }

    /// How many customers are here, on average: waiting, or being helped.
    public double peopleInside() {
        return arrivals.multiply(timeInside()).si();
    }

    /// How many servers are busy, on average.
    private double work() {
        return arrivals.multiply(service).si();
    }

    /// In seconds, only for those who have to wait.
    private double waitingIfYouWait() {
        return service.si() / (servers - work());
    }
}
