package com.github.maxpesh;

public interface Sorter<T extends Comparable<T>> {
    void sort(T[] array);
}
