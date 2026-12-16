package Service.Records;

import java.time.Month;

/**
 * Stores the number of new friendships created in a month.
 *
 * @param count the number of new friendships
 * @param month the month
 */
public record NewFriendMonthRecord(Long count, Month month) {
}
