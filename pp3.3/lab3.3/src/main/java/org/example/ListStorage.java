package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class ListStorage extends AbstractStorage {
    private final List<Dishwasher> list = new ArrayList<>();

    @Override
    public void add(Dishwasher item) {
        if (getById(item.getId()) != null) {
            System.out.println("Ошибка: Объект с ID " + item.getId() + " уже существует в List!");
            return;
        }
        list.add(item);
    }

    @Override
    public boolean update(int id, Dishwasher updatedItem) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                updatedItem.setId(id);
                list.set(i, updatedItem);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean remove(int id) {
        Iterator<Dishwasher> iterator = list.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == id) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public Dishwasher getById(int id) {
        for (Dishwasher d : list) {
            if (d.getId() == id) return d;
        }
        return null;
    }

    @Override
    public void printAllUsingIterator() {
        if (list.isEmpty()) {
            System.out.println("[List пуст]");
            return;
        }
        Iterator<Dishwasher> iterator = list.iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }

    @Override
    public List<Dishwasher> getAllAsList() {
        return new ArrayList<>(list);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public void sort(Comparator<Dishwasher> comparator) {
        list.sort(comparator);
    }
}
