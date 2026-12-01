package RepositoryTests.Helpers;

import Repository.Helpers.SQLCondition;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SQLConditionTest {
    @Test
    public void testInit(){
        SQLCondition condition = new SQLCondition("id=?", List.of(3));
        assertEquals("id=?",condition.getSQLCondition());
        assertEquals(3,condition.getParameters().getFirst());
    }
    @Test
    public void testCompose(){
        SQLCondition condition = new SQLCondition("id=?", new ArrayList<>(List.of(3)));
        SQLCondition newCondition =  new SQLCondition("(name=? OR name=?)", new ArrayList<>(List.of("abc","def")));
        condition.compose(newCondition);
        assertEquals("id=? AND (name=? OR name=?)",condition.getSQLCondition());
        assertEquals("abc",condition.getParameters().get(1));
        assertEquals("def",condition.getParameters().get(2));
    }
}