package org.example;

import java.util.Comparator;
import java.util.List;

public abstract class AbstractStorage {
    public abstract void add(Dishwasher item);
    public abstract boolean update(int id, Dishwasher updatedItem);
    public abstract boolean remove(int id);
    public abstract Dishwasher getById(int id);
    public abstract void printAllUsingIterator();
    public abstract List<Dishwasher> getAllAsList();
    public abstract void clear();
    public abstract void sort(Comparator<Dishwasher> comparator);
}
