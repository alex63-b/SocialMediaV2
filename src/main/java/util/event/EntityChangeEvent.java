package util.event;

/**
 * An entity was added, updated or deleted.
 * One generic class for all the entities: EntityChangeEvent&lt;Movie&gt;, EntityChangeEvent&lt;Screening&gt;.
 */
public record EntityChangeEvent<E>(EntityChangeEventType type, E entity, E oldEntity) implements Event {
    /**
     * @param type - what happened
     * @param data - the entity after the change (for DELETE: the deleted entity)
     */
    public EntityChangeEvent(EntityChangeEventType type, E data) {
        this(type, data, null);
    }

    /**
     * @param type      - what happened
     * @param entity    - the entity after the change
     * @param oldEntity - the entity before the change (for UPDATE)
     */
    public EntityChangeEvent {
    }
}
