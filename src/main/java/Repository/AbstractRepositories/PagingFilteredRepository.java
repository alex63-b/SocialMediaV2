package Repository.AbstractRepositories;

import Domain.Objects.Entity;
import Repository.Helpers.SQLCondition;
import util.paging.Page;
import util.paging.Pageable;

/**
 * Paging repository that additionally supports SQL-condition filtering.
 *
 * @param <ID> the entity identifier type
 * @param <E> the entity type
 */
public interface PagingFilteredRepository<ID, E extends Entity<ID>> extends PagingRepository<ID, E>{
    /**
     * Finds entities on a requested page that satisfy a SQL condition.
     *
     * @param pageable the page number and page size
     * @param filter the SQL condition and its bound parameters
     * @return a page containing matching entities
     */
    Page<E> findFilteredOnPage(Pageable pageable, SQLCondition filter);
}
