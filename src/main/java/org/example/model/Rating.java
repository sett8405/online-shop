package org.example.model;

/**
 * An immutable rating score between 1 and 5.
 */
public final class Rating {

    public static final int MIN_SCORE = 1;
    public static final int MAX_SCORE = 5;

    private final int score;

    /**
     * Creates a rating.
     *
     * @throws IllegalArgumentException if {@code score} is outside 1..5
     */
    public Rating(int score) {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                    "Rating must be between " + MIN_SCORE + " and " + MAX_SCORE + ".");
        }
        this.score = score;
    }

    public int score() {
        return score;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Rating)) {
            return false;
        }
        return score == ((Rating) other).score;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(score);
    }

    @Override
    public String toString() {
        return String.valueOf(score);
    }
}
