package Repository.Helpers;

import java.util.ArrayList;
import java.util.List;

/**
 * SQL WHERE fragment together with the parameters bound to it.
 */
public class SQLCondition {
    private String sqlCondition;
    private final List<Object> parameters;
    /**
     * Creates an SQL condition.
     *
     * @param sqlCondition the SQL fragment
     * @param parameters the values bound to placeholders in the fragment
     */
    public SQLCondition(String sqlCondition, List<Object> parameters){
        this.sqlCondition = sqlCondition;
        this.parameters = parameters;
    }
    /**
     * Returns the SQL fragment.
     *
     * @return the SQL fragment
     */
    public String getSQLCondition(){
        return sqlCondition;
    }
    /**
     * Returns the bound parameter values.
     *
     * @return the parameter values
     */
    public List<Object> getParameters(){
        return parameters;
    }
    /**
     * Combines this condition with another condition using {@code AND}.
     *
     * @param other the condition to append
     */
    public void compose(SQLCondition other){
        this.sqlCondition += " AND " + other.sqlCondition;
        this.parameters.addAll(other.parameters);
    }
}
