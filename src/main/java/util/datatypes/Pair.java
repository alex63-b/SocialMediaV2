package util.datatypes;

import java.util.Objects;

/**
 * Stores two values of potentially different types.
 *
 * @param <K> the type of the first value
 * @param <V> the type of the second value
 */
public record Pair<K, V>(K first, V second) {

}
