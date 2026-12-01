package org.example;

import java.util.*;

public class MapStorage extends AbstractStorage {
    private final SortedMap<Integer, Dishwasher> map = new TreeMap<>();

    @Override
    public void add(Dishwasher item) {
        if (map.containsKey(item.getId())) {
            System.out.println("Ошибка: Объект с ID " + item.getId() + " уже существует в Map!");
            return;
        }
        map.put(item.getId(), item);
    }

    @Override
    public boolean update(int id, Dishwasher updatedItem) {
        if (map.containsKey(id)) {
            updatedItem.setId(id);
            map.put(id, updatedItem);
            return true;
        }
        return false;
    }

    @Override
    public boolean remove(int id) {
        return map.remove(id) != null;
    }

    @Override
    public Dishwasher getById(int id) {
        return map.get(id);
    }

    @Override
    public void printAllUsingIterator() {
        if (map.isEmpty()) {
            System.out.println("[Map пуст]");
            return;
        }
        Iterator<Map.Entry<Integer, Dishwasher>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Dishwasher> entry = iterator.next();
            System.out.println("Key [" + entry.getKey() + "] -> " + entry.getValue());
        }
    }

    @Override
    public List<Dishwasher> getAllAsList() {
        return new ArrayList<>(map.values());
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public void sort(Comparator<Dishwasher> comparator) {
        List<Dishwasher> tempList = new ArrayList<>(map.values());
        tempList.sort(comparator);
        for (Dishwasher d : tempList) {
            System.out.println(d);
        }
    }
}
